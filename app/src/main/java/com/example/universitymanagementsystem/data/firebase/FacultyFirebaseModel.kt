package com.example.universitymanagementsystem.data.firebase

data class FacultyFirebaseModel(
    val facultyId: String = "",
    val name: String = "",
    val email: String = "",
    val department: String = "",
    val password: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
