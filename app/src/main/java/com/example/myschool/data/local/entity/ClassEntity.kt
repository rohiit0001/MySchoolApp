package com.example.myschool.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "classes")
data class ClassEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val className: String, // Grade 10, Grade 9, etc.
    val section: String,   // A, B, C
    val roomNo: String,
    val classTeacherName: String
)
