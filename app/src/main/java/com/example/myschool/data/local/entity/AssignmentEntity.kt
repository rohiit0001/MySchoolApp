package com.example.myschool.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "assignments")
data class AssignmentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String = "",
    val subject: String,
    val className: String,
    val dueDate: String,
    val maxScore: Int = 100,
    val isSubmitted: Boolean = false,
    val attachedPdfName: String? = null,
    val grade: Int? = null,
    val feedback: String? = null,
    val teacherName: String = ""
)
