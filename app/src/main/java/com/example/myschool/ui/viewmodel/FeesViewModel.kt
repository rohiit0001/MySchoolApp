package com.example.myschool.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.myschool.data.local.entity.FeeEntity
import com.example.myschool.data.repository.SchoolRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class FeesViewModel(private val repository: SchoolRepository) : ViewModel() {

    val fees: StateFlow<List<FeeEntity>> = repository.allFees
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun addOrUpdateFee(
        studentId: Long,
        studentName: String,
        className: String,
        totalFee: Double,
        paidAmount: Double,
        dueDate: String
    ) {
        viewModelScope.launch {
            val status = when {
                paidAmount >= totalFee -> "PAID"
                paidAmount > 0 -> "PARTIAL"
                else -> "PENDING"
            }
            val fee = FeeEntity(
                studentId = studentId,
                studentName = studentName,
                className = className,
                totalFee = totalFee,
                paidAmount = paidAmount,
                dueDate = dueDate,
                status = status
            )
            repository.insertFee(fee)
        }
    }

    fun updatePayment(fee: FeeEntity, additionalPayment: Double) {
        viewModelScope.launch {
            val newPaid = (fee.paidAmount + additionalPayment).coerceAtMost(fee.totalFee)
            val newStatus = when {
                newPaid >= fee.totalFee -> "PAID"
                newPaid > 0 -> "PARTIAL"
                else -> "PENDING"
            }
            val updated = fee.copy(paidAmount = newPaid, status = newStatus)
            repository.updateFee(updated)
        }
    }

    fun deleteFee(fee: FeeEntity) {
        viewModelScope.launch {
            repository.deleteFee(fee)
        }
    }
}

class FeesViewModelFactory(private val repository: SchoolRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(FeesViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return FeesViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
