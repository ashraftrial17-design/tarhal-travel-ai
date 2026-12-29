package com.tirhal.ai.data.local

import android.content.Context
import androidx.sqlite.db.SupportSQLiteDatabase
import androidx.sqlite.db.SupportSQLiteOpenHelper
import androidx.sqlite.db.framework.FrameworkSQLiteOpenHelperFactory
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class RoomMigration12InstrumentedTest {

    @Test
    fun migrationPreservesExistingClientAndTravelerAndAppliesDefaults() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val databaseName = "migration-1-2-acceptance.db"
        context.deleteDatabase(databaseName)

        val helper = FrameworkSQLiteOpenHelperFactory().create(
            SupportSQLiteOpenHelper.Configuration.builder(context)
                .name(databaseName)
                .callback(object : SupportSQLiteOpenHelper.Callback(1) {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        // These CREATE statements are copied from the generated Room v1
                        // schema artifact produced from the historical v1 source revision.
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `clients` (" +
                                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                "`fullName` TEXT NOT NULL, `phoneNumber` TEXT NOT NULL, " +
                                "`email` TEXT, `address` TEXT, `notes` TEXT, " +
                                "`createdAt` INTEGER NOT NULL)"
                        )
                        db.execSQL(
                            "CREATE TABLE IF NOT EXISTS `travelers` (" +
                                "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, " +
                                "`clientId` INTEGER, `fullName` TEXT NOT NULL, " +
                                "`passportNumber` TEXT, `nationalId` TEXT, " +
                                "`nationality` TEXT, `dateOfBirth` TEXT, `gender` TEXT, " +
                                "`phoneNumber` TEXT, `notes` TEXT, `createdAt` INTEGER NOT NULL, " +
                                "FOREIGN KEY(`clientId`) REFERENCES `clients`(`id`) " +
                                "ON UPDATE NO ACTION ON DELETE SET NULL)"
                        )
                        db.execSQL(
                            "CREATE INDEX IF NOT EXISTS `index_travelers_clientId` " +
                                "ON `travelers` (`clientId`)"
                        )
                    }

                    override fun onUpgrade(
                        db: SupportSQLiteDatabase,
                        oldVersion: Int,
                        newVersion: Int
                    ) {
                        error("Unexpected automatic upgrade in v1 fixture: $oldVersion -> $newVersion")
                    }
                })
                .build()
        )

        try {
            val db = helper.writableDatabase
            db.execSQL("PRAGMA foreign_keys = ON")
            db.execSQL(
                "INSERT INTO clients (id, fullName, phoneNumber, email, address, notes, createdAt) " +
                    "VALUES (7, 'عميل محفوظ', '777', 'client@example.test', 'عدن', 'ملاحظة قديمة', 1700000000000)"
            )
            db.execSQL(
                "INSERT INTO travelers (id, clientId, fullName, createdAt) " +
                    "VALUES (8, 7, 'مسافر مرتبط', 1700000000001)"
            )

            DatabaseProvider.MIGRATION_1_2.migrate(db)

            db.query(
                "SELECT fullName, phoneNumber, email, address, notes, createdAt, " +
                    "whatsappNumber, preferredDestinations, lastTripDate, expectedNextTravelDate, " +
                    "travelCycleMonths, satisfactionRating FROM clients WHERE id = 7"
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("عميل محفوظ", cursor.getString(0))
                assertEquals("777", cursor.getString(1))
                assertEquals("client@example.test", cursor.getString(2))
                assertEquals("عدن", cursor.getString(3))
                assertEquals("ملاحظة قديمة", cursor.getString(4))
                assertEquals(1700000000000L, cursor.getLong(5))
                assertTrue(cursor.isNull(6))
                assertTrue(cursor.isNull(7))
                assertTrue(cursor.isNull(8))
                assertTrue(cursor.isNull(9))
                assertEquals(6, cursor.getInt(10))
                assertEquals(5, cursor.getInt(11))
            }

            db.query("SELECT clientId, fullName FROM travelers WHERE id = 8").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(7L, cursor.getLong(0))
                assertEquals("مسافر مرتبط", cursor.getString(1))
            }

            db.execSQL(
                "INSERT INTO clients (fullName, phoneNumber, createdAt) " +
                    "VALUES ('عميل جديد', '888', 1700000000002)"
            )
            db.query(
                "SELECT travelCycleMonths, satisfactionRating FROM clients WHERE phoneNumber = '888'"
            ).use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(6, cursor.getInt(0))
                assertEquals(5, cursor.getInt(1))
            }

            db.query("PRAGMA foreign_key_check").use { cursor ->
                assertFalse("Migration must preserve foreign-key integrity", cursor.moveToFirst())
            }
            db.query("PRAGMA integrity_check").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("ok", cursor.getString(0))
            }
        } finally {
            helper.close()
            context.deleteDatabase(databaseName)
        }
    }
}
