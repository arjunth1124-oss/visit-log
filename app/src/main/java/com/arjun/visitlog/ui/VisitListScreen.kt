package com.arjun.visitlog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arjun.visitlog.data.SyncStatus
import com.arjun.visitlog.data.Visit
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VisitListScreen(
    visits: List<Visit>,
    unsyncedCount: Int,
    serverDown: Boolean,
    onServerDownChange: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onAddVisit: () -> Unit,
) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Today's visits") }) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onAddVisit) { Text("Log a visit") }
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
        ) {
            SyncSummary(unsyncedCount, onSyncNow)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Demo: make the server fail",
                    Modifier.weight(1f),
                    style = MaterialTheme.typography.bodySmall,
                )
                Switch(checked = serverDown, onCheckedChange = onServerDownChange)
            }
            if (visits.isEmpty()) {
                Text("No visits logged today.", Modifier.padding(vertical = 24.dp))
            } else {
                LazyColumn(
                    // Room at the bottom so the button never covers the last visit.
                    contentPadding = PaddingValues(top = 8.dp, bottom = 88.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    items(visits, key = { it.id }) { VisitCard(it) }
                }
            }
        }
    }
}

@Composable
private fun SyncSummary(unsyncedCount: Int, onSyncNow: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            if (unsyncedCount == 0) "Everything is synced" else "$unsyncedCount waiting, saved on this phone",
            Modifier.weight(1f),
        )
        if (unsyncedCount > 0) {
            TextButton(onClick = onSyncNow) { Text("Sync now") }
        }
    }
}

@Composable
private fun VisitCard(visit: Visit) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(visit.shopName, style = MaterialTheme.typography.titleMedium)
            Text("${visit.outcome.label} at ${formatTime(visit.createdAt)}")
            if (visit.note.isNotEmpty()) Text(visit.note, style = MaterialTheme.typography.bodyMedium)
            Text(
                when (visit.syncStatus) {
                    SyncStatus.PENDING -> "Waiting to sync"
                    SyncStatus.FAILED -> "Sync failed, will retry"
                    SyncStatus.SYNCED -> "Synced"
                },
                color = when (visit.syncStatus) {
                    SyncStatus.PENDING -> MaterialTheme.colorScheme.onSurfaceVariant
                    SyncStatus.FAILED -> MaterialTheme.colorScheme.error
                    SyncStatus.SYNCED -> MaterialTheme.colorScheme.primary
                },
                style = MaterialTheme.typography.labelLarge,
            )
        }
    }
}

private val timeFormat = DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)

private fun formatTime(millis: Long): String =
    Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).format(timeFormat)
