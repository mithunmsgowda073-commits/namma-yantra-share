package com.nammyantra.app.ui

import androidx.compose.runtime.*
import androidx.navigation.*
import androidx.navigation.compose.*
import com.nammyantra.app.data.SAMPLE_MACHINES
import com.nammyantra.app.ui.components.NammaBottomBar
import com.nammyantra.app.ui.screens.*
import com.nammyantra.app.viewmodel.AppViewModel
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun NammaNavGraph(vm: AppViewModel) {
    val state by vm.state.collectAsState()
    val navController = rememberNavController()
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route

    // Toast
    val toast = state.toastMessage
    LaunchedEffect(toast) {
        if (toast != null) {
            delay(2500)
            vm.clearToast()
        }
    }

    val mainRoutes = setOf("home", "bookings", "add_machine", "profile")
    val showBottomBar = currentRoute in mainRoutes && state.currentUser != null

    Box(modifier = Modifier.fillMaxSize()) {
        if (state.currentUser == null) {
            // Not logged in
            LoginScreen(vm = vm)
        } else {
            // Logged in — main scaffold
            Scaffold(
                bottomBar = {
                    if (showBottomBar) {
                        NammaBottomBar(
                            currentRoute = currentRoute ?: "home",
                            onNav = { route ->
                                navController.navigate(route) {
                                    popUpTo("home") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        )
                    }
                }
            ) { padding ->
                NavHost(
                    navController = navController,
                    startDestination = "home",
                    modifier = Modifier.padding(padding)
                ) {
                    composable("home") {
                        HomeScreen(
                            state = state,
                            vm = vm,
                            onMachineClick = { machine ->
                                navController.navigate(Screen.Detail.createRoute(machine.id))
                            }
                        )
                    }
                    composable(
                        "detail/{machineId}",
                        arguments = listOf(navArgument("machineId") { type = NavType.StringType })
                    ) { back ->
                        val machineId = back.arguments?.getString("machineId") ?: ""
                        val machine = state.machines.find { it.id == machineId }
                        if (machine != null) {
                            DetailScreen(
                                machine = machine,
                                userLat = state.userLat,
                                userLng = state.userLng,
                                vm = vm,
                                onBack = { navController.popBackStack() },
                                onBooked = {
                                    navController.navigate("bookings") {
                                        popUpTo("home") { saveState = true }
                                    }
                                }
                            )
                        }
                    }
                    composable("bookings") {
                        BookingsScreen(state = state)
                    }
                    composable("add_machine") {
                        AddMachineScreen(vm = vm, onAdded = {
                            navController.navigate("home") {
                                popUpTo("home") { inclusive = true }
                            }
                        })
                    }
                    composable("profile") {
                        ProfileScreen(state = state, vm = vm)
                    }
                }
            }
        }

        // Toast overlay
        if (toast != null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(bottom = if (showBottomBar) 80.dp else 24.dp),
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    shape = androidx.compose.foundation.shape.RoundedCornerShape(50),
                    color = androidx.compose.ui.graphics.Color(0xFF1A1A1A),
                    shadowElevation = 4.dp
                ) {
                    Text(
                        text = toast,
                        color = androidx.compose.ui.graphics.Color.White,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp)
                    )
                }
            }
        }
    }
}
