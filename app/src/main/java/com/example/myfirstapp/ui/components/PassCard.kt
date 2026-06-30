package com.example.myfirstapp.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.myfirstapp.data.PassRecord

@Composable
fun PassCard(
    record: PassRecord,
    onReturn: () -> Unit,
    onDelete: () -> Unit,
    onEdit: (String) -> Unit
) {

    var showEditDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf(record.name) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(6.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {

            Text("Name: ${record.name}")
            Text("ID: ${record.id}")
            Text("Reason: ${record.reason}")
            Text("Status: ${record.status}")

            Spacer(modifier = Modifier.height(10.dp))

            Row {

                Button(onClick = onReturn) {
                    Text("Return")
                }

                Spacer(modifier = Modifier.width(6.dp))

                Button(onClick = { showEditDialog = true }) {
                    Text("Edit")
                }

                Spacer(modifier = Modifier.width(6.dp))

                Button(onClick = onDelete) {
                    Text("Delete")
                }
            }
        }
    }

    // ✏️ EDIT DIALOG
    if (showEditDialog) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            confirmButton = {
                Button(onClick = {
                    onEdit(newName)
                    showEditDialog = false
                }) {
                    Text("Save")
                }
            },
            dismissButton = {
                Button(onClick = { showEditDialog = false }) {
                    Text("Cancel")
                }
            },
            title = { Text("Edit Name") },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it }
                )
            }
        )
    }
}