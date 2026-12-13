package com.attendify.app.ui.components

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.attendify.app.domain.model.AttendanceStatus
import com.attendify.app.ui.theme.StatusColors

@Composable
fun StatusChip(status: AttendanceStatus, modifier: Modifier = Modifier) {
    val (label, color) = when (status) {
        AttendanceStatus.PRESENT -> "Present" to StatusColors.Present
        AttendanceStatus.ABSENT -> "Absent" to StatusColors.Absent
        AttendanceStatus.LATE -> "Late" to StatusColors.Late
        AttendanceStatus.EXCUSED -> "Excused" to StatusColors.Excused
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.15f)
    ) {
        Text(
            text = label,
            color = color,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}