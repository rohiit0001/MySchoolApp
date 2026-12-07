package com.example.myschool.ui.screens

import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myschool.ui.components.DropdownSelectorField
import com.example.myschool.ui.viewmodel.ClassesViewModel
import com.example.myschool.ui.viewmodel.StudentsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditStudentScreen(
    studentId: Long,
    viewModel: StudentsViewModel,
    classesViewModel: ClassesViewModel,
    onNavigateBack: () -> Unit
) {
    val classes by classesViewModel.classes.collectAsState()
    val classOptions = classes.map { it.className }.distinct().ifEmpty { listOf("Grade 10", "Grade 9", "Grade 8") }
    val sectionOptions = classes.map { it.section }.distinct().ifEmpty { listOf("A", "B", "C") }
    var name by remember { mutableStateOf("") }
    var rollNumber by remember { mutableStateOf("") }
    var className by remember { mutableStateOf("Grade 10") }
    var section by remember { mutableStateOf("A") }
    var parentName by remember { mutableStateOf("") }
    var contactPhone by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LaunchedEffect(studentId) {
        if (studentId > 0) {
            val student = viewModel.getStudentById(studentId)
            student?.let {
                name = it.name
                rollNumber = it.rollNumber
                className = it.className
                section = it.section
                parentName = it.parentName
                contactPhone = it.contactPhone
                email = it.email
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = if (studentId > 0) "Edit Student Details" else "Add New Student & Set Credentials",
                        fontWeight = FontWeight.Bold
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        val classes by classesViewModel.classes.collectAsState()
        val classOptions = classes.map { it.className }.distinct().ifEmpty { listOf("Grade 10", "Grade 9", "Grade 8") }
        val sectionOptions = classes.map { it.section }.distinct().ifEmpty { listOf("A", "B", "C") }

        LaunchedEffect(classOptions) {
            if (className.isBlank() || !classOptions.contains(className)) {
                className = classOptions.firstOrNull() ?: "Grade 10"
            }
        }
        LaunchedEffect(sectionOptions) {
            if (section.isBlank() || !sectionOptions.contains(section)) {
                section = sectionOptions.firstOrNull() ?: "A"
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
                .imePadding()
                .verticalScroll(rememberScrollState())
        ) {
            Text(
                text = "Student Profile Information",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Full Name *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = rollNumber,
                onValueChange = { rollNumber = it },
                label = { Text("Roll Number *") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            DropdownSelectorField(
                label = "Class / Grade *",
                selectedValue = className,
                options = classOptions,
                onSelected = { className = it }
            )

            Spacer(modifier = Modifier.height(12.dp))

            DropdownSelectorField(
                label = "Section *",
                selectedValue = section,
                options = sectionOptions,
                onSelected = { section = it }
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = parentName,
                onValueChange = { parentName = it },
                label = { Text("Parent / Guardian Name") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = contactPhone,
                onValueChange = { contactPhone = it },
                label = { Text("Contact Phone") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email Address") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                singleLine = true
            )

            if (studentId == 0L) {
                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Student Login Credentials (For Student Portal Access)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = username,
                    onValueChange = { username = it },
                    label = { Text("Set Username for Student *") },
                    leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    singleLine = true
                )

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = { Text("Set Password for Student (Min 6 chars) *") },
                    leadingIcon = { Icon(Icons.Default.Lock, contentDescription = null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    isError = password.isNotBlank() && password.length < 6,
                    singleLine = true
                )
                if (password.isNotBlank() && password.length < 6) {
                    Text(
                        text = "Password must be at least 6 characters long",
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (name.isNotBlank() && rollNumber.isNotBlank()) {
                        viewModel.saveStudent(
                            id = studentId,
                            name = name,
                            rollNumber = rollNumber,
                            className = className,
                            section = section,
                            contactPhone = contactPhone,
                            email = email,
                            parentName = parentName,
                            username = username,
                            password = password
                        )
                        onNavigateBack()
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                enabled = name.isNotBlank() && rollNumber.isNotBlank() && (studentId > 0L || (username.isNotBlank() && password.length >= 6))
            ) {
                Icon(Icons.Default.Check, contentDescription = null)
                Spacer(modifier = Modifier.height(8.dp))
                Text(if (studentId > 0) "Update Student" else "Save Student & Create Login")
            }
        }
    }
}
