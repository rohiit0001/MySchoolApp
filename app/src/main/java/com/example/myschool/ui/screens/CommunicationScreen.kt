package com.example.myschool.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myschool.data.local.entity.CommunicationEntity
import com.example.myschool.data.local.entity.StudentEntity
import com.example.myschool.data.local.entity.TeacherEntity
import com.example.myschool.ui.components.DropdownSelectorField
import com.example.myschool.ui.theme.IconGreen
import com.example.myschool.ui.viewmodel.CommunicationViewModel
import com.example.myschool.ui.viewmodel.StudentsViewModel
import com.example.myschool.ui.viewmodel.TeachersViewModel

@Composable
fun CommunicationScreen(
    viewModel: CommunicationViewModel,
    studentsViewModel: StudentsViewModel,
    teachersViewModel: TeachersViewModel,
    userRole: String = "ADMIN",
    userName: String = ""
) {
    val allMessages by viewModel.messages.collectAsState()
    val students by studentsViewModel.students.collectAsState()
    val teachers by teachersViewModel.teachers.collectAsState()
    var showDialog by remember { mutableStateOf(false) }

    val cleanUserName = userName.replace(Regex("\\(.*\\)"), "").trim()
    val messages = when (userRole) {
        "STUDENT" -> allMessages.filter {
            it.studentName.equals(userName, ignoreCase = true) ||
            it.studentName.contains(cleanUserName, ignoreCase = true) ||
            cleanUserName.contains(it.studentName, ignoreCase = true)
        }
        "TEACHER" -> allMessages.filter {
            it.teacherName.equals(userName, ignoreCase = true) ||
            it.teacherName.contains(cleanUserName, ignoreCase = true) ||
            cleanUserName.contains(it.teacherName, ignoreCase = true)
        }
        else -> allMessages
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showDialog = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "New Message")
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (userRole == "STUDENT") "Messages & Teacher Queries" else "Parent-Teacher Communication",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lock,
                        contentDescription = null,
                        tint = IconGreen,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Encrypted & Private",
                        style = MaterialTheme.typography.labelSmall,
                        color = IconGreen,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (messages.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No private messages found.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    messages.forEach { msg ->
                        item(key = msg.id) {
                            MessageCard(
                                message = msg,
                                userRole = userRole,
                                onDelete = { viewModel.deleteMessage(msg) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        SendMessageDialog(
            userRole = userRole,
            userName = userName,
            students = students,
            teachers = teachers,
            onDismiss = { showDialog = false },
            onConfirm = { studentName, parentName, teacherName, text, sender ->
                viewModel.sendMessage(0L, studentName, parentName, teacherName, text, sender)
                showDialog = false
            }
        )
    }
}

@Composable
fun MessageCard(
    message: CommunicationEntity,
    userRole: String,
    onDelete: () -> Unit
) {
    val isTeacher = message.sender == "TEACHER"
    val containerColor = if (isTeacher) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
    else MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(
                                if (isTeacher) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.secondary
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = if (isTeacher) message.teacherName else message.parentName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = "E2E Encrypted",
                                tint = IconGreen,
                                modifier = Modifier.size(12.dp)
                            )
                        }
                        Text(
                            text = "Student: ${message.studentName} • ${message.date}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (userRole == "ADMIN" || userRole == "TEACHER") {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete Message",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = message.message,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun SendMessageDialog(
    userRole: String,
    userName: String,
    students: List<StudentEntity>,
    teachers: List<TeacherEntity>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String) -> Unit
) {
    val teacherNames = teachers.map { it.name }.ifEmpty { listOf("Mrs. Kapoor", "Mr. Sharma", "Dr. Verma") }
    val gradeClasses = students.map { it.className }.distinct().ifEmpty { listOf("Grade 10", "Grade 9", "Grade 8") }

    var targetType by remember { mutableStateOf(if (userRole == "STUDENT") "TEACHER" else if (userRole == "TEACHER") "STUDENT" else "TEACHER") }
    var selectedGrade by remember { mutableStateOf(gradeClasses.firstOrNull() ?: "Grade 10") }

    val classStudents = students.filter { it.className.equals(selectedGrade, ignoreCase = true) }.map { it.name }
    val studentNames = classStudents.ifEmpty { students.map { it.name }.ifEmpty { listOf("Aarav Sharma", "Priya Singh") } }

    var studentName by remember { mutableStateOf(if (userRole == "STUDENT") userName else studentNames.firstOrNull() ?: "Aarav Sharma") }
    var parentName by remember { mutableStateOf(if (userRole == "STUDENT") "Parent / Guardian" else "School Admin") }
    var teacherName by remember { mutableStateOf(if (userRole == "TEACHER") userName else teacherNames.firstOrNull() ?: "Mrs. Kapoor") }
    var messageText by remember { mutableStateOf("") }
    val defaultSender = if (userRole == "STUDENT") "PARENT" else if (userRole == "TEACHER") "TEACHER" else "ADMIN"

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (userRole == "STUDENT") "Send Query to Teacher" else if (userRole == "TEACHER") "Send Message to Student" else "Send Private Encrypted Message") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (userRole == "ADMIN") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { targetType = "TEACHER" },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (targetType == "TEACHER") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Text("To Teacher", color = if (targetType == "TEACHER") Color.White else MaterialTheme.colorScheme.onSurface)
                        }
                        Button(
                            onClick = { targetType = "STUDENT" },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (targetType == "STUDENT") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Text("To Student", color = if (targetType == "STUDENT") Color.White else MaterialTheme.colorScheme.onSurface)
                        }
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                }

                if (userRole == "STUDENT" || (userRole == "ADMIN" && targetType == "TEACHER")) {
                    if (userRole != "STUDENT") {
                        DropdownSelectorField(
                            label = "Select Teacher *",
                            selectedValue = teacherName,
                            options = teacherNames,
                            onSelected = { teacherName = it }
                        )
                    } else {
                        OutlinedTextField(
                            value = teacherName,
                            onValueChange = { teacherName = it },
                            label = { Text("Teacher Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }

                if (userRole == "TEACHER" || (userRole == "ADMIN" && targetType == "STUDENT")) {
                    DropdownSelectorField(
                        label = "Select Grade / Class *",
                        selectedValue = selectedGrade,
                        options = gradeClasses,
                        onSelected = {
                            selectedGrade = it
                            val newStudents = students.filter { s -> s.className.equals(it, ignoreCase = true) }.map { s -> s.name }
                            if (newStudents.isNotEmpty()) {
                                studentName = newStudents.first()
                            }
                        }
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    if (userRole != "TEACHER") {
                        DropdownSelectorField(
                            label = "Select Student in $selectedGrade *",
                            selectedValue = studentName,
                            options = studentNames,
                            onSelected = { studentName = it }
                        )
                    } else {
                        OutlinedTextField(
                            value = studentName,
                            onValueChange = { studentName = it },
                            label = { Text("Student Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedTextField(
                        value = parentName,
                        onValueChange = { parentName = it },
                        label = { Text("Parent / Guardian Name *") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                OutlinedTextField(
                    value = messageText,
                    onValueChange = { messageText = it },
                    label = { Text("Private Message *") },
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (messageText.isNotBlank()) {
                        val finalTeacher = if (userRole == "STUDENT" || (userRole == "ADMIN" && targetType == "TEACHER")) teacherName else "General Administration"
                        val finalStudent = if (userRole == "TEACHER" || (userRole == "ADMIN" && targetType == "STUDENT")) studentName else if (userRole == "STUDENT") userName else "General"
                        onConfirm(finalStudent, parentName, finalTeacher, messageText, defaultSender)
                    }
                },
                enabled = messageText.isNotBlank()
            ) {
                Icon(imageVector = Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Send Securely")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
