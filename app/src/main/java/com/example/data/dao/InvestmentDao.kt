package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.InvestmentItem
import kotlinx.coroutines.flow.Flow

@Dao
interface InvestmentDao {
    @Query("SELECT * FROM investments ORDER BY dueTimestamp ASC, id DESC")
    fun getAllInvestments(): Flow<List<InvestmentItem>>

    @Query("SELECT * FROM investments WHERE id = :id LIMIT 1")
    fun getInvestmentById(id: Long): Flow<InvestmentItem?>

    @Query("SELECT COUNT(*) FROM investments")
    suspend fun getInvestmentCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvestment(investment: InvestmentItem): Long

    @Update
    suspend fun updateInvestment(investment: InvestmentItem)

    @Delete
    suspend fun deleteInvestment(investment: InvestmentItem)

    @Query("DELETE FROM investments WHERE id = :id")
    suspend fun deleteInvestmentById(id: Long)

    @Query("DELETE FROM investments")
    suspend fun clearInvestments()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvestments(investments: List<InvestmentItem>)

    @Query("SELECT * FROM investments")
    suspend fun getAllInvestmentsSync(): List<InvestmentItem>
}
