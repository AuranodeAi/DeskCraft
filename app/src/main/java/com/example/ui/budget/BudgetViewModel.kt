package com.example.ui.budget

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.DefaultTemplateItem
import com.example.data.model.ExpenseItem
import com.example.data.model.MonthSheet
import com.example.data.repository.BudgetWiseRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class BudgetViewModel(private val repository: BudgetWiseRepository) : ViewModel() {

    val currencySymbol: StateFlow<String> = repository.currencySymbol
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "₹")

    val isAuthenticated: StateFlow<Boolean> = repository.isAuthenticated
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun setAuthenticated(isAuth: Boolean) {
        viewModelScope.launch {
            repository.setAuthenticated(isAuth)
        }
    }

    val allSheets: StateFlow<List<MonthSheet>> = repository.allMonthSheets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedSheetId = MutableStateFlow<Long?>(null)
    val selectedSheetId: StateFlow<Long?> = _selectedSheetId.asStateFlow()

    val currentSheet: StateFlow<MonthSheet?> = combine(allSheets, selectedSheetId) { sheets, selectedId ->
        if (sheets.isEmpty()) null
        else sheets.find { it.id == selectedId } ?: sheets.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val currentExpenses: StateFlow<List<ExpenseItem>> = currentSheet.flatMapLatest { sheet ->
        if (sheet != null) {
            repository.getExpensesForSheet(sheet.id)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val masterTemplates: StateFlow<List<DefaultTemplateItem>> = repository.allTemplateItems
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val spendingTrends: StateFlow<List<MonthlySpendingTrendPoint>> = combine(allSheets, repository.allExpenses) { sheets, expenses ->
        sheets.sortedWith(compareBy({ it.year }, { it.month })).takeLast(6).map { sheet ->
            val spent = expenses.filter { it.sheetId == sheet.id }.sumOf { it.amount }
            val short = sheet.name.split(" ").firstOrNull()?.take(3) ?: sheet.name
            MonthlySpendingTrendPoint(
                sheetId = sheet.id,
                monthName = sheet.name,
                shortName = short,
                totalSpent = spent,
                targetBudget = sheet.targetBudget
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectSheet(sheetId: Long) {
        _selectedSheetId.value = sheetId
    }

    fun createMonthSheet(name: String, year: Int, month: Int, targetBudget: Double) {
        viewModelScope.launch {
            val newId = repository.createMonthSheetWithTemplate(name, year, month, targetBudget)
            _selectedSheetId.value = newId
        }
    }

    fun deleteMonthSheet(sheet: MonthSheet) {
        viewModelScope.launch {
            repository.deleteMonthSheet(sheet)
            _selectedSheetId.value = null
        }
    }

    fun addExpense(sheetId: Long, name: String, category: String, amount: Double, isPaid: Boolean, notes: String = "") {
        viewModelScope.launch {
            repository.addExpense(
                ExpenseItem(
                    sheetId = sheetId,
                    name = name,
                    category = category,
                    amount = amount,
                    isPaid = isPaid,
                    notes = notes
                )
            )
        }
    }

    fun updateExpense(expense: ExpenseItem) {
        viewModelScope.launch {
            repository.updateExpense(expense)
        }
    }

    fun toggleExpensePaid(expense: ExpenseItem) {
        viewModelScope.launch {
            repository.toggleExpensePaid(expense)
        }
    }

    fun deleteExpense(expense: ExpenseItem) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
        }
    }

    fun setCurrency(symbol: String) {
        viewModelScope.launch {
            repository.setCurrencySymbol(symbol)
        }
    }

    fun addTemplateItem(name: String, category: String, amount: Double) {
        viewModelScope.launch {
            repository.addTemplateItem(
                DefaultTemplateItem(
                    name = name,
                    category = category,
                    defaultAmount = amount
                )
            )
        }
    }

    fun updateTemplateItem(item: DefaultTemplateItem) {
        viewModelScope.launch {
            repository.updateTemplateItem(item)
        }
    }

    fun deleteTemplateItem(item: DefaultTemplateItem) {
        viewModelScope.launch {
            repository.deleteTemplateItem(item)
        }
    }

    fun resetMasterTemplates() {
        viewModelScope.launch {
            repository.resetDefaultTemplates()
        }
    }

    companion object {
        fun provideFactory(repository: BudgetWiseRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return BudgetViewModel(repository) as T
                }
            }
    }
}

data class MonthlySpendingTrendPoint(
    val sheetId: Long,
    val monthName: String,
    val shortName: String,
    val totalSpent: Double,
    val targetBudget: Double
)

