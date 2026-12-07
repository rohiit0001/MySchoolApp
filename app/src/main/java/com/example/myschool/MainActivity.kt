package com.example.myschool

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.myschool.data.local.SchoolDatabase
import com.example.myschool.data.repository.SchoolRepository
import com.example.myschool.ui.navigation.Screen
import com.example.myschool.ui.navigation.SidebarContent
import com.example.myschool.ui.screens.AddEditStudentScreen
import com.example.myschool.ui.screens.AdminDashboardScreen
import com.example.myschool.ui.screens.AnnouncementsScreen
import com.example.myschool.ui.screens.AssignmentsScreen
import com.example.myschool.ui.screens.AttendanceScreen
import com.example.myschool.ui.screens.ClassesScreen
import com.example.myschool.ui.screens.CommunicationScreen
import com.example.myschool.ui.screens.FeesScreen
import com.example.myschool.ui.screens.LoginScreen
import com.example.myschool.ui.screens.PerformanceScreen
import com.example.myschool.ui.screens.ProfileScreen
import com.example.myschool.ui.screens.ScheduleScreen
import com.example.myschool.ui.screens.SettingsScreen
import com.example.myschool.ui.screens.StudentDashboardScreen
import com.example.myschool.ui.screens.StudentsScreen
import com.example.myschool.ui.screens.StudyMaterialsScreen
import com.example.myschool.ui.screens.SubjectsScreen
import com.example.myschool.ui.screens.TeacherDashboardScreen
import com.example.myschool.ui.screens.TeachersScreen
import com.example.myschool.ui.theme.IndigoPrimary
import com.example.myschool.ui.theme.MySchoolTheme
import com.example.myschool.ui.viewmodel.AnnouncementsViewModel
import com.example.myschool.ui.viewmodel.AnnouncementsViewModelFactory
import com.example.myschool.ui.viewmodel.AssignmentsViewModel
import com.example.myschool.ui.viewmodel.AssignmentsViewModelFactory
import com.example.myschool.ui.viewmodel.AttendanceViewModel
import com.example.myschool.ui.viewmodel.AttendanceViewModelFactory
import com.example.myschool.ui.viewmodel.AuthViewModel
import com.example.myschool.ui.viewmodel.AuthViewModelFactory
import com.example.myschool.ui.viewmodel.ClassesViewModel
import com.example.myschool.ui.viewmodel.ClassesViewModelFactory
import com.example.myschool.ui.viewmodel.CommunicationViewModel
import com.example.myschool.ui.viewmodel.CommunicationViewModelFactory
import com.example.myschool.ui.viewmodel.DashboardViewModel
import com.example.myschool.ui.viewmodel.DashboardViewModelFactory
import com.example.myschool.ui.viewmodel.FeesViewModel
import com.example.myschool.ui.viewmodel.FeesViewModelFactory
import com.example.myschool.ui.viewmodel.PerformanceViewModel
import com.example.myschool.ui.viewmodel.PerformanceViewModelFactory
import com.example.myschool.ui.viewmodel.ScheduleViewModel
import com.example.myschool.ui.viewmodel.ScheduleViewModelFactory
import com.example.myschool.ui.viewmodel.StudentsViewModel
import com.example.myschool.ui.viewmodel.StudentsViewModelFactory
import com.example.myschool.ui.viewmodel.StudyMaterialsViewModel
import com.example.myschool.ui.viewmodel.StudyMaterialsViewModelFactory
import com.example.myschool.ui.viewmodel.SubjectsViewModel
import com.example.myschool.ui.viewmodel.SubjectsViewModelFactory
import com.example.myschool.ui.viewmodel.TeachersViewModel
import com.example.myschool.ui.viewmodel.TeachersViewModelFactory
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val database = SchoolDatabase.getDatabase(applicationContext)
        val repository = SchoolRepository(database.schoolDao(), applicationContext)

        setContent {
            var isDarkMode by remember { mutableStateOf(false) }

            MySchoolTheme(darkTheme = isDarkMode) {
                MySchoolApp(
                    repository = repository,
                    isDarkMode = isDarkMode,
                    onDarkModeChange = { isDarkMode = it }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MySchoolApp(
    repository: SchoolRepository,
    isDarkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit
) {
    val authViewModel: AuthViewModel = viewModel(factory = AuthViewModelFactory(repository))
    val currentUser by authViewModel.currentUser.collectAsState()

    var pushNotifications by remember { mutableStateOf(true) }
    var examReminders by remember { mutableStateOf(true) }
    var attendanceAlerts by remember { mutableStateOf(true) }

    if (currentUser == null) {
        LoginScreen(viewModel = authViewModel)
        return
    }

    val user = currentUser!!
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()

    val dashboardViewModel: DashboardViewModel = viewModel(factory = DashboardViewModelFactory(repository))
    val studentsViewModel: StudentsViewModel = viewModel(factory = StudentsViewModelFactory(repository))
    val teachersViewModel: TeachersViewModel = viewModel(factory = TeachersViewModelFactory(repository))
    val classesViewModel: ClassesViewModel = viewModel(factory = ClassesViewModelFactory(repository))
    val subjectsViewModel: SubjectsViewModel = viewModel(factory = SubjectsViewModelFactory(repository))
    val attendanceViewModel: AttendanceViewModel = viewModel(factory = AttendanceViewModelFactory(repository))
    val assignmentsViewModel: AssignmentsViewModel = viewModel(factory = AssignmentsViewModelFactory(repository))
    val studyMaterialsViewModel: StudyMaterialsViewModel = viewModel(factory = StudyMaterialsViewModelFactory(repository))
    val announcementsViewModel: AnnouncementsViewModel = viewModel(factory = AnnouncementsViewModelFactory(repository))
    val feesViewModel: FeesViewModel = viewModel(factory = FeesViewModelFactory(repository))
    val scheduleViewModel: ScheduleViewModel = viewModel(factory = ScheduleViewModelFactory(repository))
    val performanceViewModel: PerformanceViewModel = viewModel(factory = PerformanceViewModelFactory(repository))
    val communicationViewModel: CommunicationViewModel = viewModel(factory = CommunicationViewModelFactory(repository))

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            SidebarContent(
                user = user,
                currentRoute = currentRoute,
                onNavigate = { route ->
                    coroutineScope.launch { drawerState.close() }
                    if (currentRoute != route) {
                        navController.navigate(route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                onLogout = {
                    coroutineScope.launch { drawerState.close() }
                    authViewModel.logout()
                }
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = {
                        Text(
                            text = "Delhi Convent Academy",
                            fontWeight = FontWeight.Bold,
                            style = MaterialTheme.typography.titleMedium
                        )
                    },
                    navigationIcon = {
                        IconButton(
                            onClick = {
                                coroutineScope.launch {
                                    if (drawerState.isClosed) drawerState.open()
                                    else drawerState.close()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Open Side Menu",
                                tint = IndigoPrimary
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { navController.navigate(Screen.Announcements.route) }) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notices",
                                tint = IndigoPrimary
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            }
        ) { innerPadding: PaddingValues ->
            NavHost(
                navController = navController,
                startDestination = Screen.Dashboard.route,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                composable(Screen.Dashboard.route) {
                    when (user.role) {
                        "ADMIN" -> AdminDashboardScreen(
                            user = user,
                            viewModel = dashboardViewModel,
                            onNavigateToStudents = { navController.navigate(Screen.Students.route) },
                            onNavigateToAddStudent = { navController.navigate(Screen.AddStudent.route) },
                            onNavigateToTeachers = { navController.navigate(Screen.Teachers.route) },
                            onNavigateToClasses = { navController.navigate(Screen.Classes.route) },
                            onNavigateToSubjects = { navController.navigate(Screen.Subjects.route) },
                            onNavigateToAttendance = { navController.navigate(Screen.Attendance.route) },
                            onNavigateToAssignments = { navController.navigate(Screen.Assignments.route) },
                            onNavigateToAnnouncements = { navController.navigate(Screen.Announcements.route) },
                            onNavigateToFees = { navController.navigate(Screen.Fees.route) },
                            onNavigateToSchedule = { navController.navigate(Screen.Schedule.route) },
                            onNavigateToCommunication = { navController.navigate(Screen.Communication.route) }
                        )
                        "TEACHER" -> TeacherDashboardScreen(
                            user = user,
                            viewModel = dashboardViewModel,
                            onNavigateToStudents = { navController.navigate(Screen.Students.route) },
                            onNavigateToAttendance = { navController.navigate(Screen.Attendance.route) },
                            onNavigateToAssignments = { navController.navigate(Screen.Assignments.route) },
                            onNavigateToAnnouncements = { navController.navigate(Screen.Announcements.route) },
                            onNavigateToSchedule = { navController.navigate(Screen.Schedule.route) },
                            onNavigateToCommunication = { navController.navigate(Screen.Communication.route) }
                        )
                        else -> StudentDashboardScreen(
                            user = user,
                            viewModel = dashboardViewModel,
                            onNavigateToAttendance = { navController.navigate(Screen.Attendance.route) },
                            onNavigateToAssignments = { navController.navigate(Screen.Assignments.route) },
                            onNavigateToAnnouncements = { navController.navigate(Screen.Announcements.route) },
                            onNavigateToFees = { navController.navigate(Screen.Fees.route) },
                            onNavigateToSchedule = { navController.navigate(Screen.Schedule.route) },
                            onNavigateToPerformance = { navController.navigate(Screen.Performance.route) },
                            onNavigateToCommunication = { navController.navigate(Screen.Communication.route) }
                        )
                    }
                }

                composable(Screen.Students.route) {
                    StudentsScreen(
                        viewModel = studentsViewModel,
                        classesViewModel = classesViewModel,
                        userRole = user.role,
                        onNavigateToAddStudent = { navController.navigate(Screen.AddStudent.route) },
                        onNavigateToEditStudent = { studentId: Long ->
                            navController.navigate(Screen.EditStudent.createRoute(studentId))
                        }
                    )
                }

                composable(Screen.Teachers.route) {
                    TeachersScreen(
                        viewModel = teachersViewModel,
                        userRole = user.role
                    )
                }

                composable(Screen.Classes.route) {
                    ClassesScreen(
                        viewModel = classesViewModel,
                        userRole = user.role
                    )
                }

                composable(Screen.Subjects.route) {
                    SubjectsScreen(
                        viewModel = subjectsViewModel,
                        userRole = user.role
                    )
                }

                composable(Screen.Materials.route) {
                    StudyMaterialsScreen(
                        viewModel = studyMaterialsViewModel,
                        userRole = user.role
                    )
                }

                composable(Screen.Profile.route) {
                    ProfileScreen(
                        user = user,
                        authViewModel = authViewModel
                    )
                }

                composable(Screen.Settings.route) {
                    val supportEmail by repository.supportEmail.collectAsState()
                    SettingsScreen(
                        userEmail = supportEmail,
                        userRole = user.role,
                        onUpdateSupportEmail = { repository.updateSupportEmail(it) },
                        isDarkMode = isDarkMode,
                        onDarkModeChange = onDarkModeChange,
                        pushNotifications = pushNotifications,
                        onPushNotificationsChange = { pushNotifications = it },
                        examReminders = examReminders,
                        onExamRemindersChange = { examReminders = it },
                        attendanceAlerts = attendanceAlerts,
                        onAttendanceAlertsChange = { attendanceAlerts = it }
                    )
                }

                composable(Screen.AddStudent.route) {
                    AddEditStudentScreen(
                        studentId = 0L,
                        viewModel = studentsViewModel,
                        classesViewModel = classesViewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = Screen.EditStudent.route,
                    arguments = listOf(navArgument("studentId") { type = NavType.LongType })
                ) { backStackEntry: NavBackStackEntry ->
                    val studentId = backStackEntry.arguments?.getLong("studentId") ?: 0L
                    AddEditStudentScreen(
                        studentId = studentId,
                        viewModel = studentsViewModel,
                        classesViewModel = classesViewModel,
                        onNavigateBack = { navController.popBackStack() }
                    )
                }

                composable(Screen.Attendance.route) {
                    AttendanceScreen(
                        viewModel = attendanceViewModel,
                        userRole = user.role
                    )
                }

                composable(Screen.Assignments.route) {
                    val userClass = if (user.assignedClass.isNullOrBlank()) "Grade 10" else user.assignedClass
                    val teacherName = if (user.fullName.isNotBlank()) user.fullName else user.username
                    AssignmentsScreen(
                        viewModel = assignmentsViewModel,
                        userRole = user.role,
                        teacherName = teacherName,
                        teacherClass = userClass,
                        studentClass = userClass
                    )
                }

                composable(Screen.Announcements.route) {
                    AnnouncementsScreen(
                        viewModel = announcementsViewModel,
                        userRole = user.role
                    )
                }

                composable(Screen.Fees.route) {
                    FeesScreen(
                        viewModel = feesViewModel,
                        userRole = user.role,
                        studentName = user.fullName
                    )
                }

                composable(Screen.Schedule.route) {
                    ScheduleScreen(
                        viewModel = scheduleViewModel,
                        userRole = user.role,
                        userName = user.fullName.ifBlank { user.username },
                        studentClass = user.assignedClass ?: "Grade 10"
                    )
                }

                composable(Screen.Performance.route) {
                    PerformanceScreen(
                        viewModel = performanceViewModel,
                        userRole = user.role,
                        studentName = user.fullName
                    )
                }

                composable(Screen.Communication.route) {
                    CommunicationScreen(
                        viewModel = communicationViewModel,
                        studentsViewModel = studentsViewModel,
                        teachersViewModel = teachersViewModel,
                        userRole = user.role,
                        userName = user.fullName
                    )
                }
            }
        }
    }
}
