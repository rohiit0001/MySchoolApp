package com.example.myschool.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myschool.data.local.entity.AttendanceEntity
import com.example.myschool.data.local.entity.ClassEntity
import com.example.myschool.data.local.entity.StudentEntity
import com.example.myschool.data.repository.SchoolRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class AttendanceViewModel(private val repository: SchoolRepository) : ViewModel() {

    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val todayDate: String = dateFormat.format(Date())

    private val _selectedDate = MutableStateFlow(todayDate)
    val selectedDate: StateFlow<String> = _selectedDate

    val classes: StateFlow<List<ClassEntity>> = repository.allClasses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val students: StateFlow<List<StudentEntity>> = repository.allStudents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val dateAttendanceLogs: StateFlow<List<AttendanceEntity>> = _selectedDate
        .flatMapLatest { date ->
            repository.getAttendanceByDate(date)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val attendanceMap: StateFlow<Map<Long, String>> = dateAttendanceLogs
        .map { logs ->
            logs.associate { it.studentId to it.status }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyMap())

    fun setSelectedDate(date: String) {
        _selectedDate.value = date
    }

    fun markAttendance(studentId: Long, status: String) {
        viewModelScope.launch {
            val date = _selectedDate.value
            val studentObj = students.value.firstOrNull { it.id == studentId }
            val existing = dateAttendanceLogs.value.firstOrNull { it.studentId == studentId }
            val studentClass = existing?.className?.ifBlank { null } ?: studentObj?.className ?: "Grade 10"
            val item = AttendanceEntity(
                id = existing?.id ?: 0L,
                studentId = studentId,
                date = date,
                status = status,
                className = studentClass,
                subject = existing?.subject?.ifBlank { "General" } ?: "General"
            )
            repository.saveAttendanceList(listOf(item))
        }
    }

    fun saveClassAttendance(
        studentStatuses: Map<Long, String>,
        className: String,
        subject: String = "General"
    ) {
        viewModelScope.launch {
            val date = _selectedDate.value
            val existingLogs = dateAttendanceLogs.value.associateBy { it.studentId }

            val list = studentStatuses.map { (studentId, status) ->
                val existing = existingLogs[studentId]
                val studentObj = students.value.firstOrNull { it.id == studentId }
                val targetClass = className.ifBlank { studentObj?.className ?: existing?.className ?: "Grade 10" }
                val existingId = existing?.id ?: 0L
                val targetSubject = existing?.subject?.ifBlank { subject } ?: subject
                AttendanceEntity(
                    id = existingId,
                    studentId = studentId,
                    date = date,
                    status = status,
                    className = targetClass,
                    subject = targetSubject
                )
            }
            repository.saveAttendanceList(list)
        }
    }

    fun getAttendanceForStudent(studentId: Long): Flow<List<AttendanceEntity>> {
        return repository.getAttendanceForStudent(studentId)
    }
}

class AttendanceViewModelFactory(private val repository: SchoolRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AttendanceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return AttendanceViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
