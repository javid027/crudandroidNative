package com.app.crudandroidNative.ui.home

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.app.crudandroidNative.data.defaultSampleTasks
import com.app.crudandroidNative.ui.counter.CounterUiState
import com.app.crudandroidNative.ui.profile.ProfileUiState
import com.app.crudandroidNative.ui.tasks.TaskItemCard
import com.app.crudandroidNative.ui.tasks.TasksUiState
import com.app.crudandroidNative.ui.theme.CrudandroidNativeTheme
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    profileState: ProfileUiState,
    tasksState: TasksUiState,
    counterState: CounterUiState,
    onNavigateToTasks: () -> Unit,
    onNavigateToCounter: () -> Unit,
    onQuickAddTask: () -> Unit,
    onToggleTaskCompletion: (String) -> Unit,
    onEditTaskFromHome: (com.app.crudandroidNative.data.Task) -> Unit,
    onDeleteTaskFromHome: (com.app.crudandroidNative.data.Task) -> Unit,
    modifier: Modifier = Modifier
) {
    val priorityTasks = tasksState.tasks
        .filter { !it.isCompleted }
        .sortedWith(
            compareByDescending<com.app.crudandroidNative.data.Task> { it.priority.sortWeight }
                .thenByDescending { it.createdAt }
        )
        .take(3)

    val animatedProgress by animateFloatAsState(
        targetValue = tasksState.completionProgress,
        label = "home_progress"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "hero_banner") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "Welcome back, ${profileState.savedName}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = profileState.savedRole,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = onQuickAddTask) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("New Task")
                        }
                        FilledTonalButton(onClick = onNavigateToTasks) {
                            Text("All Tasks")
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        item(key = "metrics_row") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DashboardStatCard(
                    title = "Pending",
                    value = tasksState.activeCount.toString(),
                    icon = Icons.Default.PendingActions,
                    onClick = onNavigateToTasks,
                    modifier = Modifier.weight(1f)
                )
                DashboardStatCard(
                    title = "Done",
                    value = tasksState.completedCount.toString(),
                    icon = Icons.Default.CheckCircle,
                    onClick = onNavigateToTasks,
                    modifier = Modifier.weight(1f)
                )
                DashboardStatCard(
                    title = "Counter",
                    value = counterState.count.toString(),
                    icon = Icons.Default.Calculate,
                    onClick = onNavigateToCounter,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item(key = "progress_card") {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Overall Completion",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "${(animatedProgress * 100).roundToInt()}%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    LinearProgressIndicator(
                        progress = { animatedProgress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    )
                }
            }
        }

        item(key = "focus_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Priority Focus",
                    style = MaterialTheme.typography.titleLarge
                )
                TextButton(onClick = onNavigateToTasks) {
                    Text("Manage")
                }
            }
        }

        if (priorityTasks.isEmpty()) {
            item(key = "all_caught_up") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.6f)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "All caught up!",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = "You have no pending tasks right now.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        } else {
            items(
                items = priorityTasks,
                key = { it.id }
            ) { task ->
                TaskItemCard(
                    task = task,
                    onToggleComplete = { onToggleTaskCompletion(task.id) },
                    onEditClick = { onEditTaskFromHome(task) },
                    onDeleteClick = { onDeleteTaskFromHome(task) },
                    modifier = Modifier.animateItem()
                )
            }
        }
    }
}

@Composable
private fun DashboardStatCard(
    title: String,
    value: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    CrudandroidNativeTheme {
        HomeScreen(
            profileState = ProfileUiState(),
            tasksState = TasksUiState(tasks = defaultSampleTasks()),
            counterState = CounterUiState(count = 12),
            onNavigateToTasks = {},
            onNavigateToCounter = {},
            onQuickAddTask = {},
            onToggleTaskCompletion = {},
            onEditTaskFromHome = {},
            onDeleteTaskFromHome = {}
        )
    }
}
