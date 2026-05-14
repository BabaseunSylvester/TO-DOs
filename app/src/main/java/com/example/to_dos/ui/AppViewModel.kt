package com.example.to_dos.ui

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
import com.example.to_dos.data.previewList
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AppViewModel(val tasksRepository: TasksRepository) : ViewModel() {

    val currentDate = System.currentTimeMillis().plus(3600000)



    private val _currentEditState = MutableStateFlow(CurrentEdit())
    val currentEditState = _currentEditState.asStateFlow()



    private val _titleState = MutableStateFlow(TitleState())
    val titleState = _titleState.asStateFlow()


    private val _detailState = MutableStateFlow(DetailState())
    val detailState = _detailState.asStateFlow()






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
        tasksRepository.getAllTasks(System.currentTimeMillis().plus(3600000))
            .map {
                CurrentListState(it)
            }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CurrentListState())



    /**private val y = MutableStateFlow(DatedListState())
    var x = y.asStateFlow()*/

    fun getDatedTasksList(date: Long?) =

            tasksRepository.getAllTasks(date)
                .filterNotNull()
                .map {
                    DatedListState(it)
                }
                .stateIn(viewModelScope, SharingStarted.Eagerly, DatedListState())

       /** y.update {
            it.copy(x.value.tasks)
        }*/






    fun onCreateToDoDone() {
        viewModelScope.launch {
            tasksRepository.addTask(_titleState.value.title, _detailState.value.detail, currentDate)
        }

        _titleState.update { it.copy(title = "") }
        _detailState.update { it.copy(detail = "") }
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
            tasksRepository.editTask(_currentEditState.value.id, _currentEditState.value.title, _currentEditState.value.detail)
        }

        _titleState.update { it.copy(title = "") }
        _detailState.update { it.copy(detail = "") }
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




    fun getDatedCheckedCount(date: Long?) = tasksRepository.getCheckedTasksCount(date)
        .map { CheckedDatedTasksState(it) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = CheckedDatedTasksState()
        )



    fun getDatedAllCount(date: Long?) = tasksRepository.getAllTasksCount(date)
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
    var detail: String = ""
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




