package com.example.universitymanagementsystem.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "students",
    indices = [Index(value = ["rollNumber"], unique = true)]
)
data class StudentEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    val rollNumber: String,
    val email: String,
    val department: String,
    val course: String,
    val yearSem: String,
    val password: String
)
