package edts.apm.android.sdk.queue

import edts.apm.android.sdk.core.Event
import edts.apm.android.sdk.core.EventContext
import edts.apm.android.sdk.core.EventType
import edts.apm.android.sdk.core.SdkHealth
import kotlinx.serialization.json.JsonObject
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File
import java.util.UUID

/**
 * A64 — the queue is FIFO by write order, not by file mtime.
 *
 * Ordering by `lastModified()` breaks in two ordinary situations: several events written in the same
 * millisecond (a tie that `listFiles()` resolves in no particular order), and a wall clock moved back
 * (the user, the network time) — a later write then sorts before an earlier one, and eviction drops the
 * wrong event. Neither may change which event is sent, or evicted, first.
 */
class DiskEventQueueOrderTest {

    @get:Rule val tmp = TemporaryFolder()

    private lateinit var dir: File
    private lateinit var health: SdkHealth

    @Before fun setUp() {
        dir = tmp.newFolder("queue")
        health = SdkHealth()
    }

    private fun event(seq: Long) = Event(
        eventId = UUID.randomUUID().toString(),
        type = EventType.ERROR,
        tsClient = "2026-12-21T00:00:00.000Z",
        seq = seq,
        attrs = JsonObject(emptyMap()),
        ctx = EventContext()
    )

    private fun DiskEventQueue.seqs(): List<Long> = peek(1_000).map { it.event.seq }

    private fun evtFiles(): List<File> = dir.listFiles { f -> f.name.endsWith(".evt") }!!.toList()

    @Test fun `events written in a burst come back in write order`() {
        val queue = DiskEventQueue(dir, health)
        // No pause between writes: most of these share a millisecond.
        (1L..200L).forEach { queue.enqueue(event(it)) }

        assertEquals((1L..200L).toList(), queue.seqs())
    }

    @Test fun `a clock moved back does not put a later write first`() {
        val queue = DiskEventQueue(dir, health)
        queue.enqueue(event(1))
        // The clock is moved back one hour after the first write: the first file now looks newer.
        evtFiles().single().setLastModified(System.currentTimeMillis() + 3_600_000L)
        queue.enqueue(event(2))

        assertEquals(listOf(1L, 2L), queue.seqs())
    }

    @Test fun `eviction drops the earliest write even when the clock moved back`() {
        val queue = DiskEventQueue(dir, health, maxEvents = 2, maxBytes = Long.MAX_VALUE)
        queue.enqueue(event(1))
        evtFiles().single().setLastModified(System.currentTimeMillis() + 3_600_000L)
        queue.enqueue(event(2))
        queue.enqueue(event(3))   // full: the earliest write (1) must go

        assertEquals(listOf(2L, 3L), queue.seqs())
        assertEquals(1L, health.snapshot().dropped)
    }

    @Test fun `order carries over to the next process`() {
        val first = DiskEventQueue(dir, health)
        first.enqueue(event(1))
        first.enqueue(event(2))
        // Make the earlier process's files look newer than anything written next.
        evtFiles().forEach { it.setLastModified(System.currentTimeMillis() + 3_600_000L) }

        val next = DiskEventQueue(dir, health)
        next.enqueue(event(3))

        assertEquals(listOf(1L, 2L, 3L), next.seqs())
    }

    @Test fun `files written by an older build go first, oldest mtime first, then new writes`() {
        // An older build named files <uuid>.evt and relied on mtime; put two there, out of name order.
        val writer = DiskEventQueue(tmp.newFolder("scratch"), SdkHealth())
        writer.enqueue(event(1)); writer.enqueue(event(2))
        val payloads = writer.peek(2).associate { it.event.seq to File(it.id).readBytes() }
        val now = System.currentTimeMillis()
        File(dir, "${UUID.randomUUID()}.evt").apply { writeBytes(payloads.getValue(2)); setLastModified(now - 1_000) }
        File(dir, "${UUID.randomUUID()}.evt").apply { writeBytes(payloads.getValue(1)); setLastModified(now - 2_000) }

        val queue = DiskEventQueue(dir, health)
        queue.enqueue(event(3))

        assertEquals(listOf(1L, 2L, 3L), queue.seqs())
    }
}
