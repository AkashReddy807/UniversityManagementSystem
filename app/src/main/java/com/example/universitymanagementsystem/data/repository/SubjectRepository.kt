package com.example.universitymanagementsystem.data.repository

import com.example.universitymanagementsystem.data.dao.SubjectDao
import com.example.universitymanagementsystem.data.entity.SubjectEntity
import com.example.universitymanagementsystem.data.model.SubjectFirebaseModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
class SubjectRepository(
    private val dao: SubjectDao
) {

    private val firestore = FirebaseFirestore.getInstance()

    /* ---------------- ADD SUBJECT (ROOM + FIREBASE) ---------------- */
    suspend fun addSubject(subject: SubjectEntity): Boolean {

        // 1️⃣ Check Room
        val localExists = dao.subjectExists(
            subject.subjectName,
            subject.department,
            subject.classType,
            subject.semester,
            subject.room
        )
        if (localExists > 0) return false

        // 2️⃣ Check Firebase (important after reinstall)
        val snapshot = firestore.collection("subjects")
            .whereEqualTo("subjectName", subject.subjectName)
            .whereEqualTo("department", subject.department)
            .whereEqualTo("classType", subject.classType)
            .whereEqualTo("semester", subject.semester)
            .whereEqualTo("room", subject.room)
            .get()
            .await()

        if (!snapshot.isEmpty) return false

        // 3️⃣ ROOM
        dao.insertSubject(subject)

        // 4️⃣ FIREBASE
        firestore.collection("subjects")
            .add(
                SubjectFirebaseModel(
                    subjectName = subject.subjectName,
                    department = subject.department,
                    classType = subject.classType,
                    semester = subject.semester,
                    room = subject.room
                )
            )
            .await()

        return true
    }

    /* ---------------- SYNC FROM FIREBASE (FIXED) ---------------- */

    suspend fun syncFromFirebase(
        department: String,
        classType: String,
        semester: String,
        room: String
    ) {

        // 🔥 1️⃣ CLEAR LOCAL CACHE FIRST
        dao.clearSubjectsForClass(
            department = department,
            classType = classType,
            semester = semester,
            room = room
        )

        // 🔥 2️⃣ FETCH ONLY REQUIRED SUBJECTS
        val snapshot = firestore
            .collection("subjects")
            .whereEqualTo("department", department)
            .whereEqualTo("classType", classType)
            .whereEqualTo("semester", semester)
            .whereEqualTo("room", room)
            .get()
            .await()

        // 🔥 3️⃣ INSERT FRESH DATA
        snapshot.documents.forEach { doc ->

            val subjectName = doc.getString("subjectName") ?: return@forEach

            dao.insertSubject(
                SubjectEntity(
                    subjectName = subjectName,
                    department = department,
                    classType = classType,
                    semester = semester,
                    room = room
                )
            )
        }
    }
}
