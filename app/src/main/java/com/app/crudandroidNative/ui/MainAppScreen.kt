package com.app.crudandroidNative.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.app.crudandroidNative.data.Task
import com.app.crudandroidNative.ui.counter.CounterScreen
import com.app.crudandroidNative.ui.counter.CounterViewModel
import com.app.crudandroidNative.ui.home.HomeScreen
import com.app.crudandroidNative.ui.navigation.Screen
import com.app.crudandroidNative.ui.profile.ProfileScreen
import com.app.crudandroidNative.ui.profile.ProfileViewModel
import com.app.crudandroidNative.ui.profile.ThemePreference
import com.app.crudandroidNative.ui.tasks.TasksScreen
import com.app.crudandroidNative.ui.tasks.TasksViewModel
import com.app.crudandroidNative.ui.theme.CrudandroidNativeTheme
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScreen() {
    val context = LocalContext.current
    val tasksViewModel: TasksViewModel = viewModel(
        factory = TasksViewModel.Factory(context)
    )
    val counterViewModel: CounterViewModel = viewModel()
    val profileViewModel: ProfileViewModel = viewModel()

    val tasksState by tasksViewModel.uiState.collectAsStateWithLifecycle()
    val counterState by counterViewModel.uiState.collectAsStateWithLifecycle()
    val profileState by profileViewModel.uiState.collectAsStateWithLifecycle()

    val systemDark = isSystemInDarkTheme()
    val useDarkTheme = when (profileState.themePreference) {
        ThemePreference.SYSTEM -> systemDark
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val currentScreen = Screen.fromRoute(currentRoute)

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    fun deleteTaskWithUndo(task: Task) {
        val removed = tasksViewModel.deleteTask(task.id) ?: return
        coroutineScope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            val result = snackbarHostState.showSnackbar(
                message = "Deleted \"${removed.title}\"",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed) {
                tasksViewModel.restoreTask(removed)
            }
        }
    }

    CrudandroidNativeTheme(darkTheme = useDarkTheme) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = currentScreen.title,
                                style = MaterialTheme.typography.titleLarge,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (currentScreen == Screen.Tasks && tasksState.totalCount > 0) {
                                Text(
                                    text = "${tasksState.activeCount} pending • ${tasksState.completedCount} done",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    actions = {
                        if (currentScreen == Screen.Tasks && tasksState.completedCount > 0) {
                            IconButton(
                                onClick = {
                                    val cleared = tasksViewModel.clearCompletedTasks()
                                    if (cleared.isNotEmpty()) {
                                        coroutineScope.launch {
                                            snackbarHostState.currentSnackbarData?.dismiss()
                                            val result = snackbarHostState.showSnackbar(
                                                message = "Cleared ${cleared.size} completed task(s)",
                                                actionLabel = "Undo",
                                                duration = SnackbarDuration.Short
                                            )
                                            if (result == SnackbarResult.ActionPerformed) {
                                                tasksViewModel.restoreTasks(cleared)
                                            }
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteSweep,
                                    contentDescription = "Clear completed tasks"
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                val nextTheme = if (useDarkTheme) {
                                    ThemePreference.LIGHT
                                } else {
                                    ThemePreference.DARK
                                }
                                profileViewModel.onThemePreferenceChange(nextTheme)
                            }
                        ) {
                            Icon(
                                imageVector = if (useDarkTheme) {
                                    Icons.Outlined.LightMode
                                } else {
                                    Icons.Outlined.DarkMode
                                },
                                contentDescription = if (useDarkTheme) {
                                    "Switch to light theme"
                                } else {
                                    "Switch to dark theme"
                                }
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            floatingActionButton = {
                AnimatedVisibility(
                    visible = currentScreen == Screen.Tasks,
                    enter = scaleIn(tween(180)) + fadeIn(tween(180)),
                    exit = scaleOut(tween(150)) + fadeOut(tween(150))
                ) {
                    ExtendedFloatingActionButton(
                        onClick = { tasksViewModel.openCreateEditor() },
                        icon = { Icon(Icons.Default.Add, contentDescription = null) },
                        text = { Text("New Task") },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                }
            },
            bottomBar = {
                AppBottomNavigationBar(
                    currentRoute = currentRoute,
                    activeTaskCount = tasksState.activeCount,
                    onNavigate = { destination ->
                        navigateToTopLevel(navController, destination.route)
                    }
                )
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(innerPadding),
                enterTransition = { fadeIn(animationSpec = tween(200)) },
                exitTransition = { fadeOut(animationSpec = tween(160)) }
            ) {
                composable(Screen.Home.route) {
                    HomeScreen(
                        profileState = profileState,
                        tasksState = tasksState,
                        counterState = counterState,
                        onNavigateToTasks = {
                            navigateToTopLevel(navController, Screen.Tasks.route)
                        },
                        onNavigateToCounter = {
                            navigateToTopLevel(navController, Screen.Counter.route)
                        },
                        onQuickAddTask = {
                            tasksViewModel.openCreateEditor()
                            navigateToTopLevel(navController, Screen.Tasks.route)
                        },
                        onToggleTaskCompletion = tasksViewModel::toggleTaskCompletion,
                        onEditTaskFromHome = { task ->
                            tasksViewModel.openEditEditor(task)
                            navigateToTopLevel(navController, Screen.Tasks.route)
                        },
                        onDeleteTaskFromHome = ::deleteTaskWithUndo
                    )
                }

                composable(Screen.Tasks.route) {
                    TasksScreen(
                        state = tasksState,
                        onSearchQueryChange = tasksViewModel::onSearchQueryChange,
                        onFilterSelected = tasksViewModel::onFilterSelected,
                        onSortSelected = tasksViewModel::onSortSelected,
                        onToggleComplete = tasksViewModel::toggleTaskCompletion,
                        onOpenCreateEditor = tasksViewModel::openCreateEditor,
                        onOpenEditEditor = tasksViewModel::openEditEditor,
                        onCloseEditor = tasksViewModel::closeEditor,
                        onSaveTask = tasksViewModel::saveTask,
                        onDeleteTask = ::deleteTaskWithUndo
                    )
                }

                composable(Screen.Counter.route) {
                    CounterScreen(
                        state = counterState,
                        onIncrement = counterViewModel::onIncrement,
                        onDecrement = counterViewModel::onDecrement,
                        onStepChange = counterViewModel::onStepChange,
                        onReset = counterViewModel::onReset,
                        onDismissError = counterViewModel::dismissError
                    )
                }

                composable(Screen.Profile.route) {
                    ProfileScreen(
                        state = profileState,
                        onNameChange = profileViewModel::onNameChange,
                        onRoleChange = profileViewModel::onRoleChange,
                        onThemePreferenceChange = profileViewModel::onThemePreferenceChange,
                        onSaveClick = {
                            if (profileViewModel.onSaveProfile()) {
                                coroutineScope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar("Profile saved")
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AppBottomNavigationBar(
    currentRoute: String?,
    activeTaskCount: Int,
    onNavigate: (Screen) -> Unit
) {
    Surface(
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        tonalElevation = 3.dp,
        shadowElevation = 8.dp
    ) {
        Column {
            HorizontalDivider(
                thickness = 0.5.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
            )
            NavigationBar(
                containerColor = Color.Transparent,
                tonalElevation = 0.dp
            ) {
                Screen.bottomNavItems.forEach { screen ->
                    val selected = currentRoute == screen.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            if (!selected) onNavigate(screen)
                        },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (screen == Screen.Tasks && activeTaskCount > 0) {
                                        Badge(
                                            containerColor = MaterialTheme.colorScheme.error,
                                            contentColor = MaterialTheme.colorScheme.onError
                                        ) {
                                            Text(
                                                text = if (activeTaskCount > 99) "99+"
                                                else activeTaskCount.toString()
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = if (selected) {
                                        screen.selectedIcon
                                    } else {
                                        screen.unselectedIcon
                                    },
                                    contentDescription = screen.navLabel
                                )
                            }
                        },
                        label = {
                            Text(
                                text = screen.navLabel,
                                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        alwaysShowLabel = true,
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    }
}

private fun navigateToTopLevel(navController: NavHostController, route: String) {
    if (navController.currentDestination?.route == route) return
    navController.navigate(route) {
        popUpTo(navController.graph.findStartDestination().id) {
            saveState = true
        }
        launchSingleTop = true
        restoreState = true
    }
}
