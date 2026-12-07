package com.example.myschool.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "exam_schedules")
data class ExamScheduleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val examName: String, // Midterm, Annual 2026...
    val className: String,
    val subject: String,
    val examDate: String,
    val startTime: String,
    val endTime: String,
    val roomNo: String
)
