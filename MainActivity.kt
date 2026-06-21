package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.LaunchedEffect
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider
import com.example.data.db.AppDatabase
import com.example.data.repository.ArenaRepository
import com.example.ui.components.AppHeader
import com.example.ui.components.NotificationDrawerBox
import com.example.ui.components.PremiumBottomNavBar
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.StatsScreen
import com.example.ui.screens.WalletScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.MainViewModelFactory
import com.example.ui.viewmodel.Screen

import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.runtime.remember
import androidx.compose.foundation.interaction.MutableInteractionSource

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = androidx.activity.SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = androidx.activity.SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        window.navigationBarColor = android.graphics.Color.TRANSPARENT

        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            window.attributes.layoutInDisplayCutoutMode = 
                android.view.WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }

        // Core data layer construction
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = ArenaRepository(
            userDao = database.userDao(),
            tournamentDao = database.tournamentDao(),
            registrationDao = database.registrationDao(),
            transactionDao = database.transactionDao(),
            notificationDao = database.notificationDao(),
            gameBoxDao = database.gameBoxDao()
        )
        val viewModelFactory = MainViewModelFactory(repository)
        val viewModel = ViewModelProvider(this, viewModelFactory)[MainViewModel::class.java]

        setContent {
            val userState by viewModel.userState.collectAsState()
            val currentScreen by viewModel.currentScreen.collectAsState()
            val notifications by viewModel.notificationsState.collectAsState()
            val notificationTrayExpanded by viewModel.notificationTrayExpanded.collectAsState()
            val selectedGameName by viewModel.selectedGameName.collectAsState()
            val selectedModeTitle by viewModel.selectedModeTitle.collectAsState()

            val isNotifEnabled by viewModel.notificationsEnabled.collectAsState()
            val notifLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.RequestPermission()
            ) { isGranted ->
                viewModel.setNotificationsEnabled(isGranted)
            }

            LaunchedEffect(Unit) {
                if (isNotifEnabled) {
                    if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                        notifLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
            }

            // Dynamic theme adapter from user Room preferences setting
            val activeTheme = userState?.currentTheme ?: "Dark"

            MyApplicationTheme(currentTheme = activeTheme) {
                // Handling phone back button click streams
                val activity = LocalContext.current as? ComponentActivity
                
                // BackHandler to close notification tray if expanded
                BackHandler(enabled = notificationTrayExpanded) {
                    viewModel.closeNotificationTray()
                }

                // Normal BackHandler for routing
                BackHandler(enabled = !notificationTrayExpanded) {
                    val handled = viewModel.navigateBack()
                    if (!handled) {
                        activity?.finish() // Pops activity to back stack (Safe termination)
                    }
                }

                val isIndianRoyal = activeTheme == "Dark"
                val appBgModifier = if (isIndianRoyal) {
                    Modifier
                        .fillMaxSize()
                        .background(
                            androidx.compose.ui.graphics.Brush.verticalGradient(
                                0.0f to Color(0xFF522204),  // Saffron (Kesari) smoke
                                0.54f to Color(0xFF522204), // Saffron (Kesari) smoke extends downwards
                                0.60f to Color(0xFF232328), // Satin smoke (black layer) starts right above MY MATCHES
                                0.88f to Color(0xFF232328), // Satin smoke continues
                                1.0f to Color(0xFF022A04)   // Emerald Green smoke at the bottom
                            )
                        )
                } else {
                    Modifier.fillMaxSize()
                }

                Scaffold(
                    modifier = appBgModifier,
                    containerColor = if (isIndianRoyal) Color.Transparent else MaterialTheme.colorScheme.background,
                    topBar = {
                        AppHeader(
                            user = userState,
                            unreadNotifications = notifications.filter { !it.isRead },
                            onNotificationBellClick = { viewModel.toggleNotificationTray() },
                            selectedGameName = selectedGameName,
                            selectedModeTitle = selectedModeTitle,
                            currentTheme = activeTheme
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = innerPadding.calculateTopPadding())
                    ) {
                        when (currentScreen) {
                            Screen.Home -> HomeScreen(viewModel = viewModel)
                            Screen.Wallet -> WalletScreen(viewModel = viewModel)
                            Screen.Leaderboard -> LeaderboardScreen(viewModel = viewModel)
                            Screen.Stats -> StatsScreen(viewModel = viewModel)
                            Screen.Profile -> ProfileScreen(viewModel = viewModel)
                        }

                        // Clicking anywhere else closes notification module
                        if (notificationTrayExpanded) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(Color.Black.copy(alpha = 0.5f))
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        viewModel.closeNotificationTray()
                                    }
                             )
                         }

                        // Floating premium bottom navigation bar overlay (no black background stripe)
                        androidx.compose.animation.AnimatedVisibility(
                            visible = selectedGameName == null,
                            enter = androidx.compose.animation.slideInVertically(
                                initialOffsetY = { it },
                                animationSpec = androidx.compose.animation.core.tween(durationMillis = 350)
                            ) + androidx.compose.animation.fadeIn(),
                            exit = androidx.compose.animation.slideOutVertically(
                                targetOffsetY = { it },
                                animationSpec = androidx.compose.animation.core.tween(durationMillis = 350)
                            ) + androidx.compose.animation.fadeOut(),
                            modifier = Modifier.align(Alignment.BottomCenter)
                        ) {
                            PremiumBottomNavBar(
                                currentScreen = currentScreen,
                                onScreenSelected = { screen ->
                                    if (screen == Screen.Home) {
                                        viewModel.selectGame(null)
                                    }
                                    viewModel.navigateTo(screen)
                                    viewModel.closeNotificationTray() // Auto collapse on navigation
                                },
                                currentTheme = activeTheme,
                                viewModel = viewModel
                            )
                        }

                        // Notification Panel Overlay (opens on top of active screens and matches height to contents)
                        NotificationDrawerBox(
                            notifications = notifications,
                            isExpanded = notificationTrayExpanded,
                            onMarkAllRead = { viewModel.markNotificationsAsRead() },
                            onClearAll = { viewModel.clearAllNotifications() },
                            onClose = { viewModel.closeNotificationTray() },
                            modifier = Modifier.align(Alignment.TopCenter)
                        )
                    }
                }
            }
        }
    }
}
