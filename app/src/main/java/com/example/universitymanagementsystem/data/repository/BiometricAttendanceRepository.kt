package com.example.universitymanagementsystem.data.repository

import com.example.universitymanagementsystem.data.dao.BiometricAttendanceDao
import com.example.universitymanagementsystem.data.entity.BiometricAttendanceEntity
import com.example.universitymanagementsystem.data.model.BiometricAttendanceFirebaseModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class BiometricAttendanceRepository(
    private val dao: BiometricAttendanceDao
) {

    private val firestore = FirebaseFirestore.getInstance()
    private val collection = firestore.collection("biometric_attendance")

    suspend fun insertAndSync(entity: BiometricAttendanceEntity) {

        // ✅ Doc ID now unique per subject too
        val docId = "${entity.roll}_${entity.date}_${entity.semester}_${entity.classType}_${entity.subject}"

        // 🔍 Check if already exists locally
        val exists = dao.exists(
            roll = entity.roll,
            date = entity.date,
            semester = entity.semester,
            classType = entity.classType,
            subject = entity.subject
        )

        if (!exists) {
            // 1️⃣ Save to ROOM
            dao.insert(entity)
        }

        // 2️⃣ Save to FIREBASE (idempotent)
        val model = BiometricAttendanceFirebaseModel(
            roll = entity.roll,
            studentName = entity.studentName,
            faculty = entity.faculty,
            date = entity.date,
            semester = entity.semester,
            classType = entity.classType,
            subject = entity.subject,
            status = entity.status
        )

        collection.document(docId)
            .set(model)
            .await()
    }

    suspend fun syncFromFirebase(
        date: String,
        semester: String,
        classType: String,
        subject: String
    ) {
        // No change needed to clearForSession if it clears by session params. 
        // But better to be specific.
        
        val snapshot = collection
            .whereEqualTo("date", date)
            .whereEqualTo("semester", semester)
            .whereEqualTo("classType", classType)
            .whereEqualTo("subject", subject)
            .get()
            .await()

        snapshot.documents.forEach { doc ->
            val model = doc.toObject(BiometricAttendanceFirebaseModel::class.java)
                ?: return@forEach

            dao.insert(
                BiometricAttendanceEntity(
                    roll = model.roll,
                    studentName = model.studentName,
                    faculty = model.faculty,
                    date = model.date,
                    semester = model.semester,
                    classType = model.classType,
                    subject = model.subject,
                    status = model.status
                )
            )
        }
    }
}
