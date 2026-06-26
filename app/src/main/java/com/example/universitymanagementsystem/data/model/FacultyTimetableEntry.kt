package com.example.universitymanagementsystem.data.model

data class FacultyTimetableEntry(
    val day: String,
    val timeSlot: String,
    val subject: String,
    val semester: String,
    val classType: String,
    val room: String,
    val twoSections: Boolean,
    val department: String
)
