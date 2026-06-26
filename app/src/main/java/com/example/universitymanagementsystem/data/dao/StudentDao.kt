package com.example.universitymanagementsystem.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.universitymanagementsystem.data.entity.StudentEntity

@Dao
interface StudentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity)

    // ✅ LOGIN VALIDATION
    @Query(
        "SELECT * FROM students WHERE rollNumber = :rollNumber AND password = :password LIMIT 1"
    )
    suspend fun loginStudent(
        rollNumber: String,
        password: String
    ): StudentEntity?
    // ✅ FETCH STUDENT BY ROLL (for Biometric Attendance)
    @Query("SELECT * FROM students WHERE rollNumber = :roll LIMIT 1")
    suspend fun getStudentByRoll(roll: String): StudentEntity?
}
