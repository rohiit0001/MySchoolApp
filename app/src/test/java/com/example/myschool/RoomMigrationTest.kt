package com.example.myschool

import com.example.myschool.data.local.MIGRATION_11_12
import com.example.myschool.data.local.MIGRATION_12_13
import com.example.myschool.data.local.MIGRATION_13_14
import com.example.myschool.data.local.MIGRATION_14_15
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class RoomMigrationTest {

    @Test
    fun testMigration11To12() {
        assertNotNull("Migration 11 to 12 must be defined", MIGRATION_11_12)
        assertEquals(11, MIGRATION_11_12.startVersion)
        assertEquals(12, MIGRATION_11_12.endVersion)
    }

    @Test
    fun testMigration12To13() {
        assertNotNull("Migration 12 to 13 must be defined", MIGRATION_12_13)
        assertEquals(12, MIGRATION_12_13.startVersion)
        assertEquals(13, MIGRATION_12_13.endVersion)
    }

    @Test
    fun testMigration13To14() {
        assertNotNull("Migration 13 to 14 must be defined", MIGRATION_13_14)
        assertEquals(13, MIGRATION_13_14.startVersion)
        assertEquals(14, MIGRATION_13_14.endVersion)
    }

    @Test
    fun testMigration14To15() {
        assertNotNull("Migration 14 to 15 must be defined", MIGRATION_14_15)
        assertEquals(14, MIGRATION_14_15.startVersion)
        assertEquals(15, MIGRATION_14_15.endVersion)
    }
}
