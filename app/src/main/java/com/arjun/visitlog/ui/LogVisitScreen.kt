package com.arjun.visitlog.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import com.arjun.visitlog.data.Outcome

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogVisitScreen(
    onSave: (shopName: String, outcome: Outcome, note: String) -> Unit,
    onCancel: () -> Unit,
) {
    // rememberSaveable keeps a half-filled form through rotation.
    var shopName by rememberSaveable { mutableStateOf("") }
    var outcome by rememberSaveable { mutableStateOf(Outcome.ORDER_PLACED) }
    var note by rememberSaveable { mutableStateOf("") }
    // Stops a double tap from saving the visit twice.
    var saving by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Log a visit") },
                actions = { TextButton(onClick = onCancel) { Text("Cancel") } },
            )
        },
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            OutlinedTextField(
                value = shopName,
                onValueChange = { shopName = it },
                label = { Text("Shop name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Column {
                Text("Outcome", style = MaterialTheme.typography.titleSmall)
                Outcome.entries.forEach { option ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .selectable(
                                selected = option == outcome,
                                role = Role.RadioButton,
                                onClick = { outcome = option },
                            )
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        RadioButton(selected = option == outcome, onClick = null)
                        Text(option.label)
                    }
                }
            }
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (optional)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth(),
            )
            Button(
                onClick = {
                    saving = true
                    onSave(shopName, outcome, note)
                },
                enabled = shopName.isNotBlank() && !saving,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Save visit") }
        }
    }
}
