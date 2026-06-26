package com.example.universitymanagementsystem.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.universitymanagementsystem.data.entity.FacultyEntity

@Dao
interface FacultyDao {

    // ✅ Insert faculty (for signup)
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertFaculty(faculty: FacultyEntity)

    // ✅ Login validation (OFFLINE)
    @Query(
        """
        SELECT * FROM faculty_table
        WHERE LOWER(email) = LOWER(:email)
        AND password = :password
        LIMIT 1
        """
    )
    suspend fun loginFaculty(
        email: String,
        password: String
    ): FacultyEntity?

    // ✅ DUPLICATE CHECK (THIS FIXES YOUR ERROR)
    @Query(
        """
        SELECT * FROM faculty_table
        WHERE LOWER(email) = LOWER(:email)
        LIMIT 1
        """
    )
    suspend fun getFacultyByEmail(email: String): FacultyEntity?

    // ✅ Get faculty names (dropdown / timetable)
    @Query(
        """
        SELECT name FROM faculty_table
        ORDER BY name
        """
    )
    suspend fun getFacultyNames(): List<String>
}
