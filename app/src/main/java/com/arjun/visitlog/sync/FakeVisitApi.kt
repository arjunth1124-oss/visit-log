package com.arjun.visitlog.sync

import com.arjun.visitlog.data.Visit
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Stands in for the real server. It lives in memory, so it forgets everything when the app closes.
 * The visits themselves are safe in Room.
 */
class FakeVisitApi(private val delayMillis: Long = 800) : VisitApi {

    /** Controlled by the switch on the main screen, to show failure and retry. */
    val serverDown = MutableStateFlow(false)

    private val received = ConcurrentHashMap<String, Visit>()
    val receivedCount: Int get() = received.size

    override suspend fun upload(visit: Visit) {
        delay(delayMillis)
        if (serverDown.value) throw IOException("Fake server is down")
        // Stored by ID, so sending the same visit twice still leaves one copy.
        received[visit.id] = visit
    }
}
