package com.example.myschool.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "teachers")
data class TeacherEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val email: String,
    val subject: String,
    val assignedClass: String,
    val phone: String,
    val username: String,
    val firebaseUid: String = ""
)
