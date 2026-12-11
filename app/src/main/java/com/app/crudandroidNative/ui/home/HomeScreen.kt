package com.app.crudandroidNative.ui.home

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PendingActions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.app.crudandroidNative.data.Task
import com.app.crudandroidNative.data.defaultSampleTasks
import com.app.crudandroidNative.ui.counter.CounterUiState
import com.app.crudandroidNative.ui.profile.ProfileUiState
import com.app.crudandroidNative.ui.tasks.TaskItemCard
import com.app.crudandroidNative.ui.tasks.TasksUiState
import com.app.crudandroidNative.ui.theme.AppTheme
import com.app.crudandroidNative.ui.theme.CrudandroidNativeTheme
import com.app.crudandroidNative.ui.theme.PriorityMediumColor
import com.app.crudandroidNative.ui.theme.SuccessColor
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
    onEditTaskFromHome: (Task) -> Unit,
    onDeleteTaskFromHome: (Task) -> Unit,
    modifier: Modifier = Modifier
) {
    val priorityTasks = tasksState.tasks
        .filter { !it.isCompleted }
        .sortedWith(
            compareByDescending<Task> { it.priority.sortWeight }
                .thenByDescending { it.createdAt }
        )
        .take(3)

    val animatedProgress by animateFloatAsState(
        targetValue = tasksState.completionProgress,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "home_progress_ring"
    )

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "hero_banner") {
            HeroProductivityCard(
                profileState = profileState,
                completedCount = tasksState.completedCount,
                totalCount = tasksState.totalCount,
                progress = animatedProgress,
                onQuickAddTask = onQuickAddTask,
                onNavigateToTasks = onNavigateToTasks
            )
        }

        item(key = "bento_metrics") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BentoMetricCard(
                    title = "Pending",
                    value = tasksState.activeCount.toString(),
                    icon = Icons.Rounded.PendingActions,
                    accentColor = PriorityMediumColor,
                    onClick = onNavigateToTasks,
                    modifier = Modifier.weight(1f)
                )
                BentoMetricCard(
                    title = "Done",
                    value = tasksState.completedCount.toString(),
                    icon = Icons.Rounded.CheckCircle,
                    accentColor = SuccessColor,
                    onClick = onNavigateToTasks,
                    modifier = Modifier.weight(1f)
                )
                BentoMetricCard(
                    title = "Counter",
                    value = counterState.count.toString(),
                    icon = Icons.Rounded.Calculate,
                    accentColor = MaterialTheme.colorScheme.primary,
                    onClick = onNavigateToCounter,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item(key = "focus_header") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "UP NEXT",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Priority Focus",
                        style = MaterialTheme.typography.titleLarge
                    )
                }
                TextButton(onClick = onNavigateToTasks) {
                    Text("See All")
                    Spacer(modifier = Modifier.width(4.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        if (priorityTasks.isEmpty()) {
            item(key = "all_caught_up") {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, AppTheme.extended.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "All caught up!",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "You have zero pending tasks right now.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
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
private fun HeroProductivityCard(
    profileState: ProfileUiState,
    completedCount: Int,
    totalCount: Int,
    progress: Float,
    onQuickAddTask: () -> Unit,
    onNavigateToTasks: () -> Unit
) {
    val percent = (progress * 100).roundToInt()

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(AppTheme.extended.heroBrush)
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            drawCircle(
                color = Color.White.copy(alpha = 0.08f),
                radius = size.height * 0.58f,
                center = Offset(size.width * 0.9f, size.height * 0.15f)
            )
            drawCircle(
                color = Color(0xFF38BDF8).copy(alpha = 0.12f),
                radius = size.height * 0.42f,
                center = Offset(size.width * 0.12f, size.height * 0.96f)
            )
        }

        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.White.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF34D399)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = profileState.initials,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFF06281E)
                                )
                            }
                            Text(
                                text = profileState.savedRole,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.92f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text(
                        text = "Hello, ${profileState.savedName}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (totalCount == 0) "Create a task to get started"
                        else "$completedCount of $totalCount tasks completed",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.78f)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier.size(76.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 7.dp.toPx()
                        drawArc(
                            color = Color.White.copy(alpha = 0.18f),
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = Color(0xFF34D399),
                            startAngle = -90f,
                            sweepAngle = 360f * progress,
                            useCenter = false,
                            style = Stroke(width = stroke, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$percent%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Text(
                            text = "DONE",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onQuickAddTask,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color.White,
                        contentColor = Color(0xFF1E1B4B)
                    )
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Task", fontWeight = FontWeight.SemiBold)
                }

                Surface(
                    onClick = onNavigateToTasks,
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "Workspace",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BentoMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, AppTheme.extended.cardBorder),
        shadowElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(19.dp)
                )
            }
            Column {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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
            counterState = CounterUiState(count = 15),
            onNavigateToTasks = {},
            onNavigateToCounter = {},
            onQuickAddTask = {},
            onToggleTaskCompletion = {},
            onEditTaskFromHome = {},
            onDeleteTaskFromHome = {}
        )
    }
}
