package com.example.universitymanagementsystem.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "biometric_attendance",
    indices = [
        Index(
            value = ["roll", "date", "semester", "classType", "subject"],
            unique = true
        )
    ]
)
data class BiometricAttendanceEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val roll: String,
    val studentName: String,
    val faculty: String,
    val date: String,
    val semester: String,
    val classType: String,
    val subject: String, // 🔹 Added subject
    val status: String = "P"
)
