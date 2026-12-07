package com.example.myschool



import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore

object FirebaseConnectionTest {

    fun testConnection(onResult: (String) -> Unit) {

        val auth = FirebaseAuth.getInstance()
        val db = FirebaseFirestore.getInstance()

        // Step 1: Sign in anonymously
        auth.signInAnonymously()
            .addOnSuccessListener { result ->

                val uid = result.user?.uid

                if (uid == null) {
                    onResult("Authentication failed: User ID not found")
                    return@addOnSuccessListener
                }

                // Step 2: Write a test document to Firestore
                val testData = hashMapOf(
                    "uid" to uid,
                    "status" to "Firebase Connected",
                    "updatedAt" to FieldValue.serverTimestamp()
                )

                db.collection("connection_test")
                    .document(uid)
                    .set(testData)
                    .addOnSuccessListener {
                        onResult(
                            "SUCCESS! Firebase Authentication and Firestore are connected."
                        )
                    }
                    .addOnFailureListener { error ->
                        onResult(
                            "Firestore Error: ${error.message}"
                        )
                    }
            }
            .addOnFailureListener { error ->
                onResult(
                    "Authentication Error: ${error.message}"
                )
            }
    }
}
