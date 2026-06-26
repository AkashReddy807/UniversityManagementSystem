package com.example.universitymanagementsystem.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "semester_dates",
    indices = [
        Index(
            value = ["semester", "classType", "room", "department"],
            unique = true
        )
    ]
)
data class SemesterEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val semester: String,      // e.g. "2024-1"
    val classType: String,     // e.g. "CSE-A"
    val room: String,          // e.g. "Room-101"
    val department: String,    // e.g. "CSE"

    val startDate: String?,    // yyyy-MM-dd
    val endDate: String?       // yyyy-MM-dd (null until ended)
)
