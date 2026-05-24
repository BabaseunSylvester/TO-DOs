package com.example.to_dos.ui

import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.work.WorkManager
import com.example.to_dos.ToDoApplication
import com.example.to_dos.data.Task
import com.example.to_dos.data.TasksRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZoneId

class AppViewModel(private val tasksRepository: TasksRepository) : ViewModel() {

    private val _currentDate = LocalDateTime.now(ZoneId.systemDefault())
    
    private val _selectedDate = MutableStateFlow<LocalDateTime?>(_currentDate)

    private val _scheduleTime = MutableStateFlow("00:00")
    val scheduleTime = _scheduleTime.asStateFlow()

    private val _remindState = MutableStateFlow(false)
    val remindState = _remindState.asStateFlow()

    private val _isTimeSelected = MutableStateFlow(false)
    val isTimeSelected = _isTimeSelected.asStateFlow()

    private val _currentEditState = MutableStateFlow(CurrentEdit())
    val currentEditState = _currentEditState.asStateFlow()

    private val _titleState = MutableStateFlow(TitleState())
    val titleState = _titleState.asStateFlow()

    private val _detailState = MutableStateFlow(DetailState())
    val detailState = _detailState.asStateFlow()



    fun onDateChange(date: LocalDateTime?) {
        _selectedDate.value = date
    }

    fun onScheduleTimeChange(scheduleTime: String) {
        _scheduleTime.value = scheduleTime
    }

    fun onTimeSelectedChange(selected: Boolean) {
        _isTimeSelected.value = selected
    }

    fun onTitleChange(newValue: String) {
        _titleState.update { it.copy(title = newValue) }
    }

    fun onDetailChange(newValue: String) {
        _detailState.update { it.copy(detail = newValue) }
    }

    fun onRemindChange(checked: Boolean) {
        _remindState.value = checked
    }

    fun onEditTitleChange(newValue: String) {
        _currentEditState.update { it.copy(title = newValue) }
    }

    fun onEditDetailChange(newValue: String) {
        _currentEditState.update { it.copy(detail = newValue) }
    }

    fun prepareEditTask(task: Task) {
        _currentEditState.value = CurrentEdit(
            id = task.id,
            title = task.name,
            detail = task.detail,
            remind = task.remind,
            scheduleTime = task.scheduleTime
        )
        _remindState.value = task.remind
        _scheduleTime.value = task.scheduleTime
        _isTimeSelected.value = task.scheduleTime != "00:00"
    }

    val currentTasksListState: StateFlow<CurrentListState> =
        tasksRepository.getAllTasks(_currentDate)
            .map { CurrentListState(it) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5_000),
                initialValue = CurrentListState()
            )

    @OptIn(ExperimentalCoroutinesApi::class)
    val datedTasksList: StateFlow<DatedListState> = _selectedDate
        .flatMapLatest { date -> tasksRepository.getAllTasks(date) }
        .map { DatedListState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DatedListState()
        )

    fun onCreateToDoDone() {
        viewModelScope.launch {
            tasksRepository.addTask(
                _titleState.value.title,
                _detailState.value.detail,
                _selectedDate.value ?: _currentDate,
                if (_isTimeSelected.value) _scheduleTime.value else "00:00",
                _remindState.value

            )
            resetTaskState()
        }
    }

    fun prepareCreateTask() {
        resetTaskState()
    }

    private fun resetTaskState() {
        _titleState.update { it.copy(title = "") }
        _detailState.update { it.copy(detail = "") }
        _selectedDate.value = _currentDate
        _scheduleTime.value = "00:00"
        _remindState.value = false
        _isTimeSelected.value = false
        _currentEditState.value = CurrentEdit()
    }

    fun addToCurrentDay(title: String, detail: String, scheduleTime: String, remind: Boolean) {
        viewModelScope.launch {
            tasksRepository.addTask(title, detail, _currentDate, scheduleTime, remind)
        }
    }

    fun deleteTask(id: Int) {
        viewModelScope.launch {
            tasksRepository.removeTask(id)
        }
    }

    fun editTask() {
        viewModelScope.launch {
            val state = _currentEditState.value
            tasksRepository.editTask(
                state.id,
                state.title,
                state.detail,
                _selectedDate.value ?: _currentDate,
                if (_isTimeSelected.value) _scheduleTime.value else "00:00",
                _remindState.value
            )
            resetTaskState()
        }
    }

    fun onCheckedStateChange(task: Task, checked: Boolean) {
        viewModelScope.launch {
            tasksRepository.updateTask(task.id, checked)
        }
    }

    val checkedTasksState: StateFlow<CheckedTasksState> = tasksRepository.getCheckedTasksCount(_currentDate)
        .map { CheckedTasksState(checkedTasks = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CheckedTasksState()
        )

    val allTasksState: StateFlow<AllTasksState> = tasksRepository.getAllTasksCount(_currentDate)
        .map { AllTasksState(allTasks = it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AllTasksState()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val datedCheckedCount: StateFlow<CheckedDatedTasksState> = _selectedDate
        .flatMapLatest { date -> tasksRepository.getCheckedTasksCount(date) }
        .map { CheckedDatedTasksState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CheckedDatedTasksState()
        )

    @OptIn(ExperimentalCoroutinesApi::class)
    val datedTasksCount: StateFlow<AllDatedTasksState> = _selectedDate
        .flatMapLatest { date -> tasksRepository.getAllTasksCount(date) }
        .map { AllDatedTasksState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AllDatedTasksState()
        )

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = this[APPLICATION_KEY] as ToDoApplication
                AppViewModel(application.container.repository)
            }
        }
    }
}

data class CurrentListState(val tasks: List<Task> = emptyList())
data class DatedListState(val tasks: List<Task> = emptyList())
data class TitleState(val title: String = "")
data class DetailState(val detail: String = "")

data class CurrentEdit(
    val id: Int = 0,
    val title: String = "",
    val detail: String = "",
    val date: LocalDateTime? = LocalDateTime.now(ZoneId.systemDefault()),
    val scheduleTime: String = "00:00",
    val remind: Boolean = false
)

data class CheckedTasksState(val checkedTasks: Int = 0)
data class AllTasksState(val allTasks: Int = 0)
data class CheckedDatedTasksState(val checkedState: Int = 0)
data class AllDatedTasksState(val allTasks: Int = 0)
