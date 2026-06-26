package com.example.universitymanagementsystem.data.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "subjects",
    indices = [
        Index(
            value = ["subjectName", "department", "classType", "semester", "room"],
            unique = true
        )
    ]
)
data class SubjectEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val subjectName: String,
    val department: String,
    val classType: String,
    val semester: String,
    val room: String
)
