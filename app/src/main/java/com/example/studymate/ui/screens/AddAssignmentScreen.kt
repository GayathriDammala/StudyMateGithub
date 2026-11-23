
package com.example.studymate.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.text.font.FontWeight
import java.time.LocalDate
import java.time.Instant
import java.time.ZoneId
import com.example.studymate.data.AssignmentEntity

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddAssignmentScreen(
    onSave: (String, Long, String) -> Unit,
    onCancel: () -> Unit,
    assignment: AssignmentEntity? = null
) {
    val purple = Color(0xFF6323A5)
    val context = LocalContext.current

    var title by remember(assignment) {
        mutableStateOf(assignment?.title ?: "")
    }

    var priority by remember(assignment) {
        mutableStateOf(assignment?.priority ?: "Medium")
    }

    var selectedDate by remember(assignment) {
        mutableStateOf(
            assignment?.let {
                Instant.ofEpochMilli(it.deadline)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
            } ?: LocalDate.now()
        )
    }

    var expanded by remember { mutableStateOf(false) }

    val datePicker = DatePickerDialog(
        context,
        { _, year, month, day ->
            selectedDate = LocalDate.of(year, month + 1, day)
        },
        selectedDate.year,
        selectedDate.monthValue - 1,
        selectedDate.dayOfMonth
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Text(
            text = if (assignment == null)
                "New Assignment" else "Edit Assignment",
            fontSize = 26.sp,
            fontWeight = FontWeight.Bold,
            color = purple
        )

        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Assignment Title") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )

        OutlinedButton(
            onClick = { datePicker.show() },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Deadline: $selectedDate")
        }

        ExposedDropdownMenuBox(
            expanded = expanded,
            onExpandedChange = { expanded = it }
        ) {
            OutlinedTextField(
                value = priority,
                onValueChange = {},
                readOnly = true,
                label = { Text("Priority") },
                trailingIcon = {
                    ExposedDropdownMenuDefaults.TrailingIcon(
                        expanded = expanded
                    )
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .menuAnchor(
                        ExposedDropdownMenuAnchorType.PrimaryNotEditable
                    )
            )

            ExposedDropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false }
            ) {
                listOf("High", "Medium", "Low").forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option) },
                        onClick = {
                            priority = option
                            expanded = false
                        }
                    )
                }
            }
        }

        Button(
            onClick = {
                if (title.isNotBlank()) {
                    val deadlineMillis = selectedDate
                        .atStartOfDay(ZoneId.systemDefault())
                        .toInstant()
                        .toEpochMilli()

                    onSave(
                        title.trim(),
                        deadlineMillis,
                        priority
                    )
                }
            },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = purple
            ),
            enabled = title.isNotBlank()
        ) {
            Text(
                if (assignment == null)
                    "Save Assignment" else "Update Assignment"
            )
        }

        TextButton(
            onClick = onCancel,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Cancel")
        }
    }
}
