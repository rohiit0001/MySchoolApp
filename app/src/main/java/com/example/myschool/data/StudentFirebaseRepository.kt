package com.example.myschool.data.remote

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class StudentFirebaseRepository {

    private val db = FirebaseFirestore.getInstance()

    private val studentsCollection =
        db.collection("students")

    suspend fun addStudent(student: StudentFirebase) {
        val documentId = student.rollNumber

        studentsCollection
            .document(documentId)
            .set(student)
            .await()
    }

    suspend fun updateStudent(student: StudentFirebase) {
        studentsCollection
            .document(student.rollNumber)
            .set(student)
            .await()
    }

    suspend fun deleteStudent(rollNumber: String) {
        studentsCollection
            .document(rollNumber)
            .delete()
            .await()
    }
}