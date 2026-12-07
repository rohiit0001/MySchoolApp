package com.example.myschool.ui.screens

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myschool.data.local.entity.AssignmentEntity
import com.example.myschool.data.local.entity.TimetableEntity
import com.example.myschool.ui.components.DropdownSelectorField
import com.example.myschool.ui.theme.IconGreen
import com.example.myschool.ui.theme.IconRed
import com.example.myschool.ui.theme.IndigoPrimary
import com.example.myschool.ui.viewmodel.AssignmentsViewModel

@Composable
fun AssignmentsScreen(
    viewModel: AssignmentsViewModel,
    userRole: String = "ADMIN",
    teacherName: String = "",
    teacherClass: String = "Grade 10",
    studentClass: String = "Grade 12"
) {
    val context = LocalContext.current
    val allAssignments by viewModel.assignments.collectAsState()
    val allTimetables by viewModel.timetables.collectAsState()
    val schoolClasses by viewModel.classes.collectAsState()

    // Retrieve timetable slots assigned to the logged-in teacher
    val teacherTimetables = remember(allTimetables, teacherName, userRole) {
        if (userRole == "TEACHER") {
            allTimetables.filter { slot ->
                slot.teacherName.equals(teacherName, ignoreCase = true) ||
                slot.teacherName.contains(teacherName, ignoreCase = true) ||
                teacherName.contains(slot.teacherName, ignoreCase = true)
            }
        } else {
            emptyList()
        }
    }

    // Extract ONLY classes assigned to this teacher in the Timetable
    val timetableClasses = remember(teacherTimetables) {
        teacherTimetables.map { it.className.trim() }.distinct().filter { it.isNotBlank() }
    }

    // Effective classes available to teacher (Timetable assigned -> profile assigned class fallback)
    val effectiveTeacherClasses = remember(timetableClasses, teacherClass, schoolClasses) {
        if (timetableClasses.isNotEmpty()) {
            timetableClasses
        } else if (teacherClass.isNotBlank()) {
            listOf(teacherClass)
        } else if (schoolClasses.isNotEmpty()) {
            schoolClasses.map { it.className.trim() }.distinct()
        } else {
            listOf("Grade 10")
        }
    }

    // Determine class filter options based on role and timetable assignments
    val classFilters = remember(userRole, effectiveTeacherClasses, schoolClasses) {
        when (userRole) {
            "TEACHER" -> if (effectiveTeacherClasses.size > 1) listOf("All Assigned") + effectiveTeacherClasses else effectiveTeacherClasses
            else -> listOf("All") + (if (schoolClasses.isNotEmpty()) schoolClasses.map { it.className.trim() }.distinct() else listOf("Grade 7", "Grade 8", "Grade 9", "Grade 10", "Grade 11", "Grade 12"))
        }
    }

    var selectedClassFilter by remember {
        mutableStateOf("All Assigned")
    }

    val effectiveFilter = if (classFilters.contains(selectedClassFilter)) selectedClassFilter else (classFilters.firstOrNull() ?: "All")

    val assignments = when (userRole) {
        "STUDENT" -> allAssignments.filter {
            it.className.equals(studentClass, ignoreCase = true) ||
            it.className.contains(studentClass, ignoreCase = true) ||
            studentClass.contains(it.className, ignoreCase = true)
        }
        "TEACHER" -> {
            if (effectiveFilter.equals("All Assigned", ignoreCase = true) || effectiveFilter.equals("All", ignoreCase = true)) {
                allAssignments.filter { assignment ->
                    effectiveTeacherClasses.any { cls ->
                        assignment.className.equals(cls, ignoreCase = true) ||
                        assignment.className.contains(cls, ignoreCase = true) ||
                        cls.contains(assignment.className, ignoreCase = true)
                    }
                }
            } else {
                allAssignments.filter {
                    it.className.equals(effectiveFilter, ignoreCase = true) ||
                    it.className.contains(effectiveFilter, ignoreCase = true) ||
                    effectiveFilter.contains(it.className, ignoreCase = true)
                }
            }
        }
        else -> {
            if (effectiveFilter.equals("All", ignoreCase = true)) allAssignments
            else allAssignments.filter { it.className.equals(effectiveFilter, ignoreCase = true) }
        }
    }

    var showAddDialog by remember { mutableStateOf(false) }
    var selectedAssignmentForSubmission by remember { mutableStateOf<AssignmentEntity?>(null) }
    var selectedAssignmentForGrading by remember { mutableStateOf<AssignmentEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            if (userRole == "ADMIN" || userRole == "TEACHER") {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = IndigoPrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Assignment")
                }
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

            Text(
                text = if (userRole == "STUDENT") "My Homework & Assignments" else "Class Assignments & Student Submissions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (userRole == "ADMIN" || userRole == "TEACHER") {
                if (classFilters.isNotEmpty()) {
                    Text(
                        text = if (userRole == "TEACHER" && timetableClasses.isNotEmpty()) "Timetable Assigned Classes" else "Select Grade / Class",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        classFilters.forEach { cls ->
                            item {
                                val isSelected = effectiveFilter.equals(cls, ignoreCase = true)
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedClassFilter = cls },
                                    label = { Text("🎓 $cls", fontWeight = FontWeight.Bold) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = IndigoPrimary,
                                        selectedLabelColor = Color.White
                                    )
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }

            if (assignments.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No assignments found for selected class ($effectiveFilter).",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    assignments.forEach { assignment ->
                        item(key = assignment.id) {
                            AssignmentCard(
                                assignment = assignment,
                                userRole = userRole,
                                onSubmit = {
                                    selectedAssignmentForSubmission = assignment
                                },
                                onGradeTeacher = {
                                    selectedAssignmentForGrading = assignment
                                },
                                onDelete = { viewModel.deleteAssignment(assignment) }
                            )
                        }
                    }
                }
            }
        }
    }

    val isSaving by viewModel.isSaving.collectAsState()
    val assignmentError by viewModel.assignmentError.collectAsState()

    if (showAddDialog) {
        AddAssignmentDialog(
            userRole = userRole,
            assignedClasses = effectiveTeacherClasses,
            teacherTimetables = teacherTimetables,
            isSaving = isSaving,
            errorMessage = assignmentError,
            defaultClass = effectiveTeacherClasses.firstOrNull() ?: teacherClass,
            onDismiss = { if (!isSaving) showAddDialog = false },
            onConfirm = { title, description, subject, className, dueDate, maxScore ->
                viewModel.addAssignment(
                    title = title,
                    description = description,
                    subject = subject,
                    className = className,
                    dueDate = dueDate,
                    maxScore = maxScore,
                    teacherName = teacherName.ifBlank { "Teacher" }
                ) { success, err ->
                    if (success) {
                        showAddDialog = false
                        Toast.makeText(context, "Assignment '$title' created & saved successfully!", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Failed to create assignment: $err", Toast.LENGTH_LONG).show()
                    }
                }
            }
        )
    }

    selectedAssignmentForSubmission?.let { assignment ->
        SubmitHomeworkDialog(
            assignment = assignment,
            onDismiss = { selectedAssignmentForSubmission = null },
            onConfirm = { pdfFileName ->
                viewModel.deleteAssignment(assignment)
                viewModel.addAssignment(
                    title = assignment.title,
                    description = assignment.description,
                    subject = assignment.subject,
                    className = assignment.className,
                    dueDate = assignment.dueDate,
                    maxScore = assignment.maxScore,
                    teacherName = assignment.teacherName
                )
                selectedAssignmentForSubmission = null
                Toast.makeText(context, "Submitted $pdfFileName to teacher successfully!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    selectedAssignmentForGrading?.let { assignment ->
        GradeSubmissionDialog(
            assignment = assignment,
            viewModel = viewModel,
            onDismiss = { selectedAssignmentForGrading = null },
            onConfirm = { marks ->
                selectedAssignmentForGrading = null
                Toast.makeText(context, "Awarded $marks marks successfully!", Toast.LENGTH_SHORT).show()
            }
        )
    }
}

@Composable
fun AssignmentCard(
    assignment: AssignmentEntity,
    userRole: String,
    onSubmit: () -> Unit,
    onGradeTeacher: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Subject Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = assignment.subject,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    if (assignment.isSubmitted) {
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(IconGreen.copy(alpha = 0.15f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = IconGreen,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (userRole == "STUDENT") "Submitted" else "1 Submission Received",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = IconGreen
                                )
                            }
                        }
                    }
                }

                if (userRole == "ADMIN" || userRole == "TEACHER") {
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Delete",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = assignment.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            if (!assignment.description.isBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = assignment.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = IndigoPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Due: ${assignment.dueDate}  |  Class: ${assignment.className}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (!assignment.teacherName.isBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Created By: ${assignment.teacherName}",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            // Grade Display if graded
            if (assignment.grade != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f))
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Graded Score: ${assignment.grade} / ${assignment.maxScore}",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (!assignment.feedback.isNullOrBlank()) {
                            Text(
                                text = "Feedback: ${assignment.feedback}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Attached PDF Preview if submitted
            if (assignment.attachedPdfName != null || assignment.isSubmitted) {
                Spacer(modifier = Modifier.height(10.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(IconRed.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PictureAsPdf,
                                    contentDescription = null,
                                    tint = IconRed,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = assignment.attachedPdfName ?: "${assignment.title.replace(" ", "_")}_Solution.pdf",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Submitted Report",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (userRole == "STUDENT") {
                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onSubmit,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (assignment.isSubmitted) IconGreen else IndigoPrimary,
                        contentColor = Color.White
                    )
                ) {
                    Icon(
                        imageVector = if (assignment.isSubmitted) Icons.Default.CheckCircle else Icons.Default.Upload,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (assignment.isSubmitted) "Resubmit PDF" else "Submit", style = MaterialTheme.typography.labelMedium)
                }
            } else if (userRole == "TEACHER" || userRole == "ADMIN") {
                Spacer(modifier = Modifier.height(14.dp))

                Button(
                    onClick = onGradeTeacher,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary, contentColor = Color.White)
                ) {
                    Icon(imageVector = Icons.Default.Grade, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Grade Submission", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
fun GradeSubmissionDialog(
    assignment: AssignmentEntity,
    viewModel: AssignmentsViewModel,
    onDismiss: () -> Unit,
    onConfirm: (Int) -> Unit
) {
    var marks by remember { mutableStateOf(assignment.grade?.toString() ?: "") }
    var remarks by remember { mutableStateOf(assignment.feedback ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Grade Student Report") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(assignment.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text("Class: ${assignment.className}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = marks,
                    onValueChange = { marks = it },
                    label = { Text("Marks Obtained (Max: ${assignment.maxScore}) *") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Teacher Feedback Remarks") },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val score = marks.toIntOrNull()
                    if (score != null) {
                        viewModel.gradeAssignment(assignment, score, remarks)
                        onConfirm(score)
                    }
                },
                enabled = marks.toIntOrNull() != null
            ) {
                Text("Save Grade")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun SubmitHomeworkDialog(
    assignment: AssignmentEntity,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    val context = LocalContext.current
    var selectedFileUri by remember { mutableStateOf<Uri?>(null) }
    var selectedFileName by remember { mutableStateOf<String?>(null) }

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            selectedFileUri = it
            selectedFileName = getFileNameFromUri(context, it)
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Submit Homework Report") },
        text = {
            Column {
                Text(assignment.title, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium)
                Text("Subject: ${assignment.subject} (${assignment.className})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Attach PDF Solution Document *",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { filePickerLauncher.launch("application/pdf") },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(IconRed.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AttachFile,
                                contentDescription = null,
                                tint = IconRed,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedFileName ?: "Select PDF File from Device",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (selectedFileName != null) "PDF Document Attached" else "Tap to browse PDF files",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val fileName = selectedFileName ?: "${assignment.title.replace(" ", "_")}_Solution.pdf"
                    onConfirm(fileName)
                },
                enabled = true
            ) {
                Icon(imageVector = Icons.Default.Upload, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Submit PDF Report")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun AddAssignmentDialog(
    userRole: String = "ADMIN",
    assignedClasses: List<String> = emptyList(),
    teacherTimetables: List<TimetableEntity> = emptyList(),
    isSaving: Boolean = false,
    errorMessage: String? = null,
    defaultClass: String = "Grade 10",
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, Int) -> Unit
) {
    val classList = remember(userRole, assignedClasses) {
        if (userRole == "TEACHER") {
            if (assignedClasses.isNotEmpty()) assignedClasses else listOf(defaultClass)
        } else {
            if (assignedClasses.isNotEmpty()) assignedClasses else listOf("Grade 7", "Grade 8", "Grade 9", "Grade 10", "Grade 11", "Grade 12")
        }
    }

    var className by remember(classList) { mutableStateOf(classList.firstOrNull() ?: defaultClass) }

    val subjectsList = remember(className, teacherTimetables, userRole) {
        if (userRole == "TEACHER" && teacherTimetables.isNotEmpty()) {
            val classSlots = teacherTimetables.filter { it.className.trim().equals(className.trim(), ignoreCase = true) || it.className.trim().contains(className.trim(), ignoreCase = true) || className.trim().contains(it.className.trim(), ignoreCase = true) }
            val subjects = classSlots.map { it.subject.trim() }.distinct().filter { it.isNotBlank() }
            if (subjects.isNotEmpty()) subjects else listOf("Mathematics", "Physics", "Chemistry", "Biology", "English", "Computer Science", "History")
        } else {
            listOf("Mathematics", "Physics", "Chemistry", "Biology", "English", "Computer Science", "History")
        }
    }

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var subject by remember(subjectsList) { mutableStateOf(subjectsList.firstOrNull() ?: "Mathematics") }
    var dueDate by remember { mutableStateOf("Dec 31, 2026") }
    var maxScoreStr by remember { mutableStateOf("100") }

    AlertDialog(
        onDismissRequest = { if (!isSaving) onDismiss() },
        title = { Text("Create New Assessment for Class") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!errorMessage.isNullOrBlank()) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Assessment / Assignment Title *") },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description / Instructions") },
                    maxLines = 3,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth()
                )
                DropdownSelectorField(
                    label = "Subject *",
                    selectedValue = subject,
                    options = subjectsList,
                    onSelected = { subject = it }
                )
                DropdownSelectorField(
                    label = "Target Class / Grade *",
                    selectedValue = className,
                    options = classList,
                    onSelected = { className = it }
                )
                OutlinedTextField(
                    value = dueDate,
                    onValueChange = { dueDate = it },
                    label = { Text("Due Date *") },
                    singleLine = true,
                    enabled = !isSaving,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = maxScoreStr,
                    onValueChange = { maxScoreStr = it },
                    label = { Text("Max Score *") },
                    singleLine = true,
                    enabled = !isSaving,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val maxScore = maxScoreStr.toIntOrNull() ?: 100
                    if (title.isNotBlank() && !isSaving) {
                        onConfirm(title, description, subject, className, dueDate, maxScore)
                    }
                },
                enabled = title.isNotBlank() && !isSaving
            ) {
                if (isSaving) {
                    androidx.compose.material3.CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = Color.White,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text("Create Assignment")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                enabled = !isSaving
            ) {
                Text("Cancel")
            }
        }
    )
}

fun getFileNameFromUri(context: Context, uri: Uri): String? {
    var name: String? = null
    val cursor = context.contentResolver.query(uri, null, null, null, null)
    cursor?.use {
        if (it.moveToFirst()) {
            val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex != -1) {
                name = it.getString(nameIndex)
            }
        }
    }
    return name
}
