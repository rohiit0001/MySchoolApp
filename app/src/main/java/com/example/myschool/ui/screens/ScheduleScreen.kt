package com.example.myschool.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myschool.data.local.entity.TimetableEntity
import com.example.myschool.ui.components.DropdownSelectorField
import com.example.myschool.ui.components.TimePickerField
import com.example.myschool.ui.theme.IndigoPrimary
import com.example.myschool.ui.viewmodel.ScheduleViewModel

@Composable
fun ScheduleScreen(
    viewModel: ScheduleViewModel,
    userRole: String = "ADMIN",
    userName: String = "",
    studentClass: String = "Grade 10"
) {
    val context = LocalContext.current
    val allTimetables by viewModel.timetables.collectAsState()
    val allExamSchedules by viewModel.examSchedules.collectAsState()
    val classes by viewModel.classes.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val subjects by viewModel.subjects.collectAsState()

    var selectedTab by remember { mutableIntStateOf(0) } // 0: Class Timetable, 1: Exam Timetable
    var selectedDayIndex by remember { mutableIntStateOf(1) } // Default Tue
    var selectedClassFilter by remember { mutableStateOf(if (userRole == "STUDENT") studentClass else "All") }

    val classList = listOf("All") + if (classes.isNotEmpty()) {
        classes.map { if (it.section.isNotBlank()) "${it.className} (${it.section})" else it.className }
    } else {
        listOf("Grade 10", "Grade 9", "Grade 8")
    }
    val daysList = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")

    var showAddTimetableDialog by remember { mutableStateOf(false) }
    var showAddExamDialog by remember { mutableStateOf(false) }
    var showClassSelectDialog by remember { mutableStateOf(false) }

    val cleanUserName = userName.replace(Regex("\\(.*\\)"), "").trim()

    val teacherSubjects = remember(allTimetables, userName, cleanUserName) {
        if (userRole == "TEACHER") {
            allTimetables.filter { slot ->
                slot.teacherName.equals(userName, ignoreCase = true) ||
                slot.teacherName.equals(cleanUserName, ignoreCase = true) ||
                (cleanUserName.isNotBlank() && (slot.teacherName.contains(cleanUserName, ignoreCase = true) || cleanUserName.contains(slot.teacherName, ignoreCase = true)))
            }.map { it.subject.trim().lowercase() }.distinct()
        } else {
            emptyList()
        }
    }

    val filteredTimetables = when (userRole) {
        "TEACHER" -> allTimetables.filter { slot ->
            val matchesTeacher = slot.teacherName.equals(userName, ignoreCase = true) ||
                slot.teacherName.equals(cleanUserName, ignoreCase = true) ||
                (cleanUserName.isNotBlank() && (slot.teacherName.contains(cleanUserName, ignoreCase = true) || cleanUserName.contains(slot.teacherName, ignoreCase = true)))
            val matchesSubject = teacherSubjects.isEmpty() || teacherSubjects.any { sub -> slot.subject.trim().equals(sub, ignoreCase = true) || slot.subject.trim().contains(sub, ignoreCase = true) || sub.contains(slot.subject.trim(), ignoreCase = true) }
            matchesTeacher && matchesSubject
        }
        "STUDENT" -> allTimetables.filter {
            it.className.equals(studentClass, ignoreCase = true) ||
            it.className.contains(studentClass, ignoreCase = true) ||
            studentClass.contains(it.className, ignoreCase = true)
        }
        else -> if (selectedClassFilter.equals("All", ignoreCase = true)) allTimetables else allTimetables.filter {
            it.className.equals(selectedClassFilter, ignoreCase = true) ||
            selectedClassFilter.contains(it.className, ignoreCase = true)
        }
    }

    val filteredExams = when (userRole) {
        "STUDENT" -> allExamSchedules.filter {
            it.className.equals(studentClass, ignoreCase = true) ||
            it.className.contains(studentClass, ignoreCase = true) ||
            studentClass.contains(it.className, ignoreCase = true)
        }
        "TEACHER" -> {
            if (teacherSubjects.isEmpty()) {
                allExamSchedules.filter { exam ->
                    exam.subject.trim().equals(cleanUserName, ignoreCase = true)
                }
            } else {
                allExamSchedules.filter { exam ->
                    teacherSubjects.any { sub ->
                        exam.subject.trim().equals(sub, ignoreCase = true) ||
                        exam.subject.trim().contains(sub, ignoreCase = true) ||
                        sub.contains(exam.subject.trim(), ignoreCase = true)
                    }
                }
            }
        }
        else -> if (selectedClassFilter.equals("All", ignoreCase = true)) allExamSchedules else allExamSchedules.filter {
            it.className.equals(selectedClassFilter, ignoreCase = true) ||
            selectedClassFilter.contains(it.className, ignoreCase = true)
        }
    }

    val selectedDayName = daysList.getOrElse(selectedDayIndex) { "Monday" }

    val dayFilteredTimetables = filteredTimetables.filter {
        it.dayOfWeek.equals(selectedDayName, ignoreCase = true) ||
        it.dayOfWeek.startsWith(selectedDayName.take(3), ignoreCase = true)
    }

    Scaffold(
        floatingActionButton = {
            if (userRole == "ADMIN") {
                FloatingActionButton(
                    onClick = {
                        if (selectedTab == 0) showAddTimetableDialog = true
                        else showAddExamDialog = true
                    },
                    containerColor = IndigoPrimary,
                    contentColor = Color.White
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Schedule Entry")
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Timetable",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (userRole == "TEACHER") "Your assigned teaching schedule" else "View & manage class schedule",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(IndigoPrimary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = IndigoPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // Segmented Tabs
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selectedTab == 0) IndigoPrimary else Color.Transparent)
                                .clickable { selectedTab = 0 }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Class Timetable",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 0) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (selectedTab == 1) IndigoPrimary else Color.Transparent)
                                .clickable { selectedTab = 1 }
                                .padding(vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Exam Timetable",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (selectedTab == 1) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Class Selector / Info Card
            if (userRole == "ADMIN") {
                item {
                    Text(
                        text = "Filter by Class",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        classList.forEach { cls ->
                            item {
                                val isSelected = selectedClassFilter.equals(cls, ignoreCase = true)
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
                }
            } else if (userRole == "TEACHER") {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = "Showing all timetable slots assigned to you by Admin",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            if (selectedTab == 0) {
                // Horizontal Day Picker Row
                item {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        daysList.forEachIndexed { index, dayName ->
                            item {
                                val isSelected = selectedDayIndex == index
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(if (isSelected) IndigoPrimary else MaterialTheme.colorScheme.surface)
                                        .clickable { selectedDayIndex = index }
                                        .padding(horizontal = 20.dp, vertical = 12.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = dayName,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }

                // Display Timetable Periods
                if (dayFilteredTimetables.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = if (userRole == "TEACHER") "No timetable slots assigned to you for $selectedDayName." else "No timetable slots added for $selectedClassFilter on $selectedDayName.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                } else {
                    items(dayFilteredTimetables, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(6.dp))
                                                .background(MaterialTheme.colorScheme.primaryContainer)
                                                .padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Text(
                                                text = item.className,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = item.subject,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "🕒 ${item.startTime} - ${item.endTime}  |  Room: ${item.roomNo}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "👨‍🏫 Teacher: ${item.teacherName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                if (userRole == "ADMIN") {
                                    IconButton(onClick = { viewModel.deleteTimetable(item) }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Period",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Exam Timetable Tab
                if (filteredExams.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No exam schedules found.",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                } else {
                    items(filteredExams, key = { it.id }) { exam ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${exam.subject} (${exam.className})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "📅 Exam Date: ${exam.examDate}  |  🕒 ${exam.startTime} - ${exam.endTime}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "📍 Hall: ${exam.roomNo}",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }

                                if (userRole == "ADMIN") {
                                    IconButton(onClick = { viewModel.deleteExamSchedule(exam) }) {
                                        Icon(
                                            imageVector = Icons.Default.Delete,
                                            contentDescription = "Delete Exam",
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddTimetableDialog && userRole == "ADMIN") {
        AddTimetableDialog(
            teachers = teachers.map { it.name },
            subjects = subjects.map { it.subjectName },
            onDismiss = { showAddTimetableDialog = false },
            onConfirm = { className, day, subject, start, end, teacher, room ->
                viewModel.addTimetable(className, day, subject, start, end, teacher, room)
                showAddTimetableDialog = false
            }
        )
    }

    if (showAddExamDialog && userRole == "ADMIN") {
        AddExamDialog(
            classes = classes.map { if (it.section.isNotBlank()) "${it.className} (${it.section})" else it.className },
            subjects = subjects.map { it.subjectName },
            onDismiss = { showAddExamDialog = false },
            onConfirm = { name, className, subject, date, start, end, room ->
                viewModel.addExamSchedule(name, className, subject, date, start, end, room)
                showAddExamDialog = false
            }
        )
    }
}

@Composable
fun AddTimetableDialog(
    teachers: List<String>,
    subjects: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, String, String) -> Unit
) {
    var className by remember { mutableStateOf("Grade 10") }
    var dayOfWeek by remember { mutableStateOf("Monday") }
    var subject by remember { mutableStateOf(subjects.firstOrNull() ?: "Mathematics") }
    var startTime by remember { mutableStateOf("08:00 AM") }
    var endTime by remember { mutableStateOf("08:50 AM") }
    var teacherName by remember { mutableStateOf(teachers.firstOrNull() ?: "Teacher") }
    var roomNo by remember { mutableStateOf("Room 101") }

    val daysList = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    val classList = listOf("Grade 7", "Grade 8", "Grade 9", "Grade 10", "Grade 11", "Grade 12")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Timetable Period") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                DropdownSelectorField(
                    label = "Target Class *",
                    selectedValue = className,
                    options = classList,
                    onSelected = { className = it }
                )
                DropdownSelectorField(
                    label = "Day of Week *",
                    selectedValue = dayOfWeek,
                    options = daysList,
                    onSelected = { dayOfWeek = it }
                )
                DropdownSelectorField(
                    label = "Subject Name *",
                    selectedValue = subject,
                    options = subjects,
                    onSelected = { subject = it }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        TimePickerField(
                            label = "Start Time",
                            selectedTime = startTime,
                            onTimeSelected = { startTime = it }
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        TimePickerField(
                            label = "End Time",
                            selectedTime = endTime,
                            onTimeSelected = { endTime = it }
                        )
                    }
                }
                DropdownSelectorField(
                    label = "Assigned Teacher Name *",
                    selectedValue = teacherName,
                    options = teachers,
                    onSelected = { teacherName = it }
                )
                OutlinedTextField(
                    value = roomNo,
                    onValueChange = { roomNo = it },
                    label = { Text("Room No") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (className.isNotBlank() && subject.isNotBlank()) {
                        onConfirm(className, dayOfWeek, subject, startTime, endTime, teacherName, roomNo)
                    }
                }
            ) {
                Text("Add")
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
fun AddExamDialog(
    classes: List<String>,
    subjects: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String, String, String, String) -> Unit
) {
    var examName by remember { mutableStateOf("Mid-Term Examination") }
    var className by remember { mutableStateOf(classes.firstOrNull() ?: "Grade 10") }
    var subject by remember { mutableStateOf(subjects.firstOrNull() ?: "Mathematics") }
    var examDate by remember { mutableStateOf("Dec 08, 2026") }
    var startTime by remember { mutableStateOf("09:00 AM") }
    var endTime by remember { mutableStateOf("12:00 PM") }
    var roomNo by remember { mutableStateOf("Exam Hall A") }

    val datePresets = listOf("Dec 05, 2026", "Dec 08, 2026", "Dec 10, 2026", "Dec 12, 2026", "Dec 15, 2026")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Schedule Exam Period") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = examName,
                    onValueChange = { examName = it },
                    label = { Text("Exam Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                DropdownSelectorField(
                    label = "Class / Grade *",
                    selectedValue = className,
                    options = classes,
                    onSelected = { className = it }
                )
                DropdownSelectorField(
                    label = "Subject *",
                    selectedValue = subject,
                    options = subjects,
                    onSelected = { subject = it }
                )
                DropdownSelectorField(
                    label = "Exam Date *",
                    selectedValue = examDate,
                    options = datePresets,
                    onSelected = { examDate = it }
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(modifier = Modifier.weight(1f)) {
                        TimePickerField(
                            label = "Start Time",
                            selectedTime = startTime,
                            onTimeSelected = { startTime = it }
                        )
                    }
                    Box(modifier = Modifier.weight(1f)) {
                        TimePickerField(
                            label = "End Time",
                            selectedTime = endTime,
                            onTimeSelected = { endTime = it }
                        )
                    }
                }
                OutlinedTextField(
                    value = roomNo,
                    onValueChange = { roomNo = it },
                    label = { Text("Room / Hall No") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (examName.isNotBlank() && subject.isNotBlank()) {
                        onConfirm(examName, className, subject, examDate, startTime, endTime, roomNo)
                    }
                }
            ) {
                Text("Save Exam Schedule")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
