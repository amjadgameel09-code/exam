package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AyahDao {
    @Query("SELECT COUNT(*) FROM ayahs")
    fun observeAyahCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM ayahs")
    suspend fun getAyahCount(): Int

    @Query("SELECT * FROM ayahs ORDER BY globalNumber ASC")
    suspend fun getAllAyahsOrdered(): List<AyahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(ayahs: List<AyahEntity>)

    @Query("DELETE FROM ayahs")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAllAyahs(ayahs: List<AyahEntity>) {
        deleteAll()
        insertAll(ayahs)
    }
}

@Dao
interface ExamRecordDao {
    @Query("SELECT * FROM exam_records ORDER BY timestamp DESC")
    fun observeAllRecords(): Flow<List<ExamRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecord(record: ExamRecordEntity): Long

    @Query("DELETE FROM exam_records WHERE id = :id")
    suspend fun deleteById(id: Long)
}
