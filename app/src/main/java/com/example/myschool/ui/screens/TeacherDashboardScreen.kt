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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.CoPresent
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myschool.data.local.entity.UserEntity
import com.example.myschool.ui.theme.IconBlue
import com.example.myschool.ui.theme.IconGreen
import com.example.myschool.ui.theme.IconIndigo
import com.example.myschool.ui.theme.IconOrange
import com.example.myschool.ui.theme.IconPurple
import com.example.myschool.ui.theme.IconRed
import com.example.myschool.ui.theme.IndigoPrimary
import com.example.myschool.ui.viewmodel.DashboardViewModel

@Composable
fun TeacherDashboardScreen(
    user: UserEntity,
    viewModel: DashboardViewModel,
    onNavigateToStudents: () -> Unit,
    onNavigateToAttendance: () -> Unit,
    onNavigateToAssignments: () -> Unit,
    onNavigateToAnnouncements: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    onNavigateToCommunication: () -> Unit
) {
    val studentCount by viewModel.studentCount.collectAsState()
    val assignments by viewModel.assignments.collectAsState()
    val timetables by viewModel.timetables.collectAsState()
    val messages by viewModel.messages.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Class Teacher Portal",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Hello, ${user.fullName.replace("(Teacher)", "").trim()} 👋",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = IndigoPrimary
                    )
                }

                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(IndigoPrimary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CoPresent,
                        contentDescription = null,
                        tint = IndigoPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // Classroom Activity Banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEBE6F7))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(IndigoPrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.HowToReg,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Grade 10 Class Teacher Portal",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF2D2B6B)
                            )
                            Text(
                                text = "Mark daily attendance, assign homework & chat with parents",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFF2D2B6B).copy(alpha = 0.8f)
                            )
                        }
                    }
                }
            }
        }

        // 3x3 Service Grid Icons matching mockup design
        item {
            Text(
                text = "Classroom Services",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ServiceTile3x3(
                        modifier = Modifier.weight(1f),
                        title = "Mark Attendance",
                        icon = Icons.Default.EventAvailable,
                        iconTint = IconGreen,
                        onClick = onNavigateToAttendance
                    )
                    ServiceTile3x3(
                        modifier = Modifier.weight(1f),
                        title = "My Students",
                        icon = Icons.Default.People,
                        iconTint = IconBlue,
                        onClick = onNavigateToStudents
                    )
                    ServiceTile3x3(
                        modifier = Modifier.weight(1f),
                        title = "Homework",
                        icon = Icons.AutoMirrored.Filled.Assignment,
                        iconTint = IconPurple,
                        onClick = onNavigateToAssignments
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ServiceTile3x3(
                        modifier = Modifier.weight(1f),
                        title = "Timetable",
                        icon = Icons.Default.CalendarMonth,
                        iconTint = IconIndigo,
                        onClick = onNavigateToSchedule
                    )
                    ServiceTile3x3(
                        modifier = Modifier.weight(1f),
                        title = "Class Notices",
                        icon = Icons.Default.Campaign,
                        iconTint = IconRed,
                        onClick = onNavigateToAnnouncements
                    )
                    ServiceTile3x3(
                        modifier = Modifier.weight(1f),
                        title = "Parent Query",
                        icon = Icons.AutoMirrored.Filled.Chat,
                        iconTint = IconGreen,
                        onClick = onNavigateToCommunication
                    )
                }
            }
        }

        // Today's Teaching Schedule
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Today's Teaching Periods",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "View Schedule",
                    style = MaterialTheme.typography.labelLarge,
                    color = IndigoPrimary,
                    modifier = Modifier.clickable { onNavigateToSchedule() }
                )
            }
        }

        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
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
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(IconIndigo.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.AutoMirrored.Filled.MenuBook, contentDescription = null, tint = IconIndigo, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Mathematics — Grade 10 (Sec A)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("08:30 – 09:30 AM", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(IconGreen.copy(alpha = 0.15f))
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("Scheduled", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, color = IconGreen)
                        }
                    }
                }
            }
        }
    }
}
