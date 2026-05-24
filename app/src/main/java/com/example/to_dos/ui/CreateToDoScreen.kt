package com.example.to_dos.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.to_dos.extras.toFormattedDateString
import com.example.to_dos.extras.toLocalDateTime
import com.example.to_dos.extras.toMillisecondLong
import java.time.LocalDateTime
import java.time.ZoneId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateToDoScreen(
    title: String,
    detail: String,
    topBarTitle: String,
    onDone: () -> Unit,
    editScreen: Boolean,
    datePickerState: DatePickerState,
    onDateSelected: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDetailChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    date: LocalDateTime? = LocalDateTime.now(ZoneId.systemDefault())
) {
    var dateDialogVisible by remember { mutableStateOf(false) }
    var dateSelected by rememberSaveable { mutableStateOf(editScreen) }
    var currentSelectedDate: LocalDateTime by remember { mutableStateOf(date ?: LocalDateTime.now(ZoneId.systemDefault())) }

    var timeDialogVisible by remember { mutableStateOf(false) }
    var timeSelected by rememberSaveable { mutableStateOf(editScreen) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { TopBarComposable(topBarTitle) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            Button(
                onClick = onDone,
                enabled = title.isNotBlank(),
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Text("Save Task")
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(innerPadding)
                .padding(16.dp)
                .fillMaxSize()
        ) {
            if (!editScreen) {
                AnimatedVisibility(!dateSelected) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Task for today?")
                        TextButton(onClick = {
                            datePickerState.selectedDateMillis = LocalDateTime.now(ZoneId.systemDefault()).toMillisecondLong()
                            dateSelected = true
                        }) {
                            Text("Yes", fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { dateDialogVisible = true }) {
                            Text("No", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            AnimatedVisibility(dateSelected || editScreen) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Date: ${currentSelectedDate.toFormattedDateString()}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                    TextButton(onClick = { dateDialogVisible = true }) {
                        Text("Change Date", fontWeight = FontWeight.Bold)
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = onTitleChange,
                label = { Text("Title") },
                singleLine = true,
                modifier = Modifier
                    .widthIn(min = 280.dp, max = 320.dp)
            )

            OutlinedTextField(
                value = detail,
                onValueChange = onDetailChange,
                label = { Text("Task Details (Optional)") },
                modifier = Modifier
                    .height(180.dp)
                    .widthIn(min = 280.dp, max = 320.dp)
            )

            if (dateDialogVisible) {
                DatePickerDialog(
                    onDismissRequest = { dateDialogVisible = false },
                    confirmButton = {
                        TextButton(onClick = {
                            currentSelectedDate = datePickerState.selectedDateMillis.toLocalDateTime()
                            onDateSelected()
                            dateSelected = true
                            dateDialogVisible = false
                        }) {
                            Text("OK")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { dateDialogVisible = false }) {
                            Text("Cancel")
                        }
                    }
                ) {
                    DatePicker(
                        state = datePickerState,
                        colors = DatePickerDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    )
                }
            }

            if (timeDialogVisible) {
                TimePickerDialog(
                    title = {},
                    onDismissRequest = {},
                    confirmButton = {}
                ) { }
            }
        }
    }
}
