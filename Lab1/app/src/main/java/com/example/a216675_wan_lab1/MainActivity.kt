package com.example.a216675_wan_lab1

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.a216675_wan_lab1.ui.theme.A216675_Wan_Lab1Theme

/* COLOR PALETTE */
val GreenPrimary = Color(0xFF0D9488)
val GreenLight   = Color(0xFFE6FAF8)
val GreenMid     = Color(0xFFB2DFDB)
val GreenText    = Color(0xFF004D40)
val Grey         = Color(0xFF6B7280)
val White        = Color(0xFFFFFFFF)

/*  MAIN ACTIVITY (APP ENTRY POINT) */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            A216675_Wan_Lab1Theme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MainScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

/* PREVIEW (ANDROID STUDIO) */
@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    A216675_Wan_Lab1Theme { MainScreen() }
}

/* MAIN SCREEN (OVERALL LAYOUT) */
@Composable
fun MainScreen(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(GreenLight)
            .padding(16.dp)
    ) {

        // Header (logo + title + notification)
        AppHeader()
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = GreenMid, thickness = 1.dp)
        Spacer(modifier = Modifier.height(12.dp))

        // Top bar (profile + upgrade + date)
        TopBar()
        Spacer(modifier = Modifier.height(20.dp))

        // Section title
        Text(
            text = "Your Trackers",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.Bold,
            color = GreenText
        )

        Spacer(modifier = Modifier.height(16.dp))
        // Food tracking card
        TrackFoodCard()
        Spacer(modifier = Modifier.height(16.dp))
        //  Tracker icons section
        TrackerList()
        Spacer(modifier = Modifier.weight(1f))
        // Bottom navigation
        BottomNav()
    }
}

/* APP HEADER (LOGO + TITLE + NOTIFICATION ICON) */
@Composable
fun AppHeader() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        // LEFT SIDE → Logo + App Name
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(GreenPrimary)
                    .border(3.dp, GreenMid, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(GreenPrimary),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Favorite,
                        contentDescription = null,
                        tint = White,
                        modifier = Modifier.size(22.dp)
                    )
                }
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

        // RIGHT SIDE → Notification Bell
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

/* TOP BAR (PROFILE + UPGRADE + DATE SELECTOR) */
@Composable
fun TopBar() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {

        // Profile Icon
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

        // Upgrade Button
        Button(
            onClick = {},
            colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
            shape = RoundedCornerShape(50),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
        ) {
            Icon(
                Icons.Default.Star,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Color.Yellow
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Upgrade Plan", fontSize = 15.sp, color = White)
        }

        // Date Dropdown
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(White)
                .padding(horizontal = 12.dp, vertical = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Today", fontSize = 15.sp, color = GreenText, fontWeight = FontWeight.Medium)
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = GreenText,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/* TRACK FOOD CARD (CALORIE & NUTRITION SECTION) */
@Composable
fun TrackFoodCard() {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(GreenLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Restaurant,
                        contentDescription = null,
                        tint = GreenPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Track Food",
                        fontWeight = FontWeight.Bold,
                        fontSize = 17.sp,
                        color = GreenText
                    )
                    Text("Eat 1,250 Cal", fontSize = 15.sp, color = Grey)
                }

                // Camera Icon
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(GreenLight),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.CameraAlt,
                        contentDescription = null,
                        tint = GreenPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))

                // Add Button
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .border(1.5.dp, GreenPrimary, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Add,
                        contentDescription = null,
                        tint = GreenPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            HorizontalDivider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = GreenLight,
                thickness = 1.dp
            )

            // Nutrients Row 1
            Row(modifier = Modifier.fillMaxWidth()) {
                NutrientItem("Protein", "0%", modifier = Modifier.weight(1f))
                NutrientItem("Fats", "0%", modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))

            // Nutrients Row 2
            Row(modifier = Modifier.fillMaxWidth()) {
                NutrientItem("Carbs", "0%", modifier = Modifier.weight(1f))
                NutrientItem("Fibre", "0%", modifier = Modifier.weight(1f))
            }
        }
    }
}

/* NUTRIENT ITEM (LABEL + VALUE + PROGRESS BAR) */
@Composable
fun NutrientItem(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier = modifier.padding(end = 12.dp)) {

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, fontSize = 15.sp, color = Grey)
            Text(value, fontSize = 15.sp, color = GreenPrimary, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(5.dp))

        // Progress Bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50))
                .background(GreenMid)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0f)
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
                    .background(GreenPrimary)
            )
        }
    }
}

/* TRACKER LIST (ICONS SECTION) */
@Composable
fun TrackerList() {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                TrackerIconItem("Weight",  "0 kg",      Icons.Default.Scale)
                TrackerIconItem("Workout", "247 cal",   Icons.Default.FitnessCenter)
                TrackerIconItem("Steps",   "Auto",      Icons.Default.DirectionsRun)
                TrackerIconItem("Sleep",   "Set Goal",  Icons.Default.Bedtime)
                TrackerIconItem("Water",   "7 glasses", Icons.Default.WaterDrop)
            }
            Spacer(modifier = Modifier.height(12.dp))
            TextButton(onClick = {}) {
                Text(
                    text = "Track More",
                    fontSize = 14.sp,
                    color = GreenPrimary,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = GreenPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/* TRACKER ICON ITEM (ICON + TITLE + SUBTITLE) */
@Composable
fun TrackerIconItem(title: String, subtitle: String, icon: ImageVector) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(GreenLight)
                .border(1.dp, GreenMid, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                icon,
                contentDescription = title,
                tint = GreenPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = title,
            fontSize = 14.sp,
            color = GreenText,
            fontWeight = FontWeight.SemiBold
        )

        Text(
            text = subtitle,
            fontSize = 13.sp,
            color = Grey
        )
    }
}

/* BOTTOM NAVIGATION BAR */
@Composable
fun BottomNav() {
    Card(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        colors = CardDefaults.cardColors(containerColor = White),
        elevation = CardDefaults.cardElevation(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            BottomNavItem(Icons.Default.Home, "Home", selected = true)
            BottomNavItem(Icons.Default.EmojiEvents, "Plans", selected = false)

            // Center Floating Add Button
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(GreenPrimary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.Default.Add,
                    contentDescription = null,
                    tint = White,
                    modifier = Modifier.size(28.dp)
                )
            }

            BottomNavItem(Icons.Default.AutoAwesome, "AI Ria", selected = false)
            BottomNavItem(Icons.Default.ShoppingBag, "Store", selected = false)
        }
    }
}

/* SINGLE NAV ITEM */
@Composable
fun BottomNavItem(icon: ImageVector, label: String, selected: Boolean) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            icon,
            contentDescription = label,
            tint = if (selected) GreenPrimary else Grey,
            modifier = Modifier.size(24.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            label,
            fontSize = 12.sp,
            color = if (selected) GreenPrimary else Grey,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}