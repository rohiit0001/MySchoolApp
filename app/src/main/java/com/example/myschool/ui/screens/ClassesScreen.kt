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
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myschool.data.local.entity.ClassEntity
import com.example.myschool.data.local.entity.TimetableEntity
import com.example.myschool.ui.components.DropdownSelectorField
import com.example.myschool.ui.components.TimePickerField
import com.example.myschool.ui.theme.IconIndigo
import com.example.myschool.ui.theme.IndigoPrimary
import com.example.myschool.ui.viewmodel.ClassesViewModel

@Composable
fun ClassesScreen(
    viewModel: ClassesViewModel,
    userRole: String = "ADMIN"
) {
    val classes by viewModel.classes.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    var showAddDialog by remember { mutableStateOf(false) }
    var classToEdit by remember { mutableStateOf<ClassEntity?>(null) }

    Scaffold(
        floatingActionButton = {
            if (userRole == "ADMIN") {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = IndigoPrimary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(imageVector = Icons.Default.Add, contentDescription = "Add Class")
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
                text = "Manage Classes & Sections",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (classes.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No active classes added.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    classes.forEach { classItem ->
                        item(key = classItem.id) {
                            ClassItemCard(
                                classItem = classItem,
                                userRole = userRole,
                                onEdit = { classToEdit = classItem },
                                onDelete = { viewModel.deleteClass(classItem) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddClassDialog(
            teachers = teachers.map { it.name },
            onDismiss = { showAddDialog = false },
            onConfirm = { className, section, roomNo, teacherName ->
                viewModel.addClass(className, section, roomNo, teacherName)
                showAddDialog = false
            }
        )
    }

    classToEdit?.let { editItem ->
        EditClassDialog(
            classItem = editItem,
            viewModel = viewModel,
            teachers = teachers.map { it.name },
            subjects = subjects.map { it.subjectName },
            onDismiss = { classToEdit = null },
            onSave = { newName, newSec, newRoom, newTeacher, updatedTimetable ->
                viewModel.updateClassWithTimetable(
                    classEntity = editItem,
                    newClassName = newName,
                    newSection = newSec,
                    newRoomNo = newRoom,
                    newTeacherName = newTeacher,
                    updatedTimetable = updatedTimetable
                )
                classToEdit = null
            }
        )
    }
}

@Composable
fun ClassItemCard(
    classItem: ClassEntity,
    userRole: String,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(IconIndigo.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Class,
                    contentDescription = null,
                    tint = IconIndigo,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${classItem.className} (Section ${classItem.section})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Room: ${classItem.roomNo}  |  Teacher: ${classItem.classTeacherName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (userRole == "ADMIN") {
                IconButton(onClick = onEdit) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = "Edit Class & Timetable",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Class",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }
}

@Composable
fun AddClassDialog(
    teachers: List<String>,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String, String) -> Unit
) {
    var className by remember { mutableStateOf("Grade 10") }
    var section by remember { mutableStateOf("A") }
    var roomNo by remember { mutableStateOf("Room 101") }
    var teacherName by remember { mutableStateOf(teachers.firstOrNull() ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Class & Section") },
        text = {
            Column {
                OutlinedTextField(
                    value = className,
                    onValueChange = { className = it },
                    label = { Text("Class / Grade Name *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = section,
                    onValueChange = { section = it },
                    label = { Text("Section *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = roomNo,
                    onValueChange = { roomNo = it },
                    label = { Text("Room / Hall No") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                DropdownSelectorField(
                    label = "Assigned Class Teacher",
                    selectedValue = teacherName,
                    options = teachers,
                    onSelected = { teacherName = it }
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (className.isNotBlank() && section.isNotBlank()) {
                        onConfirm(className, section, roomNo, teacherName)
                    }
                },
                enabled = className.isNotBlank() && section.isNotBlank()
            ) {
                Text("Save Class")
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
fun EditClassDialog(
    classItem: ClassEntity,
    viewModel: ClassesViewModel,
    teachers: List<String>,
    subjects: List<String>,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, List<TimetableEntity>) -> Unit
) {
    var className by remember { mutableStateOf(classItem.className) }
    var section by remember { mutableStateOf(classItem.section) }
    var roomNo by remember { mutableStateOf(classItem.roomNo) }
    var teacherName by remember { mutableStateOf(classItem.classTeacherName) }

    var timetables by remember { mutableStateOf<List<TimetableEntity>>(emptyList()) }

    LaunchedEffect(classItem.className) {
        timetables = viewModel.getTimetableForClass(classItem.className)
    }

    var showSlotDialog by remember { mutableStateOf(false) }
    var slotDay by remember { mutableStateOf("Monday") }
    var slotSubject by remember { mutableStateOf(subjects.firstOrNull() ?: "") }
    var slotStartTime by remember { mutableStateOf("08:00 AM") }
    var slotEndTime by remember { mutableStateOf("08:50 AM") }
    var slotTeacher by remember { mutableStateOf(teacherName.ifBlank { teachers.firstOrNull() ?: "" }) }

    val daysList = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")
    val timePresets = listOf("08:00 AM", "08:50 AM", "09:00 AM", "09:50 AM", "10:00 AM", "10:50 AM", "11:00 AM", "11:50 AM", "12:00 PM", "12:50 PM", "01:00 PM", "02:00 PM", "03:00 PM")

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Class & Timetable") },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(420.dp)
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        OutlinedTextField(
                            value = className,
                            onValueChange = { className = it },
                            label = { Text("Class Name *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = section,
                            onValueChange = { section = it },
                            label = { Text("Section *") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = roomNo,
                            onValueChange = { roomNo = it },
                            label = { Text("Room No") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        DropdownSelectorField(
                            label = "Allot Class Teacher",
                            selectedValue = teacherName,
                            options = teachers,
                            onSelected = { teacherName = it }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Timetable Slots (${timetables.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            TextButton(onClick = { showSlotDialog = true }) {
                                Text("+ Add Period")
                            }
                        }
                    }

                    items(timetables.size) { index ->
                        val slot = timetables[index]
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${slot.dayOfWeek}: ${slot.subject}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${slot.startTime} - ${slot.endTime} | Teacher: ${slot.teacherName}",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                                IconButton(onClick = {
                                    timetables = timetables.filterIndexed { i, _ -> i != index }
                                }) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Remove Slot",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (className.isNotBlank() && section.isNotBlank()) {
                        onSave(className, section, roomNo, teacherName, timetables)
                    }
                }
            ) {
                Text("Save & Notify")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )

    if (showSlotDialog) {
        AlertDialog(
            onDismissRequest = { showSlotDialog = false },
            title = { Text("Add Timetable Slot") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DropdownSelectorField(
                        label = "Day of Week *",
                        selectedValue = slotDay,
                        options = daysList,
                        onSelected = { slotDay = it }
                    )
                    DropdownSelectorField(
                        label = "Subject Name *",
                        selectedValue = slotSubject,
                        options = subjects,
                        onSelected = { slotSubject = it }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(modifier = Modifier.weight(1f)) {
                            TimePickerField(
                                label = "Start Time",
                                selectedTime = slotStartTime,
                                onTimeSelected = { slotStartTime = it }
                            )
                        }
                        Box(modifier = Modifier.weight(1f)) {
                            TimePickerField(
                                label = "End Time",
                                selectedTime = slotEndTime,
                                onTimeSelected = { slotEndTime = it }
                            )
                        }
                    }
                    DropdownSelectorField(
                        label = "Assigned Teacher Name",
                        selectedValue = slotTeacher,
                        options = teachers,
                        onSelected = { slotTeacher = it }
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (slotDay.isNotBlank() && slotSubject.isNotBlank()) {
                            val newSlot = TimetableEntity(
                                className = className,
                                dayOfWeek = slotDay,
                                subject = slotSubject,
                                startTime = slotStartTime,
                                endTime = slotEndTime,
                                teacherName = slotTeacher,
                                roomNo = roomNo
                            )
                            timetables = timetables + newSlot
                            showSlotDialog = false
                        }
                    }
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSlotDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
