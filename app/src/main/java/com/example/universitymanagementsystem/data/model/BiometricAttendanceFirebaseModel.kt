package com.example.universitymanagementsystem.data.model

data class BiometricAttendanceFirebaseModel(
    val roll: String = "",
    val studentName: String = "",
    val faculty: String = "",
    val date: String = "",
    val semester: String = "",
    val classType: String = "",
    val subject: String = "", // 🔹 Added subject
    val status: String = "P"
)
