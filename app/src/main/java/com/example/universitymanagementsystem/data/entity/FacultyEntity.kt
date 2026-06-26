package com.example.universitymanagementsystem.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "faculty_table")
data class FacultyEntity(

    @PrimaryKey
    val facultyId: String,   // ✅ STRING PRIMARY KEY

    val name: String,
    val email: String,
    val department: String,
    val password: String
)
