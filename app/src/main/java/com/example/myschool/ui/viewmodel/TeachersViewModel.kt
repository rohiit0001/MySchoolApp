package com.example.myschool.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myschool.data.local.entity.ClassEntity
import com.example.myschool.data.local.entity.SubjectEntity
import com.example.myschool.data.local.entity.TeacherEntity
import com.example.myschool.data.local.entity.UserEntity
import com.example.myschool.data.repository.SchoolRepository
import android.util.Log
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class TeachersViewModel(private val repository: SchoolRepository) : ViewModel() {

    val teachers: StateFlow<List<TeacherEntity>> = repository.allTeachers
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

    val subjects: StateFlow<List<SubjectEntity>> = repository.allSubjects
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _errorState = MutableStateFlow<String?>(null)
    val errorState: StateFlow<String?> = _errorState.asStateFlow()

    fun addTeacher(
        name: String,
        email: String,
        subject: String,
        assignedClass: String,
        phone: String,
        username: String,
        password: String,
        onResult: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            _errorState.value = null
            try {
                var firebaseUid = ""
                if (username.isNotBlank() && password.isNotBlank()) {
                    val loginEmail = "${username.trim().lowercase()}@delhiconvent.edu"
                    val user = UserEntity(
                        username = username.trim(),
                        password = password, // NO .trim() on password
                        fullName = name.trim(),
                        role = "TEACHER",
                        email = loginEmail,
                        phone = phone.trim(),
                        assignedClass = assignedClass,
                        assignedSubject = subject
                    )
                    val result = repository.registerSecondaryAccount(user, password)
                    if (result.isFailure) {
                        val errMsg = result.exceptionOrNull()?.message ?: "Failed to create teacher authentication account or Firestore profile"
                        _errorState.value = errMsg
                        Log.e("TeachersViewModel", errMsg)
                        onResult(false)
                        return@launch
                    }
                    firebaseUid = result.getOrThrow()
                }

                val teacher = TeacherEntity(
                    name = name,
                    email = email,
                    subject = subject,
                    assignedClass = assignedClass,
                    phone = phone,
                    username = username,
                    firebaseUid = firebaseUid
                )
                repository.insertTeacher(teacher)
                onResult(true)
            } catch (e: Exception) {
                val errMsg = "Error adding teacher: ${e.message}"
                _errorState.value = errMsg
                Log.e("TeachersViewModel", errMsg, e)
                onResult(false)
            }
        }
    }

    fun deleteTeacher(teacher: TeacherEntity) {
        viewModelScope.launch {
            repository.deleteTeacher(teacher)
        }
    }
}

class TeachersViewModelFactory(private val repository: SchoolRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TeachersViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TeachersViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
