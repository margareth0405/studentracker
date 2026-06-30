package com.example.myfirstapp.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.ui.res.painterResource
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
import com.example.myfirstapp.R
import com.example.myfirstapp.ui.components.DrawerItem
import com.example.myfirstapp.ui.viewmodel.AuthViewModel
import com.example.myfirstapp.ui.viewmodel.PassViewModel
import kotlinx.coroutines.launch

/**
 * SOLID - Single Responsibility Principle (SRP):
 * Manages the top-level navigation and layout for the Teacher portal.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TeacherMainScreen(
    rootNavController: NavHostController,
    authViewModel: AuthViewModel = hiltViewModel(),
    passViewModel: PassViewModel = hiltViewModel()
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val teacherNavController = rememberNavController()
    val currentUser by authViewModel.currentUser.collectAsState()
    
    val navBackStackEntry by teacherNavController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination?.route
    val teacherBlue = Color(0xFF0D47A1)

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            TeacherDrawerContent(
                name = currentUser?.name ?: "Teacher",
                photoUrl = currentUser?.photoUrl,
                onEditProfile = { 
                    scope.launch { drawerState.close() }
                    rootNavController.navigate("edit_profile")
                },
                onProfile = {
                    scope.launch { drawerState.close() }
                    rootNavController.navigate("profile")
                },
                onLogout = {
                    authViewModel.logout()
                    rootNavController.navigate("login") { 
                        popUpTo(0) { inclusive = true } 
                    }
                },
                backgroundColor = teacherBlue
            )
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(getTeacherTitle(currentDestination), color = Color.White, fontWeight = FontWeight.Bold) },
                    navigationIcon = { IconButton(onClick = { scope.launch { drawerState.open() } }) { Icon(Icons.Default.Menu, null, tint = Color.White) } },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = teacherBlue)
                )
            },
            bottomBar = {
                TeacherBottomBar(teacherNavController, currentDestination, teacherBlue)
            },
            floatingActionButton = {
                if (currentDestination == "home" || currentDestination == null) {
                    FloatingActionButton(
                        onClick = { teacherNavController.navigate("scan") },
                        containerColor = teacherBlue,
                        contentColor = Color.White
                    ) {
                        Icon(Icons.Default.QrCodeScanner, contentDescription = "Scan Student")
                    }
                }
            }
        ) { padding ->
            NavHost(navController = teacherNavController, startDestination = "home", modifier = Modifier.padding(padding)) {
                composable("home") { 
                    TeacherDashboardTab(
                        passViewModel = passViewModel, 
                        authViewModel = authViewModel,
                        onNavigateToScan = { teacherNavController.navigate("scan") }
                    ) 
                }
                composable("scan") { TeacherScanTab(teacherNavController, passViewModel) }
                composable("reports") { TeacherReportsTab(teacherNavController, passViewModel) }
            }
        }
    }
}

@Composable
private fun TeacherDrawerContent(name: String, photoUrl: String?, onEditProfile: () -> Unit, onProfile: () -> Unit, onLogout: () -> Unit, backgroundColor: Color) {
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
                            Image(painter = painterResource(id = R.drawable.background), contentDescription = null, modifier = Modifier.clip(CircleShape).background(Color.Black), contentScale = ContentScale.Fit)
                        }
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text("Welcome Back,", color = Color.White.copy(alpha = 0.8f), fontSize = 14.sp)
                        Text(name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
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
private fun TeacherBottomBar(navController: NavHostController, currentDestination: String?, accentColor: Color) {
    NavigationBar(containerColor = Color.White) {
        val items = listOf(
            Triple("home", Icons.Default.Home, "Home"),
            Triple("scan", Icons.Default.QrCodeScanner, "Scan"),
            Triple("reports", Icons.Default.BarChart, "Reports")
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

private fun getTeacherTitle(route: String?): String = when (route) {
    "scan" -> "Scan Student ID"
    "reports" -> "Reports"
    else -> "Dashboard"
}
