package com.example.myschool.ui.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myschool.data.local.entity.AssignmentEntity
import com.example.myschool.data.local.entity.ClassEntity
import com.example.myschool.data.local.entity.TimetableEntity
import com.example.myschool.data.repository.SchoolRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AssignmentsViewModel(private val repository: SchoolRepository) : ViewModel() {

    val assignments: StateFlow<List<AssignmentEntity>> = repository.allAssignments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val timetables: StateFlow<List<TimetableEntity>> = repository.allTimetables
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val classes: StateFlow<List<ClassEntity>> = repository.allClasses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isSaving = MutableStateFlow(false)
    val isSaving: StateFlow<Boolean> = _isSaving.asStateFlow()

    private val _assignmentError = MutableStateFlow<String?>(null)
    val assignmentError: StateFlow<String?> = _assignmentError.asStateFlow()

    fun addAssignment(
        title: String,
        description: String,
        subject: String,
        className: String,
        dueDate: String,
        maxScore: Int,
        teacherName: String,
        onResult: (Boolean, String?) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            _isSaving.value = true
            _assignmentError.value = null
            try {
                val assignment = AssignmentEntity(
                    title = title,
                    description = description,
                    subject = subject,
                    className = className,
                    dueDate = dueDate,
                    maxScore = maxScore,
                    teacherName = teacherName
                )
                repository.insertAssignment(assignment)
                _isSaving.value = false
                onResult(true, null)
            } catch (e: Exception) {
                _isSaving.value = false
                val err = e.message ?: "Failed to save assignment"
                _assignmentError.value = err
                Log.e("AssignmentsViewModel", "Error adding assignment: $err", e)
                onResult(false, err)
            }
        }
    }

    fun gradeAssignment(assignment: AssignmentEntity, score: Int, feedbackText: String) {
        viewModelScope.launch {
            val updated = assignment.copy(
                grade = score,
                feedback = feedbackText
            )
            repository.updateAssignment(updated)
        }
    }

    fun deleteAssignment(assignment: AssignmentEntity) {
        viewModelScope.launch {
            repository.deleteAssignment(assignment)
        }
    }
}

class AssignmentsViewModelFactory(private val repository: SchoolRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AssignmentsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AssignmentsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
