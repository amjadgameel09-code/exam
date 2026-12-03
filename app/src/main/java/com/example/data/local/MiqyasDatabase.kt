package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [AyahEntity::class, ExamRecordEntity::class],
    version = 2,
    exportSchema = false
)
abstract class MiqyasDatabase : RoomDatabase() {
    abstract fun ayahDao(): AyahDao
    abstract fun examRecordDao(): ExamRecordDao

    companion object {
        @Volatile
        private var INSTANCE: MiqyasDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE exam_records ADD COLUMN durationMinutes INTEGER NOT NULL DEFAULT 20")
                db.execSQL("ALTER TABLE exam_records ADD COLUMN elapsedSeconds INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE exam_records ADD COLUMN completedCount INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): MiqyasDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    MiqyasDatabase::class.java,
                    "miqyas_quran_db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
