package com.example.universitymanagementsystem.data.model

data class SemesterFirebaseModel(
    val semester: String = "",
    val classType: String = "",
    val room: String = "",
    val department: String = "",
    val startDate: String? = null,
    val endDate: String? = null
)
