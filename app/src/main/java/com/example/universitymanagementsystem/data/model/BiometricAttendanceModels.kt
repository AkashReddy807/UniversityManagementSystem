package com.example.universitymanagementsystem.data.model

data class BiometricAttendanceSummary(
    val subject: String,
    val attended: Int,
    val total: Int,
    val percentage: Int,
    val faculty: String
)

data class BiometricAttendanceDetail(
    val date: String,
    val status: String
)
