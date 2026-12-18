package com.arjun.visitlog.sync

import com.arjun.visitlog.data.Visit
import java.io.IOException

/** The part of the database that syncing needs. Tests use an in-memory version. */
interface VisitStore {
    suspend fun unsynced(): List<Visit>
    suspend fun markSynced(id: String)
    suspend fun markFailed(id: String)
}

/** Throws [IOException] if the visit may not have reached the server. */
interface VisitApi {
    suspend fun upload(visit: Visit)
}

/**
 * Sends every unsynced visit, oldest first. It has no Android code, so it runs in plain unit tests.
 *
 * A visit is marked synced only after the server accepts it. If the app dies before that,
 * the visit is still unsynced and is sent again. The server ignores the copy because the ID matches.
 */
class SyncEngine(
    private val store: VisitStore,
    private val api: VisitApi,
) {
    /** Returns true if everything was sent, or false if something needs a retry. */
    suspend fun syncAll(): Boolean {
        var allSent = true
        for (visit in store.unsynced()) {
            try {
                api.upload(visit)
                store.markSynced(visit.id)
            } catch (e: IOException) {
                // Keep going: one failed visit should not hold up the others.
                store.markFailed(visit.id)
                allSent = false
            }
        }
        return allSent
    }
}
