package com.example.a216675_wan_project2.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import com.example.a216675_wan_project2.data.VitalTrackViewModel

@Composable
fun ProfileScreen(navController: NavController, vm: VitalTrackViewModel) {

    val profile = vm.userProfile

    val bmi =
        profile.weight / ((profile.height / 100f) * (profile.height / 100f))

    val reminders by vm.reminders.collectAsState()

    var showEditDialog by remember {
        mutableStateOf(false)
    }

    var name by remember {
        mutableStateOf(profile.name)
    }

    var email by remember {
        mutableStateOf(profile.email)
    }

    var weight by remember {
        mutableStateOf(profile.weight.toString())
    }

    var height by remember {
        mutableStateOf(profile.height.toString())
    }

    var age by remember {
        mutableStateOf(profile.age.toString())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {

        // ── Top Bar ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = 48.dp,
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 8.dp
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Icon(
                Icons.Default.ArrowBack,
                contentDescription = "Back",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .size(24.dp)
                    .clickable {
                        navController.popBackStack()
                    }
            )

            Spacer(Modifier.width(12.dp))

            Text(
                "Profile",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        Spacer(Modifier.height(8.dp))

        // ── Avatar + Name ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(
                        3.dp,
                        MaterialTheme.colorScheme.primary,
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(40.dp)
                )
            }

            Spacer(Modifier.width(16.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {

                Text(
                    profile.name,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    profile.email,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .clickable {

                        name = profile.name
                        email = profile.email
                        weight = profile.weight.toString()
                        height = profile.height.toString()
                        age = profile.age.toString()

                        showEditDialog = true
                    },
                contentAlignment = Alignment.Center
            ) {

                Icon(
                    Icons.Default.Edit,
                    contentDescription = "Edit",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── SECTION 1: Body Metrics ──
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {

            Column {

                GoalRow(
                    Icons.Default.Scale,
                    "Weight",
                    "${profile.weight} kg"
                )

                RowDivider()

                GoalRow(
                    Icons.Default.Height,
                    "Height",
                    "${profile.height} cm"
                )

                RowDivider()

                GoalRow(
                    Icons.Default.Cake,
                    "Age",
                    "${profile.age} yrs"
                )

                RowDivider()

                GoalRow(
                    Icons.Default.Monitor,
                    "BMI",
                    String.format("%.1f", bmi)
                )

                RowDivider()

                GoalRow(
                    Icons.Default.Whatshot,
                    "Cal Goal",
                    "${profile.dailyCalorieGoal} cal"
                )

                RowDivider()

                GoalRow(
                    Icons.Default.WaterDrop,
                    "Water Goal",
                    "${profile.waterGoal} gl"
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── SECTION 2: Goals ──
        SectionLabel("Goals")

        Spacer(Modifier.height(10.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {

            Column {

                GoalRow(
                    Icons.Default.Whatshot,
                    "Daily Calorie Goal",
                    "${profile.dailyCalorieGoal} Cal"
                )

                RowDivider()

                GoalRow(
                    Icons.Default.DirectionsRun,
                    "Daily Steps Goal",
                    "${profile.dailyStepsGoal} steps"
                )

                RowDivider()

                GoalRow(
                    Icons.Default.WaterDrop,
                    "Daily Water Goal",
                    "${profile.waterGoal} glasses"
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── SECTION 3: Reminders ──
        SectionLabel("Reminders")

        Spacer(Modifier.height(10.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {

            Column {

                val iconFor: (String) -> ImageVector = { id ->

                    when (id) {
                        "meal" -> Icons.Default.Restaurant
                        "workout" -> Icons.Default.FitnessCenter
                        "water" -> Icons.Default.WaterDrop
                        else -> Icons.Default.Bedtime
                    }
                }

                reminders.forEachIndexed { index, reminder ->

                    ReminderRow(
                        icon = iconFor(reminder.id),
                        label = reminder.label,
                        subtext = reminder.timeText,
                        enabled = reminder.isEnabled,
                        onToggle = {
                            vm.toggleReminder(reminder.id, it)
                        }
                    )

                    if (index < reminders.lastIndex) {
                        RowDivider()
                    }
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // ── SECTION 4: Settings ──
        SectionLabel("Settings")

        Spacer(Modifier.height(10.dp))

        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {

            Column {

                SettingsRow(
                    Icons.Default.BarChart,
                    "Progress Reports"
                )

                RowDivider()

                SettingsRow(
                    Icons.Default.Favorite,
                    "Connect Health App"
                )

                RowDivider()

                SettingsRow(
                    Icons.Default.Flag,
                    "Goals & Budgets",
                    badge = "NEW"
                )

                RowDivider()

                SettingsRow(
                    Icons.Default.Notifications,
                    "Notification Settings"
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        // ── SECTION 5: Logout ──
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            ),
            elevation = CardDefaults.cardElevation(4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {

                Icon(
                    Icons.Default.Logout,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(22.dp)
                )

                Spacer(Modifier.width(12.dp))

                Text(
                    "Log Out",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(40.dp))
    }

    // ── Edit Dialog ──
    if (showEditDialog) {

        AlertDialog(

            onDismissRequest = {
                showEditDialog = false
            },

            title = {
                Text("Edit Profile")
            },

            text = {

                Column {

                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                        },
                        label = {
                            Text("Name")
                        }
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = email,
                        onValueChange = {
                            email = it
                        },
                        label = {
                            Text("Email")
                        }
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = weight,
                        onValueChange = {
                            weight = it
                        },
                        label = {
                            Text("Weight (kg)")
                        }
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = height,
                        onValueChange = {
                            height = it
                        },
                        label = {
                            Text("Height (cm)")
                        }
                    )

                    Spacer(Modifier.height(8.dp))

                    OutlinedTextField(
                        value = age,
                        onValueChange = {
                            age = it
                        },
                        label = {
                            Text("Age")
                        }
                    )
                }
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        vm.updateProfile(

                            profile.copy(

                                name = name,

                                email = email,

                                weight = weight.toFloatOrNull()
                                    ?: profile.weight,

                                height = height.toFloatOrNull()
                                    ?: profile.height,

                                age = age.toIntOrNull()
                                    ?: profile.age
                            )
                        )

                        showEditDialog = false
                    }
                ) {

                    Text("Save")
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        showEditDialog = false
                    }
                ) {

                    Text("Cancel")
                }
            }
        )
    }
}

// ── Helper composables ───────────────────────

@Composable
private fun SectionLabel(title: String) {

    Text(
        title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onBackground,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun RowDivider() {

    HorizontalDivider(
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
fun MetricBadge(
    label: String,
    value: String,
    icon: ImageVector
) {

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.height(4.dp))

        Text(
            value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold
        )

        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun GoalRow(
    icon: ImageVector,
    label: String,
    value: String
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
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )

        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun ReminderRow(
    icon: ImageVector,
    label: String,
    subtext: String,
    enabled: Boolean,
    onToggle: (Boolean) -> Unit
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
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {

            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                subtext,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedTrackColor = MaterialTheme.colorScheme.primary,
                checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                uncheckedTrackColor = MaterialTheme.colorScheme.surfaceVariant
            )
        )
    }
}

@Composable
private fun SettingsRow(
    icon: ImageVector,
    label: String,
    badge: String? = null
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { }
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {

        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(22.dp)
        )

        Spacer(Modifier.width(12.dp))

        Text(
            label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )

        if (badge != null) {

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(4.dp))
                    .background(MaterialTheme.colorScheme.primary)
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {

                Text(
                    badge,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

        } else {

            Icon(
                Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}