package com.example.universitymanagementsystem.data.repository

import com.example.universitymanagementsystem.data.dao.FacultyDao
import com.example.universitymanagementsystem.data.entity.FacultyEntity
import com.example.universitymanagementsystem.data.firebase.FacultyFirebaseModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class FacultyRepository(
    private val facultyDao: FacultyDao
) {

    private val firestore = FirebaseFirestore.getInstance()
    private val facultyCollection = firestore.collection("faculty")

    /* ---------- SIGNUP ---------- */
    suspend fun registerFaculty(faculty: FacultyEntity): Result<Unit> {
        return try {
            // 1️⃣ Save OFFLINE (Room)
            facultyDao.insertFaculty(faculty)

            // 2️⃣ Save ONLINE (Firebase)
            val firebaseFaculty = FacultyFirebaseModel(
                facultyId = faculty.facultyId,
                name = faculty.name,
                email = faculty.email,
                department = faculty.department,
                password = faculty.password
            )

            facultyCollection
                .document(faculty.facultyId)   // unique id
                .set(firebaseFaculty)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /* ---------- LOGIN (Room → Firebase fallback) ---------- */
    suspend fun loginFaculty(
        email: String,
        password: String
    ): FacultyEntity? {

        // 1️⃣ Try local (Room)
        val local = facultyDao.loginFaculty(email, password)
        if (local != null) return local

        // 2️⃣ If not found, fetch from Firebase
        return try {
            val snapshot = facultyCollection
                .whereEqualTo("email", email)
                .get()
                .await()

            if (snapshot.isEmpty) return null

            val firebaseFaculty =
                snapshot.documents.first()
                    .toObject(FacultyFirebaseModel::class.java)
                    ?: return null

            if (firebaseFaculty.password != password) return null

            val entity = FacultyEntity(
                facultyId = firebaseFaculty.facultyId,
                name = firebaseFaculty.name,
                email = firebaseFaculty.email,
                department = firebaseFaculty.department,
                password = firebaseFaculty.password
            )

            // 3️⃣ Save back to Room for offline use
            facultyDao.insertFaculty(entity)

            entity
        } catch (e: Exception) {
            null
        }
    }

    /* ---------- DUPLICATE CHECK ---------- */
    suspend fun isFacultyExists(email: String): Boolean {

        // 1️⃣ Check Room
        if (facultyDao.getFacultyByEmail(email) != null) return true

        // 2️⃣ Check Firebase
        return try {
            val snapshot = facultyCollection
                .whereEqualTo("email", email)
                .get()
                .await()

            !snapshot.isEmpty
        } catch (e: Exception) {
            false
        }
    }

}
