package com.example.myschool.data.remote.repository



import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FirebaseRepository {

    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    // Connect to Firebase using Anonymous Authentication
    fun connect(): Result<String> {
        return try {
            val currentUser = auth.currentUser
                ?: throw Exception("No authenticated Firebase user found. Please log in.")

            val uid = currentUser.uid
            Result.success(uid)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // Test writing data to Firestore
    suspend fun testFirestoreConnection(): Result<String> {
        return try {
            val uid = connect().getOrThrow()

            val testData = hashMapOf(
                "message" to "MySchool Firebase Connected",
                "userId" to uid,
                "status" to "SUCCESS"
            )

            firestore.collection("connection_test")
                .document(uid)
                .set(testData)
                .await()

            Result.success("Firebase Firestore connected successfully!")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
