package com.example.myschool.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.Class
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Settings
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String,
    val icon: ImageVector? = null
) {
    object Login : Screen("login", "Login")
    object Dashboard : Screen("dashboard", "Dashboard", Icons.Default.Dashboard)
    object Students : Screen("students", "Students", Icons.Default.People)
    object Teachers : Screen("teachers", "Teachers", Icons.Default.Badge)
    object Classes : Screen("classes", "Classes", Icons.Default.Class)
    object Subjects : Screen("subjects", "Subjects", Icons.AutoMirrored.Filled.MenuBook)
    object Materials : Screen("materials", "Materials", Icons.AutoMirrored.Filled.MenuBook)
    object AddStudent : Screen("add_student", "Add Student")
    object EditStudent : Screen("edit_student/{studentId}", "Edit Student") {
        fun createRoute(studentId: Long) = "edit_student/$studentId"
    }
    object Attendance : Screen("attendance", "Attendance", Icons.Default.HowToReg)
    object Assignments : Screen("assignments", "Assignments", Icons.AutoMirrored.Filled.Assignment)
    object Announcements : Screen("announcements", "Announcements", Icons.Default.Campaign)
    object Fees : Screen("fees", "Fees", Icons.Default.Payments)
    object Schedule : Screen("schedule", "Schedule", Icons.Default.Schedule)
    object Performance : Screen("performance", "Grades", Icons.Default.Insights)
    object Communication : Screen("communication", "Messages", Icons.Default.Chat)
    object Profile : Screen("profile", "Profile", Icons.Default.Person)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}
