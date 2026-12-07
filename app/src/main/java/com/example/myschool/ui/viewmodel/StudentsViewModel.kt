package com.example.myschool.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myschool.data.local.entity.FeeEntity
import com.example.myschool.data.local.entity.StudentEntity
import com.example.myschool.data.local.entity.UserEntity
import com.example.myschool.data.repository.SchoolRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudentsViewModel(private val repository: SchoolRepository) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery

    private val _selectedClass = MutableStateFlow("All")
    val selectedClass: StateFlow<String> = _selectedClass

    val students: StateFlow<List<StudentEntity>> = combine(
        repository.allStudents,
        _searchQuery,
        _selectedClass
    ) { allStudents, query, filterClass ->
        allStudents.filter { student ->
            val matchesQuery = student.name.contains(query, ignoreCase = true) ||
                    student.rollNumber.contains(query, ignoreCase = true)
            val studentClassSec = if (student.section.isNotBlank()) "${student.className} (${student.section})" else student.className
            val matchesClass = filterClass == "All" ||
                    filterClass.equals(student.className, ignoreCase = true) ||
                    filterClass.equals(studentClassSec, ignoreCase = true)
            matchesQuery && matchesClass
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun updateSelectedClass(className: String) {
        _selectedClass.value = className
    }

    fun deleteStudent(student: StudentEntity) {
        viewModelScope.launch {
            repository.deleteStudent(student)
        }
    }

    suspend fun getStudentById(id: Long): StudentEntity? {
        return repository.getStudentById(id)
    }

    private val _errorState = MutableStateFlow<String?>(null)
    val errorState: StateFlow<String?> = _errorState.asStateFlow()

    fun saveStudent(
        id: Long = 0,
        name: String,
        rollNumber: String,
        className: String,
        section: String,
        contactPhone: String,
        email: String,
        parentName: String,
        username: String = "",
        password: String = ""
    ) {
        viewModelScope.launch {
            _errorState.value = null
            try {
                if (id == 0L) {
                    val student = StudentEntity(
                        id = 0L,
                        name = name,
                        rollNumber = rollNumber,
                        className = className,
                        section = section,
                        contactPhone = contactPhone,
                        email = email,
                        parentName = parentName
                    )
                    val newStudentId = repository.insertStudent(student)
                    var firebaseUid = ""

                    // If credentials provided, create student UserEntity for login
                    if (username.isNotBlank() && password.isNotBlank()) {
                        val loginEmail = "${username.trim().lowercase()}@delhiconvent.edu"
                        val user = UserEntity(
                            username = username.trim(),
                            password = password, // NO .trim() on password
                            fullName = name.trim(),
                            role = "STUDENT",
                            studentId = newStudentId,
                            email = loginEmail,
                            phone = contactPhone.trim(),
                            assignedClass = className
                        )
                        val regResult = repository.registerSecondaryAccount(user, password)
                        if (regResult.isFailure) {
                            val errMsg = regResult.exceptionOrNull()?.message ?: "Failed to create Student Firebase Auth / Firestore profile"
                            _errorState.value = errMsg
                            android.util.Log.e("StudentsViewModel", errMsg)
                            return@launch
                        }
                        firebaseUid = regResult.getOrThrow()
                        repository.insertStudent(student.copy(id = newStudentId, firebaseUid = firebaseUid))
                    }
                    // Automatically initialize student fee statement
                    val initialFee = FeeEntity(
                        studentId = newStudentId,
                        studentName = name,
                        className = className,
                        totalFee = 25000.0,
                        paidAmount = 0.0,
                        dueDate = "Dec 31, 2026",
                        status = "PENDING"
                    )
                    repository.insertFee(initialFee)
                } else {
                    val student = StudentEntity(
                        id = id,
                        name = name,
                        rollNumber = rollNumber,
                        className = className,
                        section = section,
                        contactPhone = contactPhone,
                        email = email,
                        parentName = parentName
                    )
                    repository.updateStudent(student)
                }
            } catch (e: Exception) {
                _errorState.value = "Error saving student: ${e.message}"
                android.util.Log.e("StudentsViewModel", "Error saving student", e)
            }
        }
    }
}

class StudentsViewModelFactory(private val repository: SchoolRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StudentsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StudentsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
