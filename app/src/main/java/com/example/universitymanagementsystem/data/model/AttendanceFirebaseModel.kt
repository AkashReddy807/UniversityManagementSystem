package com.example.universitymanagementsystem.data.model

data class AttendanceFirebaseModel(
    val student_name: String = "",
    val roll_no: String = "",
    val attendance_status: String = "", // present / absent
    val date: String = "",
    val subject: String = "",
    val faculty: String = "",
    val semester: String = "",
    val classType: String = "",
    val room: String = ""
)
