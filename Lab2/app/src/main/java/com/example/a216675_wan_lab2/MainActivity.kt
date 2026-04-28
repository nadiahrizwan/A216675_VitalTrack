package com.example.a216675_wan_lab2
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a216675_wan_lab2.ui.theme.A216675_Wan_Lab2Theme

/* COLOR PALETTE */
val GreenPrimary = Color(0xFF0D9488)
val GreenLight   = Color(0xFFE6FAF8)
val GreenMid     = Color(0xFFB2DFDB)
val GreenText    = Color(0xFF004D40)
val Grey         = Color(0xFF6B7280)
val White        = Color(0xFFFFFFFF)

/* DATA CLASS FOR FOOD ENTRY */
data class FoodEntry(val name: String, val calories: Int)

/* MAIN ACTIVITY */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A216675_Wan_Lab2Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

/* PREVIEW */
@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    A216675_Wan_Lab2Theme { MainScreen() }
}

/* MAIN SCREEN */
@Composable
fun MainScreen(modifier: Modifier = Modifier) {

    var showAddFoodDialog by remember { mutableStateOf(false) }
    var foodEntries by remember { mutableStateOf(listOf<FoodEntry>()) }

    val targetCalories = 1500
    val totalCalories = foodEntries.sumOf { it.calories }
    val caloriePercent = (totalCalories.toFloat() / targetCalories).coerceIn(0f, 1f)

    val proteinPercent = (caloriePercent * 0.30f).coerceIn(0f, 1f)
    val fatsPercent    = (caloriePercent * 0.25f).coerceIn(0f, 1f)
    val carbsPercent   = (caloriePercent * 0.35f).coerceIn(0f, 1f)
    val fibrePercent   = (caloriePercent * 0.10f).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GreenLight)
            .padding(16.dp)
    ) {
        AppHeader()
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = GreenMid, thickness = 1.dp)
        Spacer(modifier = Modifier.height(12.dp))
        TopBar()
        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Your Trackers",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = GreenText
        )

        Spacer(modifier = Modifier.height(16.dp))

        TrackFoodCard(
            totalCalories  = totalCalories,
            targetCalories = targetCalories,
            proteinPercent = proteinPercent,
            fatsPercent    = fatsPercent,
            carbsPercent   = carbsPercent,
            fibrePercent   = fibrePercent,
            foodEntries    = foodEntries,
            onAddClick     = { showAddFoodDialog = true }
        )

        Spacer(modifier = Modifier.height(16.dp))
        TrackerList()
        Spacer(modifier = Modifier.weight(1f))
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

/* ADD FOOD DIALOG */
@Composable
fun AddFoodDialog(onDismiss: () -> Unit, onAddFood: (FoodEntry) -> Unit) {
    var foodName by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = White,
        shape = RoundedCornerShape(20.dp),
        title = {
            Text(
                text = "Add Your New Food",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = GreenText
            )
        },
        text = {
            Column {
                OutlinedTextField(
                    value = foodName,
                    onValueChange = { foodName = it },
                    label = { Text("Enter food name", color = Grey) },
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GreenPrimary,
                        unfocusedBorderColor = GreenMid
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(12.dp))

                OutlinedTextField(
                    value = calories,
                    onValueChange = { calories = it.filter { c -> c.isDigit() } },
                    label = { Text("Enter calories", color = Grey) },
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GreenPrimary,
                        unfocusedBorderColor = GreenMid
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))

                Button(
                    onClick = {
                        val cal = calories.toIntOrNull() ?: 0
                        if (foodName.isNotBlank() && cal > 0) {
                            onAddFood(FoodEntry(foodName, cal)) // call onAddFood
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Add Food", color = White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        },
        confirmButton = {}
    )
}

/* APP HEADER */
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
                    .background(GreenPrimary)
                    .border(3.dp, GreenMid, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Favorite,
                    contentDescription = null,
                    tint = White,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = "VitalTrack",
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = GreenPrimary,
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "Your Health Companion",
                    fontSize = 11.sp,
                    color = Grey,
                    fontWeight = FontWeight.Normal
                )
            }
        }
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(White)
                .border(1.dp, GreenMid, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Notifications,
                contentDescription = "Notifications",
                tint = GreenPrimary,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/* TOP BAR */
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
                .background(GreenMid)
                .border(2.dp, GreenPrimary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.Default.Person,
                contentDescription = "Profile",
                tint = GreenPrimary,
                modifier = Modifier.size(24.dp)
            )
        }
        Button(
            onClick = {},
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.Yellow)
            Spacer(modifier = Modifier.width(6.dp))
            Text("Upgrade Plan", fontSize = 15.sp, color = White)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(White)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Today", fontSize = 15.sp, color = GreenText, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = GreenText, modifier = Modifier.size(16.dp))
            }
        }
    }
}

/* TRACK FOOD CARD */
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
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(44.dp).clip(CircleShape).background(GreenLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Restaurant, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(22.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Track Food", fontWeight = FontWeight.Bold, fontSize = 17.sp, color = GreenText)
                    Text("$totalCalories / $targetCalories Cal", fontSize = 15.sp, color = Grey)
                }
                Box(
                    modifier = Modifier.size(36.dp).clip(RoundedCornerShape(8.dp)).background(GreenLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.CameraAlt, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(20.dp))
                }
                Spacer(modifier = Modifier.width(8.dp))
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.5.dp, GreenPrimary, RoundedCornerShape(8.dp))
                        .clickable { onAddClick() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Food", tint = GreenPrimary, modifier = Modifier.size(20.dp))
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = GreenLight, thickness = 1.dp)

            Row(modifier = Modifier.fillMaxWidth()) {
                NutrientItem("Protein", "${(proteinPercent * 100).toInt()}%", proteinPercent, modifier = Modifier.weight(1f))
                NutrientItem("Fats",    "${(fatsPercent * 100).toInt()}%",    fatsPercent,    modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth()) {
                NutrientItem("Carbs",  "${(carbsPercent * 100).toInt()}%",  carbsPercent,  modifier = Modifier.weight(1f))
                NutrientItem("Fibre",  "${(fibrePercent * 100).toInt()}%",  fibrePercent,  modifier = Modifier.weight(1f))
            }

            // Recently Added
            if (foodEntries.isNotEmpty()) {
                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = GreenLight, thickness = 1.dp)
                Spacer(modifier = Modifier.height(8.dp))
                val last = foodEntries.last()
                Text(
                    text = "Recently Added: ${last.name} (${last.calories} Cal)",
                    fontSize = 15.sp,
                    color = GreenText,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

/* NUTRIENT ITEM */
@Composable
fun NutrientItem(label: String, value: String, progress: Float = 0f, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(end = 12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, fontSize = 15.sp, color = Grey)
            Text(value, fontSize = 15.sp, color = GreenPrimary, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(5.dp))
        Box(
            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)).background(GreenMid)
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(progress).height(6.dp).clip(RoundedCornerShape(50)).background(GreenPrimary)
            )
        }
    }
}

/* TRACKER LIST */
@Composable
fun TrackerList() {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                TrackerIconItem("Weight",  "0 kg",      Icons.Default.Scale)
                TrackerIconItem("Workout", "247 cal",   Icons.Default.FitnessCenter)
                TrackerIconItem("Steps",   "Auto",      Icons.Default.DirectionsRun)
                TrackerIconItem("Sleep",   "Set Goal",  Icons.Default.Bedtime)
                TrackerIconItem("Water",   "7 glasses", Icons.Default.WaterDrop)
            }
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(onClick = {}) {
                Text("Track More", fontSize = 14.sp, color = GreenPrimary, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(16.dp))
            }
        }
    }
}

/* TRACKER ICON ITEM */
@Composable
fun TrackerIconItem(title: String, subtitle: String, icon: ImageVector) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier.size(48.dp).clip(CircleShape).background(GreenLight).border(1.dp, GreenMid, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = title, tint = GreenPrimary, modifier = Modifier.size(22.dp))
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(text = title, fontSize = 14.sp, color = GreenText, fontWeight = FontWeight.SemiBold)
        Text(text = subtitle, fontSize = 13.sp, color = Grey)
    }
}

/* BOTTOM NAV */
@Composable
fun BottomNav() {
    Card(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem("Home",  Icons.Default.Home,        selected = true)  {}
            BottomNavItem("Plans", Icons.Default.EmojiEvents, selected = false) {}
            Box(
                modifier = Modifier.size(52.dp).clip(CircleShape).background(GreenPrimary),
                contentAlignment = Alignment.Center
            ) {
                IconButton(onClick = {}) {
                    Icon(Icons.Default.Add, contentDescription = "Add", tint = White, modifier = Modifier.size(28.dp))
                }
            }
            BottomNavItem("AI Ria", Icons.Default.AutoAwesome,  selected = false) {}
            BottomNavItem("Store",  Icons.Default.ShoppingBag,  selected = false) {}
        }
    }
}

/* BOTTOM NAV ITEM */
@Composable
fun BottomNavItem(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }.padding(vertical = 4.dp)
    ) {
        Icon(icon, contentDescription = label, tint = if (selected) GreenPrimary else Grey, modifier = Modifier.size(24.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(label, fontSize = 12.sp, color = if (selected) GreenPrimary else Grey, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
    }
}