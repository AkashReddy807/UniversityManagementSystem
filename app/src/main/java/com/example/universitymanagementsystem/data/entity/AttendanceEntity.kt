package com.example.universitymanagementsystem.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "attendance",
    indices = [
        Index(value = ["roll_no", "date", "subject"], unique = true)
    ]
)
data class AttendanceEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val student_name: String,
    val roll_no: String,
    val attendance_status: String, // "present" / "absent"
    val date: String,
    val subject: String,
    val faculty: String,
    val semester: String,
    val classType: String
)
