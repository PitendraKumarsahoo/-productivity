package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.database.AppDatabase
import com.example.data.repository.AppRepository
import com.example.ui.ViewModelFactory
import com.example.ui.home.HomeScreen
import com.example.ui.home.HomeViewModel
import com.example.ui.navigation.Screen
import com.example.ui.screens.ModulePlaceholderScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.SmartUtilityTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Initialize SQLite local database & repository
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = AppRepository(database.appDao())
        val factory = ViewModelFactory(application, repository)

        setContent {
            var isDarkMode by remember { mutableStateOf(true) } // Default to professional premium dark theme!

            SmartUtilityTheme(darkTheme = isDarkMode) {
                val homeViewModel: HomeViewModel = ViewModelProvider(this, factory)[HomeViewModel::class.java]
                MainAppContainer(
                    homeViewModel = homeViewModel,
                    isDarkMode = isDarkMode,
                    onDarkModeToggle = { isDarkMode = it }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppContainer(
    homeViewModel: HomeViewModel,
    isDarkMode: Boolean,
    onDarkModeToggle: (Boolean) -> Unit
) {
    val navController = rememberNavController()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route ?: Screen.Home.route

    val navigationItems = listOf(
        Screen.Home,
        Screen.Scanner,
        Screen.FileManager,
        Screen.PdfToolkit,
        Screen.Expense,
        Screen.Planner,
        Screen.Settings
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Smart Utility Pro",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 16.dp)
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(12.dp))

                navigationItems.forEach { screen ->
                    NavigationDrawerItem(
                        icon = { Icon(screen.selectedIcon, contentDescription = screen.title) },
                        label = { Text(screen.title) },
                        selected = currentRoute == screen.route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate(screen.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        modifier = Modifier
                            .padding(NavigationDrawerItemDefaults.ItemPadding)
                            .testTag("drawer_item_${screen.route}")
                    )
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                if (currentRoute != Screen.Settings.route) {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = when (currentRoute) {
                                    Screen.Home.route -> "Smart Utility Pro"
                                    Screen.Scanner.route -> "Document Scanner"
                                    Screen.FileManager.route -> "File Manager"
                                    Screen.PdfToolkit.route -> "PDF Toolkit"
                                    Screen.Expense.route -> "Expense Manager"
                                    Screen.Planner.route -> "Daily Planner"
                                    else -> "Smart Utility"
                                },
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge
                            )
                        },
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                Icon(Icons.Default.Menu, contentDescription = "Open Drawer")
                            }
                        },
                        actions = {
                            IconButton(onClick = { onDarkModeToggle(!isDarkMode) }) {
                                Icon(
                                    imageVector = if (isDarkMode) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = "Toggle Dark Mode"
                                )
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background
                        )
                    )
                }
            },
            bottomBar = {
                NavigationBar(
                    modifier = Modifier.testTag("bottom_nav_bar"),
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    val bottomNavScreens = listOf(
                        Screen.Home,
                        Screen.Scanner,
                        Screen.PdfToolkit,
                        Screen.Expense,
                        Screen.Planner
                    )
                    bottomNavScreens.forEach { screen ->
                        val isSelected = currentRoute == screen.route
                        NavigationBarItem(
                            icon = {
                                Icon(
                                    imageVector = if (isSelected) screen.selectedIcon else screen.unselectedIcon,
                                    contentDescription = screen.title
                                )
                            },
                            label = { Text(screen.title) },
                            selected = isSelected,
                            onClick = {
                                navController.navigate(screen.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            modifier = Modifier.testTag("nav_item_${screen.route}")
                        )
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Home.route) {
                    HomeScreen(
                        viewModel = homeViewModel,
                        onNavigateToScreen = { route ->
                            navController.navigate(route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }

                composable(Screen.Scanner.route) {
                    ModulePlaceholderScreen(
                        moduleName = "Document Scanner",
                        tagline = "Professional offline doc scanning and OCR.",
                        features = listOf(
                            "Auto Edge Detection & Crop",
                            "Perspective Correction",
                            "Filters: Original, Black & White, Magic Color",
                            "Multi-page Batch Scanning",
                            "Export as high-quality JPG & PDF",
                            "Offline Folder Organization"
                        )
                    )
                }

                composable(Screen.FileManager.route) {
                    ModulePlaceholderScreen(
                        moduleName = "File Manager",
                        tagline = "Full offline local and SD Card file Explorer.",
                        features = listOf(
                            "Create folders, Search, Sort & filter",
                            "File actions: Copy, Move, Rename, Zip/Unzip",
                            "Storage analyzer & Large files finder",
                            "Duplicate file detector",
                            "Private hidden secure safe folders"
                        )
                    )
                }

                composable(Screen.PdfToolkit.route) {
                    ModulePlaceholderScreen(
                        moduleName = "PDF Toolkit & Editor",
                        tagline = "Complete local PDF viewer, creator, and modifier.",
                        features = listOf(
                            "Convert images to PDF on device",
                            "Merge, Split & Compress PDFs locally",
                            "Add password or watermark protection",
                            "Edit text, Highlight, Annotate, Draw & Sign",
                            "Reorder, Delete, or Insert blank pages"
                        )
                    )
                }

                composable(Screen.Expense.route) {
                    ModulePlaceholderScreen(
                        moduleName = "Expense Manager",
                        tagline = "Local finance companion & offline budget planner.",
                        features = listOf(
                            "Log Income vs Expense with Categories",
                            "Establish monthly budgets & track goals",
                            "View detailed charts, statistics & trends",
                            "Set recurring transactions",
                            "Export reports as CSV & PDF formats"
                        )
                    )
                }

                composable(Screen.Planner.route) {
                    ModulePlaceholderScreen(
                        moduleName = "Daily Planner & Habits",
                        tagline = "Track days, habits, tasks, and goals on-device.",
                        features = listOf(
                            "Daily, Weekly & Monthly Calendar Planner",
                            "Task checklist with priority levels & reminders",
                            "Habit builder with streak tracker & logs",
                            "Built-in offline Pomodoro Timer",
                            "Local notifications & archive support"
                        )
                    )
                }

                composable(Screen.Settings.route) {
                    SettingsScreen(
                        isDarkMode = isDarkMode,
                        onDarkModeToggle = onDarkModeToggle
                    )
                }
            }
        }
    }
}
