package com.example.a216675_wan_lab3
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a216675_wan_lab3.ui.theme.A216675_Wan_Lab3Theme

/* DATA CLASS */
data class FoodEntry(val name: String, val calories: Int)

/* ── MAIN ACTIVITY ── */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A216675_Wan_Lab3Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    A216675_Wan_Lab3Theme { MainScreen() }  //apply theme
}

/* ── MAIN SCREEN ── */
@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    var showAddFoodDialog by remember { mutableStateOf(false) }
    var foodEntries       by remember { mutableStateOf(listOf<FoodEntry>()) }

    val targetCalories = 1500
    val totalCalories  = foodEntries.sumOf { it.calories }
    val caloriePercent = (totalCalories.toFloat() / targetCalories).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
    ) {
        AppHeader()
        Spacer(Modifier.height(12.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
        Spacer(Modifier.height(12.dp))
        TopBar()
        Spacer(Modifier.height(20.dp))

        Text(
            text  = "Your Trackers",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground // instead of put hex color
        )

        Spacer(Modifier.height(16.dp))

        // ── TASK 2: Daily Summary Card (NEW) ──
        DailySummaryCard(totalCalories, targetCalories, caloriePercent)

        Spacer(Modifier.height(16.dp))

        // ── TASK 3: Animated expandable TrackFoodCard ──
        TrackFoodCard(
            totalCalories  = totalCalories,
            targetCalories = targetCalories,
            proteinPercent = (caloriePercent * 0.30f).coerceIn(0f, 1f),
            fatsPercent    = (caloriePercent * 0.25f).coerceIn(0f, 1f),
            carbsPercent   = (caloriePercent * 0.35f).coerceIn(0f, 1f),
            fibrePercent   = (caloriePercent * 0.10f).coerceIn(0f, 1f),
            foodEntries    = foodEntries,
            onAddClick     = { showAddFoodDialog = true }
        )

        Spacer(Modifier.height(16.dp))
        TrackerList()
        Spacer(Modifier.weight(1f))
        BottomNav()
    }

    if (showAddFoodDialog) {
        AddFoodDialog(
            onDismiss = { showAddFoodDialog = false },
            onAddFood = { entry ->
                foodEntries = foodEntries + entry
                showAddFoodDialog = false
            }
        )
    }
}

/* ── TASK 2: DAILY SUMMARY CARD (NEW CARD) ── */
@Composable
fun DailySummaryCard(totalCalories: Int, targetCalories: Int, progress: Float) {
    Card(
        shape  = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(6.dp),
        modifier  = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Animated circular progress indicator
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress        = { progress },
                    modifier        = Modifier.size(64.dp),
                    color           = MaterialTheme.colorScheme.primary,
                    trackColor      = MaterialTheme.colorScheme.surface,
                    strokeWidth     = 7.dp
                )
                Text(
                    text       = "${(progress * 100).toInt()}%",
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color      = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(Modifier.width(16.dp))

            Column {
                Text(
                    text       = "Daily Summary",
                    style      = MaterialTheme.typography.titleMedium,
                    color      = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text  = "$totalCalories / $targetCalories Cal consumed",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text  = "${(targetCalories - totalCalories).coerceAtLeast(0)} Cal remaining",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

/* ── TASK 3: EXPANDABLE TRACK FOOD CARD (ANIMATION) ── */
@Composable
fun TrackFoodCard(
    totalCalories  : Int,
    targetCalories : Int,
    proteinPercent : Float,
    fatsPercent    : Float,
    carbsPercent   : Float,
    fibrePercent   : Float,
    foodEntries    : List<FoodEntry>,
    onAddClick     : () -> Unit
) {
    // State to track expanded/collapsed
    var expanded by remember { mutableStateOf(false) }

    // Animate the chevron rotation (bulat rotate)
    val chevronAngle by animateFloatAsState(
        targetValue  = if (expanded) 180f else 0f,
        animationSpec = tween(durationMillis = 300),
        label        = "chevron"
    )

    Card(
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(4.dp),
        modifier  = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // ── Header Row (always visible, tappable to expand) ──
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Restaurant,
                        contentDescription = null,
                        tint   = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Track Food",
                        style      = MaterialTheme.typography.titleMedium,
                        color      = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "$totalCalories / $targetCalories Cal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Camera Icon
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint     = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(Modifier.width(8.dp))

                // Add Button
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.5.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                        .clickable { onAddClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = "Add Food",
                        tint     = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(Modifier.width(8.dp))

                // ── Animated Chevron ──
                Icon(
                    Icons.Default.KeyboardArrowDown,
                    contentDescription = "Expand",
                    tint     = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .size(22.dp)
                        .rotate(chevronAngle)   // bulat rotates 0→180
                )
            }

            // ── Animated Expandable Content ── button expand
            AnimatedVisibility(
                visible = expanded,
                enter   = expandVertically(animationSpec = tween(300)) + fadeIn(tween(300)),
                exit    = shrinkVertically(animationSpec = tween(300)) + fadeOut(tween(300))
            ) {
                Column {
                    HorizontalDivider(
                        modifier  = Modifier.padding(vertical = 12.dp),
                        color     = MaterialTheme.colorScheme.surfaceVariant,
                        thickness = 1.dp
                    )

                    // Nutrient bars
                    Row(Modifier.fillMaxWidth()) {
                        NutrientItem("Protein", "${(proteinPercent*100).toInt()}%", proteinPercent, Modifier.weight(1f))
                        NutrientItem("Fats",    "${(fatsPercent*100).toInt()}%",    fatsPercent,    Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(Modifier.fillMaxWidth()) {
                        NutrientItem("Carbs",  "${(carbsPercent*100).toInt()}%",  carbsPercent,  Modifier.weight(1f))
                        NutrientItem("Fibre",  "${(fibrePercent*100).toInt()}%",  fibrePercent,  Modifier.weight(1f))
                    }

                    // Food log list
                    if (foodEntries.isNotEmpty()) {
                        Spacer(Modifier.height(10.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "Food Log",
                            style      = MaterialTheme.typography.titleMedium,
                            color      = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(6.dp))
                        foodEntries.forEach { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    entry.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    "${entry.calories} Cal",
                                    style      = MaterialTheme.typography.bodyMedium,
                                    color      = MaterialTheme.colorScheme.primary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
/* ── NUTRIENT ITEM ── */
@Composable
fun NutrientItem(label: String, value: String, progress: Float = 0f, modifier: Modifier = Modifier) {
    // Animate progress bar fill
    val animatedProgress by animateFloatAsState(
        targetValue   = progress,
        animationSpec = tween(durationMillis = 600, easing = EaseOut),
        label         = "nutrient_$label"
    )

    Column(modifier = modifier.padding(end = 12.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedProgress)   // smoothly animates width
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.primary)
            )
        }
    }
}

/* ── APP HEADER ── */
@Composable
fun AppHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary)
                    .border(3.dp, MaterialTheme.colorScheme.primaryContainer, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Favorite, contentDescription = null, tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column {
                Text("VitalTrack", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, letterSpacing = 0.5.sp)
                Text("Your Health Companion", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface)
                .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Notifications, contentDescription = "Notifications", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
        }
    }
}

/* ── TOP BAR ── */
@Composable
fun TopBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Person, contentDescription = "Profile", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(24.dp))
        }
        Button(
            onClick = {},
            colors  = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
            shape   = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onPrimary)
            Spacer(Modifier.width(6.dp))
            Text("Upgrade Plan", fontSize = 15.sp, color = MaterialTheme.colorScheme.onPrimary)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(MaterialTheme.colorScheme.surface)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Today", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Medium)
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(16.dp))
            }
        }
    }
}

/* ── TRACKER LIST ── */
@Composable
fun TrackerList() {
    Card(
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(4.dp),
        modifier  = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                TrackerIconItem("Weight",  "0 kg",      Icons.Default.Scale)
                TrackerIconItem("Workout", "247 cal",   Icons.Default.FitnessCenter)
                TrackerIconItem("Steps",   "Auto",      Icons.Default.DirectionsRun)
                TrackerIconItem("Sleep",   "Set Goal",  Icons.Default.Bedtime)
                TrackerIconItem("Water",   "7 glasses", Icons.Default.WaterDrop)
            }
            Spacer(Modifier.height(12.dp))
            TextButton(onClick = {}) {
                Text("Track More", fontSize = 14.sp, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            }
        }
    }
}

/* ── TRACKER ICON ITEM ── */
@Composable
fun TrackerIconItem(title: String, subtitle: String, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer)
                .border(1.dp, MaterialTheme.colorScheme.surfaceVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
        }
        Spacer(Modifier.height(5.dp))
        Text(title,    style = MaterialTheme.typography.bodyMedium,  color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.SemiBold)
        Text(subtitle, style = MaterialTheme.typography.labelSmall,  color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

/* ── ADD FOOD DIALOG ── */
@Composable
fun AddFoodDialog(onDismiss: () -> Unit, onAddFood: (FoodEntry) -> Unit) {
    var foodName by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor   = MaterialTheme.colorScheme.surface,
        shape            = RoundedCornerShape(20.dp),
        title = {
            Text("Add Your New Food", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
        },
        text = {
            Column {
                OutlinedTextField(
                    value         = foodName,
                    onValueChange = { foodName = it },
                    label         = { Text("Enter food name") },
                    shape         = RoundedCornerShape(10.dp),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value         = calories,
                    onValueChange = { calories = it.filter { c -> c.isDigit() } },
                    label         = { Text("Enter calories") },
                    shape         = RoundedCornerShape(10.dp),
                    colors        = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor   = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        val cal = calories.toIntOrNull() ?: 0
                        if (foodName.isNotBlank() && cal > 0) onAddFood(FoodEntry(foodName, cal))
                    },
                    colors   = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape    = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Food", color = MaterialTheme.colorScheme.onPrimary, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {}
    )
}

/* ── BOTTOM NAV ── */
@Composable
fun BottomNav() {
    Card(
        shape     = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        colors    = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(8.dp),
        modifier  = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem("Home",   Icons.Default.Home,         selected = true)  {}
            BottomNavItem("Plans",  Icons.Default.EmojiEvents,  selected = false) {}
            Box(
                modifier = Modifier.size(52.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = {}) {
                    Icon(Icons.Default.Add, contentDescription = "Add", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(28.dp))
                }
            }
            BottomNavItem("AI Ria", Icons.Default.AutoAwesome,  selected = false) {}
            BottomNavItem("Store",  Icons.Default.ShoppingBag,  selected = false) {}
        }
    }
}

/* ── BOTTOM NAV ITEM ── */
@Composable
fun BottomNavItem(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }.padding(vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(24.dp))
        Spacer(Modifier.height(2.dp))
        Text(label, fontSize = 12.sp, color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
    }
}