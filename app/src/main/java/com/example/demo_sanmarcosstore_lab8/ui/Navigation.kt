package com.example.demo_sanmarcosstore_lab8.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.navigation
import androidx.navigation.compose.rememberNavController
import com.example.demo_sanmarcosstore_lab8.DemoDataApp
import com.example.demo_sanmarcosstore_lab8.ui.screens.AudioScreen
import com.example.demo_sanmarcosstore_lab8.ui.screens.GpsScreen
import com.example.demo_sanmarcosstore_lab8.ui.screens.LoginScreen
import com.example.demo_sanmarcosstore_lab8.ui.screens.MediaScreen
import com.example.demo_sanmarcosstore_lab8.ui.screens.ProfileScreen
import com.example.demo_sanmarcosstore_lab8.ui.screens.RegisterScreen
import com.example.demo_sanmarcosstore_lab8.ui.viewmodel.GpsViewModel
import com.example.demo_sanmarcosstore_lab8.ui.viewmodel.SessionViewModel
import com.example.demo_sanmarcosstore_lab8.ui.screens.ProjectConfigScreen


@Composable
fun Navigation(
    gpsViewModel: GpsViewModel
) {
    val app =
        LocalContext.current.applicationContext as DemoDataApp

    val sessionVm: SessionViewModel = viewModel(
        factory = SessionViewModel.Factory(
            app.sessionManager
        )
    )

    val rootNavController =
        rememberNavController()

    val isLoggedIn by
    sessionVm.isLoggedIn.collectAsStateWithLifecycle()

    val projectSlug by
    sessionVm.projectSlug.collectAsStateWithLifecycle()

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            rootNavController.navigate("main") {
                popUpTo("auth") {
                    inclusive = true
                }

                launchSingleTop = true
            }
        } else {
            rootNavController.navigate("auth") {
                popUpTo(0) {
                    inclusive = true
                }

                launchSingleTop = true
            }
        }
    }

    NavHost(
        navController = rootNavController,
        startDestination =
            if (isLoggedIn) {
                "main"
            } else {
                "auth"
            }
    ) {
        navigation(
            startDestination = "login",
            route = "auth"
        ) {

            composable("project_config") {
                ProjectConfigScreen(
                    currentSlug = projectSlug,
                    onBack = {
                        rootNavController.popBackStack()
                    },
                    onSave = {
                            newSlug,
                            onResult ->

                        sessionVm.setProjectSlug(
                            projectSlug = newSlug
                        ) { success ->

                            onResult(success)

                            if (success) {
                                rootNavController
                                    .popBackStack()
                            }
                        }
                    }
                )
            }


            composable("login") {
                LoginScreen(
                    onSubmit = sessionVm::login,
                    onRegisterNavigate = {
                        rootNavController.navigate(
                            "register"
                        )
                    },
                    onConfigNavigate = {
                        rootNavController.navigate(
                            "project_config"
                        )
                    }
                )
            }

            composable("register") {
                RegisterScreen(
                    onBack = {
                        rootNavController.popBackStack()
                    },
                    onSubmit = {
                            email,
                            password,
                            onResult ->

                        sessionVm.register(
                            email = email,
                            password = password
                        ) { success ->

                            onResult(success)

                            if (success) {
                                rootNavController
                                    .popBackStack()
                            }
                        }
                    }
                )
            }
        }

        composable("main") {
            MainScaffold(
                sessionVm = sessionVm,
                gpsViewModel = gpsViewModel
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MainScaffold(
    sessionVm: SessionViewModel,
    gpsViewModel: GpsViewModel
) {
    val navController =
        rememberNavController()

    var selectedTab by remember {
        mutableIntStateOf(0)
    }

    val username by
    sessionVm.username.collectAsStateWithLifecycle()

    val tabs = listOf(
        Triple(
            "gps",
            Icons.Default.LocationOn,
            "GNSS"
        ),
        Triple(
            "media",
            Icons.Default.CameraAlt,
            "Media"
        ),
        Triple(
            "audio",
            Icons.Default.Mic,
            "Audio"
        ),
        Triple(
            "profile",
            Icons.Default.Person,
            "Perfil"
        )
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "DemoData — ${username ?: "?"}"
                    )
                },
                actions = {
                    IconButton(
                        onClick = {
                            sessionVm.logout()
                        }
                    ) {
                        Icon(
                            imageVector =
                                Icons.AutoMirrored.Filled.Logout,
                            contentDescription =
                                "Cerrar sesión"
                        )
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                tabs.forEachIndexed {
                        index,
                        tab ->

                    val route = tab.first
                    val icon = tab.second
                    val label = tab.third

                    NavigationBarItem(
                        selected =
                            selectedTab == index,
                        onClick = {
                            selectedTab = index

                            navController.navigate(route) {
                                popUpTo(
                                    navController.graph
                                        .startDestinationId
                                ) {
                                    saveState = true
                                }

                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = label
                            )
                        },
                        label = {
                            Text(label)
                        }
                    )
                }
            }
        }
    ) { paddingValues ->

        NavHost(
            navController = navController,
            startDestination = "gps",
            modifier = Modifier.padding(
                paddingValues
            )
        ) {
            composable("gps") {
                GpsScreen(
                    viewModel = gpsViewModel
                )
            }

            composable("media") {
                MediaScreen()
            }

            composable("audio") {
                AudioScreen()
            }

            composable("profile") {
                ProfileScreen(
                    onLogout = sessionVm::logout,
                    username = username
                )
            }
        }
    }
}