package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.DataRepository
import com.example.ui.screens.*
import com.example.ui.theme.*

enum class AppNavScreen {
    Splash,
    Login,
    Register,
    MainApp
}

enum class MainTab {
    Dashboard,
    History,
    Withdraw,
    Profile
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                DataSellAppEntry()
            }
        }
    }
}

@Composable
fun DataSellAppEntry() {
    val context = LocalContext.current
    val repository = remember { DataRepository.getInstance(context) }
    
    // States from repository
    val isLoggedIn by repository.isLoggedIn.collectAsState()

    // Navigation and Tab states
    var currentScreen by remember { mutableStateOf(AppNavScreen.Splash) }
    var currentTab by remember { mutableStateOf(MainTab.Dashboard) }

    // Navigation Router
    AnimatedContent(
        targetState = currentScreen,
        transitionSpec = {
            fadeIn() togetherWith fadeOut()
        },
        label = "screen_routing"
    ) { screen ->
        when (screen) {
            AppNavScreen.Splash -> {
                SplashScreen(
                    onLoadingComplete = {
                        if (isLoggedIn) {
                            currentScreen = AppNavScreen.MainApp
                        } else {
                            currentScreen = AppNavScreen.Login
                        }
                    }
                )
            }
            AppNavScreen.Login -> {
                LoginScreen(
                    repository = repository,
                    onNavigateToRegister = { currentScreen = AppNavScreen.Register },
                    onLoginSuccess = { currentScreen = AppNavScreen.MainApp }
                )
            }
            AppNavScreen.Register -> {
                RegisterScreen(
                    repository = repository,
                    onNavigateToLogin = { currentScreen = AppNavScreen.Login },
                    onRegisterSuccess = { currentScreen = AppNavScreen.MainApp }
                )
            }
            AppNavScreen.MainApp -> {
                MainAppScaffold(
                    repository = repository,
                    currentTab = currentTab,
                    onTabSelected = { currentTab = it },
                    onLogout = {
                        currentScreen = AppNavScreen.Login
                        currentTab = MainTab.Dashboard
                    }
                )
            }
        }
    }
}

@Composable
fun MainAppScaffold(
    repository: DataRepository,
    currentTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = CyberDarkNavy,
                tonalElevation = 8.dp,
                modifier = Modifier.background(CyberDarkNavy)
            ) {
                // Tab 1: Dashboard
                NavigationBarItem(
                    selected = currentTab == MainTab.Dashboard,
                    onClick = { onTabSelected(MainTab.Dashboard) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Home,
                            contentDescription = "Dashboard",
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            "Dashboard",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NeonGreen,
                        selectedTextColor = NeonGreen,
                        indicatorColor = NeonGreen.copy(alpha = 0.1f),
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray
                    )
                )

                // Tab 2: History
                NavigationBarItem(
                    selected = currentTab == MainTab.History,
                    onClick = { onTabSelected(MainTab.History) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.BarChart,
                            contentDescription = "History",
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            "History",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NeonGreen,
                        selectedTextColor = NeonGreen,
                        indicatorColor = NeonGreen.copy(alpha = 0.1f),
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray
                    )
                )

                // Tab 3: Withdraw
                NavigationBarItem(
                    selected = currentTab == MainTab.Withdraw,
                    onClick = { onTabSelected(MainTab.Withdraw) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = "Withdraw",
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            "Withdraw",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NeonGreen,
                        selectedTextColor = NeonGreen,
                        indicatorColor = NeonGreen.copy(alpha = 0.1f),
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray
                    )
                )

                // Tab 4: Profile
                NavigationBarItem(
                    selected = currentTab == MainTab.Profile,
                    onClick = { onTabSelected(MainTab.Profile) },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile",
                            modifier = Modifier.size(24.dp)
                        )
                    },
                    label = {
                        Text(
                            "Profile",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = NeonGreen,
                        selectedTextColor = NeonGreen,
                        indicatorColor = NeonGreen.copy(alpha = 0.1f),
                        unselectedIconColor = TextGray,
                        unselectedTextColor = TextGray
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (currentTab) {
                MainTab.Dashboard -> {
                    DashboardScreen(repository = repository)
                }
                MainTab.History -> {
                    HistoryScreen(
                        repository = repository,
                        onBack = { onTabSelected(MainTab.Dashboard) }
                    )
                }
                MainTab.Withdraw -> {
                    WithdrawScreen(
                        repository = repository,
                        onNavigateToHistory = { onTabSelected(MainTab.History) }
                    )
                }
                MainTab.Profile -> {
                    ProfileScreen(
                        repository = repository,
                        onNavigateToWithdraw = { onTabSelected(MainTab.Withdraw) },
                        onLogout = onLogout
                    )
                }
            }
        }
    }
}
