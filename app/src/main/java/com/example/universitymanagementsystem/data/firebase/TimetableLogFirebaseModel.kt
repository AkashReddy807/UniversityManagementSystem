package com.example.universitymanagementsystem.data.model

/**
 * Firebase model for timetable log
 * Used ONLY for Firestore
 */
data class TimetableLogFirebaseModel(
    val semester: String = "",
    val classType: String = "",
    val room: String = "",
    val department: String = ""
)
