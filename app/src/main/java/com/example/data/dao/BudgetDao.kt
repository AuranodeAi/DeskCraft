package com.example.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.data.model.DefaultTemplateItem
import com.example.data.model.ExpenseItem
import com.example.data.model.MonthSheet
import kotlinx.coroutines.flow.Flow

@Dao
interface BudgetDao {
    // Month Sheets
    @Query("SELECT * FROM month_sheets ORDER BY year DESC, month DESC, id DESC")
    fun getAllMonthSheets(): Flow<List<MonthSheet>>

    @Query("SELECT * FROM month_sheets WHERE id = :id LIMIT 1")
    fun getMonthSheetById(id: Long): Flow<MonthSheet?>

    @Query("SELECT * FROM month_sheets WHERE id = :id LIMIT 1")
    suspend fun getMonthSheetByIdSync(id: Long): MonthSheet?

    @Query("SELECT COUNT(*) FROM month_sheets")
    suspend fun getMonthSheetCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMonthSheet(sheet: MonthSheet): Long

    @Update
    suspend fun updateMonthSheet(sheet: MonthSheet)

    @Delete
    suspend fun deleteMonthSheet(sheet: MonthSheet)

    // Expense Items
    @Query("SELECT * FROM expense_items WHERE sheetId = :sheetId ORDER BY category ASC, id ASC")
    fun getExpensesForSheet(sheetId: Long): Flow<List<ExpenseItem>>

    @Query("SELECT * FROM expense_items WHERE sheetId = :sheetId ORDER BY category ASC, id ASC")
    suspend fun getExpensesForSheetSync(sheetId: Long): List<ExpenseItem>

    @Query("SELECT * FROM expense_items")
    fun getAllExpenses(): Flow<List<ExpenseItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(item: ExpenseItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(items: List<ExpenseItem>)

    @Update
    suspend fun updateExpense(item: ExpenseItem)

    @Delete
    suspend fun deleteExpense(item: ExpenseItem)

    @Query("DELETE FROM expense_items WHERE id = :id")
    suspend fun deleteExpenseById(id: Long)

    // Default Template Items
    @Query("SELECT * FROM default_templates ORDER BY category ASC, sortOrder ASC, id ASC")
    fun getAllTemplateItems(): Flow<List<DefaultTemplateItem>>

    @Query("SELECT * FROM default_templates ORDER BY category ASC, sortOrder ASC, id ASC")
    suspend fun getTemplateItemsSync(): List<DefaultTemplateItem>

    @Query("SELECT COUNT(*) FROM default_templates")
    suspend fun getTemplateCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplateItem(item: DefaultTemplateItem): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemplateItems(items: List<DefaultTemplateItem>)

    @Update
    suspend fun updateTemplateItem(item: DefaultTemplateItem)

    @Delete
    suspend fun deleteTemplateItem(item: DefaultTemplateItem)

    @Query("DELETE FROM default_templates WHERE id = :id")
    suspend fun deleteTemplateItemById(id: Long)

    @Query("DELETE FROM default_templates")
    suspend fun clearTemplateItems()

    @Query("DELETE FROM month_sheets")
    suspend fun clearMonthSheets()

    @Query("DELETE FROM expense_items")
    suspend fun clearExpenses()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMonthSheets(sheets: List<MonthSheet>)

    @Query("SELECT * FROM month_sheets")
    suspend fun getAllMonthSheetsSync(): List<MonthSheet>

    @Query("SELECT * FROM expense_items")
    suspend fun getAllExpensesSync(): List<ExpenseItem>
}
