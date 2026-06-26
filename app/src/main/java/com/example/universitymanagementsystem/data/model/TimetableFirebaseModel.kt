package com.example.universitymanagementsystem.data.model

data class TimetableFirebaseModel(
    val day: String = "",
    val timeSlot: String = "",
    val subject: String = "",
    val faculty: String = "",
    val twoSections: Boolean = false,

    val semester: String = "",
    val classType: String = "",
    val room: String = "",
    val department: String = ""
)
