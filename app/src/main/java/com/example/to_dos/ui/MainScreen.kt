package com.example.to_dos.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideIn
import androidx.compose.animation.slideOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarColors
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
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
    var selectedItem by rememberSaveable { mutableStateOf(0) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    TopBarComposable(
                        if (selectedItem == 0) "Home" else "Go-To"
                    )
                },
                //colors = TopAppBarDefaults.topAppBarColors(Color(0xFFCCC2DC)),
                modifier = modifier.graphicsLayer(shadowElevation = 10f)
            )
        },
        bottomBar = {
            BottomNavComposable(
                onClicked = { selectedItem = it }
            )
        }
    ) { innerPadding ->
        AnimatedVisibility(
            selectedItem == 0,
            enter = slideIn(initialOffset = { IntOffset(1200,10) }),
            exit = slideOut(targetOffset = { IntOffset(1200,0) })
        ) {
            Column(
                verticalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier
                    .padding(innerPadding)
                    .background(color = Color.Transparent)
            ) {
                if (toDos.isEmpty()) {
                    CurrentDateComposable()
                } else {
                    TasksProgressComposable(progress, toDos.size.toString())
                }

                CurrentDayToDoList(
                    toDos = toDos.reversed(),
                    onCheckedChange = { toDo, checked -> onCheckedChange(toDo, checked) },
                    onFabClick = onFabClick,
                    onDeleteClick = { id -> onDeleteClick(id) },
                    onEditClick = { toDo -> onEditClick(toDo) }
                )
            }
        }

        AnimatedVisibility (
            selectedItem != 0,
            enter = slideIn(initialOffset = { IntOffset(1200,1200) }),
            exit = slideOut(targetOffset = { IntOffset(1200,1200) })
        ) {
            Column(
                verticalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(innerPadding)
            ) {
                DatePickerComposable(
                    datePickerState = datePickerState,
                    onButtonClick = onDateButtonClick
                )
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
        onCheckedChange = { task, completed ->

        },
        onDeleteClick = {},
        onEditClick = {}
    )
}