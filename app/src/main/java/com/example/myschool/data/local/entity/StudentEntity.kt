package com.example.myschool.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "students")
data class StudentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val rollNumber: String,
    val className: String,
    val section: String,
    val contactPhone: String = "",
    val email: String = "",
    val parentName: String = "",
    val firebaseUid: String = ""
)
