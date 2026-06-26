package com.example.universitymanagementsystem.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.universitymanagementsystem.data.entity.FacultyAssignmentEntity

@Dao
interface FacultyAssignmentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(entity: FacultyAssignmentEntity)

    @Query("""
        SELECT subject FROM faculty_assignments
        WHERE semester = :semester
        AND classType = :classType
        AND room = :room
        AND department = :department
        ORDER BY subject
    """)
    suspend fun getAssignedSubjects(
        semester: String,
        classType: String,
        room: String,
        department: String
    ): List<String>

    @Query("""
        SELECT * FROM faculty_assignments
        WHERE semester = :semester
        AND classType = :classType
        AND room = :room
        AND department = :department
    """)
    suspend fun getAssignments(
        semester: String,
        classType: String,
        room: String,
        department: String
    ): List<FacultyAssignmentEntity>

    @Query("""
        DELETE FROM faculty_assignments
        WHERE semester = :semester
        AND classType = :classType
        AND room = :room
        AND department = :department
    """)
    suspend fun clearAssignments(
        semester: String,
        classType: String,
        room: String,
        department: String
    )

    @Query("""
        SELECT subject FROM faculty_assignments
        WHERE (faculty1 LIKE '%' || :faculty || '%'
               OR faculty2 LIKE '%' || :faculty || '%')
        AND semester = :semester
        AND classType = :classType
        LIMIT 1
    """)
    suspend fun getFacultySubject(
        faculty: String,
        semester: String,
        classType: String
    ): String?

    // 🔧 ADD THIS: existence check
    @Query("""
        SELECT COUNT(*) FROM faculty_assignments
        WHERE subject = :subject
        AND semester = :semester
        AND classType = :classType
        AND room = :room
        AND department = :department
    """)
    suspend fun assignmentExists(
        subject: String,
        semester: String,
        classType: String,
        room: String,
        department: String
    ): Int
}

