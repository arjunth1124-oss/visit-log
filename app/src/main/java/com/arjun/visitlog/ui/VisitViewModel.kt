package com.arjun.visitlog.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.arjun.visitlog.VisitLogApp
import com.arjun.visitlog.data.Outcome
import com.arjun.visitlog.data.Visit
import com.arjun.visitlog.sync.SyncWorker
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class VisitViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as VisitLogApp
    private val dao = app.visitDao
    private val dayStart = MutableStateFlow(startOfToday())

    val visits: StateFlow<List<Visit>> = dayStart
        .flatMapLatest { dao.visitsSince(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val unsyncedCount: StateFlow<Int> = dao.unsyncedCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 0)

    val serverDown: StateFlow<Boolean> = app.api.serverDown

    init {
        // Covers the app dying after a visit was saved but before its sync was scheduled.
        // This must not move to Application.onCreate: that also runs when WorkManager starts
        // the app to sync, so the sync would keep replacing itself.
        syncNow()
    }

    /** Called when the screen comes back, so the list is right after midnight. */
    fun refreshToday() {
        dayStart.value = startOfToday()
    }

    fun syncNow() = SyncWorker.enqueue(app)

    fun setServerDown(down: Boolean) {
        app.api.serverDown.value = down
    }

    /** Saves on the phone first, then schedules the sync. [onSaved] runs once the save is done. */
    fun save(shopName: String, outcome: Outcome, note: String, onSaved: () -> Unit) {
        viewModelScope.launch {
            dao.insert(
                Visit(
                    shopName = shopName.trim(),
                    outcome = outcome,
                    note = note.trim(),
                    createdAt = System.currentTimeMillis(),
                ),
            )
            syncNow()
            onSaved()
        }
    }

    private fun startOfToday(): Long =
        LocalDate.now().atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
}
