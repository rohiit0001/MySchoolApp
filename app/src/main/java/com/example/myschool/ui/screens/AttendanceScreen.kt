package com.example.myschool.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myschool.data.local.entity.StudentEntity
import com.example.myschool.ui.theme.IconGreen
import com.example.myschool.ui.theme.IconRed
import com.example.myschool.ui.theme.IndigoPrimary
import com.example.myschool.ui.viewmodel.AttendanceViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AttendanceScreen(
    viewModel: AttendanceViewModel,
    userRole: String = "ADMIN",
    teacherClass: String = "Grade 10"
) {
    val context = LocalContext.current
    val allStudents by viewModel.students.collectAsState()
    val dateAttendanceLogs by viewModel.dateAttendanceLogs.collectAsState()
    val attendanceMap by viewModel.attendanceMap.collectAsState()
    val classes by viewModel.classes.collectAsState()
    val selectedDate by viewModel.selectedDate.collectAsState()

    val classList = when (userRole) {
        "TEACHER" -> listOf(teacherClass)
        else -> if (classes.isNotEmpty()) classes.map { it.className } else listOf("Grade 10", "Grade 9", "Grade 8")
    }

    var selectedClass by remember(classList, teacherClass) {
        mutableStateOf(if (userRole == "TEACHER") teacherClass else (classList.firstOrNull() ?: teacherClass))
    }
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedStudentForDetail by remember { mutableStateOf<StudentEntity?>(null) }

    val students = allStudents.filter { it.className.equals(selectedClass, ignoreCase = true) }

    // Check if attendance for selectedClass on selectedDate has already been saved to database
    val savedClassLogs = dateAttendanceLogs.filter { log -> students.any { it.id == log.studentId } }
    val isAttendanceSaved = savedClassLogs.isNotEmpty()

    var isEditMode by remember(selectedDate, selectedClass) { mutableStateOf(false) }

    // Draft statuses map for user interaction
    val draftMap = remember(selectedDate, selectedClass, attendanceMap) {
        mutableStateMapOf<Long, String>().apply {
            students.forEach { student ->
                put(student.id, attendanceMap[student.id] ?: "PRESENT")
            }
        }
    }

    val presentCount = students.count { (draftMap[it.id] ?: attendanceMap[it.id] ?: "PRESENT") == "PRESENT" }
    val absentCount = students.count { (draftMap[it.id] ?: attendanceMap[it.id] ?: "PRESENT") == "ABSENT" }
    val totalMarked = presentCount + absentCount
    val presentPercentage = if (totalMarked > 0) (presentCount * 100) / totalMarked else 0

    Scaffold(
        floatingActionButton = {
            if (userRole == "ADMIN" || userRole == "TEACHER") {
                if (!isAttendanceSaved) {
                    // Not saved yet: Show "Save Attendance" button
                    FloatingActionButton(
                        onClick = {
                            val finalMap = students.associate { student ->
                                student.id to (draftMap[student.id] ?: "PRESENT")
                            }
                            viewModel.saveClassAttendance(finalMap, selectedClass)
                            Toast.makeText(context, "Attendance for $selectedClass on $selectedDate saved!", Toast.LENGTH_SHORT).show()
                        },
                        containerColor = IndigoPrimary,
                        contentColor = Color.White
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.Save, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save Attendance", fontWeight = FontWeight.Bold)
                        }
                    }
                } else if (isEditMode) {
                    // Currently rectifying: Show "Update Attendance" button
                    FloatingActionButton(
                        onClick = {
                            val finalMap = students.associate { student ->
                                student.id to (draftMap[student.id] ?: attendanceMap[student.id] ?: "PRESENT")
                            }
                            viewModel.saveClassAttendance(finalMap, selectedClass)
                            isEditMode = false
                            Toast.makeText(context, "Attendance updated for $selectedClass on $selectedDate!", Toast.LENGTH_SHORT).show()
                        },
                        containerColor = IconGreen,
                        contentColor = Color.White
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(imageVector = Icons.Default.Check, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Update Attendance", fontWeight = FontWeight.Bold)
                        }
                    }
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
                text = "Attendance Dashboard",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Date: $selectedDate",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                OutlinedButton(
                    onClick = {
                        showDatePicker = true
                        isEditMode = false
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        contentColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(imageVector = Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Change Date")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (userRole == "ADMIN") {
                Text(
                    text = "Select Grade / Class",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    classList.forEach { cls ->
                        item {
                            val isSelected = selectedClass.equals(cls, ignoreCase = true)
                            FilterChip(
                                selected = isSelected,
                                onClick = {
                                    selectedClass = cls
                                    isEditMode = false
                                },
                                label = { Text("🎓 $cls", fontWeight = FontWeight.Bold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = IndigoPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                ) {
                    Text(
                        text = "Assigned Class: $teacherClass (Attendance Management)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Spacer(modifier = Modifier.height(14.dp))
            }

            // Status Banner for Saved / Editing Mode
            if (isAttendanceSaved) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isEditMode) MaterialTheme.colorScheme.secondaryContainer else IconGreen.copy(alpha = 0.15f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (isEditMode) Icons.Default.Edit else Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (isEditMode) MaterialTheme.colorScheme.onSecondaryContainer else IconGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isEditMode) "Rectifying attendance for $selectedDate" else "Attendance saved for $selectedDate",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isEditMode) MaterialTheme.colorScheme.onSecondaryContainer else IconGreen
                            )
                        }

                        if (!isEditMode && (userRole == "ADMIN" || userRole == "TEACHER")) {
                            Button(
                                onClick = { isEditMode = true },
                                colors = ButtonDefaults.buttonColors(containerColor = IndigoPrimary),
                                shape = RoundedCornerShape(8.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Edit Attendance", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Attendance Ring Progress & Stats Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier.size(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            progress = { presentPercentage / 100f },
                            modifier = Modifier.fillMaxSize(),
                            color = IconGreen,
                            strokeWidth = 10.dp,
                            trackColor = IconGreen.copy(alpha = 0.15f)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$presentPercentage%", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                            Text("Present", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }

                    Spacer(modifier = Modifier.width(20.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(IconGreen))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Present", style = MaterialTheme.typography.bodyMedium)
                            }
                            Text(presentCount.toString(), fontWeight = FontWeight.Bold)
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(IconRed))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Absent", style = MaterialTheme.typography.bodyMedium)
                            }
                            Text(absentCount.toString(), fontWeight = FontWeight.Bold)
                        }
                        HorizontalDivider()
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Total Students", fontWeight = FontWeight.Bold)
                            Text(students.size.toString(), fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "Students in $selectedClass (Tap card to view Pie Chart)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(10.dp))

            if (students.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No students registered in $selectedClass.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    students.forEach { student ->
                        item(key = student.id) {
                            val currentStatus = draftMap[student.id] ?: attendanceMap[student.id] ?: "PRESENT"
                            val canEdit = (!isAttendanceSaved || isEditMode) && (userRole == "ADMIN" || userRole == "TEACHER")

                            AttendanceStudentCard(
                                student = student,
                                currentStatus = currentStatus,
                                canEdit = canEdit,
                                onStatusChange = { status ->
                                    if (canEdit) {
                                        draftMap[student.id] = status
                                    }
                                },
                                onClick = {
                                    selectedStudentForDetail = student
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDatePicker) {
        AppDatePickerDialog(
            onDismiss = { showDatePicker = false },
            onDateSelected = { dateStr ->
                viewModel.setSelectedDate(dateStr)
                showDatePicker = false
                isEditMode = false
            }
        )
    }

    selectedStudentForDetail?.let { student ->
        StudentAttendanceDetailDialog(
            student = student,
            viewModel = viewModel,
            onDismiss = { selectedStudentForDetail = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppDatePickerDialog(
    onDismiss: () -> Unit,
    onDateSelected: (String) -> Unit
) {
    val datePickerState = rememberDatePickerState()
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                        onDateSelected(formatter.format(Date(millis)))
                    }
                }
            ) {
                Text("OK")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    ) {
        DatePicker(state = datePickerState)
    }
}

@Composable
fun AttendanceStudentCard(
    student: StudentEntity,
    currentStatus: String,
    canEdit: Boolean,
    onStatusChange: (String) -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(IndigoPrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = student.name.take(1).uppercase(),
                            fontWeight = FontWeight.Bold,
                            color = IndigoPrimary
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = student.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${student.className} - Roll: #${student.rollNumber}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Pie Chart Details",
                    tint = IndigoPrimary
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = currentStatus == "PRESENT",
                    onClick = { if (canEdit) onStatusChange("PRESENT") },
                    enabled = canEdit || currentStatus == "PRESENT",
                    label = { Text("Present") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = IconGreen,
                        selectedLabelColor = Color.White
                    )
                )
                FilterChip(
                    selected = currentStatus == "ABSENT",
                    onClick = { if (canEdit) onStatusChange("ABSENT") },
                    enabled = canEdit || currentStatus == "ABSENT",
                    label = { Text("Absent") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = IconRed,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }
    }
}

@Composable
fun StudentAttendanceDetailDialog(
    student: StudentEntity,
    viewModel: AttendanceViewModel,
    onDismiss: () -> Unit
) {
    val studentAttendanceLogs by viewModel.getAttendanceForStudent(student.id).collectAsState(initial = emptyList())

    val totalDays = studentAttendanceLogs.size
    val present = studentAttendanceLogs.count { it.status == "PRESENT" }
    val absent = studentAttendanceLogs.count { it.status == "ABSENT" }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Attendance Record: ${student.name}") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(400.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Pie Chart Card
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text("Overall Attendance Pie Chart", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(12.dp))
                        AttendancePieChart(presentCount = present, absentCount = absent)
                    }
                }

                Text("Date-wise History:", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)

                if (studentAttendanceLogs.isEmpty()) {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No attendance history recorded yet.", color = MaterialTheme.colorScheme.outline)
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        studentAttendanceLogs.forEach { log ->
                            item(key = log.id) {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(log.date, fontWeight = FontWeight.Medium)
                                        Text(
                                            log.status,
                                            fontWeight = FontWeight.Bold,
                                            color = if (log.status == "PRESENT") IconGreen else IconRed
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = onDismiss) {
                Text("Close")
            }
        }
    )
}

@Composable
fun AttendancePieChart(
    presentCount: Int,
    absentCount: Int
) {
    val total = presentCount + absentCount
    val presentSweep = if (total > 0) (presentCount.toFloat() / total) * 360f else 0f
    val absentSweep = if (total > 0) (absentCount.toFloat() / total) * 360f else 0f

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier.size(120.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 24f
                val radius = (size.minDimension - strokeWidth) / 2
                val topLeft = androidx.compose.ui.geometry.Offset(strokeWidth / 2, strokeWidth / 2)
                val sizeVal = androidx.compose.ui.geometry.Size(radius * 2, radius * 2)

                // Present Arc
                drawArc(
                    color = IconGreen,
                    startAngle = -90f,
                    sweepAngle = presentSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = sizeVal,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )

                // Absent Arc
                drawArc(
                    color = IconRed,
                    startAngle = -90f + presentSweep,
                    sweepAngle = absentSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = sizeVal,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                val pct = if (total > 0) (presentCount * 100) / total else 100
                Text("$pct%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Text("Present", style = MaterialTheme.typography.labelSmall)
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(IconGreen))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Present ($presentCount)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(IconRed))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Absent ($absentCount)", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold)
            }
        }
    }
}
