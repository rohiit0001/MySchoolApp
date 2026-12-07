package com.example.myschool.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "announcements")
data class AnnouncementEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val description: String,
    val date: String,
    val priority: String = "NORMAL",
    val targetClass: String = "ALL", // ALL or specific className (e.g., "Grade 10")
    val creatorUid: String = "" // Added creator Firebase UID link
)
