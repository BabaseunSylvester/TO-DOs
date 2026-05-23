package com.example.to_dos.ui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.to_dos.data.Task
import com.example.to_dos.extras.toCurrentTimeZone
import com.example.to_dos.extras.toLocalDateTime
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZoneOffset
import kotlin.collections.listOf

enum class Routes {
    MainScreen, CreateToDoScreen, DatedTasksScreen, EditToDoScreen
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationComposable(
    modifier: Modifier = Modifier
) {
    var createScreenOpen by rememberSaveable { mutableStateOf(false) }
    val navController = rememberNavController()
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )

    val createEditDatePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis(),
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val todayUtc = LocalDate.now().atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
                return utcTimeMillis >= todayUtc
            }
        }
    )

    val selectedDate = if (createScreenOpen) createEditDatePickerState.selectedDateMillis else datePickerState.selectedDateMillis
    val appViewModel = viewModel<AppViewModel>(factory = AppViewModel.Factory)

    LaunchedEffect(selectedDate) {
        appViewModel.onDateChange(selectedDate.toLocalDateTime())
    }

    val currentListState = appViewModel.currentTasksListState.collectAsState().value
    val datedListState = appViewModel.datedTasksList.collectAsState().value

    val checkedTasksState = appViewModel.checkedTasksState.collectAsState().value
    val allTasksState = appViewModel.allTasksState.collectAsState().value

    val datedCheckedTasksState =
        appViewModel.datedCheckedCount.collectAsState().value
    val datedAllTasksState = appViewModel.datedTasksCount.collectAsState().value

//    val progress by rememberSaveable { derivedStateOf { if (allTasksState.allTasks == 0) 0 else 100 * checkedTasksState.checkedTasks / allTasksState.allTasks } }


    var x by rememberSaveable { mutableStateOf(listOf<Task>()) }
    var y by rememberSaveable { mutableIntStateOf(0) }
    var z by rememberSaveable { mutableIntStateOf(0) }


    lateinit var currentEdit: Task

    val titleState = appViewModel.titleState.collectAsState().value
    val detailState = appViewModel.detailState.collectAsState().value
    val currentEditState = appViewModel.currentEditState.collectAsState().value

    NavHost(
        navController = navController,
        startDestination = Routes.MainScreen.name,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Right,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Left,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        },
        modifier = modifier.fillMaxSize()
    ) {
        composable(route = Routes.MainScreen.name) {
            MainScreen(
                toDos = currentListState.tasks,
                datePickerState = datePickerState,
                progress = if (allTasksState.allTasks == 0) 0 else 100 * checkedTasksState.checkedTasks / allTasksState.allTasks,
                onCheckedChange = { task, checked ->
                    appViewModel.onCheckedStateChange(task, checked)
                },
                onFabClick = {
                    navController.navigate(Routes.CreateToDoScreen.name)
                    createScreenOpen = !createScreenOpen
                },
                onDateButtonClick = {
                    x = datedListState.tasks
                    y = datedCheckedTasksState.checkedState
                    z = datedAllTasksState.allTasks
                    navController.navigate(Routes.DatedTasksScreen.name)
                },
                onDeleteClick = { id -> appViewModel.deleteTask(id) },
                onEditClick = { toDo ->
                    currentEdit = toDo
                    currentEditState.title = currentEdit.name
                    currentEditState.detail = currentEdit.detail
                    currentEditState.id = currentEdit.id
                    navController.navigate(Routes.EditToDoScreen.name)
                    createScreenOpen = !createScreenOpen
                }
            )
        }


        composable(route = Routes.CreateToDoScreen.name) {
            CreateToDoScreen(
                title = titleState.title,
                detail = detailState.detail,
                topBarTitle = "Create To-Do",
                editScreen = false,
                datePickerState = createEditDatePickerState,
                onDateSelected = {},
                onTitleChange = { appViewModel.onTitleChange(it) },
                onDetailChange = { appViewModel.onDetailChange(it) },
                onDone = {
                    appViewModel.onCreateToDoDone()
                    navController.popBackStack(route = Routes.MainScreen.name, inclusive = false)
                    createScreenOpen = !createScreenOpen
                }
            )
        }


        composable(route = Routes.EditToDoScreen.name) {
            CreateToDoScreen(
                title = currentEditState.title,
                detail = currentEditState.detail,
                topBarTitle = "Edit To-Do",
                editScreen = true,
                date = currentEditState.date,
                datePickerState = createEditDatePickerState,
                onDateSelected = {},
                onTitleChange = { appViewModel.onEditTitleChange(it) },
                onDetailChange = { appViewModel.onEditDetailChange(it) },
                onDone = {
                    appViewModel.editTask()
                    navController.popBackStack(route = Routes.MainScreen.name, inclusive = false)
                    createScreenOpen = !createScreenOpen
                }
            )
        }


        composable(route = Routes.DatedTasksScreen.name) {
            DatedTasksScreen(
                toDos = x,
                progress = if (z == 0) 0 else 100 * y / z,
                onAddToTodayClick = { title, detail ->
                    appViewModel.addToCurrentDay(title, detail)
                }
            )
        }
    }
}




