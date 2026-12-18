package com.arjun.visitlog

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.arjun.visitlog.ui.LogVisitScreen
import com.arjun.visitlog.ui.VisitListScreen
import com.arjun.visitlog.ui.VisitViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MaterialTheme(if (isSystemInDarkTheme()) darkColorScheme() else lightColorScheme()) {
                VisitLog()
            }
        }
    }
}

@Composable
private fun VisitLog(viewModel: VisitViewModel = viewModel()) {
    // Two screens, so a flag is enough and a navigation library is not needed.
    var showForm by rememberSaveable { mutableStateOf(false) }

    LifecycleResumeEffect(Unit) {
        viewModel.refreshToday()
        onPauseOrDispose { }
    }

    if (showForm) {
        BackHandler { showForm = false }
        LogVisitScreen(
            onSave = { shopName, outcome, note ->
                viewModel.save(shopName, outcome, note, onSaved = { showForm = false })
            },
            onCancel = { showForm = false },
        )
    } else {
        val visits by viewModel.visits.collectAsStateWithLifecycle()
        val unsyncedCount by viewModel.unsyncedCount.collectAsStateWithLifecycle()
        val serverDown by viewModel.serverDown.collectAsStateWithLifecycle()
        VisitListScreen(
            visits = visits,
            unsyncedCount = unsyncedCount,
            serverDown = serverDown,
            onServerDownChange = viewModel::setServerDown,
            onSyncNow = { viewModel.syncNow() },
            onAddVisit = { showForm = true },
        )
    }
}
