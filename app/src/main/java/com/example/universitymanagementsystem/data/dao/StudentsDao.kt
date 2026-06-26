package com.example.universitymanagementsystem.data.dao

import androidx.room.*
import com.example.universitymanagementsystem.data.entity.StudentsEntity

@Dao
interface StudentsDao {

    @Query("""
        SELECT * FROM student_list
        WHERE semester = :semester
          AND classType = :classType
          AND room = :room
          AND department = :department
        ORDER BY roll
    """)
    suspend fun getStudents(
        semester: String,
        classType: String,
        room: String,
        department: String
    ): List<StudentsEntity>

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertStudent(student: StudentsEntity)

    @Delete
    suspend fun deleteStudent(student: StudentsEntity)

    /* 🔴 REQUIRED FOR SAVE BUTTON */
    @Query("""
        DELETE FROM student_list
        WHERE semester = :semester
          AND classType = :classType
          AND room = :room
          AND department = :department
    """)
    suspend fun clearStudents(
        semester: String,
        classType: String,
        room: String,
        department: String
    )

    @Query("""
        SELECT COUNT(*) FROM student_list
        WHERE semester = :semester
          AND classType = :classType
          AND room = :room
          AND department = :department
    """)
    suspend fun getStudentCount(
        semester: String,
        classType: String,
        room: String,
        department: String
    ): Int

    @Query("""
        SELECT COUNT(*) FROM student_list
        WHERE roll = :roll
          AND semester = :semester
          AND classType = :classType
          AND room = :room
          AND department = :department
    """)
    suspend fun isDuplicateRoll(
        roll: String,
        semester: String,
        classType: String,
        room: String,
        department: String
    ): Int

    @Query("""
        DELETE FROM student_list
        WHERE roll = :roll
          AND semester = :semester
          AND classType = :classType
          AND room = :room
          AND department = :department
    """)
    suspend fun deleteStudent(
        roll: String,
        semester: String,
        classType: String,
        room: String,
        department: String
    )

    @Query("""
    SELECT * FROM student_list
    WHERE semester = :semester
      AND classType = :classType
      AND room = :room
    ORDER BY roll
""")

    suspend fun getStudentsForAttendance(
        semester: String,
        classType: String,
        room: String
    ): List<StudentsEntity>


}
