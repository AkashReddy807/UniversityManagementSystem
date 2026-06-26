package com.example.universitymanagementsystem.data.repository

import com.example.universitymanagementsystem.data.dao.StudentDao
import com.example.universitymanagementsystem.data.entity.StudentEntity
import com.example.universitymanagementsystem.data.model.StudentsAuthFirebaseModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class StudentRepository(
    private val dao: StudentDao
) {
    private val firestore = FirebaseFirestore.getInstance()
    private val collection = firestore.collection("students")

    /* ---------- REGISTER ---------- */
    suspend fun registerStudent(student: StudentEntity): Result<Unit> {
        return try {
            // 1️⃣ ROOM
            dao.insertStudent(student)

            // 2️⃣ FIREBASE
            collection.document(student.rollNumber)
                .set(
                    StudentsAuthFirebaseModel(
                        name = student.name,
                        rollNumber = student.rollNumber,
                        email = student.email,
                        department = student.department,
                        course = student.course,
                        yearSem = student.yearSem,
                        password = student.password
                    )
                )
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    suspend fun loginStudent(
        roll: String,
        password: String
    ): StudentEntity? {

        // 1️⃣ Try local first
        val local = dao.loginStudent(roll, password)
        if (local != null) return local

        // 2️⃣ If not found, sync from Firebase
        syncFromFirebase()

        // 3️⃣ Try again after sync
        return dao.loginStudent(roll, password)
    }
    suspend fun isStudentExists(roll: String): Boolean {

        // 1️⃣ Check Room
        if (dao.getStudentByRoll(roll) != null) return true

        // 2️⃣ Check Firebase
        return try {
            val snapshot = collection
                .document(roll)
                .get()
                .await()

            snapshot.exists()
        } catch (e: Exception) {
            false
        }
    }

    /* ---------- SYNC FIREBASE → ROOM ---------- */
    suspend fun syncFromFirebase() {
        val snapshot = collection.get().await()

        snapshot.documents.forEach { doc ->
            val model = doc.toObject(StudentsAuthFirebaseModel::class.java)
                ?: return@forEach

            dao.insertStudent(
                StudentEntity(
                    name = model.name,
                    rollNumber = model.rollNumber,
                    email = model.email,
                    department = model.department,
                    course = model.course,
                    yearSem = model.yearSem,
                    password = model.password
                )
            )
        }
    }

}
