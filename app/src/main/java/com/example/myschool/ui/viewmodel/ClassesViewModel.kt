package com.example.myschool.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myschool.data.local.entity.AnnouncementEntity
import com.example.myschool.data.local.entity.ClassEntity
import com.example.myschool.data.local.entity.SubjectEntity
import com.example.myschool.data.local.entity.TeacherEntity
import com.example.myschool.data.local.entity.TimetableEntity
import com.example.myschool.data.repository.SchoolRepository
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ClassesViewModel(private val repository: SchoolRepository) : ViewModel() {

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

    fun addClass(className: String, section: String, roomNo: String, classTeacherName: String) {
        viewModelScope.launch {
            val classEntity = ClassEntity(
                className = className,
                section = section,
                roomNo = roomNo,
                classTeacherName = classTeacherName
            )
            repository.insertClass(classEntity)
        }
    }

    suspend fun getTimetableForClass(className: String): List<TimetableEntity> {
        return repository.getTimetableForClassList(className)
    }

    fun updateClassWithTimetable(
        classEntity: ClassEntity,
        newClassName: String,
        newSection: String,
        newRoomNo: String,
        newTeacherName: String,
        updatedTimetable: List<TimetableEntity>
    ) {
        viewModelScope.launch {
            val updatedClass = classEntity.copy(
                className = newClassName,
                section = newSection,
                roomNo = newRoomNo,
                classTeacherName = newTeacherName
            )
            repository.updateClass(updatedClass)

            // Save timetable entries
            updatedTimetable.forEach { slot ->
                repository.insertTimetable(slot.copy(className = newClassName, roomNo = newRoomNo))
            }

            // Send notification / announcement to students and teachers
            val dateStr = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault()).format(Date())
            val announcement = AnnouncementEntity(
                title = "Timetable & Teacher Update: $newClassName ($newSection)",
                description = "Timetable has been revised and Class Teacher is updated to $newTeacherName for $newClassName - Section $newSection. Please check your schedule.",
                date = dateStr,
                priority = "HIGH"
            )
            repository.insertAnnouncement(announcement)
        }
    }

    fun deleteClass(classEntity: ClassEntity) {
        viewModelScope.launch {
            repository.deleteClass(classEntity)
        }
    }
}

class ClassesViewModelFactory(private val repository: SchoolRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ClassesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ClassesViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
