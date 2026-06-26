package com.example.universitymanagementsystem.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.universitymanagementsystem.data.entity.BiometricAttendanceEntity

@Dao
interface BiometricAttendanceDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: BiometricAttendanceEntity)

    @Query("""
        SELECT * FROM biometric_attendance
        WHERE roll = :roll
        ORDER BY date DESC
    """)
    suspend fun getAllForStudent(roll: String): List<BiometricAttendanceEntity>

    @Query("""
        SELECT * FROM biometric_attendance
        WHERE roll = :roll AND subject = :subject
        ORDER BY date ASC
    """)
    suspend fun getDetailsForStudent(
        roll: String,
        subject: String
    ): List<BiometricAttendanceEntity>

    @Query("""
        DELETE FROM biometric_attendance
        WHERE roll = :roll
    """)
    suspend fun clearAllForStudent(roll: String)

    @Query("""
        DELETE FROM biometric_attendance 
        WHERE date = :date AND semester = :semester AND classType = :classType AND subject = :subject
    """)
    suspend fun deleteForSession(date: String, semester: String, classType: String, subject: String)

    @Query("""
        SELECT * FROM biometric_attendance 
        WHERE roll = :roll 
        AND date = :date 
        AND semester = :semester 
        AND classType = :classType 
        AND subject = :subject
        LIMIT 1
    """)
    suspend fun getOne(
        roll: String,
        date: String,
        semester: String,
        classType: String,
        subject: String
    ): BiometricAttendanceEntity?

    @Query("""
    SELECT * FROM biometric_attendance
    WHERE date = :date
      AND semester = :semester
      AND classType = :classType
      AND subject = :subject
    ORDER BY id DESC
""")
    suspend fun getForSession(
        date: String,
        semester: String,
        classType: String,
        subject: String
    ): List<BiometricAttendanceEntity>

    @Query("""
        SELECT EXISTS(
            SELECT 1 FROM biometric_attendance
            WHERE roll = :roll
              AND date = :date
              AND semester = :semester
              AND classType = :classType
              AND subject = :subject
        )
    """)
    suspend fun exists(
        roll: String,
        date: String,
        semester: String,
        classType: String,
        subject: String
    ): Boolean

    @Query("""
        DELETE FROM biometric_attendance
        WHERE date = :date
          AND semester = :semester
          AND classType = :classType
          AND subject = :subject
    """)
    suspend fun clearForSession(
        date: String,
        semester: String,
        classType: String,
        subject: String
    )

}
