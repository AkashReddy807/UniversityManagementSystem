package com.example.universitymanagementsystem.data.firebase

data class FacultyAssignmentFirebaseModel(
    val subject: String = "",
    val faculty1: String = "",
    val faculty2: String? = null,
    val semester: String = "",
    val classType: String = "",
    val room: String = "",
    val department: String = "",
    val isLab: Boolean = false
)
