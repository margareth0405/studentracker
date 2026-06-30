package com.example.myfirstapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.myfirstapp.ui.components.DrawerItem
import com.example.myfirstapp.ui.viewmodel.AuthViewModel
import com.example.myfirstapp.ui.viewmodel.PassViewModel
import kotlinx.coroutines.launch

/**
 * SOLID - Single Responsibility Principle (SRP):
 * Manages top-level navigation for the Student portal.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentMainScreen(
    studentId: String,
    rootNavController: NavHostController,
    authViewModel: AuthViewModel = hiltViewModel(),
    passViewModel: PassViewModel = hiltViewModel()
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val studentNavController = rememberNavController()
    val currentUser by authViewModel.currentUser.collectAsState()
    
    val navBackStackEntry by studentNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination?.route
    val studentGreen = Color(0xFF1B5E20)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            StudentDrawerContent(
                name = currentUser?.name ?: "Student",
                id = currentUser?.studentId ?: studentId,
                photoUrl = currentUser?.photoUrl,
                onEditProfile = { scope.launch { drawerState.close() }; rootNavController.navigate("edit_profile") },
                onProfile = { scope.launch { drawerState.close() }; rootNavController.navigate("profile") },
                onLogout = {
                    authViewModel.logout()
                    rootNavController.navigate("login") { 
                        popUpTo(0) { inclusive = true } 
                    }
                },
                backgroundColor = studentGreen
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(getStudentTitle(currentDestination), color = Color.White, fontWeight = FontWeight.Bold) },
                    navigationIcon = { IconButton(onClick = { scope.launch { drawerState.open() } }) { Icon(Icons.Default.Menu, null, tint = Color.White) } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = studentGreen)
                )
            },
            bottomBar = {
                StudentBottomBar(studentNavController, currentDestination, studentGreen)
            }
        ) { padding ->
            NavHost(navController = studentNavController, startDestination = "home", modifier = Modifier.padding(padding)) {
                composable("home") { StudentHomeTab(studentId, passViewModel, authViewModel) }
                composable("passes") { StudentPassesTab(studentId, passViewModel) }
                composable("history") { StudentHistoryTab(studentId, passViewModel) }
            }
        }
    }
}

@Composable
private fun StudentDrawerContent(name: String, id: String, photoUrl: String?, onEditProfile: () -> Unit, onProfile: () -> Unit, onLogout: () -> Unit, backgroundColor: Color) {
    ModalDrawerSheet(modifier = Modifier.width(300.dp)) {
        Column(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxWidth().background(backgroundColor).padding(24.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(modifier = Modifier.size(60.dp), shape = CircleShape, color = Color.White.copy(alpha = 0.2f)) {
                        if (!photoUrl.isNullOrBlank()) {
                            AsyncImage(
                                model = photoUrl,
                                contentDescription = "Profile Picture",
                                modifier = Modifier.clip(CircleShape).fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(Icons.Default.Person, null, modifier = Modifier.padding(12.dp), tint = Color.White)
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        Text(id, color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            DrawerItem(Icons.Default.Edit, "Edit Profile", onClick = onEditProfile)
            DrawerItem(Icons.Default.Person, "Personal Information", onClick = onProfile)
            Spacer(modifier = Modifier.weight(1f))
            DrawerItem(Icons.Default.ExitToApp, "Logout", textColor = Color.Red, onClick = onLogout)
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StudentBottomBar(navController: NavHostController, currentDestination: String?, accentColor: Color) {
    NavigationBar(containerColor = Color.White) {
        val items = listOf(
            Triple("home", Icons.Default.Home, "Home"),
            Triple("passes", Icons.Default.Assignment, "Passes"),
            Triple("history", Icons.Default.History, "History")
        )
        items.forEach { (route, icon, label) ->
            NavigationBarItem(
                icon = { Icon(icon, null) },
                label = { Text(label) },
                selected = currentDestination == route || (route == "home" && currentDestination == null),
                onClick = { navController.navigate(route) { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true } },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = accentColor, selectedTextColor = accentColor)
            )
        }
    }
}

private fun getStudentTitle(route: String?): String = when (route) {
    "passes" -> "My Passes"
    "history" -> "Pass History"
    else -> "Dashboard"
}
