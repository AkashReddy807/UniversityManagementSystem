package com.example.universitymanagementsystem.data.model

data class AttendanceSummary(
    val subject: String,
    val faculty: String,
    val attended: Int,
    val total: Int
) {
    val percentage: Int
        get() = if (total == 0) 0 else (attended * 100) / total
}
