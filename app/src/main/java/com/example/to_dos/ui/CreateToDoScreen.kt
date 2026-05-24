package com.example.to_dos.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.NotInterested
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDefaults
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerDefaults
import androidx.compose.material3.TimePickerDialog
import androidx.compose.material3.TimePickerState
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
    timePickerState: TimePickerState,
    onDateSelected: () -> Unit,
    onTitleChange: (String) -> Unit,
    onDetailChange: (String) -> Unit,
    onCheckChange: (Boolean) -> Unit,
    isTimeSelected: Boolean,
    onTimeSelectedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    scheduleTime: String = "00:00",
    checked: Boolean = false,
    date: LocalDateTime? = LocalDateTime.now(ZoneId.systemDefault())
) {
    var dateDialogVisible by remember { mutableStateOf(false) }
    var isDateSelected by rememberSaveable { mutableStateOf(editScreen) }
    var currentSelectedDate: LocalDateTime by rememberSaveable { mutableStateOf(date ?: LocalDateTime.now(ZoneId.systemDefault())) }

    var timeDialogVisible by remember { mutableStateOf(false) }
    var selectedHour by rememberSaveable { mutableIntStateOf(0) }
    var selectedMin by rememberSaveable { mutableIntStateOf(0) }

    var menuState by rememberSaveable { mutableStateOf(false) }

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
                AnimatedVisibility(!isDateSelected) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Task for today?")
                        TextButton(onClick = {
                            datePickerState.selectedDateMillis = LocalDateTime.now(ZoneId.systemDefault()).toMillisecondLong()
                            isDateSelected = true
                        }) {
                            Text("Yes", fontWeight = FontWeight.Bold)
                        }
                        TextButton(onClick = { dateDialogVisible = true }) {
                            Text("No", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            AnimatedVisibility(isDateSelected || editScreen) {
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
                    .fillMaxWidth()
            )

            OutlinedTextField(
                value = detail,
                onValueChange = onDetailChange,
                label = { Text("Task Details (Optional)") },
                modifier = Modifier
                    .height(180.dp)
                    .fillMaxWidth()
            )


            Card(
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .padding(8.dp)
                        .fillMaxWidth()
                ) {
                    Box {
                        TextButton(
                            onClick = { menuState = true }
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text("Schedule Time")
                                Icon(Icons.Default.ArrowDropDown, null)
                            }
                        }

                        DropdownMenu(
                            expanded = menuState,
                            onDismissRequest = { menuState = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Any Time") },
                                onClick = {
                                    menuState = false
                                    onTimeSelectedChange(false)
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.NotInterested,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Set Time") },
                                onClick = {
                                    menuState = false
                                    timeDialogVisible = true
                                },
                                leadingIcon = {
                                    Icon(
                                        Icons.Default.AccessTime,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            )
                        }
                    }

                    AnimatedVisibility(isTimeSelected) {
                        val min = timePickerState.minute
                        val selectedMinString =
                            if (min in 0..9) "0$min" else "$min"
                        Text("Task scheduled for ${timePickerState.hour}:$selectedMinString")
                    }

                    Spacer(Modifier.height(4.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .padding(bottom = 8.dp)
                            .fillMaxWidth()
                    ) {
                        Text(
                            "Remind me about this task?",
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Checkbox(
                            checked = checked,
                            onCheckedChange = { onCheckChange(it) }
                        )
                    }
                }
            }


            if (dateDialogVisible) {
                DatePickerDialog(
                    onDismissRequest = { dateDialogVisible = false },
                    confirmButton = {
                        TextButton(onClick = {
                            currentSelectedDate = datePickerState.selectedDateMillis.toLocalDateTime()
                            onDateSelected()
                            isDateSelected = true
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
                    onDismissRequest = { timeDialogVisible = false },
                    confirmButton = {
                        TextButton(onClick = {
                            onTimeSelectedChange(true)
                            timeDialogVisible = false
                        }) {
                            Text("OK")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { timeDialogVisible = false }) {
                            Text("Cancel")
                        }
                    }
                ) {
                    TimePicker(
                        state = timePickerState,
                        colors = TimePickerDefaults.colors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        )
                    )
                }
            }
        }
    }
}
