package com.example.myschool.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "communication")
data class CommunicationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val studentId: Long,
    val studentName: String,
    val parentName: String,
    val teacherName: String,
    val message: String,
    val date: String,
    val sender: String, // TEACHER or PARENT
    val status: String, // READ or UNREAD
    val senderUid: String = "",
    val recipientUid: String = ""
)
