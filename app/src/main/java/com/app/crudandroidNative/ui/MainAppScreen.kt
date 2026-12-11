package com.app.crudandroidNative.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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
import com.app.crudandroidNative.ui.theme.AppTheme
import com.app.crudandroidNative.ui.theme.CrudandroidNativeTheme
import com.app.crudandroidNative.ui.theme.PriorityHighColor
import kotlinx.coroutines.launch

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
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                AppPremiumTopBar(
                    screen = currentScreen,
                    activeCount = tasksState.activeCount,
                    completedCount = tasksState.completedCount,
                    useDarkTheme = useDarkTheme,
                    onClearCompleted = {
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
                    },
                    onToggleTheme = {
                        val next = if (useDarkTheme) ThemePreference.LIGHT else ThemePreference.DARK
                        profileViewModel.onThemePreferenceChange(next)
                    }
                )
            },
            floatingActionButton = {
                AnimatedVisibility(
                    visible = currentScreen == Screen.Tasks,
                    enter = scaleIn(spring(dampingRatio = 0.7f)) + fadeIn(tween(180)),
                    exit = scaleOut(tween(150)) + fadeOut(tween(150))
                ) {
                    FloatingActionButton(
                        onClick = { tasksViewModel.openCreateEditor() },
                        shape = RoundedCornerShape(18.dp),
                        containerColor = Color.Transparent,
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .background(AppTheme.extended.heroBrush, RoundedCornerShape(18.dp))
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                tint = Color.White
                            )
                            Text(
                                text = "New Task",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }
            },
            bottomBar = {
                AppFloatingBottomBar(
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
                enterTransition = { fadeIn(animationSpec = tween(220)) },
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
                        completedTasks = tasksState.completedCount,
                        totalTasks = tasksState.totalCount,
                        onNameChange = profileViewModel::onNameChange,
                        onRoleChange = profileViewModel::onRoleChange,
                        onThemePreferenceChange = profileViewModel::onThemePreferenceChange,
                        onSaveClick = {
                            if (profileViewModel.onSaveProfile()) {
                                coroutineScope.launch {
                                    snackbarHostState.currentSnackbarData?.dismiss()
                                    snackbarHostState.showSnackbar("Profile updated")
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
private fun AppPremiumTopBar(
    screen: Screen,
    activeCount: Int,
    completedCount: Int,
    useDarkTheme: Boolean,
    onClearCompleted: () -> Unit,
    onToggleTheme: () -> Unit
) {
    val eyebrowText = if (screen == Screen.Tasks) {
        "$activeCount ACTIVE • $completedCount COMPLETED"
    } else {
        screen.eyebrow
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = eyebrowText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = screen.title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AnimatedVisibility(visible = screen == Screen.Tasks && completedCount > 0) {
                TopBarActionChip(
                    icon = Icons.Outlined.DeleteSweep,
                    contentDescription = "Clear completed tasks",
                    onClick = onClearCompleted
                )
            }

            TopBarActionChip(
                icon = if (useDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                contentDescription = if (useDarkTheme) "Switch to light mode" else "Switch to dark mode",
                onClick = onToggleTheme
            )
        }
    }
}

@Composable
private fun TopBarActionChip(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.size(42.dp),
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, AppTheme.extended.cardBorder),
        shadowElevation = 2.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun AppFloatingBottomBar(
    currentRoute: String?,
    activeTaskCount: Int,
    onNavigate: (Screen) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(30.dp),
            color = AppTheme.extended.dockContainer,
            border = BorderStroke(1.dp, AppTheme.extended.dockBorder),
            shadowElevation = 14.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Screen.bottomNavItems.forEach { screen ->
                    val selected = currentRoute == screen.route
                    val itemWeight by animateFloatAsState(
                        targetValue = if (selected) 1.5f else 0.85f,
                        animationSpec = spring(
                            dampingRatio = 0.78f,
                            stiffness = Spring.StiffnessMediumLow
                        ),
                        label = "dock_item_weight"
                    )
                    FloatingDockItem(
                        screen = screen,
                        selected = selected,
                        badgeCount = if (screen == Screen.Tasks) activeTaskCount else 0,
                        onClick = { if (!selected) onNavigate(screen) },
                        modifier = Modifier.weight(itemWeight)
                    )
                }
            }
        }
    }
}

@Composable
private fun FloatingDockItem(
    screen: Screen,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pillColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "dock_pill_color"
    )
    val contentColor by animateColorAsState(
        targetValue = if (selected) {
            if (AppTheme.extended.isDark) Color(0xFF0B0D14) else Color.White
        } else {
            Color(0xFF94A3B8)
        },
        label = "dock_content_color"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.08f else 1f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessMedium),
        label = "dock_icon_scale"
    )

    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .height(50.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(
                brush = if (selected) {
                    Brush.horizontalGradient(
                        listOf(
                            pillColor,
                            pillColor.copy(alpha = 0.88f)
                        )
                    )
                } else {
                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                }
            )
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        ) {
            Box(contentAlignment = Alignment.TopEnd) {
                Icon(
                    imageVector = if (selected) screen.selectedIcon else screen.unselectedIcon,
                    contentDescription = screen.navLabel,
                    tint = contentColor,
                    modifier = Modifier
                        .size(21.dp)
                        .scale(iconScale)
                )
                if (badgeCount > 0) {
                    Box(
                        modifier = Modifier
                            .offset(x = 6.dp, y = (-5).dp)
                            .size(width = if (badgeCount > 9) 20.dp else 16.dp, height = 16.dp)
                            .clip(CircleShape)
                            .background(PriorityHighColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (badgeCount > 99) "99" else badgeCount.toString(),
                            color = Color.White,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 10.sp
                        )
                    }
                }
            }

            AnimatedVisibility(visible = selected) {
                Row {
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = screen.navLabel,
                        color = contentColor,
                        style = MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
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
