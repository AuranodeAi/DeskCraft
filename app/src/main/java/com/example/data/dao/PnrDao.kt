package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.PnrRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface PnrDao {

    @Query("SELECT * FROM pnr_records ORDER BY journeyTimestamp ASC")
    fun getAllPnrAscending(): Flow<List<PnrRecord>>

    @Query("SELECT * FROM pnr_records ORDER BY journeyTimestamp DESC")
    fun getAllPnrDescending(): Flow<List<PnrRecord>>

    @Query("SELECT * FROM pnr_records WHERE pnrNumber = :pnrNumber LIMIT 1")
    suspend fun getPnrByNumber(pnrNumber: String): PnrRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPnr(record: PnrRecord): Long

    @Update
    suspend fun updatePnr(record: PnrRecord)

    @Delete
    suspend fun deletePnr(record: PnrRecord)

    @Query("DELETE FROM pnr_records WHERE id = :id")
    suspend fun deletePnrById(id: Long)

    @Query("DELETE FROM pnr_records")
    suspend fun clearPnrRecords()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPnrRecords(records: List<PnrRecord>)

    @Query("SELECT * FROM pnr_records")
    suspend fun getAllPnrSync(): List<PnrRecord>
}
