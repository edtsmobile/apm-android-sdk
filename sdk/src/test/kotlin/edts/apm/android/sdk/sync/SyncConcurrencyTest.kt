package edts.apm.android.sdk.sync

import android.content.Context
import android.os.Looper
import androidx.test.core.app.ApplicationProvider
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import edts.apm.android.sdk.core.AppInfo
import edts.apm.android.sdk.core.DeviceInfo
import edts.apm.android.sdk.core.Envelope
import edts.apm.android.sdk.core.Event
import edts.apm.android.sdk.core.EventContext
import edts.apm.android.sdk.core.EventType
import edts.apm.android.sdk.core.IntegrityInfo
import edts.apm.android.sdk.core.SdkHealth
import edts.apm.android.sdk.core.UserIdSource
import edts.apm.android.sdk.queue.EventQueue
import edts.apm.android.sdk.queue.QueueStats
import edts.apm.android.sdk.queue.QueuedEvent
import kotlinx.serialization.json.JsonObject
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import java.util.Collections
import java.util.UUID
import java.util.concurrent.CountDownLatch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit

/**
 * A60 — two sync runs at once must never upload the same batch.
 *
 * `SyncScheduler` enqueues with `ExistingWorkPolicy.REPLACE`, and WorkManager does not stop a running
 * `Worker` it replaces: `doWork()` carries on while the replacement starts on another executor thread.
 * So a `triggerNow` (connectivity back, app to background) during an upload means two runs draining
 * one queue. Each event must still reach the server once, and `sdk.health.sent` must count it once.
 */
@RunWith(RobolectricTestRunner::class)
class SyncConcurrencyTest {

    /** Thread-safe in-memory queue: the real [edts.apm.android.sdk.queue.DiskEventQueue] is too. */
    private class SharedQueue(count: Int) : EventQueue {
        private val events = Collections.synchronizedList((1..count).map { queued(it) }.toMutableList())
        override fun enqueue(event: Event) = true
        override fun peek(maxCount: Int): List<QueuedEvent> = synchronized(events) { events.take(maxCount) }
        override fun delete(ids: List<String>) { synchronized(events) { events.removeAll { it.id in ids } } }
        override fun stats() = QueueStats(events.size, 0)
    }

    /**
     * Records every uploaded event id. The first upload parks until [release] opens, which holds the
     * first run in the middle of its request — the moment a `triggerNow` races it in production.
     */
    private class GatedUploader : Uploader {
        val firstUploadEntered = CountDownLatch(1)
        val release = CountDownLatch(1)
        val uploadedEventIds: MutableList<String> = Collections.synchronizedList(mutableListOf())
        @Volatile var gated = true

        override fun upload(envelope: Envelope): UploadResult {
            synchronized(uploadedEventIds) { envelope.events.forEach { uploadedEventIds.add(it.eventId) } }
            if (gated) {
                gated = false
                firstUploadEntered.countDown()
                release.await(10, TimeUnit.SECONDS)
            }
            return UploadResult.HttpResponse(202, null)
        }
    }

    private var pool: ExecutorService? = null

    @After fun tearDown() {
        pool?.shutdownNow()
    }

    @Test fun `two concurrent syncOnce calls upload each event once`() {
        val queue = SharedQueue(3)
        val uploader = GatedUploader()
        val health = SdkHealth()
        val engine = SyncEngine(queue, uploader, health, ::staticContext)

        val first = Thread { engine.syncOnce() }.apply { start() }
        assertTrue("first upload never started", uploader.firstUploadEntered.await(5, TimeUnit.SECONDS))

        // The second run starts while the first is inside its upload, as a replacement worker does.
        val second = Thread { engine.syncOnce() }.apply { start() }
        waitUntil { uploader.uploadedEventIds.size > 3 || second.state == Thread.State.BLOCKED || !second.isAlive }

        uploader.release.countDown()
        first.join(5_000)
        second.join(5_000)

        assertEachEventUploadedOnce(uploader, expected = 3)
        assertEquals("sdk.health.sent counts each event once", 3L, health.snapshot().sent)
    }

    @Test fun `triggerNow during a running upload does not upload the batch twice`() {
        val context: Context = ApplicationProvider.getApplicationContext()
        val queue = SharedQueue(3)
        val uploader = GatedUploader()
        val engine = SyncEngine(queue, uploader, SdkHealth(), ::staticContext)
        pool = Executors.newFixedThreadPool(2)
        WorkManagerTestInitHelper.initializeTestWorkManager(
            context,
            Configuration.Builder()
                .setExecutor(pool!!)
                .setWorkerFactory(SyncWorkerFactory({ engine }, uploadIntervalMs = 30_000L))
                .build()
        )
        val workManager = WorkManager.getInstance(context)
        val driver = WorkManagerTestInitHelper.getTestDriver(context)!!

        SyncScheduler.scheduleNext(context, delayMs = 0L)
        val firstRun = workManager.getWorkInfosForUniqueWork(SyncScheduler.UNIQUE_WORK_NAME).get().single().id
        driver.setAllConstraintsMet(firstRun)
        assertTrue("first run never reached its upload", awaitIdling(uploader.firstUploadEntered))

        // Connectivity comes back (or the app goes to background) while the first run is uploading.
        SyncScheduler.triggerNow(context)
        idleMain()
        val replacement = workManager.getWorkInfosForUniqueWork(SyncScheduler.UNIQUE_WORK_NAME).get()
            .single { it.id != firstRun && it.state == WorkInfo.State.ENQUEUED }.id
        driver.setAllConstraintsMet(replacement)
        // Give the replacement run time to reach the queue while the first one is still parked.
        waitUntil { uploader.uploadedEventIds.size > 3 }

        uploader.release.countDown()
        waitUntil { queue.stats().eventCount == 0 && pool!!.let { (it as java.util.concurrent.ThreadPoolExecutor).activeCount == 0 } }

        assertEachEventUploadedOnce(uploader, expected = 3)
    }

    private fun assertEachEventUploadedOnce(uploader: GatedUploader, expected: Int) {
        val ids = synchronized(uploader.uploadedEventIds) { uploader.uploadedEventIds.toList() }
        val repeated = ids.groupingBy { it }.eachCount().filterValues { it > 1 }
        assertTrue("events uploaded more than once: $repeated", repeated.isEmpty())
        assertEquals(expected, ids.size)
    }

    private fun awaitIdling(latch: CountDownLatch): Boolean {
        val deadline = System.currentTimeMillis() + 5_000
        while (System.currentTimeMillis() < deadline) {
            idleMain()
            if (latch.await(20, TimeUnit.MILLISECONDS)) return true
        }
        return false
    }

    /** Polls [condition] for up to [timeoutMs], idling the main looper between polls; never fails by itself. */
    private fun waitUntil(timeoutMs: Long = 1_000, condition: () -> Boolean) {
        val deadline = System.currentTimeMillis() + timeoutMs
        while (System.currentTimeMillis() < deadline && !condition()) {
            idleMain()
            Thread.sleep(10)
        }
    }

    private fun idleMain() {
        shadowOf(Looper.getMainLooper()).idle()
    }

    private companion object {
        fun queued(n: Int) = QueuedEvent(
            id = "id-$n",
            event = Event(
                eventId = UUID.randomUUID().toString(),
                type = EventType.ERROR,
                tsClient = "2026-12-21T00:00:00.000Z",
                seq = n.toLong(),
                attrs = JsonObject(emptyMap()),
                ctx = EventContext()
            ),
            sizeBytes = 10
        )

        fun staticContext() = EnvelopeStaticContext(
            sdkName = "apm-android-sdk",
            sdkVersion = "0.1.0",
            app = AppInfo("edts.apm.android.sdk", "1.0", "100"),
            device = DeviceInfo(osVersion = "14", model = "Pixel 9", locale = "id_ID", timezone = "Asia/Jakarta"),
            integrity = IntegrityInfo(),
            installId = "install-1",
            sessionId = "session-1",
            userId = "user-1",
            userIdSource = UserIdSource.HOST
        )
    }
}
