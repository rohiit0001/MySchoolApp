package com.example.myschool.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val username: String,
    val password: String,
    val fullName: String,
    val role: String, // ADMIN, TEACHER, STUDENT
    val studentId: Long? = null,
    val email: String = "user@delhiconvent.edu",
    val phone: String = "+91 9876543210",
    val profilePictureUri: String? = null,
    val assignedClass: String? = null,
    val assignedSubject: String? = null
)
