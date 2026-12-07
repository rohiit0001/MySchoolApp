package com.example.myschool.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myschool.data.local.entity.StudyMaterialEntity
import com.example.myschool.data.repository.SchoolRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class StudyMaterialsViewModel(private val repository: SchoolRepository) : ViewModel() {

    val materials: StateFlow<List<StudyMaterialEntity>> = repository.allStudyMaterials
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addMaterial(title: String, subject: String, className: String, fileType: String, fileSize: String) {
        viewModelScope.launch {
            val material = StudyMaterialEntity(
                title = title,
                subject = subject,
                className = className,
                fileType = fileType,
                fileSize = fileSize,
                date = "Today"
            )
            repository.insertStudyMaterial(material)
        }
    }

    fun deleteMaterial(material: StudyMaterialEntity) {
        viewModelScope.launch {
            repository.deleteStudyMaterial(material)
        }
    }
}

class StudyMaterialsViewModelFactory(private val repository: SchoolRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(StudyMaterialsViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return StudyMaterialsViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
