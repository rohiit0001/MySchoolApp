package com.example.myschool.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myschool.data.local.entity.GradeEntity
import com.example.myschool.data.repository.SchoolRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PerformanceViewModel(private val repository: SchoolRepository) : ViewModel() {

    val grades: StateFlow<List<GradeEntity>> = repository.allGrades
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addGrade(
        studentId: Long,
        studentName: String,
        className: String,
        subject: String,
        examType: String,
        marksObtained: Double,
        totalMarks: Double,
        remarks: String
    ) {
        viewModelScope.launch {
            val percentage = if (totalMarks > 0) (marksObtained / totalMarks) * 100 else 0.0
            val gradeStr = when {
                percentage >= 90 -> "A+"
                percentage >= 80 -> "A"
                percentage >= 70 -> "B+"
                percentage >= 60 -> "B"
                percentage >= 50 -> "C"
                else -> "D"
            }
            val grade = GradeEntity(
                studentId = studentId,
                studentName = studentName,
                className = className,
                subject = subject,
                examType = examType,
                marksObtained = marksObtained,
                totalMarks = totalMarks,
                grade = gradeStr,
                remarks = remarks
            )
            repository.insertGrade(grade)
        }
    }

    fun deleteGrade(grade: GradeEntity) {
        viewModelScope.launch {
            repository.deleteGrade(grade)
        }
    }
}

class PerformanceViewModelFactory(private val repository: SchoolRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PerformanceViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PerformanceViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
