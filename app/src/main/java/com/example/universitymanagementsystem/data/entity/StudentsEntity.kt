package com.example.universitymanagementsystem.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "student_list")
data class StudentsEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val name: String,
    val roll: String,

    val semester: String,
    val classType: String,
    val room: String,
    val department: String
)
