package com.example.to_dos.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.to_dos.R
import com.example.to_dos.data.Task
import com.example.to_dos.data.previewList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    toDos: List<Task>,
    progress: Int,
    datePickerState: DatePickerState,
    onFabClick: () -> Unit,
    onDateButtonClick: () -> Unit,
    onCheckedChange: (Task, Boolean) -> Unit,
    onDeleteClick: (Int) -> Unit,
    onEditClick: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedItem by rememberSaveable { mutableIntStateOf(0) }
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    TopBarComposable(
                        if (selectedItem == 0) "Home" else "Select Date"
                    )
                },
                scrollBehavior = scrollBehavior,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            )
        },
        bottomBar = {
            BottomNavComposable(
                onClicked = { selectedItem = it }
            )
        },
        floatingActionButton = {
            if (selectedItem == 0) {
                FloatingActionButton(
                    onClick = onFabClick,
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                ) {
                    Icon(
                        painter = painterResource(R.drawable.plus_svgrepo_com),
                        contentDescription = "Add Task",
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        },
        modifier = modifier.nestedScroll(scrollBehavior.nestedScrollConnection)
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            AnimatedVisibility(
                visible = selectedItem == 0,
                enter = fadeIn() + slideInHorizontally(),
                exit = fadeOut() + slideOutHorizontally()
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    item {
                        if (toDos.isEmpty()) {
                            CurrentDateComposable(modifier = Modifier.padding(top = 16.dp))
                        } else {
                            TasksProgressComposable(progress, toDos.size.toString())
                        }
                    }

                    items(toDos.reversed(), key = { it.id }) { toDo ->
                        ToDoListItem(
                            toDo = toDo,
                            onCheckedChange = onCheckedChange,
                            onDeleteClick = onDeleteClick,
                            onEditClick = onEditClick
                        )
                    }
                    
                    item {
                        // Spacing at the bottom
                        androidx.compose.foundation.layout.Spacer(modifier = Modifier.size(80.dp))
                    }
                }
            }

            AnimatedVisibility(
                visible = selectedItem != 0,
                enter = fadeIn() + slideInHorizontally(initialOffsetX = { it }),
                exit = fadeOut() + slideOutHorizontally(targetOffsetX = { it })
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    DatePickerComposable(
                        datePickerState = datePickerState,
                        onButtonClick = onDateButtonClick
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun MainScreenPreview() {
    MainScreen(
        toDos = previewList,
        datePickerState = rememberDatePickerState(),
        progress = 50,
        onFabClick = {},
        onDateButtonClick = {},
        onCheckedChange = { _, _ -> },
        onDeleteClick = {},
        onEditClick = {}
    )
}
