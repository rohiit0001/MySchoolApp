package com.example.myschool.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fees")
data class FeeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val className: String,
    val totalFee: Double,
    val paidAmount: Double,
    val dueDate: String,
    val status: String // PAID, PARTIAL, PENDING
)
