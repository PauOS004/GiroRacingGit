package com.example.giroracing

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.giroracing.data.AuthRepository
import com.example.giroracing.data.ConnectivityObserver
import com.example.giroracing.data.ConnectivityStatus
import com.example.giroracing.data.FirestoreRepository
import com.example.giroracing.data.UserPreferencesRepository
import com.example.giroracing.ui.screens.*
import com.example.giroracing.ui.theme.GiroRacingTheme
import com.example.giroracing.viewmodel.AuthViewModel
import com.example.giroracing.viewmodel.GiroRacingViewModel
import com.example.giroracing.viewmodel.LeaderboardViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefsRepository = UserPreferencesRepository(applicationContext)
        val firestoreRepository = FirestoreRepository()
        val authRepository = AuthRepository()
        val connectivityObserver = ConnectivityObserver(applicationContext)

        val gameViewModelFactory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return GiroRacingViewModel(prefsRepository, firestoreRepository, connectivityObserver) as T
            }
        }

        val authViewModelFactory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return AuthViewModel(authRepository) as T
            }
        }

        val leaderboardViewModelFactory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return LeaderboardViewModel(firestoreRepository) as T
            }
        }

        setContent {
            GiroRacingTheme {
                val gameViewModel: GiroRacingViewModel = viewModel(factory = gameViewModelFactory)
                val authViewModel: AuthViewModel = viewModel(factory = authViewModelFactory)
                val leaderboardViewModel: LeaderboardViewModel = viewModel(factory = leaderboardViewModelFactory)
                val navController = rememberNavController()

                val startDestination = if (authViewModel.isLoggedIn) {
                    gameViewModel.initializeUserInFirestore(
                        uid = authViewModel.currentUser!!.uid,
                        email = authViewModel.currentUser!!.email ?: "",
                        displayName = authViewModel.currentUser!!.displayName ?: "Player"
                    )
                    "menu"
                } else {
                    "login"
                }

                NavHost(navController = navController, startDestination = startDestination) {

                    composable("login") {
                        LoginScreen(
                            authViewModel = authViewModel,
                            onNavigateToRegister = { navController.navigate("register") },
                            onLoginSuccess = {
                                val user = authViewModel.currentUser!!
                                gameViewModel.initializeUserInFirestore(
                                    uid = user.uid,
                                    email = user.email ?: "",
                                    displayName = user.displayName ?: "Player"
                                )
                                navController.navigate("menu") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("register") {
                        RegisterScreen(
                            authViewModel = authViewModel,
                            onNavigateBack = { navController.popBackStack() },
                            onRegisterSuccess = { user ->
                                gameViewModel.initializeUserInFirestore(
                                    uid = user.uid,
                                    email = user.email ?: "",
                                    displayName = user.displayName ?: "Player"
                                )
                                navController.navigate("menu") {
                                    popUpTo("login") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("menu") {
                        MainMenuScreen(
                            displayName = authViewModel.currentUser?.displayName,
                            isOffline = gameViewModel.connectivityStatus != ConnectivityStatus.AVAILABLE,
                            onPlayClick = {
                                gameViewModel.resetGame()
                                navController.navigate("game")
                            },
                            onShopClick = { navController.navigate("shop") },
                            onLeaderboardClick = {
                                authViewModel.currentUser?.uid?.let {
                                    leaderboardViewModel.loadUserRank(it)
                                }
                                navController.navigate("leaderboard")
                            },
                            onProfileClick = {
                                gameViewModel.loadUserProfile()
                                authViewModel.currentUser?.uid?.let {
                                    leaderboardViewModel.loadUserRank(it)
                                }
                                navController.navigate("profile")
                            },
                            onSettingsClick = { navController.navigate("settings") }
                        )
                    }

                    composable("game") {
                        GiroRacingScreen(
                            viewModel = gameViewModel,
                            onBackToMenu = {
                                navController.navigate("menu") {
                                    popUpTo("menu") { inclusive = true }
                                }
                            }
                        )
                    }

                    composable("shop") {
                        ShopScreen(
                            onBackClick = { navController.popBackStack() },
                            onSkinSelect = { color, model ->
                                gameViewModel.setCarSkin(color, model)
                            }
                        )
                    }

                    composable("leaderboard") {
                        LeaderboardScreen(
                            leaderboardViewModel = leaderboardViewModel,
                            currentUid = authViewModel.currentUser?.uid,
                            onBackClick = { navController.popBackStack() }
                        )
                    }

                    composable("profile") {
                        ProfileScreen(
                            user = gameViewModel.userProfile,
                            userRank = leaderboardViewModel.userRank,
                            onBackClick = { navController.popBackStack() },
                            onLogout = {
                                authViewModel.logout {
                                    navController.navigate("login") {
                                        popUpTo(0) { inclusive = true }
                                    }
                                }
                            }
                        )
                    }

                    composable("settings") {
                        SettingsScreen(
                            sensitivity = gameViewModel.accelerometerSensitivity,
                            vibrationEnabled = gameViewModel.vibrationEnabled,
                            autoSyncScores = gameViewModel.autoSyncScores,
                            wifiOnly = gameViewModel.wifiOnly,
                            notificationsEnabled = gameViewModel.notificationsEnabled,
                            onSensitivityChange = { gameViewModel.saveSensitivity(it) },
                            onVibrationChange = { gameViewModel.saveVibration(it) },
                            onAutoSyncChange = { gameViewModel.saveAutoSync(it) },
                            onWifiOnlyChange = { gameViewModel.saveWifiOnly(it) },
                            onNotificationsChange = { gameViewModel.saveNotifications(it) },
                            onBackClick = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }
}
