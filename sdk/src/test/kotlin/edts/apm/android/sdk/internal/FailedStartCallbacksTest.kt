package edts.apm.android.sdk.internal

import android.app.Activity
import android.app.Application
import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import androidx.test.core.app.ApplicationProvider
import androidx.work.Configuration
import androidx.work.testing.WorkManagerTestInitHelper
import edts.apm.android.sdk.APM
import edts.apm.android.sdk.ApmConfig
import io.mockk.mockk
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.io.File
import java.util.concurrent.Executors

/**
 * A63 — a start that fails at its last step (`SyncScheduler.scheduleNext`, WorkManager not initialized) has
 * already registered the connectivity watcher and the lifecycle callbacks. Both call `SyncScheduler.triggerNow`
 * later, on the connectivity callback thread and on the main thread. Neither may throw into the host app
 * (CONSTITUTION rule 1), whatever state the start was left in.
 */
@RunWith(RobolectricTestRunner::class)
class FailedStartCallbacksTest {

    private lateinit var app: Application

    @Before fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        WorkManagerTestInitHelper.initializeTestWorkManager(app, Configuration.Builder().setExecutor(Executors.newSingleThreadExecutor()).build())
    }

    @After fun tearDown() {
        // Leave WorkManager usable for whatever runs next in this JVM.
        WorkManagerTestInitHelper.initializeTestWorkManager(app, Configuration.Builder().setExecutor(Executors.newSingleThreadExecutor()).build())
        ApmRuntime.current?.userIds?.awaitPersisted()
        ApmRuntime.reset()
        NoBackupPrefs.awaitPendingWrites()
        SdkStorage.queueDir(app).deleteRecursively()
        SdkStorage.configCache(app).delete()
        File(SdkStorage.root(app), SdkStorage.STATE_FILE_NAME).delete()
    }

    private fun config() = ApmConfig(
        appId = "edts.apm.android.sdk", appVersion = "2.0", appBuild = "200",
        ingestUrl = "https://ingest.example.com/v1/ingest", appKey = "k"
    )

    /** Makes `WorkManager.getInstance` throw, as in a host that has not initialized WorkManager yet. */
    private fun breakWorkManager() {
        val impl = Class.forName("androidx.work.impl.WorkManagerImpl")
        for (field in listOf("sDelegatedInstance", "sDefaultInstance")) {
            impl.getDeclaredField(field).apply { isAccessible = true }.set(null, null)
        }
    }

    /** One start attempt run to its end (off the main thread `APM.start` runs it inline), as in A62. */
    private fun failedStart() {
        breakWorkManager()
        val attempt = Thread { APM.start(app, config()) }.apply { start() }
        attempt.join(10_000)
        assertFalse("the start attempt did not finish", attempt.isAlive)
        assertFalse("the start must have failed for this test to mean anything", APM.isStarted)
    }

    @Test fun `connectivity coming back after a failed start does not throw`() {
        failedStart()

        val cm = app.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val callbacks = shadowOf(cm).networkCallbacks
        assertTrue("the failed start registered no network callback, so this test proves nothing", callbacks.isNotEmpty())
        // Each callback as the system would call it when a network becomes available.
        callbacks.toList().forEach { it.onAvailable(mockk<Network>()) }
    }

    @Test fun `the app going to background after a failed start does not throw`() {
        failedStart()

        // The launch observers registered at the top of APM.start() forward to the start's lifecycle tracker,
        // whose background transition asks for a sync.
        Robolectric.buildActivity(Activity::class.java).setup().pause().stop()
    }
}
