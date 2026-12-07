package com.example.myschool.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_materials")
data class StudyMaterialEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val subject: String,
    val className: String,
    val fileType: String, // PDF, PPTX, DOCX
    val fileSize: String,
    val date: String
)
