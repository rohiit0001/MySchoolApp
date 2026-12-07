package com.example.myschool.data.repository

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
import com.example.myschool.data.remote.FirestoreSyncManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

class SchoolRepository(private val dao: SchoolDao, private val context: android.content.Context? = null) {

    private val firestoreSync = FirestoreSyncManager()
    private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val prefs = context?.applicationContext?.getSharedPreferences("school_prefs", android.content.Context.MODE_PRIVATE)

    private val _supportEmail = MutableStateFlow(
        prefs?.getString("support_email", "support@delhiconvent.edu") ?: "support@delhiconvent.edu"
    )
    val supportEmail: StateFlow<String> = _supportEmail.asStateFlow()

    fun updateSupportEmail(email: String) {
        _supportEmail.value = email
        prefs?.edit()?.putString("support_email", email)?.apply()
    }

    init {
        repositoryScope.launch {
            try {
                firestoreSync.initAndSync(dao)
                seedSampleDataIfEmpty()
            } catch (e: Exception) {
                Log.e("SchoolRepository", "Error initializing Firebase sync: ${e.message}", e)
            }
        }
    }

    val allStudents: Flow<List<StudentEntity>> = dao.getAllStudents()
    val studentCount: Flow<Int> = dao.getStudentCount()
    val allTeachers: Flow<List<TeacherEntity>> = dao.getAllTeachers()
    val allClasses: Flow<List<ClassEntity>> = dao.getAllClasses()
    val allSubjects: Flow<List<SubjectEntity>> = dao.getAllSubjects()
    val allAssignments: Flow<List<AssignmentEntity>> = dao.getAllAssignments()
    val allStudyMaterials: Flow<List<StudyMaterialEntity>> = dao.getAllStudyMaterials()
    val allAnnouncements: Flow<List<AnnouncementEntity>> = dao.getAllAnnouncements()
    val allFees: Flow<List<FeeEntity>> = dao.getAllFees()
    val allTimetables: Flow<List<TimetableEntity>> = dao.getAllTimetable()
    val allExamSchedules: Flow<List<ExamScheduleEntity>> = dao.getAllExamSchedules()
    val allGrades: Flow<List<GradeEntity>> = dao.getAllGrades()
    val allMessages: Flow<List<CommunicationEntity>> = dao.getAllMessages()
    val allUsers: Flow<List<UserEntity>> = dao.getAllUsers()

    suspend fun getUserByUsername(username: String): UserEntity? = dao.getUserByUsername(username)
    suspend fun getUserByIdentifier(identifier: String): UserEntity? = dao.getUserByUsernameOrEmail(identifier)

    suspend fun getTrustedFirestoreRole(uid: String?): String? {
        if (uid.isNullOrBlank()) return null
        return try {
            val doc = com.google.firebase.firestore.FirebaseFirestore.getInstance()
                .collection("users")
                .document(uid)
                .get()
                .await()
            doc.getString("role")
        } catch (e: Exception) {
            null
        }
    }

    suspend fun syncFirebaseUserAuth(user: UserEntity, password: String): Result<Unit> {
        return try {
            firestoreSync.authenticateFirebaseUser(user, password, dao)
        } catch (e: Exception) {
            Log.e("SchoolRepository", "Error syncing Firebase Auth user: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun authenticateDirectEmail(email: String, password: String): Result<UserEntity> {
        return try {
            firestoreSync.authenticateDirectEmail(email, password, dao)
        } catch (e: Exception) {
            Log.e("SchoolRepository", "Error direct email login: ${e.message}", e)
            Result.failure(e)
        }
    }

    suspend fun registerSecondaryAccount(user: UserEntity, rawPassword: String): Result<String> {
        val existing = dao.getUserByUsernameOrEmail(user.username.trim())
            ?: if (user.email.isNotBlank()) dao.getUserByUsernameOrEmail(user.email.trim()) else null
        if (existing != null && existing.id != 0L && existing.username == user.username.trim()) {
            return Result.failure(Exception("Username '${user.username}' is already registered"))
        }

        return if (context != null) {
            val result = firestoreSync.createSecondaryFirebaseAuthAccount(context, user, rawPassword)
            if (result.isSuccess) {
                dao.insertUser(user)
            }
            result
        } else {
            val id = dao.insertUser(user)
            firestoreSync.saveUserToCloud(user.copy(id = id))
            Result.success("local_$id")
        }
    }

    suspend fun insertUser(user: UserEntity): Long {
        val id = dao.insertUser(user)
        val item = if (user.id == 0L) user.copy(id = id) else user
        try { firestoreSync.saveUserToCloud(item) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
        return id
    }

    suspend fun updateUser(user: UserEntity) {
        dao.updateUser(user)
        try { firestoreSync.saveUserToCloud(user) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
    }

    suspend fun insertTeacher(teacher: TeacherEntity): Long {
        val id = dao.insertTeacher(teacher)
        val item = if (teacher.id == 0L) teacher.copy(id = id) else teacher
        try { firestoreSync.saveTeacherToCloud(item) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
        return id
    }

    suspend fun deleteTeacher(teacher: TeacherEntity) {
        dao.deleteTeacher(teacher)
        try { firestoreSync.deleteTeacherFromCloud(teacher) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
    }

    suspend fun insertClass(classEntity: ClassEntity): Long {
        val id = dao.insertClass(classEntity)
        val item = if (classEntity.id == 0L) classEntity.copy(id = id) else classEntity
        try { firestoreSync.saveClassToCloud(item) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
        return id
    }

    suspend fun updateClass(classEntity: ClassEntity) {
        dao.updateClass(classEntity)
        try { firestoreSync.saveClassToCloud(classEntity) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
    }

    suspend fun deleteClass(classEntity: ClassEntity) {
        dao.deleteClass(classEntity)
        try { firestoreSync.deleteClassFromCloud(classEntity) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
    }

    suspend fun insertSubject(subjectEntity: SubjectEntity): Long {
        val id = dao.insertSubject(subjectEntity)
        val item = if (subjectEntity.id == 0L) subjectEntity.copy(id = id) else subjectEntity
        try { firestoreSync.saveSubjectToCloud(item) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
        return id
    }

    suspend fun deleteSubject(subjectEntity: SubjectEntity) {
        dao.deleteSubject(subjectEntity)
        try { firestoreSync.deleteSubjectFromCloud(subjectEntity) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
    }

    suspend fun insertStudyMaterial(studyMaterial: StudyMaterialEntity): Long {
        val id = dao.insertStudyMaterial(studyMaterial)
        val item = if (studyMaterial.id == 0L) studyMaterial.copy(id = id) else studyMaterial
        try { firestoreSync.saveStudyMaterialToCloud(item) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
        return id
    }

    suspend fun deleteStudyMaterial(studyMaterial: StudyMaterialEntity) {
        dao.deleteStudyMaterial(studyMaterial)
        try { firestoreSync.deleteStudyMaterialFromCloud(studyMaterial) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
    }

    suspend fun getStudentById(id: Long): StudentEntity? = dao.getStudentById(id)

    fun getStudentsByClass(className: String): Flow<List<StudentEntity>> =
        dao.getStudentsByClass(className)

    suspend fun insertStudent(student: StudentEntity): Long {
        val id = dao.insertStudent(student)
        val item = if (student.id == 0L) student.copy(id = id) else student
        try { firestoreSync.saveStudentToCloud(item) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
        return id
    }

    suspend fun updateStudent(student: StudentEntity) {
        dao.updateStudent(student)
        try { firestoreSync.saveStudentToCloud(student) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
    }

    suspend fun deleteStudent(student: StudentEntity) {
        dao.deleteStudent(student)
        try { firestoreSync.deleteStudentFromCloud(student) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
    }

    fun getAttendanceByDate(date: String): Flow<List<AttendanceEntity>> =
        dao.getAttendanceByDate(date)

    fun getAttendanceForStudent(studentId: Long): Flow<List<AttendanceEntity>> =
        dao.getAttendanceForStudent(studentId)

    suspend fun saveAttendanceList(list: List<AttendanceEntity>) {
        for (item in list) {
            val existing = if (item.id == 0L) dao.getAttendanceForStudentAndDate(item.studentId, item.date) else null
            val toSave = if (existing != null) item.copy(id = existing.id) else item
            val id = dao.insertOrUpdateAttendance(toSave)
            val updatedItem = if (toSave.id == 0L && id > 0) toSave.copy(id = id) else toSave
            try {
                firestoreSync.saveAttendanceToCloud(updatedItem)
            } catch (e: Exception) {
                Log.e("SchoolRepository", "Cloud sync error for attendance", e)
            }
        }
    }

    suspend fun insertAssignment(assignment: AssignmentEntity): Long {
        val id = dao.insertAssignment(assignment)
        val item = if (assignment.id == 0L) assignment.copy(id = id) else assignment
        try { firestoreSync.saveAssignmentToCloud(item) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
        return id
    }

    suspend fun updateAssignment(assignment: AssignmentEntity) {
        dao.updateAssignment(assignment)
        try { firestoreSync.saveAssignmentToCloud(assignment) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
    }

    suspend fun deleteAssignment(assignment: AssignmentEntity) {
        dao.deleteAssignment(assignment)
        try { firestoreSync.deleteAssignmentFromCloud(assignment) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
    }

    suspend fun insertAnnouncement(announcement: AnnouncementEntity): Long {
        val id = dao.insertAnnouncement(announcement)
        val item = if (announcement.id == 0L) announcement.copy(id = id) else announcement
        try { firestoreSync.saveAnnouncementToCloud(item) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
        return id
    }

    suspend fun deleteAnnouncement(announcement: AnnouncementEntity) {
        dao.deleteAnnouncement(announcement)
        try { firestoreSync.deleteAnnouncementFromCloud(announcement) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
    }

    // Fees
    suspend fun insertFee(fee: FeeEntity): Long {
        val id = dao.insertFee(fee)
        val item = if (fee.id == 0L) fee.copy(id = id) else fee
        try { firestoreSync.saveFeeToCloud(item) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
        return id
    }

    suspend fun updateFee(fee: FeeEntity) {
        dao.updateFee(fee)
        try { firestoreSync.saveFeeToCloud(fee) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
    }

    suspend fun deleteFee(fee: FeeEntity) {
        dao.deleteFee(fee)
        try { firestoreSync.deleteFeeFromCloud(fee) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
    }

    // Timetable & Exams
    suspend fun insertTimetable(timetable: TimetableEntity): Long {
        val id = dao.insertTimetable(timetable)
        val item = if (timetable.id == 0L) timetable.copy(id = id) else timetable
        try { firestoreSync.saveTimetableToCloud(item) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
        return id
    }

    suspend fun deleteTimetable(timetable: TimetableEntity) {
        dao.deleteTimetable(timetable)
        try { firestoreSync.deleteTimetableFromCloud(timetable) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
    }

    suspend fun getTimetableForClassList(className: String): List<TimetableEntity> = dao.getTimetableForClassList(className)

    suspend fun insertExamSchedule(examSchedule: ExamScheduleEntity): Long {
        val id = dao.insertExamSchedule(examSchedule)
        val item = if (examSchedule.id == 0L) examSchedule.copy(id = id) else examSchedule
        try { firestoreSync.saveExamScheduleToCloud(item) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
        return id
    }

    suspend fun deleteExamSchedule(examSchedule: ExamScheduleEntity) {
        dao.deleteExamSchedule(examSchedule)
        try { firestoreSync.deleteExamScheduleFromCloud(examSchedule) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
    }

    // Grades
    suspend fun insertGrade(grade: GradeEntity): Long {
        val id = dao.insertGrade(grade)
        val item = if (grade.id == 0L) grade.copy(id = id) else grade
        try { firestoreSync.saveGradeToCloud(item) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
        return id
    }

    suspend fun deleteGrade(grade: GradeEntity) {
        dao.deleteGrade(grade)
        try { firestoreSync.deleteGradeFromCloud(grade) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
    }

    // Communication
    suspend fun insertMessage(message: CommunicationEntity): Long {
        val id = dao.insertMessage(message)
        val item = if (message.id == 0L) message.copy(id = id) else message
        try { firestoreSync.saveMessageToCloud(item) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
        return id
    }

    suspend fun deleteMessage(message: CommunicationEntity) {
        dao.deleteMessage(message)
        try { firestoreSync.deleteMessageFromCloud(message) } catch (e: Exception) { Log.e("SchoolRepository", "Cloud sync error", e) }
    }

    private suspend fun seedSampleDataIfEmpty() {
        val existingUsers = dao.getAllUsers().first()
        if (existingUsers.isEmpty()) {
            val adminUser = UserEntity(
                username = "dayush898",
                password = "admin123",
                fullName = "Ayush Dwivedi",
                role = "ADMIN",
                email = "dayush898@gmail.com",
                phone = "+91 9811100011"
            )
            insertUser(adminUser)
        }
    }
}
