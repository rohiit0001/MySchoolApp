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
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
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
fun AdminDashboardScreen(
    user: UserEntity,
    viewModel: DashboardViewModel,
    onNavigateToStudents: () -> Unit,
    onNavigateToAddStudent: () -> Unit,
    onNavigateToTeachers: () -> Unit,
    onNavigateToClasses: () -> Unit,
    onNavigateToSubjects: () -> Unit,
    onNavigateToAttendance: () -> Unit,
    onNavigateToAssignments: () -> Unit,
    onNavigateToAnnouncements: () -> Unit,
    onNavigateToFees: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    onNavigateToCommunication: () -> Unit
) {
    val studentCount by viewModel.studentCount.collectAsState()
    val teachers by viewModel.teachers.collectAsState()
    val classes by viewModel.classes.collectAsState()
    val subjects by viewModel.subjects.collectAsState()
    val fees by viewModel.fees.collectAsState()
    val messages by viewModel.messages.collectAsState()

    val totalDues = fees.sumOf { (it.totalFee - it.paidAmount).coerceAtLeast(0.0) }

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
                        text = "Admin Management Portal",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Hello, ${user.fullName.replace("(Admin)", "").trim()} 👋",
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
                        imageVector = Icons.Default.AdminPanelSettings,
                        contentDescription = null,
                        tint = IndigoPrimary,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // School Statistics Overview Cards
        item {
            Text(
                text = "School Statistics Overview",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToStudents() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Total Students", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("$studentCount", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = IconBlue)
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToTeachers() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Total Faculty", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${teachers.size}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = IconPurple)
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToClasses() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Active Classes", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${classes.size}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = IconIndigo)
                    }
                }

                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onNavigateToFees() },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Pending Dues", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("₹${totalDues.toInt()}", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = IconRed)
                    }
                }
            }
        }

        // 3x3 Grid Admin Service Tile Cards
        item {
            Text(
                text = "Administrative Services",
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
                        title = "Students",
                        icon = Icons.Default.People,
                        iconTint = IconBlue,
                        onClick = onNavigateToStudents
                    )
                    ServiceTile3x3(
                        modifier = Modifier.weight(1f),
                        title = "Teachers",
                        icon = Icons.Default.Badge,
                        iconTint = IconPurple,
                        onClick = onNavigateToTeachers
                    )
                    ServiceTile3x3(
                        modifier = Modifier.weight(1f),
                        title = "Classes",
                        icon = Icons.Default.Class,
                        iconTint = IconIndigo,
                        onClick = onNavigateToClasses
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    ServiceTile3x3(
                        modifier = Modifier.weight(1f),
                        title = "Subjects",
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        iconTint = IconBlue,
                        onClick = onNavigateToSubjects
                    )
                    ServiceTile3x3(
                        modifier = Modifier.weight(1f),
                        title = "Attendance",
                        icon = Icons.Default.EventAvailable,
                        iconTint = IconGreen,
                        onClick = onNavigateToAttendance
                    )
                    ServiceTile3x3(
                        modifier = Modifier.weight(1f),
                        title = "Fees",
                        icon = Icons.Default.CreditCard,
                        iconTint = IconBlue,
                        onClick = onNavigateToFees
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
                        title = "Notices",
                        icon = Icons.Default.Campaign,
                        iconTint = IconPurple,
                        onClick = onNavigateToAnnouncements
                    )
                    ServiceTile3x3(
                        modifier = Modifier.weight(1f),
                        title = "Messages",
                        icon = Icons.AutoMirrored.Filled.Chat,
                        iconTint = IconGreen,
                        onClick = onNavigateToCommunication
                    )
                }
            }
        }

        // Quick Administrative Actions
        item {
            Text(
                text = "Quick Administrative Actions",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionButton(
                    label = "Add Student",
                    icon = Icons.Default.PersonAdd,
                    onClick = onNavigateToAddStudent
                )
                QuickActionButton(
                    label = "Add Teacher",
                    icon = Icons.Default.Badge,
                    onClick = onNavigateToTeachers
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickActionButton(
                    label = "Add Class & Section",
                    icon = Icons.Default.Class,
                    onClick = onNavigateToClasses
                )
                QuickActionButton(
                    label = "Set Timetable",
                    icon = Icons.Default.CalendarMonth,
                    onClick = onNavigateToSchedule
                )
            }
        }
    }
}
