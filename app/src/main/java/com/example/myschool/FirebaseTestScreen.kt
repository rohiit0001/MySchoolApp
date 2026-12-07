package com.example.myschool


import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FirebaseTestScreen() {
    var message by remember { mutableStateOf("Not tested yet") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text("MySchool Firebase Test")

        Spacer(modifier = Modifier.height(20.dp))

        Button(
            onClick = {
                message = "Connecting..."

                FirebaseConnectionTest.testConnection {
                    message = it
                }
            }
        ) {
            Text("Test Firebase Connection")
        }

        Spacer(modifier = Modifier.height(20.dp))

        Text(message)
    }
}