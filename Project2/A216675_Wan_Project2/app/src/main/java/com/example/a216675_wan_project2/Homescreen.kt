package com.example.a216675_wan_project2.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.EaseOut
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.a216675_wan_project2.data.FoodEntry
import com.example.a216675_wan_project2.data.VitalTrackViewModel
import com.example.a216675_wan_project2.navigation.Routes

@Composable
fun HomeScreen(
    navController: NavController,
    vm: VitalTrackViewModel
) {
    var showAddFoodDialog by remember { mutableStateOf(false) }

    val targetCalories = vm.userProfile.dailyCalorieGoal
    val foodLog by vm.foodLog.collectAsState()
    val totalCalories = foodLog.sumOf { it.calories }
    val caloriePercent = (totalCalories.toFloat() / targetCalories).coerceIn(0f, 1f)

    Box(modifier = Modifier.fillMaxSize()) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(16.dp))

            // ── App Header ──
            Row(
                modifier              = Modifier.fillMaxWidth(),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(44.dp).clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary)
                            .border(3.dp, MaterialTheme.colorScheme.primaryContainer, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null,
                            tint     = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(22.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("VitalTrack",
                            style         = MaterialTheme.typography.titleLarge,
                            color         = MaterialTheme.colorScheme.primary,
                            letterSpacing = 0.5.sp)
                        Text("Your Health Companion",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Box(
                    modifier = Modifier
                        .size(36.dp).clip(CircleShape)
                        .background(MaterialTheme.colorScheme.surface)
                        .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Notifications, contentDescription = null,
                        tint     = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            Spacer(Modifier.height(12.dp))

            // ── Top Bar ──
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Button(
                    onClick        = {},
                    colors         = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary),
                    shape          = RoundedCornerShape(50),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Default.Star, contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint     = MaterialTheme.colorScheme.onPrimary)
                    Spacer(Modifier.width(6.dp))
                    Text("Upgrade Plan", fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onPrimary)
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .background(MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Today",
                            style      = MaterialTheme.typography.bodyMedium,
                            color      = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium)
                        Spacer(Modifier.width(4.dp))
                        Icon(Icons.Default.KeyboardArrowDown, contentDescription = null,
                            tint     = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp))
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Text("Your Trackers",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground)
            Spacer(Modifier.height(16.dp))

            // ── Daily Summary Card ──
            Card(
                shape     = RoundedCornerShape(20.dp),
                colors    = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer),
                elevation = CardDefaults.cardElevation(6.dp),
                modifier  = Modifier.fillMaxWidth()
                    .clickable { navController.navigate(Routes.TODAY_LOG) }
            ) {
                Row(
                    modifier          = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress    = { caloriePercent },
                            modifier    = Modifier.size(64.dp),
                            color       = MaterialTheme.colorScheme.primary,
                            trackColor  = MaterialTheme.colorScheme.surface,
                            strokeWidth = 7.dp
                        )
                        Text("${(caloriePercent * 100).toInt()}%",
                            fontSize   = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color      = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Today's Log",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(Modifier.height(4.dp))
                        Text("$totalCalories / $targetCalories Cal consumed",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer)
                        Spacer(Modifier.height(4.dp))
                        Text("${(targetCalories - totalCalories).coerceAtLeast(0)} Cal remaining",
                            style      = MaterialTheme.typography.labelSmall,
                            color      = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold)
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary)
                }
            }

            Spacer(Modifier.height(24.dp))

            // ── Community Card ──
            Card(
                shape     = RoundedCornerShape(20.dp),
                colors    = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primary),
                elevation = CardDefaults.cardElevation(6.dp),
                modifier  = Modifier.fillMaxWidth()
                    .clickable { navController.navigate(Routes.COMMUNITY) }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier.size(52.dp).clip(CircleShape)
                            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.People, contentDescription = null,
                            tint     = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(28.dp))
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Food Community",
                            style      = MaterialTheme.typography.titleMedium,
                            color      = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold)
                        Text("See what others are eating • Firebase",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.8f))
                    }
                    Icon(Icons.Default.ChevronRight, contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimary)
                }
            }

            Spacer(Modifier.height(22.dp))

            // ── Track Food Card ──
            TrackFoodCard(
                totalCalories  = totalCalories,
                targetCalories = targetCalories,
                caloriePercent = caloriePercent,
                foodLog        = foodLog,
                onAddClick     = { showAddFoodDialog = true }
            )

            Spacer(Modifier.height(16.dp))

            // ── Tracker Icons Row ──
            Card(
                shape     = RoundedCornerShape(20.dp),
                colors    = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(4.dp),
                modifier  = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier            = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        TrackerIcon("Weight", "0 kg",
                            Icons.Default.Scale, onClick = {})
                        TrackerIcon("Workout", "${vm.totalCaloriesBurned} cal",
                            Icons.Default.FitnessCenter,
                            onClick = { navController.navigate(Routes.WORKOUT) })
                        TrackerIcon("Steps", "Auto",
                            Icons.Default.DirectionsRun, onClick = {})
                        TrackerIcon("Sleep", "Set Goal",
                            Icons.Default.Bedtime, onClick = {})
                        TrackerIcon("Water", "${vm.waterGlasses} gl",
                            Icons.Default.WaterDrop, onClick = { vm.addWater() })

                    }
                }
            }

            Spacer(Modifier.height(80.dp))
        }

        // ── Bottom Nav ──
        BottomNavBar(
            navController = navController,
            currentRoute  = Routes.MAIN,
            modifier      = Modifier.align(Alignment.BottomCenter)
        )
    }

    if (showAddFoodDialog) {
        AddFoodDialog(
            onDismiss = { showAddFoodDialog = false },
            onAdd     = { entry -> vm.addFood(entry); showAddFoodDialog = false }
        )
    }
}

// ── Track Food Expandable Card ──────────────
@Composable
private fun TrackFoodCard(
    totalCalories: Int,
    targetCalories: Int,
    caloriePercent: Float,
    foodLog: List<com.example.a216675_wan_project2.data.FoodLogEntity>,
    onAddClick: () -> Unit
) {
    Card(
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(4.dp),
        modifier  = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header row
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Restaurant, contentDescription = null,
                        tint     = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp))
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Track Food",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface)
                    Text("$totalCalories / $targetCalories Cal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.5.dp, MaterialTheme.colorScheme.primary,
                            RoundedCornerShape(8.dp))
                        .clickable { onAddClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add",
                        tint     = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp))
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
            Spacer(Modifier.height(12.dp))

            // Nutrient bars — always visible
            Row(Modifier.fillMaxWidth()) {
                NutrientBar("Protein",
                    (caloriePercent * 0.30f).coerceIn(0f, 1f),
                    Modifier.weight(1f))
                NutrientBar("Fats",
                    (caloriePercent * 0.25f).coerceIn(0f, 1f),
                    Modifier.weight(1f))
            }
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth()) {
                NutrientBar("Carbs",
                    (caloriePercent * 0.35f).coerceIn(0f, 1f),
                    Modifier.weight(1f))
                NutrientBar("Fibre",
                    (caloriePercent * 0.10f).coerceIn(0f, 1f),
                    Modifier.weight(1f))
            }

            // Recent food — always visible
            if (foodLog.isNotEmpty()) {
                Spacer(Modifier.height(10.dp))
                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)
                Spacer(Modifier.height(8.dp))
                Text("Recent Food",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface)
                Spacer(Modifier.height(6.dp))
                foodLog.take(3).forEach { entry ->
                    Row(
                        modifier              = Modifier.fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(entry.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface)
                        Text("${entry.calories} kcal",
                            style      = MaterialTheme.typography.bodyMedium,
                            color      = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun NutrientBar(label: String, progress: Float, modifier: Modifier = Modifier) {
    val anim by animateFloatAsState(
        targetValue   = progress,
        animationSpec = tween(600, easing = EaseOut),
        label         = label
    )
    Column(modifier = modifier.padding(end = 12.dp)) {
        Row(Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("${(progress * 100).toInt()}%",
                style      = MaterialTheme.typography.bodyMedium,
                color      = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(5.dp))
        Box(modifier = Modifier.fillMaxWidth().height(6.dp)
            .clip(RoundedCornerShape(50))
            .background(MaterialTheme.colorScheme.surfaceVariant)) {
            Box(modifier = Modifier.fillMaxWidth(anim).height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.primary))
        }
    }
}

@Composable
fun TrackerIcon(
    title: String, subtitle: String,
    icon: ImageVector, onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier            = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier.size(48.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title,
                tint     = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(5.dp))
        Text(title,
            style      = MaterialTheme.typography.bodyMedium,
            color      = MaterialTheme.colorScheme.onSurface,
            fontWeight = FontWeight.SemiBold)
        Text(subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ── Add Food Dialog ──────────────────────────
@Composable
fun AddFoodDialog(onDismiss: () -> Unit, onAdd: (FoodEntry) -> Unit) {
    var name     by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = MaterialTheme.colorScheme.surface,
        shape            = RoundedCornerShape(20.dp),
        title = {
            Text("Add Food Manually",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface)
        },
        text = {
            Column {
                OutlinedTextField(
                    value         = name,
                    onValueChange = { name = it },
                    label         = { Text("Food name") },
                    shape         = RoundedCornerShape(10.dp),
                    modifier      = Modifier.fillMaxWidth())
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value         = calories,
                    onValueChange = { calories = it.filter { c -> c.isDigit() } },
                    label         = { Text("Calories") },
                    shape         = RoundedCornerShape(10.dp),
                    modifier      = Modifier.fillMaxWidth())
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        val cal = calories.toIntOrNull() ?: 0
                        if (name.isNotBlank() && cal > 0) onAdd(FoodEntry(name, cal))
                    },
                    colors   = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary),
                    shape    = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Food",
                        color      = MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {}
    )
}

// ── Bottom Nav Bar ───────────────────────────
@Composable
fun BottomNavBar(
    navController: NavController,
    currentRoute: String,
    modifier: Modifier = Modifier
) {
    Card(
        shape     = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        colors    = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(8.dp),
        modifier  = modifier.fillMaxWidth()
    ) {
        Row(
            modifier              = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            NavItem("Home", Icons.Default.Home, currentRoute == Routes.MAIN)
            { navController.navigate(Routes.MAIN) }
            NavItem("Food Log", Icons.Default.MenuBook, currentRoute == Routes.FOOD_LOG)
            { navController.navigate(Routes.FOOD_LOG) }
            // Centre button → Barcode Scan
            Box(
                modifier = Modifier.size(52.dp).clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = { navController.navigate(Routes.BARCODE_SCAN) }) {
                    Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan",
                        tint     = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(26.dp))
                }
            }
            NavItem("BMI", Icons.Default.Monitor, currentRoute == Routes.BMI)
            { navController.navigate(Routes.BMI) }
            NavItem("Profile", Icons.Default.Person, currentRoute == Routes.PROFILE)
            { navController.navigate(Routes.PROFILE) }
        }
    }
}

@Composable
private fun NavItem(
    label: String, icon: ImageVector,
    selected: Boolean, onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier            = Modifier.clickable { onClick() }.padding(vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = label,
            tint     = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 12.sp,
            color      = if (selected) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
    }
}