package com.example.myschool.ui.screens

import android.widget.Toast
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.myschool.ui.theme.IconBlue
import com.example.myschool.ui.theme.IconIndigo
import com.example.myschool.ui.theme.IconPurple
import com.example.myschool.ui.theme.IndigoPrimary

@Composable
fun SettingsScreen(
    userEmail: String = "support@delhiconvent.edu",
    userRole: String = "STUDENT",
    onUpdateSupportEmail: (String) -> Unit = {},
    isDarkMode: Boolean,
    onDarkModeChange: (Boolean) -> Unit,
    pushNotifications: Boolean,
    onPushNotificationsChange: (Boolean) -> Unit,
    examReminders: Boolean,
    onExamRemindersChange: (Boolean) -> Unit,
    attendanceAlerts: Boolean,
    onAttendanceAlertsChange: (Boolean) -> Unit
) {
    val context = LocalContext.current
    var showEditSupportEmailDialog by remember { mutableStateOf(false) }
    var newSupportEmailInput by remember(userEmail) { mutableStateOf(userEmail) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Application Settings",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
        }

        // Notification Settings Group
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Notifications & Reminders",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                    Spacer(modifier = Modifier.height(10.dp))

                    SettingSwitchRow(
                        icon = Icons.Default.Notifications,
                        iconTint = IconIndigo,
                        title = "Push Notifications",
                        subtitle = "Receive instant school notices and announcements",
                        checked = pushNotifications,
                        onCheckedChange = {
                            onPushNotificationsChange(it)
                            Toast.makeText(context, if (it) "Push Notifications Enabled" else "Push Notifications Disabled", Toast.LENGTH_SHORT).show()
                        }
                    )

                    SettingSwitchRow(
                        icon = Icons.Default.Notifications,
                        iconTint = IconPurple,
                        title = "Exam & Assignment Reminders",
                        subtitle = "Alerts for upcoming due dates & test schedules",
                        checked = examReminders,
                        onCheckedChange = {
                            onExamRemindersChange(it)
                            Toast.makeText(context, if (it) "Exam Reminders Enabled" else "Exam Reminders Disabled", Toast.LENGTH_SHORT).show()
                        }
                    )

                    SettingSwitchRow(
                        icon = Icons.Default.Notifications,
                        iconTint = IconBlue,
                        title = "Daily Attendance Alerts",
                        subtitle = "Notify when daily attendance is marked",
                        checked = attendanceAlerts,
                        onCheckedChange = {
                            onAttendanceAlertsChange(it)
                            Toast.makeText(context, if (it) "Attendance Alerts Enabled" else "Attendance Alerts Disabled", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        // Theme & Appearance Settings Group
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Theme & Appearance",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                    Spacer(modifier = Modifier.height(10.dp))

                    SettingSwitchRow(
                        icon = Icons.Default.DarkMode,
                        iconTint = IconIndigo,
                        title = "Dark Theme Mode",
                        subtitle = "Switch application theme between light and dark mode",
                        checked = isDarkMode,
                        onCheckedChange = {
                            onDarkModeChange(it)
                            Toast.makeText(context, if (it) "Dark Mode Enabled" else "Light Mode Enabled", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        // About & Help Group
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Support & About",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                    Spacer(modifier = Modifier.height(10.dp))

                    SettingActionRow(
                        icon = Icons.AutoMirrored.Filled.HelpOutline,
                        iconTint = IconBlue,
                        title = "School Support Helpline",
                        subtitle = if (userRole == "ADMIN") "Contact $userEmail (Tap to update)" else "Contact $userEmail",
                        onClick = {
                            if (userRole == "ADMIN") {
                                showEditSupportEmailDialog = true
                            } else {
                                Toast.makeText(context, "Support Helpline: $userEmail", Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
        }
    }

    if (showEditSupportEmailDialog) {
        AlertDialog(
            onDismissRequest = { showEditSupportEmailDialog = false },
            title = { Text("Update Support & About Email") },
            text = {
                Column {
                    Text(
                        text = "This email address is displayed across Support & About for all school users. Only administrators can modify it.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = newSupportEmailInput,
                        onValueChange = { newSupportEmailInput = it },
                        label = { Text("Support Email Address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newSupportEmailInput.isNotBlank()) {
                            onUpdateSupportEmail(newSupportEmailInput.trim())
                            showEditSupportEmailDialog = false
                            Toast.makeText(context, "Support email updated successfully!", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Email cannot be blank", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditSupportEmailDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun SettingSwitchRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = IndigoPrimary)
        )
    }
}

@Composable
fun SettingActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.weight(1f),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(iconTint.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
    }
}
