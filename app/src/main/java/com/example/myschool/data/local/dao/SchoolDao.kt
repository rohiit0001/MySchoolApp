
package com.example.myschool.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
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
import kotlinx.coroutines.flow.Flow

@Dao
interface SchoolDao {

    // Users & Authentication

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users WHERE LOWER(username) = LOWER(:identifier) OR LOWER(email) = LOWER(:identifier) LIMIT 1")
    suspend fun getUserByUsernameOrEmail(identifier: String): UserEntity?

    @Query("SELECT * FROM users ORDER BY id ASC")
    fun getAllUsers(): Flow<List<UserEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)


    // Study Materials

    @Query("SELECT * FROM study_materials ORDER BY id DESC")
    fun getAllStudyMaterials(): Flow<List<StudyMaterialEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudyMaterial(studyMaterial: StudyMaterialEntity): Long

    @Delete
    suspend fun deleteStudyMaterial(studyMaterial: StudyMaterialEntity)


    // Classes & Sections

    @Query("SELECT * FROM classes ORDER BY className ASC, section ASC")
    fun getAllClasses(): Flow<List<ClassEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClass(classEntity: ClassEntity): Long

    @Update
    suspend fun updateClass(classEntity: ClassEntity)

    @Delete
    suspend fun deleteClass(classEntity: ClassEntity)


    // Subjects

    @Query("SELECT * FROM subjects ORDER BY subjectName ASC")
    fun getAllSubjects(): Flow<List<SubjectEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subjectEntity: SubjectEntity): Long

    @Delete
    suspend fun deleteSubject(subjectEntity: SubjectEntity)


    // Teachers

    @Query("SELECT * FROM teachers ORDER BY name ASC")
    fun getAllTeachers(): Flow<List<TeacherEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTeacher(teacher: TeacherEntity): Long

    @Delete
    suspend fun deleteTeacher(teacher: TeacherEntity)


    // Students

    @Query("SELECT * FROM students ORDER BY name ASC")
    fun getAllStudents(): Flow<List<StudentEntity>>

    @Query("SELECT * FROM students WHERE id = :id")
    suspend fun getStudentById(id: Long): StudentEntity?

    @Query("SELECT * FROM students WHERE className = :className ORDER BY rollNumber ASC")
    fun getStudentsByClass(className: String): Flow<List<StudentEntity>>

    @Query("SELECT COUNT(*) FROM students")
    fun getStudentCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStudent(student: StudentEntity): Long

    @Update
    suspend fun updateStudent(student: StudentEntity)

    @Delete
    suspend fun deleteStudent(student: StudentEntity)


    // Attendance

    @Query("SELECT * FROM attendance WHERE date = :date GROUP BY studentId ORDER BY id DESC")
    fun getAttendanceByDate(date: String): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE studentId = :studentId GROUP BY date ORDER BY date DESC")
    fun getAttendanceForStudent(studentId: Long): Flow<List<AttendanceEntity>>

    @Query("SELECT * FROM attendance WHERE studentId = :studentId AND date = :date LIMIT 1")
    suspend fun getAttendanceForStudentAndDate(studentId: Long, date: String): AttendanceEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAttendance(attendance: AttendanceEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAttendanceList(list: List<AttendanceEntity>)


    // Assignments

    @Query("SELECT * FROM assignments ORDER BY dueDate ASC")
    fun getAllAssignments(): Flow<List<AssignmentEntity>>

    @Query("SELECT * FROM assignments WHERE className = :className")
    fun getAssignmentsForClass(className: String): Flow<List<AssignmentEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAssignment(assignment: AssignmentEntity): Long

    @Update
    suspend fun updateAssignment(assignment: AssignmentEntity)

    @Delete
    suspend fun deleteAssignment(assignment: AssignmentEntity)


    // Announcements

    @Query("SELECT * FROM announcements ORDER BY id DESC")
    fun getAllAnnouncements(): Flow<List<AnnouncementEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAnnouncement(announcement: AnnouncementEntity): Long

    @Delete
    suspend fun deleteAnnouncement(announcement: AnnouncementEntity)


    // Fees

    @Query("SELECT * FROM fees ORDER BY studentName ASC")
    fun getAllFees(): Flow<List<FeeEntity>>

    @Query("SELECT * FROM fees WHERE studentId = :studentId")
    fun getFeeForStudent(studentId: Long): Flow<FeeEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFee(fee: FeeEntity): Long

    @Update
    suspend fun updateFee(fee: FeeEntity)

    @Delete
    suspend fun deleteFee(fee: FeeEntity)


    // Timetable

    @Query("SELECT * FROM timetable ORDER BY dayOfWeek ASC, startTime ASC")
    fun getAllTimetable(): Flow<List<TimetableEntity>>

    @Query("SELECT * FROM timetable WHERE className = :className ORDER BY dayOfWeek ASC, startTime ASC")
    fun getTimetableForClass(className: String): Flow<List<TimetableEntity>>

    @Query("SELECT * FROM timetable WHERE className = :className ORDER BY dayOfWeek ASC, startTime ASC")
    suspend fun getTimetableForClassList(className: String): List<TimetableEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimetable(timetable: TimetableEntity): Long

    @Delete
    suspend fun deleteTimetable(timetable: TimetableEntity)


    // Exam Schedules

    @Query("SELECT * FROM exam_schedules ORDER BY examDate ASC, startTime ASC")
    fun getAllExamSchedules(): Flow<List<ExamScheduleEntity>>

    @Query("SELECT * FROM exam_schedules WHERE className = :className ORDER BY examDate ASC")
    fun getExamSchedulesForClass(className: String): Flow<List<ExamScheduleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExamSchedule(examSchedule: ExamScheduleEntity): Long

    @Delete
    suspend fun deleteExamSchedule(examSchedule: ExamScheduleEntity)


    // Grades / Academic Performance

    @Query("SELECT * FROM grades ORDER BY id DESC")
    fun getAllGrades(): Flow<List<GradeEntity>>

    @Query("SELECT * FROM grades WHERE studentId = :studentId")
    fun getGradesForStudent(studentId: Long): Flow<List<GradeEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGrade(grade: GradeEntity): Long

    @Delete
    suspend fun deleteGrade(grade: GradeEntity)


    // Communication / Parent-Teacher Messages

    @Query("SELECT * FROM communication ORDER BY id DESC")
    fun getAllMessages(): Flow<List<CommunicationEntity>>

    @Query("SELECT * FROM communication WHERE studentId = :studentId ORDER BY id ASC")
    fun getMessagesForStudent(studentId: Long): Flow<List<CommunicationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: CommunicationEntity): Long

    @Delete
    suspend fun deleteMessage(message: CommunicationEntity)
}
