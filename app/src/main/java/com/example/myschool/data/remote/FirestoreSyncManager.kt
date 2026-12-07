package com.example.myschool.data.remote

import android.content.Context
import android.util.Log
import com.example.myschool.data.local.dao.SchoolDao
import com.example.myschool.data.local.entity.AnnouncementEntity
import com.example.myschool.data.local.entity.AssignmentEntity
import com.example.myschool.data.local.entity.AttendanceEntity
import com.example.myschool.data.local.entity.ClassEntity
import com.example.myschool.data.local.entity.CommunicationEntity
import com.example.myschool.data.local.entity.ExamScheduleEntity
import com.example.myschool.data.local.entity.FeeEntity
import com.example.myschool.data.local.entity.GradeEntity
import com.example.myschool.data.local.entity.StudentEntity
import com.example.myschool.data.local.entity.StudyMaterialEntity
import com.example.myschool.data.local.entity.SubjectEntity
import com.example.myschool.data.local.entity.TeacherEntity
import com.example.myschool.data.local.entity.TimetableEntity
import com.example.myschool.data.local.entity.UserEntity
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentChange
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class FirestoreSyncManager {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val db: FirebaseFirestore = FirebaseFirestore.getInstance()
    private val scope = CoroutineScope(Dispatchers.IO)
    private val activeListeners = mutableListOf<ListenerRegistration>()

    companion object {
        fun generateLoginEmail(identifier: String): String {
            val clean = identifier.trim()
            return if (clean.contains("@") && !clean.endsWith("@example.com", ignoreCase = true)) {
                clean
            } else {
                "${clean.lowercase()}@delhiconvent.edu"
            }
        }
    }

    suspend fun initAndSync(dao: SchoolDao) {
        val currentUser = auth.currentUser
        if (currentUser != null && !currentUser.isAnonymous) {
            try {
                val uidDoc = db.collection("users").document(currentUser.uid).get().await()
                if (uidDoc.exists()) {
                    val trustedRole = uidDoc.getString("role") ?: "STUDENT"
                    val trustedStudentId = uidDoc.getLong("studentId")
                    val trustedAssignedClass = uidDoc.getString("assignedClass")
                    setupRealtimeListeners(dao, trustedRole, trustedStudentId, trustedAssignedClass)
                }
            } catch (e: Exception) {
                Log.e("FirestoreSyncManager", "Failed to fetch trusted user profile on startup: ${e.message}")
            }
        }
    }

    suspend fun authenticateFirebaseUser(user: UserEntity, passwordInput: String, dao: SchoolDao): Result<Unit> {
        val loginEmail = generateLoginEmail(if (user.email.contains("@")) user.email else user.username)
        val projectId = try { FirebaseApp.getInstance().options.projectId } catch (_: Exception) { "unknown" }
        Log.d("FirestoreSyncManager", "Authenticating Firebase Auth for user='${user.username}', email='$loginEmail' on projectId='$projectId'")

        return try {
            auth.signInWithEmailAndPassword(loginEmail, passwordInput).await()
            val firebaseUid = auth.currentUser!!.uid
            val uidDoc = db.collection("users").document(firebaseUid).get().await()
            if (!uidDoc.exists()) {
                auth.signOut()
                return Result.failure(Exception("User profile not found in Firestore at /users/$firebaseUid. Please contact Administrator."))
            }

            val trustedRole = uidDoc.getString("role") ?: user.role
            if (user.role == "ADMIN" && trustedRole != "ADMIN") {
                auth.signOut()
                return Result.failure(Exception("Unauthorized: Firestore role is not ADMIN"))
            }
            val trustedStudentId = uidDoc.getLong("studentId") ?: user.studentId
            val trustedAssignedClass = uidDoc.getString("assignedClass")

            clearListeners()
            setupRealtimeListeners(dao, trustedRole, trustedStudentId, trustedAssignedClass)
            Result.success(Unit)
        } catch (e: Exception) {
            Log.e("FirestoreSyncManager", "Firebase Authentication failed for '$loginEmail': ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun authenticateDirectEmail(emailOrUsername: String, passwordInput: String, dao: SchoolDao): Result<UserEntity> {
        val loginEmail = generateLoginEmail(emailOrUsername)
        val projectId = try { FirebaseApp.getInstance().options.projectId } catch (_: Exception) { "unknown" }
        Log.d("FirestoreSyncManager", "Direct Firebase Auth login for email='$loginEmail' on projectId='$projectId'")

        return try {
            auth.signInWithEmailAndPassword(loginEmail, passwordInput).await()
            val firebaseUid = auth.currentUser!!.uid
            val uidDoc = db.collection("users").document(firebaseUid).get().await()
            if (!uidDoc.exists()) {
                auth.signOut()
                return Result.failure(Exception("User profile document not found in Firestore at /users/$firebaseUid. Please contact Administrator."))
            }

            val role = (uidDoc.getString("role") ?: "STUDENT").uppercase()
            val fullName = uidDoc.getString("fullName") ?: "User"
            val username = uidDoc.getString("username") ?: loginEmail.substringBefore("@")
            val email = uidDoc.getString("email") ?: loginEmail
            val phone = uidDoc.getString("phone") ?: ""
            val studentId = uidDoc.getLong("studentId") ?: 0L
            val assignedClass = uidDoc.getString("assignedClass") ?: ""
            val assignedSubject = uidDoc.getString("assignedSubject") ?: ""

            val fetchedUser = UserEntity(
                username = username,
                password = passwordInput,
                fullName = fullName,
                role = role,
                email = email,
                phone = phone,
                studentId = studentId,
                assignedClass = assignedClass,
                assignedSubject = assignedSubject
            )

            dao.insertUser(fetchedUser)

            clearListeners()
            setupRealtimeListeners(dao, role, studentId, assignedClass)
            Result.success(fetchedUser)
        } catch (e: Exception) {
            Log.e("FirestoreSyncManager", "Direct Firebase Authentication failed for '$loginEmail': ${e.message}")
            Result.failure(e)
        }
    }

    suspend fun createSecondaryFirebaseAuthAccount(
        context: Context,
        user: UserEntity,
        rawPassword: String
    ): Result<String> {
        val loginEmail = generateLoginEmail(if (user.email.contains("@")) user.email else user.username)
        val projectId = try { FirebaseApp.getInstance().options.projectId } catch (_: Exception) { "unknown" }
        Log.d("FirestoreSyncManager", "Creating secondary Firebase Auth account for email='$loginEmail' on projectId='$projectId'")

        var secondaryApp: FirebaseApp? = null
        return try {
            val primaryApp = FirebaseApp.getInstance()
            val appName = "SecondaryAccountCreator_${System.currentTimeMillis()}"
            secondaryApp = FirebaseApp.initializeApp(context, primaryApp.options, appName)
            val secondaryAuth = FirebaseAuth.getInstance(secondaryApp)

            val newUid: String = try {
                val authResult = secondaryAuth.createUserWithEmailAndPassword(loginEmail, rawPassword).await()
                authResult.user?.uid ?: throw Exception("Failed to retrieve UID from Firebase Auth result")
            } catch (e: Exception) {
                val errStr = e.message?.lowercase() ?: ""
                if (errStr.contains("already-in-use") || errStr.contains("email-already-in-use")) {
                    throw Exception("Username '${user.username}' ($loginEmail) is already registered in Firebase. Please choose a unique username.")
                } else {
                    throw e
                }
            }

            val profileData = mapOf(
                "uid" to newUid,
                "username" to user.username.trim(),
                "email" to loginEmail,
                "fullName" to user.fullName,
                "role" to user.role,
                "studentId" to (user.studentId ?: 0L),
                "phone" to user.phone,
                "assignedClass" to (user.assignedClass ?: ""),
                "assignedSubject" to (user.assignedSubject ?: "")
            )

            // Write profile to /users/{newUid} using primary db instance (where Admin isAdmin() is true)
            db.collection("users").document(newUid).set(profileData, SetOptions.merge()).await()

            // Verify the profile document was successfully written
            val verificationDoc = db.collection("users").document(newUid).get().await()
            if (!verificationDoc.exists()) {
                throw Exception("Firestore profile write verification failed: document at /users/$newUid does not exist.")
            }

            Log.d("FirestoreSyncManager", "Successfully created Auth and Firestore profile for '$loginEmail' at /users/$newUid")
            Result.success(newUid)
        } catch (e: Exception) {
            Log.e("FirestoreSyncManager", "Failed to create secondary account and profile for '$loginEmail': ${e.message}", e)
            Result.failure(e)
        } finally {
            secondaryApp?.let { app ->
                try {
                    FirebaseAuth.getInstance(app).signOut()
                    app.delete()
                } catch (e: Exception) {
                    Log.e("FirestoreSyncManager", "Error cleaning up secondary app: ${e.message}")
                }
            }
        }
    }

    private fun clearListeners() {
        for (listener in activeListeners) {
            listener.remove()
        }
        activeListeners.clear()
    }

    fun setupRealtimeListeners(dao: SchoolDao, userRole: String, studentId: Long?, assignedClass: String? = null) {
        clearListeners()

        fun handleListenerError(collection: String, error: Exception?) {
            if (error != null) {
                if (error is FirebaseFirestoreException && error.code == FirebaseFirestoreException.Code.PERMISSION_DENIED) {
                    Log.e("FirestoreSyncManager", "Permission denied accessing collection '$collection': ${error.message}")
                } else {
                    Log.e("FirestoreSyncManager", "Firestore listener error in '$collection': ${error.message}")
                }
            }
        }

        val isAdmin = userRole.equals("ADMIN", ignoreCase = true)
        val isTeacher = userRole.equals("TEACHER", ignoreCase = true)
        val teacherClassFilter = assignedClass?.trim() ?: ""

        activeListeners.add(
            db.collection("classes").addSnapshotListener { snapshot, error ->
                if (error != null) { handleListenerError("classes", error); return@addSnapshotListener }
                if (snapshot == null) return@addSnapshotListener
                scope.launch {
                    for (change in snapshot.documentChanges) {
                        val entity = parseClass(change.document)
                        when (change.type) {
                            DocumentChange.Type.ADDED, DocumentChange.Type.MODIFIED -> dao.insertClass(entity)
                            DocumentChange.Type.REMOVED -> dao.deleteClass(entity)
                        }
                    }
                }
            }
        )

        activeListeners.add(
            db.collection("subjects").addSnapshotListener { snapshot, error ->
                if (error != null) { handleListenerError("subjects", error); return@addSnapshotListener }
                if (snapshot == null) return@addSnapshotListener
                scope.launch {
                    for (change in snapshot.documentChanges) {
                        val entity = parseSubject(change.document)
                        when (change.type) {
                            DocumentChange.Type.ADDED, DocumentChange.Type.MODIFIED -> dao.insertSubject(entity)
                            DocumentChange.Type.REMOVED -> dao.deleteSubject(entity)
                        }
                    }
                }
            }
        )

        activeListeners.add(
            db.collection("teachers").addSnapshotListener { snapshot, error ->
                if (error != null) { handleListenerError("teachers", error); return@addSnapshotListener }
                if (snapshot == null) return@addSnapshotListener
                scope.launch {
                    for (change in snapshot.documentChanges) {
                        val entity = parseTeacher(change.document)
                        when (change.type) {
                            DocumentChange.Type.ADDED, DocumentChange.Type.MODIFIED -> dao.insertTeacher(entity)
                            DocumentChange.Type.REMOVED -> dao.deleteTeacher(entity)
                        }
                    }
                }
            }
        )

        activeListeners.add(
            db.collection("assignments").addSnapshotListener { snapshot, error ->
                if (error != null) { handleListenerError("assignments", error); return@addSnapshotListener }
                if (snapshot == null) return@addSnapshotListener
                scope.launch {
                    for (change in snapshot.documentChanges) {
                        val entity = parseAssignment(change.document)
                        when (change.type) {
                            DocumentChange.Type.ADDED, DocumentChange.Type.MODIFIED -> dao.insertAssignment(entity)
                            DocumentChange.Type.REMOVED -> dao.deleteAssignment(entity)
                        }
                    }
                }
            }
        )

        activeListeners.add(
            db.collection("study_materials").addSnapshotListener { snapshot, error ->
                if (error != null) { handleListenerError("study_materials", error); return@addSnapshotListener }
                if (snapshot == null) return@addSnapshotListener
                scope.launch {
                    for (change in snapshot.documentChanges) {
                        val entity = parseStudyMaterial(change.document)
                        when (change.type) {
                            DocumentChange.Type.ADDED, DocumentChange.Type.MODIFIED -> dao.insertStudyMaterial(entity)
                            DocumentChange.Type.REMOVED -> dao.deleteStudyMaterial(entity)
                        }
                    }
                }
            }
        )

        activeListeners.add(
            db.collection("announcements").addSnapshotListener { snapshot, error ->
                if (error != null) { handleListenerError("announcements", error); return@addSnapshotListener }
                if (snapshot == null) return@addSnapshotListener
                scope.launch {
                    for (change in snapshot.documentChanges) {
                        val entity = parseAnnouncement(change.document)
                        when (change.type) {
                            DocumentChange.Type.ADDED, DocumentChange.Type.MODIFIED -> dao.insertAnnouncement(entity)
                            DocumentChange.Type.REMOVED -> dao.deleteAnnouncement(entity)
                        }
                    }
                }
            }
        )

        activeListeners.add(
            db.collection("timetable").addSnapshotListener { snapshot, error ->
                if (error != null) { handleListenerError("timetable", error); return@addSnapshotListener }
                if (snapshot == null) return@addSnapshotListener
                scope.launch {
                    for (change in snapshot.documentChanges) {
                        val entity = parseTimetable(change.document)
                        when (change.type) {
                            DocumentChange.Type.ADDED, DocumentChange.Type.MODIFIED -> dao.insertTimetable(entity)
                            DocumentChange.Type.REMOVED -> dao.deleteTimetable(entity)
                        }
                    }
                }
            }
        )

        activeListeners.add(
            db.collection("exam_schedules").addSnapshotListener { snapshot, error ->
                if (error != null) { handleListenerError("exam_schedules", error); return@addSnapshotListener }
                if (snapshot == null) return@addSnapshotListener
                scope.launch {
                    for (change in snapshot.documentChanges) {
                        val entity = parseExamSchedule(change.document)
                        when (change.type) {
                            DocumentChange.Type.ADDED, DocumentChange.Type.MODIFIED -> dao.insertExamSchedule(entity)
                            DocumentChange.Type.REMOVED -> dao.deleteExamSchedule(entity)
                        }
                    }
                }
            }
        )

        if (isAdmin) {
            activeListeners.add(
                db.collection("students").addSnapshotListener { snapshot, error ->
                    if (error != null) { handleListenerError("students", error); return@addSnapshotListener }
                    if (snapshot == null) return@addSnapshotListener
                    scope.launch {
                        for (change in snapshot.documentChanges) {
                            val entity = parseStudent(change.document)
                            when (change.type) {
                                DocumentChange.Type.ADDED, DocumentChange.Type.MODIFIED -> dao.insertStudent(entity)
                                DocumentChange.Type.REMOVED -> dao.deleteStudent(entity)
                            }
                        }
                    }
                }
            )

            activeListeners.add(
                db.collection("attendance").addSnapshotListener { snapshot, error ->
                    if (error != null) { handleListenerError("attendance", error); return@addSnapshotListener }
                    if (snapshot == null) return@addSnapshotListener
                    scope.launch {
                        for (change in snapshot.documentChanges) {
                            val entity = parseAttendance(change.document)
                            when (change.type) {
                                DocumentChange.Type.ADDED, DocumentChange.Type.MODIFIED -> dao.insertOrUpdateAttendance(entity)
                                DocumentChange.Type.REMOVED -> { }
                            }
                        }
                    }
                }
            )

            activeListeners.add(
                db.collection("grades").addSnapshotListener { snapshot, error ->
                    if (error != null) { handleListenerError("grades", error); return@addSnapshotListener }
                    if (snapshot == null) return@addSnapshotListener
                    scope.launch {
                        for (change in snapshot.documentChanges) {
                            val entity = parseGrade(change.document)
                            when (change.type) {
                                DocumentChange.Type.ADDED, DocumentChange.Type.MODIFIED -> dao.insertGrade(entity)
                                DocumentChange.Type.REMOVED -> dao.deleteGrade(entity)
                            }
                        }
                    }
                }
            )

            activeListeners.add(
                db.collection("communication").addSnapshotListener { snapshot, error ->
                    if (error != null) { handleListenerError("communication", error); return@addSnapshotListener }
                    if (snapshot == null) return@addSnapshotListener
                    scope.launch {
                        for (change in snapshot.documentChanges) {
                            val entity = parseMessage(change.document)
                            when (change.type) {
                                DocumentChange.Type.ADDED, DocumentChange.Type.MODIFIED -> dao.insertMessage(entity)
                                DocumentChange.Type.REMOVED -> dao.deleteMessage(entity)
                            }
                        }
                    }
                }
            )
        } else if (isTeacher) {
            activeListeners.add(
                db.collection("attendance").addSnapshotListener { snapshot, error ->
                    if (error != null) { handleListenerError("attendance", error); return@addSnapshotListener }
                    if (snapshot == null) return@addSnapshotListener
                    scope.launch {
                        for (change in snapshot.documentChanges) {
                            val entity = parseAttendance(change.document)
                            when (change.type) {
                                DocumentChange.Type.ADDED, DocumentChange.Type.MODIFIED -> dao.insertOrUpdateAttendance(entity)
                                DocumentChange.Type.REMOVED -> { }
                            }
                        }
                    }
                }
            )

            val gradesQuery = if (teacherClassFilter.isNotBlank()) db.collection("grades").whereEqualTo("className", teacherClassFilter) else db.collection("grades")
            activeListeners.add(
                gradesQuery.addSnapshotListener { snapshot, error ->
                    if (error != null) { handleListenerError("grades", error); return@addSnapshotListener }
                    if (snapshot == null) return@addSnapshotListener
                    scope.launch {
                        for (change in snapshot.documentChanges) {
                            val entity = parseGrade(change.document)
                            when (change.type) {
                                DocumentChange.Type.ADDED, DocumentChange.Type.MODIFIED -> dao.insertGrade(entity)
                                DocumentChange.Type.REMOVED -> dao.deleteGrade(entity)
                            }
                        }
                    }
                }
            )
        }
    }

    // Cloud Persistence Helpers
    suspend fun saveStudentToCloud(student: StudentEntity) {
        val data = mapOf(
            "id" to student.id,
            "name" to student.name,
            "rollNumber" to student.rollNumber,
            "className" to student.className,
            "section" to student.section,
            "contactPhone" to student.contactPhone,
            "email" to student.email,
            "parentName" to student.parentName,
            "firebaseUid" to student.firebaseUid
        )
        db.collection("students").document(student.id.toString()).set(data, SetOptions.merge()).await()
    }

    suspend fun deleteStudentFromCloud(student: StudentEntity) {
        db.collection("students").document(student.id.toString()).delete().await()
    }

    suspend fun saveTeacherToCloud(teacher: TeacherEntity) {
        val data = mapOf(
            "id" to teacher.id,
            "name" to teacher.name,
            "email" to teacher.email,
            "subject" to teacher.subject,
            "assignedClass" to teacher.assignedClass,
            "phone" to teacher.phone,
            "username" to teacher.username,
            "firebaseUid" to teacher.firebaseUid
        )
        db.collection("teachers").document(teacher.id.toString()).set(data, SetOptions.merge()).await()
    }

    suspend fun deleteTeacherFromCloud(teacher: TeacherEntity) {
        db.collection("teachers").document(teacher.id.toString()).delete().await()
    }

    suspend fun saveUserToCloud(user: UserEntity) {
        val data = mapOf(
            "id" to user.id,
            "username" to user.username,
            "fullName" to user.fullName,
            "role" to user.role,
            "studentId" to user.studentId,
            "email" to user.email,
            "phone" to user.phone,
            "assignedClass" to user.assignedClass,
            "assignedSubject" to user.assignedSubject
        )
        db.collection("users").document(user.username.trim().lowercase()).set(data, SetOptions.merge()).await()
    }

    suspend fun saveClassToCloud(classEntity: ClassEntity) {
        val data = mapOf(
            "id" to classEntity.id,
            "className" to classEntity.className,
            "section" to classEntity.section,
            "classTeacherName" to classEntity.classTeacherName,
            "roomNo" to classEntity.roomNo
        )
        db.collection("classes").document(classEntity.id.toString()).set(data, SetOptions.merge()).await()
    }

    suspend fun deleteClassFromCloud(classEntity: ClassEntity) {
        db.collection("classes").document(classEntity.id.toString()).delete().await()
    }

    suspend fun saveSubjectToCloud(subject: SubjectEntity) {
        val data = mapOf(
            "id" to subject.id,
            "subjectName" to subject.subjectName,
            "teacherName" to subject.teacherName
        )
        db.collection("subjects").document(subject.id.toString()).set(data, SetOptions.merge()).await()
    }

    suspend fun deleteSubjectFromCloud(subject: SubjectEntity) {
        db.collection("subjects").document(subject.id.toString()).delete().await()
    }

    suspend fun saveAttendanceToCloud(attendance: AttendanceEntity) {
        val docId = if (attendance.id > 0) attendance.id.toString() else "${attendance.studentId}_${attendance.date}"
        val targetClass = attendance.className.ifBlank { "Grade 10" }
        val data = mapOf(
            "id" to if (attendance.id > 0) attendance.id else docId.hashCode().toLong(),
            "studentId" to attendance.studentId,
            "date" to attendance.date,
            "status" to attendance.status,
            "className" to targetClass,
            "subject" to attendance.subject.ifBlank { "General" }
        )
        db.collection("attendance").document(docId).set(data, SetOptions.merge()).await()
        Log.d("FirestoreSyncManager", "Attendance record successfully saved to Cloud Firestore at attendance/$docId: $data")
    }

    suspend fun saveAssignmentToCloud(assignment: AssignmentEntity) {
        val data = mapOf(
            "id" to assignment.id,
            "title" to assignment.title,
            "description" to assignment.description,
            "subject" to assignment.subject,
            "className" to assignment.className,
            "dueDate" to assignment.dueDate,
            "maxScore" to assignment.maxScore,
            "isSubmitted" to assignment.isSubmitted,
            "attachedPdfName" to assignment.attachedPdfName,
            "grade" to assignment.grade,
            "feedback" to assignment.feedback,
            "teacherName" to assignment.teacherName
        )
        db.collection("assignments").document(assignment.id.toString()).set(data, SetOptions.merge()).await()
    }

    suspend fun deleteAssignmentFromCloud(assignment: AssignmentEntity) {
        db.collection("assignments").document(assignment.id.toString()).delete().await()
    }

    suspend fun saveStudyMaterialToCloud(material: StudyMaterialEntity) {
        val data = mapOf(
            "id" to material.id,
            "title" to material.title,
            "subject" to material.subject,
            "className" to material.className,
            "fileType" to material.fileType,
            "fileSize" to material.fileSize,
            "date" to material.date
        )
        db.collection("study_materials").document(material.id.toString()).set(data, SetOptions.merge()).await()
    }

    suspend fun deleteStudyMaterialFromCloud(material: StudyMaterialEntity) {
        db.collection("study_materials").document(material.id.toString()).delete().await()
    }

    suspend fun saveAnnouncementToCloud(announcement: AnnouncementEntity) {
        val currentUid = auth.currentUser?.uid ?: ""
        val creatorUidToSave = if (announcement.creatorUid.isNotBlank()) announcement.creatorUid else currentUid
        val data = mapOf(
            "id" to announcement.id,
            "title" to announcement.title,
            "description" to announcement.description,
            "date" to announcement.date,
            "priority" to announcement.priority,
            "targetClass" to announcement.targetClass,
            "creatorUid" to creatorUidToSave
        )
        db.collection("announcements").document(announcement.id.toString()).set(data, SetOptions.merge()).await()
    }

    suspend fun deleteAnnouncementFromCloud(announcement: AnnouncementEntity) {
        db.collection("announcements").document(announcement.id.toString()).delete().await()
    }

    suspend fun saveFeeToCloud(fee: FeeEntity) {
        val data = mapOf(
            "id" to fee.id,
            "studentId" to fee.studentId,
            "studentName" to fee.studentName,
            "className" to fee.className,
            "totalFee" to fee.totalFee,
            "paidAmount" to fee.paidAmount,
            "dueDate" to fee.dueDate,
            "status" to fee.status
        )
        db.collection("fees").document(fee.id.toString()).set(data, SetOptions.merge()).await()
    }

    suspend fun deleteFeeFromCloud(fee: FeeEntity) {
        db.collection("fees").document(fee.id.toString()).delete().await()
    }

    suspend fun saveTimetableToCloud(timetable: TimetableEntity) {
        val data = mapOf(
            "id" to timetable.id,
            "className" to timetable.className,
            "dayOfWeek" to timetable.dayOfWeek,
            "subject" to timetable.subject,
            "startTime" to timetable.startTime,
            "endTime" to timetable.endTime,
            "teacherName" to timetable.teacherName,
            "roomNo" to timetable.roomNo
        )
        db.collection("timetable").document(timetable.id.toString()).set(data, SetOptions.merge()).await()
    }

    suspend fun deleteTimetableFromCloud(timetable: TimetableEntity) {
        db.collection("timetable").document(timetable.id.toString()).delete().await()
    }

    suspend fun saveExamScheduleToCloud(exam: ExamScheduleEntity) {
        val data = mapOf(
            "id" to exam.id,
            "examName" to exam.examName,
            "className" to exam.className,
            "subject" to exam.subject,
            "examDate" to exam.examDate,
            "startTime" to exam.startTime,
            "endTime" to exam.endTime,
            "roomNo" to exam.roomNo
        )
        db.collection("exam_schedules").document(exam.id.toString()).set(data, SetOptions.merge()).await()
    }

    suspend fun deleteExamScheduleFromCloud(exam: ExamScheduleEntity) {
        db.collection("exam_schedules").document(exam.id.toString()).delete().await()
    }

    suspend fun saveGradeToCloud(grade: GradeEntity) {
        val data = mapOf(
            "id" to grade.id,
            "studentId" to grade.studentId,
            "studentName" to grade.studentName,
            "className" to grade.className,
            "subject" to grade.subject,
            "examType" to grade.examType,
            "marksObtained" to grade.marksObtained,
            "totalMarks" to grade.totalMarks,
            "grade" to grade.grade,
            "remarks" to grade.remarks
        )
        db.collection("grades").document(grade.id.toString()).set(data, SetOptions.merge()).await()
    }

    suspend fun deleteGradeFromCloud(grade: GradeEntity) {
        db.collection("grades").document(grade.id.toString()).delete().await()
    }

    suspend fun saveMessageToCloud(message: CommunicationEntity) {
        val data = mapOf(
            "id" to message.id,
            "studentId" to message.studentId,
            "studentName" to message.studentName,
            "parentName" to message.parentName,
            "teacherName" to message.teacherName,
            "message" to message.message,
            "date" to message.date,
            "sender" to message.sender,
            "status" to message.status,
            "senderUid" to message.senderUid,
            "recipientUid" to message.recipientUid
        )
        db.collection("communication").document(message.id.toString()).set(data, SetOptions.merge()).await()
    }

    suspend fun deleteMessageFromCloud(message: CommunicationEntity) {
        db.collection("communication").document(message.id.toString()).delete().await()
    }

    // Parsers
    private fun parseStudent(doc: DocumentSnapshot): StudentEntity {
        return StudentEntity(
            id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L,
            name = doc.getString("name") ?: "",
            rollNumber = doc.getString("rollNumber") ?: "",
            className = doc.getString("className") ?: "",
            section = doc.getString("section") ?: "",
            contactPhone = doc.getString("contactPhone") ?: "",
            email = doc.getString("email") ?: "",
            parentName = doc.getString("parentName") ?: "",
            firebaseUid = doc.getString("firebaseUid") ?: ""
        )
    }

    private fun parseTeacher(doc: DocumentSnapshot): TeacherEntity {
        return TeacherEntity(
            id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L,
            name = doc.getString("name") ?: "",
            email = doc.getString("email") ?: "",
            subject = doc.getString("subject") ?: "",
            assignedClass = doc.getString("assignedClass") ?: "",
            phone = doc.getString("phone") ?: "",
            username = doc.getString("username") ?: "",
            firebaseUid = doc.getString("firebaseUid") ?: ""
        )
    }

    private fun parseClass(doc: DocumentSnapshot): ClassEntity {
        return ClassEntity(
            id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L,
            className = doc.getString("className") ?: "",
            section = doc.getString("section") ?: "",
            classTeacherName = doc.getString("classTeacherName") ?: "",
            roomNo = doc.getString("roomNo") ?: ""
        )
    }

    private fun parseSubject(doc: DocumentSnapshot): SubjectEntity {
        return SubjectEntity(
            id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L,
            subjectName = doc.getString("subjectName") ?: "",
            teacherName = doc.getString("teacherName") ?: ""
        )
    }

    private fun parseAttendance(doc: DocumentSnapshot): AttendanceEntity {
        return AttendanceEntity(
            id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L,
            studentId = doc.getLong("studentId") ?: 0L,
            date = doc.getString("date") ?: "",
            status = doc.getString("status") ?: "PRESENT",
            className = doc.getString("className") ?: "",
            subject = doc.getString("subject") ?: ""
        )
    }

    private fun parseAssignment(doc: DocumentSnapshot): AssignmentEntity {
        return AssignmentEntity(
            id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L,
            title = doc.getString("title") ?: "",
            description = doc.getString("description") ?: "",
            subject = doc.getString("subject") ?: "",
            className = doc.getString("className") ?: "",
            dueDate = doc.getString("dueDate") ?: "",
            maxScore = doc.getLong("maxScore")?.toInt() ?: 100,
            isSubmitted = doc.getBoolean("isSubmitted") ?: false,
            attachedPdfName = doc.getString("attachedPdfName"),
            grade = doc.getLong("grade")?.toInt(),
            feedback = doc.getString("feedback"),
            teacherName = doc.getString("teacherName") ?: ""
        )
    }

    private fun parseStudyMaterial(doc: DocumentSnapshot): StudyMaterialEntity {
        return StudyMaterialEntity(
            id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L,
            title = doc.getString("title") ?: "",
            subject = doc.getString("subject") ?: "",
            className = doc.getString("className") ?: "",
            fileType = doc.getString("fileType") ?: "PDF",
            fileSize = doc.getString("fileSize") ?: "1.0 MB",
            date = doc.getString("date") ?: ""
        )
    }

    private fun parseAnnouncement(doc: DocumentSnapshot): AnnouncementEntity {
        return AnnouncementEntity(
            id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L,
            title = doc.getString("title") ?: "",
            description = doc.getString("description") ?: "",
            date = doc.getString("date") ?: "",
            priority = doc.getString("priority") ?: "NORMAL",
            targetClass = doc.getString("targetClass") ?: "ALL",
            creatorUid = doc.getString("creatorUid") ?: ""
        )
    }

    private fun parseFee(doc: DocumentSnapshot): FeeEntity {
        return FeeEntity(
            id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L,
            studentId = doc.getLong("studentId") ?: 0L,
            studentName = doc.getString("studentName") ?: "",
            className = doc.getString("className") ?: "",
            totalFee = doc.getDouble("totalFee") ?: 0.0,
            paidAmount = doc.getDouble("paidAmount") ?: 0.0,
            dueDate = doc.getString("dueDate") ?: "",
            status = doc.getString("status") ?: "PENDING"
        )
    }

    private fun parseTimetable(doc: DocumentSnapshot): TimetableEntity {
        return TimetableEntity(
            id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L,
            className = doc.getString("className") ?: "",
            dayOfWeek = doc.getString("dayOfWeek") ?: "",
            subject = doc.getString("subject") ?: "",
            startTime = doc.getString("startTime") ?: "",
            endTime = doc.getString("endTime") ?: "",
            teacherName = doc.getString("teacherName") ?: "",
            roomNo = doc.getString("roomNo") ?: ""
        )
    }

    private fun parseExamSchedule(doc: DocumentSnapshot): ExamScheduleEntity {
        return ExamScheduleEntity(
            id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L,
            examName = doc.getString("examName") ?: "",
            className = doc.getString("className") ?: "",
            subject = doc.getString("subject") ?: "",
            examDate = doc.getString("examDate") ?: "",
            startTime = doc.getString("startTime") ?: "",
            endTime = doc.getString("endTime") ?: "",
            roomNo = doc.getString("roomNo") ?: ""
        )
    }

    private fun parseGrade(doc: DocumentSnapshot): GradeEntity {
        return GradeEntity(
            id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L,
            studentId = doc.getLong("studentId") ?: 0L,
            studentName = doc.getString("studentName") ?: "",
            className = doc.getString("className") ?: "",
            subject = doc.getString("subject") ?: "",
            examType = doc.getString("examType") ?: "Term 1",
            marksObtained = doc.getDouble("marksObtained") ?: 0.0,
            totalMarks = doc.getDouble("totalMarks") ?: 100.0,
            grade = doc.getString("grade") ?: "A",
            remarks = doc.getString("remarks") ?: ""
        )
    }

    private fun parseMessage(doc: DocumentSnapshot): CommunicationEntity {
        return CommunicationEntity(
            id = doc.getLong("id") ?: doc.id.toLongOrNull() ?: 0L,
            studentId = doc.getLong("studentId") ?: 0L,
            studentName = doc.getString("studentName") ?: "",
            parentName = doc.getString("parentName") ?: "",
            teacherName = doc.getString("teacherName") ?: "",
            message = doc.getString("message") ?: "",
            date = doc.getString("date") ?: "",
            sender = doc.getString("sender") ?: "TEACHER",
            status = doc.getString("status") ?: "UNREAD",
            senderUid = doc.getString("senderUid") ?: "",
            recipientUid = doc.getString("recipientUid") ?: ""
        )
    }
}
