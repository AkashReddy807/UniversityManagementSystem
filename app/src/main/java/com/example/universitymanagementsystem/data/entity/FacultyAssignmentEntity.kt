package com.example.universitymanagementsystem.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "faculty_assignments",
    indices = [
        Index(
            value = ["subject", "semester", "classType", "room", "department"],
            unique = true
        )
    ]
)
data class FacultyAssignmentEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val subject: String,
    val faculty1: String,
    val faculty2: String? = null,
    val semester: String,
    val classType: String,
    val room: String,
    val department: String,

    val isLab: Boolean
)
