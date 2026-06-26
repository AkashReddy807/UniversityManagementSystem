package com.example.universitymanagementsystem.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "timetable",
    indices = [
        Index(
            value = ["day", "timeSlot", "semester", "classType", "room", "department"],
            unique = true
        )
    ]
)
data class TimetableEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val day: String,
    val timeSlot: String,
    val subject: String,
    val faculty: String,
    val twoSections: Boolean,

    val semester: String,
    val classType: String,
    val room: String,
    val department: String
)
