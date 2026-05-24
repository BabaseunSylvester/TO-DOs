package com.example.to_dos.ui

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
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
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.to_dos.data.Task
import com.example.to_dos.extras.convertTimeToString
import com.example.to_dos.extras.toLocalDateTime
import com.example.to_dos.extras.toMillisecondLong
import java.time.LocalDate
import java.time.ZoneId
import androidx.compose.runtime.key

enum class Routes {
    MainScreen, CreateToDoScreen, DatedTasksScreen, EditToDoScreen
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationComposable(
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val isCreateScreen = navBackStackEntry?.destination?.route == Routes.CreateToDoScreen.name ||
            navBackStackEntry?.destination?.route == Routes.EditToDoScreen.name

    val appViewModel = viewModel<AppViewModel>(factory = AppViewModel.Factory)
    val currentEditState by appViewModel.currentEditState.collectAsState()
    val isTimeSelectedState by appViewModel.isTimeSelected.collectAsState()
    val remindState by appViewModel.remindState.collectAsState()

    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = System.currentTimeMillis()
    )

    val createEditDatePickerState = key(currentEditState.id) {
        rememberDatePickerState(
            initialSelectedDateMillis = currentEditState.date?.toMillisecondLong()
                ?: System.currentTimeMillis(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    val todayUtc =
                        LocalDate.now().atStartOfDay(ZoneId.of("UTC")).toInstant().toEpochMilli()
                    return utcTimeMillis >= todayUtc
                }
            }
        )
    }

    val timePickerState = key(currentEditState.id) {
        val timeParts = currentEditState.scheduleTime.split(":")
        val h = timeParts.getOrNull(0)?.toIntOrNull() ?: 0
        val m = timeParts.getOrNull(1)?.toIntOrNull() ?: 0
        rememberTimePickerState(initialHour = h, initialMinute = m)
    }

    val selectedHour = timePickerState.hour
    val selectedMin = timePickerState.minute

    val currentMillis =
        if (isCreateScreen) createEditDatePickerState.selectedDateMillis else datePickerState.selectedDateMillis

    LaunchedEffect(currentMillis) {
        appViewModel.onDateChange(currentMillis.toLocalDateTime())
    }

    LaunchedEffect(selectedHour, selectedMin) {
        appViewModel.onScheduleTimeChange(convertTimeToString(selectedHour, selectedMin))
    }

    val currentListState by appViewModel.currentTasksListState.collectAsState()
    val datedListState by appViewModel.datedTasksList.collectAsState()

    val checkedTasksState by appViewModel.checkedTasksState.collectAsState()
    val allTasksState by appViewModel.allTasksState.collectAsState()

    val datedCheckedCount by appViewModel.datedCheckedCount.collectAsState()
    val datedTasksCount by appViewModel.datedTasksCount.collectAsState()

    var datedTasks by rememberSaveable { mutableStateOf(listOf<Task>()) }
    var datedCheckedCountValue by rememberSaveable { mutableIntStateOf(0) }
    var datedTotalCountValue by rememberSaveable { mutableIntStateOf(0) }

    val titleState by appViewModel.titleState.collectAsState()
    val detailState by appViewModel.detailState.collectAsState()

    NavHost(
        navController = navController,
        startDestination = Routes.MainScreen.name,
        enterTransition = {
            slideIntoContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        },
        exitTransition = {
            slideOutOfContainer(
                towards = AnimatedContentTransitionScope.SlideDirection.End,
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
                    appViewModel.prepareCreateTask()
                    navController.navigate(Routes.CreateToDoScreen.name)
                },
                onDateButtonClick = {
                    datedTasks = datedListState.tasks
                    datedCheckedCountValue = datedCheckedCount.checkedState
                    datedTotalCountValue = datedTasksCount.allTasks
                    navController.navigate(Routes.DatedTasksScreen.name)
                },
                onDeleteClick = { id -> appViewModel.deleteTask(id) },
                onEditClick = { toDo ->
                    appViewModel.prepareEditTask(toDo)
                    navController.navigate(Routes.EditToDoScreen.name)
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
                timePickerState = timePickerState,
                isTimeSelected = isTimeSelectedState,
                onTimeSelectedChange = { appViewModel.onTimeSelectedChange(it) },
                onDateSelected = {},
                onTitleChange = { appViewModel.onTitleChange(it) },
                onDetailChange = { appViewModel.onDetailChange(it) },
                checked = remindState,
                onCheckChange = { appViewModel.onRemindChange(it) },
                onDone = {
                    appViewModel.onCreateToDoDone()
                    navController.popBackStack()
                }
            )
        }

        composable(route = Routes.EditToDoScreen.name) {
            CreateToDoScreen(
                title = currentEditState.title,
                detail = currentEditState.detail,
                topBarTitle = "Edit To-Do",
                editScreen = true,
                datePickerState = createEditDatePickerState,
                timePickerState = timePickerState,
                isTimeSelected = isTimeSelectedState,
                onTimeSelectedChange = { appViewModel.onTimeSelectedChange(it) },
                onDateSelected = {},
                onTitleChange = { appViewModel.onEditTitleChange(it) },
                onDetailChange = { appViewModel.onEditDetailChange(it) },
                checked = remindState,
                scheduleTime = currentEditState.scheduleTime,
                onCheckChange = { appViewModel.onRemindChange(it) },
                onDone = {
                    appViewModel.editTask()
                    navController.popBackStack()
                }
            )
        }

        composable(route = Routes.DatedTasksScreen.name) {
            DatedTasksScreen(
                toDos = datedTasks,
                progress = if (datedTotalCountValue == 0) 0 else 100 * datedCheckedCountValue / datedTotalCountValue,
                onAddToTodayClick = { title, detail, scheduleTime, remind ->
                    appViewModel.addToCurrentDay(title, detail, scheduleTime, remind)
                }
            )
        }
    }
}
