package com.arjun.visitlog.sync

import com.arjun.visitlog.data.Outcome
import com.arjun.visitlog.data.SyncStatus
import com.arjun.visitlog.data.Visit
import java.io.IOException
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.yield
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncEngineTest {

    private val store = InMemoryStore()
    private val server = FakeVisitApi(delayMillis = 0)

    @Test
    fun `failed visit is kept and syncs on retry`() = runBlocking {
        store.add("a")
        val engine = SyncEngine(store, server)

        server.serverDown.value = true
        assertFalse(engine.syncAll())
        assertEquals(SyncStatus.FAILED, store.statusOf("a"))

        server.serverDown.value = false
        assertTrue(engine.syncAll())
        assertEquals(SyncStatus.SYNCED, store.statusOf("a"))
        assertEquals(1, server.receivedCount)
    }

    @Test
    fun `visit is not duplicated when the server saves it but the reply is lost`() = runBlocking {
        store.add("a")
        var loseReply = true
        val flaky = api { visit ->
            server.upload(visit)
            if (loseReply) throw IOException("Connection dropped")
        }
        val engine = SyncEngine(store, flaky)

        assertFalse(engine.syncAll())
        loseReply = false
        assertTrue(engine.syncAll())

        assertEquals(SyncStatus.SYNCED, store.statusOf("a"))
        assertEquals(1, server.receivedCount)
    }

    @Test
    fun `one failed visit does not block the others`() = runBlocking {
        store.add("a")
        store.add("b")
        store.add("c")
        val engine = SyncEngine(
            store,
            api { if (it.id == "b") throw IOException("Timed out") },
        )

        assertFalse(engine.syncAll())

        assertEquals(SyncStatus.SYNCED, store.statusOf("a"))
        assertEquals(SyncStatus.FAILED, store.statusOf("b"))
        assertEquals(SyncStatus.SYNCED, store.statusOf("c"))
    }

    @Test
    fun `synced visit is not sent again`() = runBlocking {
        store.add("a")
        var uploads = 0
        val engine = SyncEngine(store, api { uploads++ })

        engine.syncAll()
        engine.syncAll()

        assertEquals(1, uploads)
    }

    @Test
    fun `visit stays unsynced when the sync is stopped halfway`() = runBlocking {
        store.add("a")
        val slowServer = FakeVisitApi(delayMillis = 60_000)
        val job = launch { SyncEngine(store, slowServer).syncAll() }
        yield() // Let the upload start.
        job.cancelAndJoin()
        assertEquals(SyncStatus.PENDING, store.statusOf("a"))

        assertTrue(SyncEngine(store, server).syncAll())
        assertEquals(SyncStatus.SYNCED, store.statusOf("a"))
    }

    private fun api(onUpload: suspend (Visit) -> Unit) = object : VisitApi {
        override suspend fun upload(visit: Visit) = onUpload(visit)
    }

    private class InMemoryStore : VisitStore {
        private val visits = linkedMapOf<String, Visit>()

        fun add(id: String) {
            visits[id] = Visit(id, "Shop $id", Outcome.NO_ORDER, note = "", createdAt = 0)
        }

        fun statusOf(id: String) = visits.getValue(id).syncStatus

        override suspend fun unsynced() =
            visits.values.filter { it.syncStatus != SyncStatus.SYNCED }

        override suspend fun markSynced(id: String) = setStatus(id, SyncStatus.SYNCED)

        override suspend fun markFailed(id: String) = setStatus(id, SyncStatus.FAILED)

        private fun setStatus(id: String, status: SyncStatus) {
            visits[id] = visits.getValue(id).copy(syncStatus = status)
        }
    }
}
