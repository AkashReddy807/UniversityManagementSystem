package com.example.universitymanagementsystem.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.universitymanagementsystem.data.entity.SubjectEntity

@Dao
interface SubjectDao {


    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSubject(subject: SubjectEntity)


    @Query("""
    SELECT COUNT(*) FROM subjects
    WHERE subjectName = :subjectName
    AND department = :department
    AND classType = :classType
    AND semester = :semester
    AND room = :room
""")
    suspend fun subjectExists(
        subjectName: String,
        department: String,
        classType: String,
        semester: String,
        room: String
    ): Int
    @Query("""
        SELECT subjectName FROM subjects
        WHERE department = :department
        AND classType = :classType
        AND semester = :semester
        AND room = :room
        ORDER BY subjectName
    """)
    suspend fun getSubjectNames(
        department: String,
        classType: String,
        semester: String,
        room: String
    ): List<String>
    @Query("""
        SELECT subjectName FROM subjects
        WHERE semester = :semester
        AND classType = :classType
        AND room = :room
        AND department = :department
    """)
    suspend fun getSubjects(
        semester: String,
        classType: String,
        room: String,
        department: String
    ): List<String>

    @Query("""
        DELETE FROM subjects
        WHERE semester = :semester
        AND classType = :classType
        AND room = :room
        AND department = :department
    """)
    suspend fun deleteSubjects(
        semester: String,
        classType: String,
        room: String,
        department: String
    )
    @Query("""
    DELETE FROM subjects
    WHERE department = :department
    AND classType = :classType
    AND semester = :semester
    AND room = :room
""")
    suspend fun clearSubjectsForClass(
        department: String,
        classType: String,
        semester: String,
        room: String
    )
    @Query("""
    SELECT subjectName FROM subjects
    WHERE semester = :semester
      AND classType = :classType
      AND room = :room
      AND department = :department
""")
    suspend fun getAllSubjects(
        semester: String,
        classType: String,
        room: String,
        department: String
    ): List<String>

}
