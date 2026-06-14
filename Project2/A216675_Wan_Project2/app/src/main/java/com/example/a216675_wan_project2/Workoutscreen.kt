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
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.a216675_wan_project2.data.VitalTrackViewModel
import com.example.a216675_wan_project2.data.WorkoutEntry

// ── Preset workout list ──────────────────────
data class PresetWorkout(
    val name: String,
    val icon: ImageVector,
    val defaultMinutes: Int,
    val calPerMinute: Int
)

val presetList = listOf(
    PresetWorkout("Running",    Icons.Default.DirectionsRun,   30, 10),
    PresetWorkout("Cycling",    Icons.Default.DirectionsBike,  45,  8),
    PresetWorkout("Gym",        Icons.Default.FitnessCenter,   40,  6),
    PresetWorkout("Swimming",   Icons.Default.Pool,            30,  9),
    PresetWorkout("Walking",    Icons.Default.DirectionsWalk,  60,  4),
    PresetWorkout("Yoga",       Icons.Default.SelfImprovement, 45,  3),
    PresetWorkout("HIIT",       Icons.Default.Whatshot,        20, 13),
    PresetWorkout("Jump Rope",  Icons.Default.Loop,            15, 12),
)

@Composable
fun WorkoutScreen(navController: NavController, vm: VitalTrackViewModel) {
    var selectedTab   by remember { mutableStateOf(0) }
    var showManual    by remember { mutableStateOf(false) }
    var pickedPreset  by remember { mutableStateOf<PresetWorkout?>(null) }

    val totalBurned = vm.totalCaloriesBurned

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // ── Green Header ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(top = 48.dp, bottom = 28.dp)
        ) {
            Column(
                modifier            = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier          = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back",
                        tint     = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(24.dp).clickable { navController.popBackStack() })
                    Spacer(Modifier.weight(1f))
                    Text("Today",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.weight(1f))
                    Spacer(Modifier.size(24.dp))
                }
                Spacer(Modifier.height(12.dp))
                Text("$totalBurned of 247 Cal",
                    style      = MaterialTheme.typography.titleLarge.copy(fontSize = 28.sp),
                    color      = MaterialTheme.colorScheme.onPrimary,
                    fontWeight = FontWeight.ExtraBold)
            }
        }

        // ── Tabs ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Workouts", "Analysis").forEachIndexed { i, label ->
                val sel = selectedTab == i
                Box(
                    modifier = Modifier
                        .weight(1f).clip(RoundedCornerShape(50))
                        .background(if (sel) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant)
                        .clickable { selectedTab = i }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, fontWeight = FontWeight.SemiBold,
                        color = if (sel) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            if (selectedTab == 0) {
                // ── Promo Card ──
                Card(
                    shape  = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Create your Personal Routine",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer)
                            Text("Unlock complete workout library",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer)
                        }
                        Icon(Icons.Default.FitnessCenter, contentDescription = null,
                            tint     = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(40.dp))
                    }
                }

                Spacer(Modifier.height(20.dp))

                // ── Quick Add Presets ──
                Text("Quick Add", style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground)
                Spacer(Modifier.height(12.dp))

                // 2 rows of 4
                presetList.chunked(4).forEach { row ->
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        row.forEach { preset ->
                            PresetItem(preset = preset) { pickedPreset = preset }
                        }
                        repeat(4 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                    Spacer(Modifier.height(12.dp))
                }

                Spacer(Modifier.height(8.dp))

                // ── Logged Workouts ──
                if (vm.workoutEntries.isNotEmpty()) {
                    Text("Today's Workouts", style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground)
                    Spacer(Modifier.height(8.dp))
                    vm.workoutEntries.forEach { entry ->
                        WorkoutCard(entry)
                        Spacer(Modifier.height(8.dp))
                    }
                    Spacer(Modifier.height(8.dp))
                } else {
                    // Empty state
                    Column(
                        modifier            = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            listOf(Icons.Default.DirectionsRun,
                                Icons.Default.DirectionsBike,
                                Icons.Default.FitnessCenter).forEach {
                                Icon(it, contentDescription = null,
                                    tint     = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(36.dp))
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("No Activity tracked for today",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(16.dp))
                    }
                }

                // ── Manual Track Button ──
                Button(
                    onClick  = { showManual = true },
                    colors   = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape    = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(8.dp))
                    Text("TRACK YOUR ACTIVITY", fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary)
                }

            } else {
                // ── Analysis Tab ──
                AnalysisTab(vm = vm)
            }
        }
    }

    // Preset confirm dialog
    pickedPreset?.let { preset ->
        PresetDialog(
            preset    = preset,
            onDismiss = { pickedPreset = null },
            onConfirm = { entry -> vm.addWorkout(entry); pickedPreset = null }
        )
    }

    // Manual entry dialog
    if (showManual) {
        ManualWorkoutDialog(
            onDismiss = { showManual = false },
            onAdd     = { entry -> vm.addWorkout(entry); showManual = false }
        )
    }
}

// ── Preset grid item ─────────────────────────
@Composable
private fun PresetItem(preset: PresetWorkout, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier            = Modifier.clickable { onClick() }.padding(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(58.dp).clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) {
            Icon(preset.icon, contentDescription = preset.name,
                tint     = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(4.dp))
        Text(preset.name, style = MaterialTheme.typography.labelSmall,
            color    = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1)
    }
}

// ── Preset confirm dialog ────────────────────
@Composable
private fun PresetDialog(
    preset: PresetWorkout,
    onDismiss: () -> Unit,
    onConfirm: (WorkoutEntry) -> Unit
) {
    var durationStr by remember { mutableStateOf(preset.defaultMinutes.toString()) }
    val duration    = durationStr.toIntOrNull() ?: preset.defaultMinutes
    val estimated   = duration * preset.calPerMinute

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = MaterialTheme.colorScheme.surface,
        shape            = RoundedCornerShape(20.dp),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(40.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center) {
                    Icon(preset.icon, contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Text(preset.name, style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface)
            }
        },
        text = {
            Column {
                OutlinedTextField(
                    value         = durationStr,
                    onValueChange = { durationStr = it.filter { c -> c.isDigit() } },
                    label         = { Text("Duration (minutes)") },
                    shape         = RoundedCornerShape(10.dp),
                    modifier      = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                // Estimated cal chip
                Card(shape  = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)) {
                    Row(modifier = Modifier.fillMaxWidth().padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically) {
                        Text("Est. calories burned",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Text("~$estimated Cal",
                            style      = MaterialTheme.typography.titleMedium,
                            color      = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick  = { if (duration > 0) onConfirm(WorkoutEntry(preset.name, duration, estimated)) },
                    colors   = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape    = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Log Workout", color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {}
    )
}

// ── Manual workout dialog ────────────────────
@Composable
private fun ManualWorkoutDialog(onDismiss: () -> Unit, onAdd: (WorkoutEntry) -> Unit) {
    var name     by remember { mutableStateOf("") }
    var duration by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = MaterialTheme.colorScheme.surface,
        shape            = RoundedCornerShape(20.dp),
        title = { Text("Log Workout", style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface) },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it },
                    label = { Text("Workout name") }, shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = duration, onValueChange = { duration = it.filter { c -> c.isDigit() } },
                    label = { Text("Duration (minutes)") }, shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(value = calories, onValueChange = { calories = it.filter { c -> c.isDigit() } },
                    label = { Text("Calories burned") }, shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth())
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick  = {
                        val dur = duration.toIntOrNull() ?: 0
                        val cal = calories.toIntOrNull() ?: 0
                        if (name.isNotBlank() && dur > 0 && cal > 0) onAdd(WorkoutEntry(name, dur, cal))
                    },
                    colors   = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape    = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Workout", color = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {}
    )
}

// ── Workout entry card ───────────────────────
@Composable
private fun WorkoutCard(entry: WorkoutEntry) {
    Card(
        shape     = RoundedCornerShape(12.dp),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier  = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(44.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center) {
                Icon(Icons.Default.FitnessCenter, contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(entry.name, style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface)
                Text("${entry.duration} min", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Text("${entry.caloriesBurned} Cal",
                style      = MaterialTheme.typography.titleMedium,
                color      = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold)
        }
    }
}

// ── Analysis Tab ─────────────────────────────
@Composable
private fun AnalysisTab(vm: VitalTrackViewModel) {
    Card(
        shape     = RoundedCornerShape(16.dp),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(4.dp),
        modifier  = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Today's Summary", style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface)
            Spacer(Modifier.height(16.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                StatItem("Cal Burned",  "${vm.totalCaloriesBurned} Cal",     Icons.Default.Whatshot)
                StatItem("Duration",    "${vm.workoutEntries.sumOf { it.duration }} min", Icons.Default.Timer)
                StatItem("Sessions",    "${vm.workoutEntries.size}",          Icons.Default.FitnessCenter)
            }
        }
    }
}

@Composable
private fun StatItem(label: String, value: String, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(modifier = Modifier.size(48.dp).clip(CircleShape)
            .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center) {
            Icon(icon, contentDescription = null,
                tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(6.dp))
        Text(value, style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}