package com.mypackage.uei_app.ui.screens.app

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mypackage.uei_app.data.models.*
import com.mypackage.uei_app.ui.components.midnight.*
import com.mypackage.uei_app.ui.theme.*
import com.mypackage.uei_app.ui.theme.stitch.*
import com.mypackage.uei_app.ui.viewmodels.TeamUIState
import com.mypackage.uei_app.ui.viewmodels.UserUIState
import kotlinx.serialization.Serializable

@Serializable
object DashTaskUserScreen

enum class ViewMode {
    TOTAL,     // Estadísticas totales del equipo
    MEMBER     // Estadísticas por miembro del equipo
}

data class TaskStats(
    val completedTasks: Int,
    val pendingConfirmation: Int,
    val pending:Int,
    val outOfTime: Int
) {
    val totalTasks: Int get() = completedTasks + pendingConfirmation + pending + outOfTime

    val completedPercentage: Float get() = if (totalTasks > 0) (completedTasks.toFloat() / totalTasks) else 0f
    val notDonePercentage: Float get() = if (totalTasks > 0) (pending.toFloat() / totalTasks) else 0f
    val incompletePercentage: Float get() = if (totalTasks > 0) (outOfTime.toFloat() / totalTasks) else 0f

    val efficiency: Int get() {
        if (totalTasks == 0) return 0
        val onTime = completedTasks
        val total = completedTasks + pendingConfirmation + pending + outOfTime
        return if (total > 0) ((onTime.toFloat() / total) * 100).toInt() else 0
    }
}

data class TeamMember(
    val userId: String,
    val userName: String
)

@Composable
fun DashTaskUser(
    paddingValues: PaddingValues,
    userState: UserUIState,
    teamState: TeamUIState = TeamUIState.NoTeamSelected,
    currentUserId: String = ""
) {
    var viewMode by remember { mutableStateOf(ViewMode.TOTAL) }
    var selectedMember by remember { mutableStateOf<TeamMember?>(null) }
    var showUserSelector by remember { mutableStateOf(false) }

    // Extract user data
    var userPersonalTaskList: List<PersonalTask> = emptyList()
    var userName = ""
    var isOwner = false
    var teamMembers: List<TeamMember> = emptyList()
    var currentTeam: Team? = null

    when (userState) {
        UserUIState.UserNotFound -> {
            Splash(modifier = Modifier.padding(paddingValues))
            return
        }
        is UserUIState.HasTeams -> {
            userPersonalTaskList = userState.user.personalTasks
            userName = userState.user.profile.username
        }
        is UserUIState.NoTeams -> {
            userPersonalTaskList = userState.user.personalTasks
            userName = userState.user.profile.username
        }
    }

    // Extract team data
    when (teamState) {
        TeamUIState.NoTeamSelected -> {
            viewMode = ViewMode.TOTAL
        }
        is TeamUIState.TeamWithTasks -> {
            currentTeam = teamState.team
            isOwner = teamState.team.info.owner == currentUserId
            teamMembers = teamState.team.info.users
                .filter { it.userId != teamState.team.info.owner }
                .map { TeamMember(it.userId, it.userName) }
        }
        is TeamUIState.TeamWithNoTasks -> {
            currentTeam = teamState.team
            isOwner = teamState.team.info.owner == currentUserId
            teamMembers = teamState.team.info.users
                .filter { it.userId != teamState.team.info.owner }
                .map { TeamMember(it.userId, it.userName) }
        }
    }

    // Calculate statistics based on view mode
    val stats = when (viewMode) {
        ViewMode.TOTAL -> {
            // Calculate total team statistics
            if (currentTeam != null) {
                calculateTotalTeamStats(currentTeam.sharedTasks)
            } else {
                TaskStats(0, 0, 0,0)
            }
        }
        ViewMode.MEMBER -> {
            if (selectedMember != null && currentTeam != null) {
                calculateTeamMemberStats(currentTeam.sharedTasks, selectedMember!!.userId)
            } else {
                TaskStats(0, 0, 0,0)
            }
        }
    }

    val displayName = when (viewMode) {
        ViewMode.TOTAL -> "Equipo Completo"
        ViewMode.MEMBER -> selectedMember?.userName ?: "Selecciona un miembro"
    }

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
        color = MaterialTheme.colorScheme.background
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = MaterialTheme.midnightSpacing.space4),
            verticalArrangement = Arrangement.spacedBy(MaterialTheme.midnightSpacing.space4)
        ) {
            // Header
            item {
                Spacer(modifier = Modifier.height(MaterialTheme.midnightSpacing.space2))

                Column(
                    verticalArrangement = Arrangement.spacedBy(MaterialTheme.midnightSpacing.space3)
                ) {
                    Text(
                        text = "Weekly Focus",
                        style = MaterialTheme.typography.displaySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontWeight = FontWeight.ExtraBold
                    )

                    // View Mode Selector
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // Total Tasks Button
                        FilterChip(
                            selected = viewMode == ViewMode.TOTAL,
                            onClick = {
                                viewMode = ViewMode.TOTAL
                                showUserSelector = false
                                selectedMember = null
                            },
                            label = {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Assignment,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text("Tareas Totales", style = MetadataStyle)
                                }
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                            ),
                            shape = RoundedCornerShape(MaterialTheme.midnightRadius.full)
                        )

                        // Member Stats Button (only show if user is owner and has team members)
                        if (isOwner && teamMembers.isNotEmpty()) {
                            FilterChip(
                                selected = viewMode == ViewMode.MEMBER,
                                onClick = {
                                    viewMode = ViewMode.MEMBER
                                    showUserSelector = true
                                },
                                label = {
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Group,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text("Por Miembro", style = MetadataStyle)
                                    }
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.tertiary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onTertiary,
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                shape = RoundedCornerShape(MaterialTheme.midnightRadius.full)
                            )
                        }
                    }
                }
            }

            // User Selector (only show in TEAM mode)
            if (viewMode == ViewMode.MEMBER && isOwner) {
                item {
                    UserSelectorCard(
                        teamMembers = teamMembers,
                        selectedMember = selectedMember,
                        onMemberSelected = { member ->
                            selectedMember = member
                            showUserSelector = false
                        },
                        expanded = showUserSelector,
                        onExpandChange = { showUserSelector = it }
                    )
                }
            }

            // Stats Display (only if we have data to show)
            if (viewMode == ViewMode.TOTAL || (viewMode == ViewMode.MEMBER && selectedMember != null)) {
                // Current User/Member Display
                item {
                    MidnightCard(
                        backgroundColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        elevation = 1.dp
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(MaterialTheme.midnightSpacing.space4),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Avatar
                            MidnightAvatar(
                                initials = displayName.take(2).uppercase(),
                                color = if (viewMode == ViewMode.TOTAL)
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.tertiary,
                                size = 48.dp
                            )

                            Column {
                                Text(
                                    text = displayName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = if (viewMode == ViewMode.TOTAL) "Tareas del Equipo" else "Tareas Asignadas",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }

                // Pie Chart Card
                item {
                    MidnightCard(
                        backgroundColor = MaterialTheme.colorScheme.surfaceContainer,
                        elevation = 4.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(MaterialTheme.midnightSpacing.space6),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(MaterialTheme.midnightSpacing.space5)
                        ) {
                            // Donut Chart
                            DonutChart(
                                stats = stats,
                                modifier = Modifier.size(240.dp)
                            )

                            // Legend
                            Column(
                                verticalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                LegendItem(
                                    color = Green,
                                    label = "${stats.completedTasks} tareas Completadas",
                                    percentage = "${(stats.completedPercentage * 100).toInt()}%"
                                )
                                LegendItem(
                                    color = Amber,
                                    label = "${stats.pending} tareas pendientes",
                                    percentage = "${(stats.notDonePercentage * 100).toInt()}%"
                                )
                                LegendItem(
                                    color = Red,
                                    label = "${stats.outOfTime} tareas vencidass",
                                    percentage = "${(stats.incompletePercentage * 100).toInt()}%"
                                )
                            }
                        }
                    }
                }

                // Metrics Cards
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Efficiency Card
                        MidnightCard(
                            modifier = Modifier.weight(1f),
                            backgroundColor = MaterialTheme.colorScheme.surfaceContainer,
                            elevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(MaterialTheme.midnightSpacing.space4),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.TrendingUp,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Eficiencia",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }

                                Text(
                                    text = "${stats.efficiency}%",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )

                                // Progress bar
                                LinearProgressIndicator(
                                    progress = { stats.efficiency / 100f },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp),
                                    color = MaterialTheme.colorScheme.primary,
                                    trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    strokeCap = StrokeCap.Round
                                )
                            }
                        }

                        // Total Tasks Card
                        MidnightCard(
                            modifier = Modifier.weight(1f),
                            backgroundColor = MaterialTheme.colorScheme.surfaceContainer,
                            elevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier.padding(MaterialTheme.midnightSpacing.space4),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Assignment,
                                        contentDescription = null,
                                        tint = Amber,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Text(
                                        text = "Total",
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.SemiBold,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }

                                Text(
                                    text = "${stats.totalTasks}",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = if (viewMode == ViewMode.TOTAL) "tareas del equipo" else "tareas asignadas",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            // Bottom spacing
            item {
                Spacer(modifier = Modifier.height(MaterialTheme.midnightSpacing.space4))
            }
        }
    }
}

@Composable
fun UserSelectorCard(
    teamMembers: List<TeamMember>,
    selectedMember: TeamMember?,
    onMemberSelected: (TeamMember) -> Unit,
    expanded: Boolean,
    onExpandChange: (Boolean) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    val filteredMembers = remember(searchQuery, teamMembers) {
        if (searchQuery.isEmpty()) {
            teamMembers
        } else {
            teamMembers.filter {
                it.userName.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    MidnightCard(
        backgroundColor = MaterialTheme.colorScheme.surfaceContainer,
        elevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.midnightSpacing.space4),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onExpandChange(!expanded) },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Group,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.tertiary,
                        modifier = Modifier.size(24.dp)
                    )
                    Column {
                        Text(
                            text = selectedMember?.userName ?: "Seleccionar Miembro",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${teamMembers.size} miembros disponibles",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Icon(
                    imageVector = if (expanded) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = if (expanded) "Colapsar" else "Expandir",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Expandable content
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Search field
                    MidnightTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = "Buscar",
                        placeholder = "Escribe el nombre...",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Divider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))

                    // Member list
                    if (filteredMembers.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(MaterialTheme.midnightSpacing.space4),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No se encontraron miembros",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .heightIn(max = 300.dp)
                                .verticalScroll(rememberScrollState())
                        ) {
                            filteredMembers.forEach { member ->
                                MemberItem(
                                    member = member,
                                    isSelected = member.userId == selectedMember?.userId,
                                    onClick = { onMemberSelected(member) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MemberItem(
    member: TeamMember,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(MaterialTheme.midnightRadius.lg),
        color = if (isSelected)
            MaterialTheme.colorScheme.tertiaryContainer
        else
            MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(MaterialTheme.midnightSpacing.space3),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Avatar
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            if (isSelected)
                                MaterialTheme.colorScheme.tertiary
                            else
                                MaterialTheme.colorScheme.primary
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = member.userName.take(2).uppercase(),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isSelected)
                            MaterialTheme.colorScheme.onTertiary
                        else
                            MaterialTheme.colorScheme.onPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Text(
                    text = member.userName,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isSelected)
                        MaterialTheme.colorScheme.onTertiaryContainer
                    else
                        MaterialTheme.colorScheme.onSurface,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            }

            if (isSelected) {
                Icon(
                    imageVector = Icons.Filled.Check,
                    contentDescription = "Seleccionado",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}


// Helper function to calculate total team statistics from all shared tasks
fun calculateTotalTeamStats(tasks: List<SharedTask>): TaskStats {
    val completedTasks = tasks.count {
        it.sharedTaskStatus == SharedTaskStatus.DONE
    }
    val pendingCOnfirmationTasks = tasks.count {
        it.sharedTaskStatus == SharedTaskStatus.PENDING_CONFIRMATION
    }
    val pendingTasks = tasks.count {
        it.sharedTaskStatus == SharedTaskStatus.PENDING
    }

    val outOfTimeTasks = tasks.count{
        it.sharedTaskStatus == SharedTaskStatus.OUT_OF_TIME
    }
    println("${completedTasks},${pendingCOnfirmationTasks},${pendingTasks},${outOfTimeTasks}")
    return TaskStats(
        completedTasks = completedTasks,
        pending = pendingTasks+pendingCOnfirmationTasks,
        pendingConfirmation = 0,
        outOfTime = outOfTimeTasks
    )
}

// Helper function to calculate team member statistics from shared tasks
fun calculateTeamMemberStats(tasks: List<SharedTask>, userId: String): TaskStats {
    val userTasks = tasks.filter { it.issuedTo.userId == userId }

    val completedTasks = userTasks.count {
        it.sharedTaskStatus == SharedTaskStatus.DONE
    }
    val pendingCOnfirmationTasks = userTasks.count {
        it.sharedTaskStatus == SharedTaskStatus.PENDING_CONFIRMATION
    }
    val pendingTasks = userTasks.count {
        it.sharedTaskStatus == SharedTaskStatus.PENDING
    }

    val outOfTimeTasks = userTasks.count{
        it.sharedTaskStatus == SharedTaskStatus.OUT_OF_TIME
    }

    return TaskStats(
        completedTasks = completedTasks,
        pending = pendingTasks+pendingCOnfirmationTasks, //TODO(REMOVE THIS IN THE  FUTURE)
        pendingConfirmation = 0,
        outOfTime = outOfTimeTasks
    )
}

@Composable
fun DonutChart(
    stats: TaskStats,
    modifier: Modifier = Modifier
) {
    val animatedProgress = remember { Animatable(0f) }

    LaunchedEffect(stats) {
        animatedProgress.snapTo(0f)
        animatedProgress.animateTo(
            targetValue = 1f,
            animationSpec = tween(
                durationMillis = 1000,
                easing = FastOutSlowInEasing
            )
        )
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Donut Chart Canvas
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 32.dp.toPx()
            val radius = (size.minDimension - strokeWidth) / 2
            val topLeft = Offset(
                x = (size.width - radius * 2) / 2,
                y = (size.height - radius * 2) / 2
            )

            val chartSize = Size(radius * 2, radius * 2)

            var currentAngle = -90f
            val progress = animatedProgress.value

            // Draw completed tasks (green)
            if (stats.completedPercentage > 0) {
                val sweepAngle = 360f * stats.completedPercentage * progress
                drawArc(
                    color = Green,
                    startAngle = currentAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = chartSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                currentAngle += sweepAngle
            }

            // Draw late tasks (yellow/amber)
            if (stats.notDonePercentage > 0) {
                val sweepAngle = 360f * stats.notDonePercentage * progress
                drawArc(
                    color = Amber,
                    startAngle = currentAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = chartSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
                currentAngle += sweepAngle
            }

            // Draw incomplete tasks (red)
            if (stats.incompletePercentage > 0) {
                val sweepAngle = 360f * stats.incompletePercentage * progress
                drawArc(
                    color = Red,
                    startAngle = currentAngle,
                    sweepAngle = sweepAngle,
                    useCenter = false,
                    topLeft = topLeft,
                    size = chartSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        // Center text
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = stats.totalTasks.toString(),
                style = MaterialTheme.typography.displayLarge,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 48.sp
            )
            Text(
                text = "total tasks",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
            )
        }
    }
}

@Composable
fun LegendItem(
    color: Color,
    label: String,
    percentage: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(color, RoundedCornerShape(4.dp))
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
        }

        Text(
            text = percentage,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(
    showBackground = true,
    showSystemUi = true,
    uiMode = android.content.res.Configuration.UI_MODE_NIGHT_YES
)
@Composable
fun DashTaskUserPreview() {
    MidnightArchitectTheme(darkTheme = true) {
        val mockPersonalTasks = listOf(
            PersonalTask(
                taskId = "1",
                taskName = "Tarea completada 1",
                taskDescription = "Desc",
                personalTaskStatus = PersonalTaskStatus.DONE,
                createdAt = System.currentTimeMillis() - 86400000,
                deadLine = System.currentTimeMillis() + 86400000,
                tags = listOf(Tag("Project", "11111"))
            ),
            PersonalTask(
                taskId = "2",
                taskName = "Tarea completada tardía",
                taskDescription = "Desc",
                personalTaskStatus = PersonalTaskStatus.DONE,
                createdAt = System.currentTimeMillis() - 172800000,
                deadLine = System.currentTimeMillis() - 86400000,
                tags = listOf(Tag("Late", "55555"))
            ),
            PersonalTask(
                taskId = "3",
                taskName = "Tarea pendiente",
                taskDescription = "Desc",
                personalTaskStatus = PersonalTaskStatus.PENDING,
                createdAt = System.currentTimeMillis(),
                deadLine = System.currentTimeMillis() + 86400000,
                tags = listOf(Tag("Todo", "99999"))
            )
        )

        val mockSharedTasks = listOf(
            SharedTask(
                taskId = "s1",
                taskName = "Tarea compartida 1",
                taskDescription = "Desc",
                issuedBy = UserIndex("owner1", "Owner"),
                issuedTo = UserIndex("user1", "Juan Pérez"),
                createdAt = System.currentTimeMillis(),
                deadLine = System.currentTimeMillis() + 86400000,
                sharedTaskStatus = SharedTaskStatus.DONE,
                lastTimeModified = System.currentTimeMillis(),
                denialReason = "",
                tags = listOf(Tag("Team", "11111"))
            ),
            SharedTask(
                taskId = "s2",
                taskName = "Tarea compartida 2",
                taskDescription = "Desc",
                issuedBy = UserIndex("owner1", "Owner"),
                issuedTo = UserIndex("user1", "Juan Pérez"),
                createdAt = System.currentTimeMillis(),
                deadLine = System.currentTimeMillis() + 86400000,
                sharedTaskStatus = SharedTaskStatus.PENDING,
                lastTimeModified = System.currentTimeMillis(),
                denialReason = "",
                tags = listOf(Tag("Team", "22222"))
            )
        )

        val mockTeamInfo = TeamInfo(
            teamId = "team1",
            teamName = "Equipo de Desarrollo",
            owner = "owner1",
            users = listOf(
                TeamInfo.User("owner1", "Admin"),
                TeamInfo.User("user1", "Juan Pérez"),
                TeamInfo.User("user2", "María García")
            )
        )

        val mockTeam = Team(
            info = mockTeamInfo,
            sharedTasks = mockSharedTasks
        )

        val mockUser = User(
            profile = UserProfile(
                userId = "owner1",
                username = "Admin",
                teams = listOf(
                    UserProfile.Team("team1", "Equipo de Desarrollo", owner = true)
                )
            ),
            personalTasks = mockPersonalTasks
        )

        DashTaskUser(
            paddingValues = PaddingValues(0.dp),
            userState = UserUIState.HasTeams(user = mockUser),
            teamState = TeamUIState.TeamWithTasks(team = mockTeam),
            currentUserId = "owner1"
        )
    }
}
