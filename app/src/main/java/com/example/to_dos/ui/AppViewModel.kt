package com.example.to_dos.ui

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.core.graphics.component1
import androidx.core.graphics.component2
import androidx.core.graphics.component3
import androidx.core.graphics.component4
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.to_dos.ToDoApplication
import com.example.to_dos.data.Task
import com.example.to_dos.data.TasksRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.OptIn
class AppViewModel(val tasksRepository: TasksRepository) : ViewModel() {


    private val currentDate = LocalDateTime.now(ZoneId.systemDefault())
    private val selectedDate = MutableStateFlow<LocalDateTime?>(currentDate)


    private val _currentEditState = MutableStateFlow(CurrentEdit())
    val currentEditState = _currentEditState.asStateFlow()


    private val _titleState = MutableStateFlow(TitleState())
    val titleState = _titleState.asStateFlow()


    private val _detailState = MutableStateFlow(DetailState())
    val detailState = _detailState.asStateFlow()



    fun onDateChange(date: LocalDateTime?) {
        selectedDate.value = date
    }


    fun onTitleChange(newValue: String) {
        _titleState.update {
            it.copy(
                title = newValue
            )
        }
    }

    fun onDetailChange(newValue: String) {
        _detailState.update {
            it.copy(
                detail = newValue
            )
        }
    }



    fun onEditTitleChange(newValue: String) {
        _currentEditState.update {
            it.copy(
                title = newValue
            )
        }
    }


    fun onEditDetailChange(newValue: String) {
        _currentEditState.update {
            it.copy(
                detail = newValue
            )
        }
    }





    val currentTasksListState: StateFlow<CurrentListState> =
        tasksRepository.getAllTasks(currentDate)
            .map {
                CurrentListState(it)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CurrentListState())



    /**private val y = MutableStateFlow(DatedListState())
    var x = y.asStateFlow()*/

    @OptIn(ExperimentalCoroutinesApi::class)
    val datedTasksList: StateFlow<DatedListState> = selectedDate
        .flatMapLatest { date -> tasksRepository.getAllTasks(date) }
        .map { DatedListState(it) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            DatedListState()
        )

       /** y.update {
            it.copy(x.value.tasks)
        }*/






    fun onCreateToDoDone() {
        viewModelScope.launch {
            tasksRepository.addTask(_titleState.value.title, _detailState.value.detail, selectedDate.value ?: currentDate)
        }

        _titleState.update { it.copy(title = "") }
        _detailState.update { it.copy(detail = "") }
        selectedDate.value = currentDate
    }



    fun addToCurrentDay(title: String, detail: String) {
        viewModelScope.launch {
            tasksRepository.addTask(title, detail, currentDate)
        }
    }



    fun deleteTask(id: Int) {
        viewModelScope.launch {
            tasksRepository.removeTask(id)
        }
    }


    fun editTask() {
        viewModelScope.launch {
            tasksRepository.editTask(_currentEditState.value.id, _currentEditState.value.title, _currentEditState.value.detail, selectedDate.value?: currentDate)
        }

        _titleState.update { it.copy(title = "") }
        _detailState.update { it.copy(detail = "") }
        selectedDate.value = currentDate
    }



    fun onCheckedStateChange(task: Task, checked: Boolean) {
        viewModelScope.launch {
            tasksRepository.updateTask(task.id, checked)
        }
    }



    val checkedTasksState = tasksRepository.getCheckedTasksCount(currentDate)
        .map { i -> CheckedTasksState(checkedTasks = i) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CheckedTasksState()
        )

    val allTasksState = tasksRepository.getAllTasksCount(currentDate)
        .map { i -> AllTasksState(allTasks = i) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = AllTasksState()
        )




    @OptIn(ExperimentalCoroutinesApi::class)
    val datedCheckedCount: StateFlow<CheckedDatedTasksState> = selectedDate
        .flatMapLatest { date -> tasksRepository.getCheckedTasksCount(date) }
        .map { CheckedDatedTasksState(it) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            CheckedDatedTasksState()
        )



    @OptIn(ExperimentalCoroutinesApi::class)
    val datedTasksCount: StateFlow<AllDatedTasksState> = selectedDate
        .flatMapLatest { date -> tasksRepository.getAllTasksCount(date) }
        .map { AllDatedTasksState(it) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            AllDatedTasksState()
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


data class CurrentListState(
    val tasks: List<Task> = listOf()
)

data class DatedListState(
    var tasks: List<Task> = emptyList()
)

data class TitleState(
    var title: String = ""
)

data class DetailState(
    var detail: String = ""
)

data class CurrentEdit(
    var id: Int = 0,
    var title: String = "",
    var detail: String = "",
    var date: LocalDateTime? = LocalDateTime.now(ZoneId.systemDefault())
)


data class CheckedTasksState(
    var checkedTasks: Int = 0
)

data class AllTasksState(
    var allTasks: Int = 1
)

data class CheckedDatedTasksState(
    var checkedState: Int = 0
)

data class AllDatedTasksState(
    var allTasks: Int = 1
)




