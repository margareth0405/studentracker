package com.example.myfirstapp.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.myfirstapp.ui.screens.*

/**
 * SOLID - Single Responsibility Principle (SRP):
 * Navigation logic is extracted from MainActivity into this dedicated component.
 */
@Composable
fun AppNavigator(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = "login") {
        
        composable("login") { LoginScreen(navController) }
        composable("register") { RegisterScreen(navController) }
        composable("forgot_password") { ForgotPasswordScreen(navController) }
        
        composable("home") { TeacherMainScreen(navController) }
        
        composable("student_home/{studentId}") {
            val studentId = it.arguments?.getString("studentId") ?: ""
            StudentMainScreen(studentId = studentId, rootNavController = navController)
        }

        composable("history") { HistoryScreen(navController) }
        composable("scanner") { ScannerScreen(navController) }
        composable("chart") { ChartScreen(navController) }
        
        composable("profile") { EditProfileScreen(navController, readOnly = true) }
        composable("edit_profile") { EditProfileScreen(navController, readOnly = false) }
        
        composable("pass") { PassTrackingScreen(navController) }
    }
}
