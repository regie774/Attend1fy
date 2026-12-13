package com.attendify.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.MeetingRoom
import androidx.compose.material.icons.filled.School
import androidx.compose.ui.graphics.vector.ImageVector
import com.attendify.app.domain.model.UserRole

enum class Section(
    val route: String,
    val title: String,
    val icon: ImageVector,
    val comingIn: String
) {
    DASHBOARD("dashboard", "Dashboard", Icons.Filled.Dashboard, "Phase 1"),
    STUDENTS("students", "Students", Icons.Filled.Groups, "Phase 2"),
    TEACHERS("teachers", "Teachers", Icons.Filled.School, "Phase 2"),
    CLASSES("classes", "Classes", Icons.Filled.MeetingRoom, "Phase 3"),
    ATTENDANCE("attendance", "Attendance", Icons.Filled.HowToReg, "Phase 4"),
    REPORTS("reports", "Reports", Icons.Filled.Assessment, "Phase 7");

    companion object {
        fun forRole(role: UserRole): List<Section> = when (role) {
            UserRole.ADMIN -> listOf(DASHBOARD, STUDENTS, TEACHERS, CLASSES, REPORTS)
            UserRole.TEACHER -> listOf(DASHBOARD, ATTENDANCE, CLASSES, REPORTS)
            UserRole.STUDENT -> listOf(DASHBOARD, ATTENDANCE)
        }
    }
}