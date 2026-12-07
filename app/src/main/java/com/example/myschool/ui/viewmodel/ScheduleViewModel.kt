package com.example.myschool.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myschool.data.local.entity.ClassEntity
import com.example.myschool.data.local.entity.ExamScheduleEntity
import com.example.myschool.data.local.entity.SubjectEntity
import com.example.myschool.data.local.entity.TeacherEntity
import com.example.myschool.data.local.entity.TimetableEntity
import com.example.myschool.data.repository.SchoolRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ScheduleViewModel(private val repository: SchoolRepository) : ViewModel() {

    val timetables: StateFlow<List<TimetableEntity>> = repository.allTimetables
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val examSchedules: StateFlow<List<ExamScheduleEntity>> = repository.allExamSchedules
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val classes: StateFlow<List<ClassEntity>> = repository.allClasses
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val teachers: StateFlow<List<TeacherEntity>> = repository.allTeachers
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val subjects: StateFlow<List<SubjectEntity>> = repository.allSubjects
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addTimetable(
        className: String,
        dayOfWeek: String,
        subject: String,
        startTime: String,
        endTime: String,
        teacherName: String,
        roomNo: String
    ) {
        viewModelScope.launch {
            val entry = TimetableEntity(
                className = className,
                dayOfWeek = dayOfWeek,
                subject = subject,
                startTime = startTime,
                endTime = endTime,
                teacherName = teacherName,
                roomNo = roomNo
            )
            repository.insertTimetable(entry)
        }
    }

    fun deleteTimetable(timetable: TimetableEntity) {
        viewModelScope.launch {
            repository.deleteTimetable(timetable)
        }
    }

    fun addExamSchedule(
        examName: String,
        className: String,
        subject: String,
        examDate: String,
        startTime: String,
        endTime: String,
        roomNo: String
    ) {
        viewModelScope.launch {
            val exam = ExamScheduleEntity(
                examName = examName,
                className = className,
                subject = subject,
                examDate = examDate,
                startTime = startTime,
                endTime = endTime,
                roomNo = roomNo
            )
            repository.insertExamSchedule(exam)
        }
    }

    fun deleteExamSchedule(examSchedule: ExamScheduleEntity) {
        viewModelScope.launch {
            repository.deleteExamSchedule(examSchedule)
        }
    }
}

class ScheduleViewModelFactory(private val repository: SchoolRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ScheduleViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ScheduleViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
