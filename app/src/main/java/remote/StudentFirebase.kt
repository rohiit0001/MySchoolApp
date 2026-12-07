package com.example.myschool.data.remote

data class StudentFirebase(
    val id: String = "",
    val name: String = "",
    val rollNumber: String = "",
    val className: String = "",
    val section: String = "",
    val contactPhone: String = "",
    val email: String = "",
    val parentName: String = ""
)