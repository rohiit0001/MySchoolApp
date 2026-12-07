package com.example.myschool.ui.navigation

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Grade
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.myschool.data.local.entity.UserEntity

data class DrawerMenuItem(
    val title: String,
    val route: String,
    val icon: ImageVector
)

@Composable
fun SidebarContent(
    user: UserEntity,
    currentRoute: String?,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val profileBitmap = remember(user.profilePictureUri) {
        user.profilePictureUri?.let { uriStr ->
            try {
                val uri = Uri.parse(uriStr)
                val inputStream = context.contentResolver.openInputStream(uri)
                BitmapFactory.decodeStream(inputStream)
            } catch (e: Exception) {
                null
            }
        }
    }

    val navItems = when (user.role) {
        "TEACHER" -> listOf(
            DrawerMenuItem("Dashboard", Screen.Dashboard.route, Icons.Default.Home),
            DrawerMenuItem("My Students", Screen.Students.route, Icons.Default.People),
            DrawerMenuItem("Attendance", Screen.Attendance.route, Icons.Default.EventAvailable),
            DrawerMenuItem("Assignments", Screen.Assignments.route, Icons.AutoMirrored.Filled.Assignment),
            DrawerMenuItem("Timetable & Exams", Screen.Schedule.route, Icons.Default.CalendarMonth),
            DrawerMenuItem("Notices", Screen.Announcements.route, Icons.Default.Notifications),
            DrawerMenuItem("Messages", Screen.Communication.route, Icons.AutoMirrored.Filled.Chat)
        )
        "STUDENT" -> listOf(
            DrawerMenuItem("Dashboard", Screen.Dashboard.route, Icons.Default.Home),
            DrawerMenuItem("Attendance", Screen.Attendance.route, Icons.Default.EventAvailable),
            DrawerMenuItem("Assignments", Screen.Assignments.route, Icons.AutoMirrored.Filled.Assignment),
            DrawerMenuItem("Exams & Results", Screen.Performance.route, Icons.Default.Grade),
            DrawerMenuItem("Fees", Screen.Fees.route, Icons.Default.CreditCard),
            DrawerMenuItem("Timetable", Screen.Schedule.route, Icons.Default.CalendarMonth),
            DrawerMenuItem("Notices", Screen.Announcements.route, Icons.Default.Notifications),
            DrawerMenuItem("Messages", Screen.Communication.route, Icons.AutoMirrored.Filled.Chat)
        )
        else -> listOf(
            DrawerMenuItem("Dashboard", Screen.Dashboard.route, Icons.Default.Home),
            DrawerMenuItem("Students", Screen.Students.route, Icons.Default.People),
            DrawerMenuItem("Teachers", Screen.Teachers.route, Icons.Default.Badge),
            DrawerMenuItem("Classes", Screen.Classes.route, Icons.Default.Class),
            DrawerMenuItem("Subjects", Screen.Subjects.route, Icons.AutoMirrored.Filled.MenuBook),
            DrawerMenuItem("Attendance", Screen.Attendance.route, Icons.Default.EventAvailable),
            DrawerMenuItem("Fees", Screen.Fees.route, Icons.Default.CreditCard),
            DrawerMenuItem("Timetable", Screen.Schedule.route, Icons.Default.CalendarMonth),
            DrawerMenuItem("Notices", Screen.Announcements.route, Icons.Default.Notifications),
            DrawerMenuItem("Messages", Screen.Communication.route, Icons.AutoMirrored.Filled.Chat)
        )
    }

    ModalDrawerSheet(
        drawerContainerColor = Color.White,
        modifier = Modifier.width(310.dp).fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
            // Purple Wavy Gradient Header matching mockup image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF6C42EC),
                                Color(0xFF532DBE)
                            )
                        ),
                        shape = RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp)
                    )
                    .padding(20.dp)
            ) {
                Column {
                    // School Branding Row
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.School,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "MySchool",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = "School Management System",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // User Profile Box matching mockup image
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate(Screen.Profile.route) },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Avatar Badge
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .border(2.dp, Color.White, CircleShape)
                                    .background(Color.White.copy(alpha = 0.3f)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (profileBitmap != null) {
                                    Image(
                                        bitmap = profileBitmap.asImageBitmap(),
                                        contentDescription = "Profile Picture",
                                        modifier = Modifier.fillMaxSize(),
                                        contentScale = ContentScale.Crop
                                    )
                                } else {
                                    Text(
                                        text = user.fullName.take(1).uppercase(),
                                        style = MaterialTheme.typography.titleLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = user.fullName.replace(Regex("\\(.*\\)"), "").trim(),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = when (user.role) {
                                        "STUDENT" -> "Student • Class 12 (A)"
                                        "TEACHER" -> "Teacher • Grade 10"
                                        else -> "Admin • Principal"
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                            }
                        }

                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Navigation Items Scrollable List
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                navItems.forEach { item ->
                    val isSelected = currentRoute == item.route
                    DrawerRowItem(
                        item = item,
                        isSelected = isSelected,
                        onClick = { onNavigate(item.route) }
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color(0xFFEEEEEE))
                Spacer(modifier = Modifier.height(8.dp))

                DrawerRowItem(
                    item = DrawerMenuItem("Profile", Screen.Profile.route, Icons.Default.Person),
                    isSelected = currentRoute == Screen.Profile.route,
                    onClick = { onNavigate(Screen.Profile.route) }
                )

                DrawerRowItem(
                    item = DrawerMenuItem("Settings", Screen.Settings.route, Icons.Default.Settings),
                    isSelected = currentRoute == Screen.Settings.route,
                    onClick = { onNavigate(Screen.Settings.route) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Red Logout Button matching mockup image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color(0xFFFDE8E8))
                        .clickable { onLogout() }
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint = Color(0xFFE53935),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Text(
                            text = "Logout",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFE53935)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
fun DrawerRowItem(
    item: DrawerMenuItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isSelected) Color(0xFFE0D9FA) else Color.Transparent)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = item.icon,
                contentDescription = null,
                tint = if (isSelected) Color(0xFF4A2CB3) else Color(0xFF4A4A4A),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (isSelected) Color(0xFF1E1A4D) else Color(0xFF2C2C2C)
            )
        }
    }
}
