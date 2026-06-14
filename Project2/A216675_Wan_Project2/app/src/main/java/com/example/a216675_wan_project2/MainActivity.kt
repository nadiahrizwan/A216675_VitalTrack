package com.example.a216675_wan_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.a216675_wan_project2.data.VitalTrackViewModel
import com.example.a216675_wan_project2.navigation.Routes
import com.example.a216675_wan_project2.screens.*
import com.example.a216675_wan_project2.ui.theme.A216675_Wan_Project2Theme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        //enableEdgeToEdge()
        setContent {
            A216675_Wan_Project2Theme {
                VitalTrackApp()
            }
        }
    }
}

@Composable
fun VitalTrackApp() {
    val navController = rememberNavController()
    val vm: VitalTrackViewModel = viewModel()

    NavHost(
        navController    = navController,
        startDestination = Routes.MAIN
    ) {
        composable(Routes.MAIN) {
            HomeScreen(navController = navController, vm = vm)
        }
        composable(Routes.WORKOUT) {
            WorkoutScreen(navController = navController, vm = vm)
        }
        composable(Routes.PROFILE) {
            ProfileScreen(navController = navController, vm = vm)
        }
        composable(Routes.TODAY_LOG) {
            TodayLogScreen(navController = navController, vm = vm)
        }
        composable(Routes.BMI) {
            BmiScreen(navController = navController, vm = vm)
        }
        composable(Routes.BARCODE_SCAN) {       // NEW
            BarcodeScanScreen(navController = navController, vm = vm)
        }
        composable(Routes.FOOD_LOG) {           // NEW
            FoodLogScreen(navController = navController, vm = vm)
        }
        composable(Routes.COMMUNITY) {
            CommunityScreen(navController = navController, vm = vm)
        }
    }
}