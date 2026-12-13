package com.attendify.app.ui.dashboard

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.attendify.app.domain.model.DailyAttendance
import com.attendify.app.domain.model.DashboardStats
import com.attendify.app.domain.model.RecentRecord
import com.attendify.app.domain.model.UserRole
import com.attendify.app.ui.common.UiState
import com.attendify.app.ui.components.ErrorView
import com.attendify.app.ui.components.LoadingView
import com.attendify.app.ui.components.StatCard
import com.attendify.app.ui.components.StatusChip
import com.attendify.app.ui.theme.Blue500
import com.attendify.app.ui.theme.Blue700
import com.attendify.app.ui.theme.StatusColors
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DashboardScreen(role: UserRole, viewModel: DashboardViewModel = viewModel()) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (val s = state) {
        UiState.Loading -> LoadingView()
        is UiState.Error -> ErrorView(s.message, onRetry = viewModel::load)
        is UiState.Success -> DashboardContent(role, s.data)
    }
}

private data class StatItem(
    val title: String,
    val value: Int,
    val icon: ImageVector,
    val color: Color
)

@Composable
private fun DashboardContent(role: UserRole, stats: DashboardStats) {
    val width = LocalConfiguration.current.screenWidthDp
    val columns = if (width >= 600) 3 else 2
    val twoPane = width >= 840

    val items = listOf(
        StatItem("Total students", stats.totalStudents, Icons.Filled.Groups, Blue700),
        StatItem("Total teachers", stats.totalTeachers, Icons.Filled.School, Blue500),
        StatItem("Classrooms", stats.totalClassrooms, Icons.Filled.MeetingRoom, Color(0xFF0891B2)),
        StatItem("Present", stats.present, Icons.Filled.CheckCircle, StatusColors.Present),
        StatItem("Absent", stats.absent, Icons.Filled.Cancel, StatusColors.Absent),
        StatItem("Late", stats.late, Icons.Filled.Schedule, StatusColors.Late)
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        WelcomeBanner(role)

        items.chunked(columns).forEach { rowItems ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                rowItems.forEach {
                    StatCard(it.title, it.value, it.icon, it.color, Modifier.weight(1f))
                }
            }
        }

        if (twoPane) {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OverviewCard(stats, Modifier.weight(1f))
                WeeklyCard(stats.weekly, Modifier.weight(1f))
            }
        } else {
            OverviewCard(stats, Modifier.fillMaxWidth())
            WeeklyCard(stats.weekly, Modifier.fillMaxWidth())
        }

        RecentTable(stats.recent)
    }
}

@Composable
private fun WelcomeBanner(role: UserRole) {
    val today = remember {
        LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, MMM d, yyyy"))
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Brush.horizontalGradient(listOf(Blue700, Blue500)))
            .padding(20.dp)
    ) {
        Column {
            Text(
                "Welcome, ${role.label}",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
            Text(
                "$today - attendance snapshot",
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.85f)
            )
        }
    }
}

@Composable
private fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    ElevatedCard(
        modifier = modifier,
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            content()
        }
    }
}

@Composable
private fun OverviewCard(stats: DashboardStats, modifier: Modifier = Modifier) {
    val total = (stats.present + stats.absent + stats.late).coerceAtLeast(1)
    SectionCard("Today's overview", modifier) {
        StatusBar("Present", stats.present, total, StatusColors.Present)
        StatusBar("Absent", stats.absent, total, StatusColors.Absent)
        StatusBar("Late", stats.late, total, StatusColors.Late)
    }
}

@Composable
private fun StatusBar(label: String, count: Int, total: Int, color: Color) {
    val percent = count * 100 / total
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium)
            Text("$count ($percent%)", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LinearProgressIndicator(
            progress = { count / total.toFloat() },
            color = color,
            trackColor = color.copy(alpha = 0.15f),
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp))
        )
    }
}

@Composable
private fun WeeklyCard(weekly: List<DailyAttendance>, modifier: Modifier = Modifier) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }

    SectionCard("Weekly attendance rate", modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().height(150.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            weekly.forEach { d ->
                val fraction by animateFloatAsState(
                    targetValue = if (started) d.ratePercent / 100f else 0f,
                    animationSpec = tween(800),
                    label = "bar"
                )
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("${d.ratePercent}%", style = MaterialTheme.typography.labelSmall)
                    Spacer(Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp * fraction)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(MaterialTheme.colorScheme.primary)
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(d.day, style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun RecentTable(records: List<RecentRecord>) {
    SectionCard("Recent check-ins", Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            HeaderCell("ID", 1.2f)
            HeaderCell("Student", 1.8f)
            HeaderCell("Time", 1f)
            HeaderCell("Status", 1.2f)
        }
        records.forEachIndexed { i, r ->
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(r.studentId, Modifier.weight(1.2f), style = MaterialTheme.typography.bodySmall)
                Text(r.name, Modifier.weight(1.8f), style = MaterialTheme.typography.bodyMedium)
                Text(r.time, Modifier.weight(1f), style = MaterialTheme.typography.bodySmall)
                Box(Modifier.weight(1.2f)) { StatusChip(r.status) }
            }
            if (i != records.lastIndex) HorizontalDivider()
        }
    }
}

@Composable
private fun RowScope.HeaderCell(text: String, weight: Float) {
    Text(
        text,
        modifier = Modifier.weight(weight),
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )
}