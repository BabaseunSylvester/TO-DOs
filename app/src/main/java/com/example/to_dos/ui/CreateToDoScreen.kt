package com.example.to_dos.ui

import android.os.Build
import androidx.annotation.RequiresApi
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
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
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { TopBarComposable(topBarTitle) },
                //colors = TopAppBarDefaults.topAppBarColors(Color(0xFFCCC2DC)),
                modifier = modifier.graphicsLayer(shadowElevation = 10f)
            )
        },
        bottomBar = {
            Button(
                onClick = { onDone() },
                enabled = title.isNotEmpty() || detail.isNotEmpty(),
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) {
                Text("Done")
            }
        }
    ) { innerPadding ->
        var dialogVisible by remember { mutableStateOf(false) }
        var dateSelected by rememberSaveable { mutableStateOf(false) }
        var selectedDate: LocalDateTime by rememberSaveable { mutableStateOf(date ?: LocalDateTime.now(ZoneId.systemDefault())) }

        Column(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            if (!editScreen) {
                AnimatedVisibility(!dateSelected) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Task for today?")
                        TextButton({
                            datePickerState.selectedDateMillis = LocalDateTime.now(ZoneId.systemDefault()).toMillisecondLong()
                            dateSelected = true
                        }) { Text("Yes", fontWeight = FontWeight.Bold) }
                        TextButton({ dialogVisible = true }) { Text("No", fontWeight = FontWeight.Bold) }
                    }
                }
            }

            AnimatedVisibility(dateSelected || editScreen) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Text(
                        text = selectedDate.toFormattedDateString()
                    )
                    TextButton({ dialogVisible = true }) { Text("Change date", fontWeight = FontWeight.Bold) }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { onTitleChange(it) },
                label = { Text("Title") },
                singleLine = true,
                modifier = Modifier
                    .widthIn(min = 280.dp, max = 320.dp)
            )

            OutlinedTextField(
                value = detail,
                onValueChange = { onDetailChange(it) },
                label = { Text("Task Detail") },
                modifier = Modifier
                    .height(180.dp)
                    .widthIn(min = 280.dp, max = 320.dp)
            )

            if (dialogVisible) {
                DatePickerDialog(
                    onDismissRequest = { dialogVisible = false },
                    confirmButton = {
                        TextButton(
                            {
                                selectedDate = datePickerState.selectedDateMillis.toLocalDateTime()
                                onDateSelected()
                                dateSelected = true
                                dialogVisible = !dialogVisible
                            }
                        ) { Text("OK") }
                    },
                    dismissButton = {
                        TextButton({ dialogVisible = false }) {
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

        }
    }
}




//@Preview(showBackground = true, showSystemUi = true)
//@Composable
//fun CreateToDoScreenPreview() {
//    CreateToDoScreen(
//        title = "",
//        detail = "",
//        topBarTitle = "Create To-Do",
//        onDone = {},
//        onTitleChange = {},
//        onDetailChange = {},
//        datePickerState = DatePickerState,
//        onDateSelected = {},
//    )
//}