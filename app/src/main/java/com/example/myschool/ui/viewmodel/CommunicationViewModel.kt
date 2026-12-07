package com.example.myschool.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myschool.data.local.entity.CommunicationEntity
import com.example.myschool.data.repository.SchoolRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CommunicationViewModel(private val repository: SchoolRepository) : ViewModel() {

    val messages: StateFlow<List<CommunicationEntity>> = repository.allMessages
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun sendMessage(
        studentId: Long,
        studentName: String,
        parentName: String,
        teacherName: String,
        messageText: String,
        sender: String
    ) {
        viewModelScope.launch {
            val dateFormat = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
            val currentDate = dateFormat.format(Date())
            val message = CommunicationEntity(
                studentId = studentId,
                studentName = studentName,
                parentName = parentName,
                teacherName = teacherName,
                message = messageText,
                date = currentDate,
                sender = sender,
                status = "READ"
            )
            repository.insertMessage(message)
        }
    }

    fun deleteMessage(message: CommunicationEntity) {
        viewModelScope.launch {
            repository.deleteMessage(message)
        }
    }
}

class CommunicationViewModelFactory(private val repository: SchoolRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CommunicationViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CommunicationViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
