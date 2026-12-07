package com.example.myschool.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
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

val MIGRATION_11_12 = object : Migration(11, 12) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE students ADD COLUMN firebaseUid TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE teachers ADD COLUMN firebaseUid TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE attendance ADD COLUMN className TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE attendance ADD COLUMN subject TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE communication ADD COLUMN senderUid TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE communication ADD COLUMN recipientUid TEXT NOT NULL DEFAULT ''")
    }
}

val MIGRATION_12_13 = object : Migration(12, 13) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE announcements ADD COLUMN targetClass TEXT NOT NULL DEFAULT 'ALL'")
    }
}

val MIGRATION_13_14 = object : Migration(13, 14) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE announcements ADD COLUMN creatorUid TEXT NOT NULL DEFAULT ''")
    }
}

val MIGRATION_14_15 = object : Migration(14, 15) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE users ADD COLUMN assignedClass TEXT")
        db.execSQL("ALTER TABLE users ADD COLUMN assignedSubject TEXT")
    }
}

val MIGRATION_15_16 = object : Migration(15, 16) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE assignments ADD COLUMN description TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE assignments ADD COLUMN teacherName TEXT NOT NULL DEFAULT ''")
    }
}

@Database(
    entities = [
        StudentEntity::class,
        AttendanceEntity::class,
        AssignmentEntity::class,
        AnnouncementEntity::class,
        FeeEntity::class,
        TimetableEntity::class,
        ExamScheduleEntity::class,
        GradeEntity::class,
        CommunicationEntity::class,
        UserEntity::class,
        TeacherEntity::class,
        ClassEntity::class,
        SubjectEntity::class,
        StudyMaterialEntity::class
    ],
    version = 16,
    exportSchema = false
)
abstract class SchoolDatabase : RoomDatabase() {

    abstract fun schoolDao(): SchoolDao

    companion object {
        @Volatile
        private var INSTANCE: SchoolDatabase? = null

        fun getDatabase(context: Context): SchoolDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SchoolDatabase::class.java,
                    "myschool_database_v13"
                )
                    .addMigrations(MIGRATION_11_12, MIGRATION_12_13, MIGRATION_13_14, MIGRATION_14_15, MIGRATION_15_16)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
