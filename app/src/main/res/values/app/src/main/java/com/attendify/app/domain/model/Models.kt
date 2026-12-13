package com.attendify.app.domain.model

enum class UserRole(val label: String, val shortLabel: String) {
    ADMIN("Administrator", "Admin"),
    TEACHER("Teacher", "Teacher"),
    STUDENT("Student", "Student")
}

enum class AttendanceStatus { PRESENT, ABSENT, LATE, EXCUSED }

data class DailyAttendance(val day: String, val ratePercent: Int)

data class RecentRecord(
    val studentId: String,
    val name: String,
    val time: String,
    val status: AttendanceStatus
)

data class DashboardStats(
    val totalStudents: Int,
    val totalTeachers: Int,
    val totalClassrooms: Int,
    val present: Int,
    val absent: Int,
    val late: Int,
    val weekly: List<DailyAttendance>,
    val recent: List<RecentRecord>
)