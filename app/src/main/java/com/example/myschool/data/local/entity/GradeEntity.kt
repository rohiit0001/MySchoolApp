package com.example.myschool.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "grades")
data class GradeEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val className: String,
    val subject: String,
    val examType: String, // Term 1, Midterm, Unit Test 1...
    val marksObtained: Double,
    val totalMarks: Double,
    val grade: String, // A+, A, B...
    val remarks: String
)
