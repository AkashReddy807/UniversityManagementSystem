package com.example.universitymanagementsystem.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "timetable_log")
data class TimetableLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val semester: String,
    val classType: String,
    val room: String,
    val department: String
)
