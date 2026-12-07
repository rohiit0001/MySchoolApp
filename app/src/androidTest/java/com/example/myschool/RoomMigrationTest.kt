package com.example.myschool

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.myschool.data.local.SchoolDatabase
import com.example.myschool.data.local.MIGRATION_11_12
import com.example.myschool.data.local.MIGRATION_12_13
import com.example.myschool.data.local.MIGRATION_13_14
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException

@RunWith(AndroidJUnit4::class)
class RoomMigrationTest {

    private val TEST_DB = "migration-test"

    @get:Rule
    val helper: MigrationTestHelper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        SchoolDatabase::class.java.canonicalName,
        FrameworkSQLiteOpenHelperFactory()
    )

    @Test
    @Throws(IOException::class)
    fun migrate11To14() {
        var db = helper.createDatabase(TEST_DB, 11).apply {
            execSQL("INSERT INTO students (id, name, rollNumber, className, section) VALUES (1, 'Test Student', '101', 'Grade 10', 'A')")
            execSQL("INSERT INTO teachers (id, name, email, subject, assignedClass, phone, username) VALUES (1, 'Test Teacher', 't@school.com', 'Math', 'Grade 10', '12345', 'teacher')")
            execSQL("INSERT INTO attendance (id, studentId, date, status) VALUES (1, 1, '2026-11-30', 'PRESENT')")
            execSQL("INSERT INTO communication (id, studentId, studentName, parentName, teacherName, message, date, sender, status) VALUES (1, 1, 'Test', 'Parent', 'Teacher', 'Hello', 'Today', 'PARENT', 'READ')")
            execSQL("INSERT INTO announcements (id, title, description, date, priority) VALUES (1, 'Title', 'Desc', 'Today', 'NORMAL')")
            close()
        }

        db = helper.runMigrationsAndValidate(TEST_DB, 14, true, MIGRATION_11_12, MIGRATION_12_13, MIGRATION_13_14)
    }
}
