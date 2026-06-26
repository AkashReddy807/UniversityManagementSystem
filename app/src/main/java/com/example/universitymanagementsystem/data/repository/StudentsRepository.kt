package com.example.universitymanagementsystem.data.repository

import com.example.universitymanagementsystem.data.dao.StudentsDao
import com.example.universitymanagementsystem.data.entity.StudentsEntity
import com.example.universitymanagementsystem.data.model.StudentsFirebaseModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

class StudentsRepository(
    private val dao: StudentsDao
) {

    private val firestore = FirebaseFirestore.getInstance()
    private val collection = firestore.collection("student_list")

    /* ---------------- SAVE (ROOM + FIREBASE) ---------------- */
    suspend fun saveStudents(students: List<StudentsEntity>) {
        if (students.isEmpty()) return

        val first = students.first()

        // 🔥 Clear local students for this class first
        dao.clearStudents(
            semester = first.semester,
            classType = first.classType,
            room = first.room,
            department = first.department
        )
        students.forEach { student ->

            // ROOM
            dao.insertStudent(student)

            // FIREBASE
            val docId =
                "${student.department}_${student.semester}_${student.classType}_${student.room}_${student.roll}"

            collection.document(docId)
                .set(
                    StudentsFirebaseModel(
                        name = student.name,
                        roll = student.roll,
                        semester = student.semester,
                        classType = student.classType,
                        room = student.room,
                        department = student.department
                    )
                )
                .await()
        }
    }

    /* ---------------- SYNC FIREBASE → ROOM ---------------- */
    suspend fun syncFromFirebase(
        semester: String,
        classType: String,
        room: String,
        department: String
    ) {

        dao.clearStudents(semester, classType, room, department)

        val snapshot = collection
            .whereEqualTo("semester", semester)
            .whereEqualTo("classType", classType)
            .whereEqualTo("room", room)
            .whereEqualTo("department", department)
            .get()
            .await()

        snapshot.documents.forEach { doc ->
            val model = doc.toObject(StudentsFirebaseModel::class.java)
                ?: return@forEach

            dao.insertStudent(
                StudentsEntity(
                    name = model.name,
                    roll = model.roll,
                    semester = model.semester,
                    classType = model.classType,
                    room = model.room,
                    department = model.department
                )
            )
        }
    }

    /* ---------------- DELETE FROM FIREBASE ---------------- */
    suspend fun deleteFromFirebase(
        semester: String,
        classType: String,
        room: String,
        department: String
    ) {
        val snapshot = collection
            .whereEqualTo("semester", semester)
            .whereEqualTo("classType", classType)
            .whereEqualTo("room", room)
            .whereEqualTo("department", department)
            .get()
            .await()

        snapshot.documents.forEach {
            it.reference.delete().await()
        }
    }
}
