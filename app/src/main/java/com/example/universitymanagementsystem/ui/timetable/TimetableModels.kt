package com.example.universitymanagementsystem.ui.timetable


data class DayTimetable(
    val day: String,
    val slots: List<TimetableSlot>
)

data class TimetableSlot(
    val day: String,
    val time: String,
    val subject: String = "Select Subject",
    val twoSections: Boolean = false,
    val disabled: Boolean = false
)