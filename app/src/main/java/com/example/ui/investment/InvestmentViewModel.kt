package com.example.ui.investment

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.InvestmentItem
import com.example.data.repository.BudgetWiseRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class InvestmentViewModel(private val repository: BudgetWiseRepository) : ViewModel() {

    val currencySymbol: StateFlow<String> = repository.currencySymbol
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "₹")

    val allInvestments: StateFlow<List<InvestmentItem>> = repository.allInvestments
        .map { list ->
            // Dynamically refresh status based on current time
            val now = System.currentTimeMillis()
            val thirtyDaysMillis = 30L * 24 * 60 * 60 * 1000
            list.map { item ->
                val computedStatus = when {
                    item.dueTimestamp in 1 until now -> "Matured"
                    item.dueTimestamp in now until (now + thirtyDaysMillis) -> "Due Soon"
                    else -> item.status.ifBlank { "Active" }
                }
                if (computedStatus != item.status) item.copy(status = computedStatus) else item
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val totalInvested: StateFlow<Double> = allInvestments
        .map { list -> list.sumOf { it.amount } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    fun addInvestment(
        name: String,
        description: String,
        amount: Double,
        createdDate: String,
        dueDate: String,
        dueTimestamp: Long,
        status: String,
        investmentType: String,
        platform: String,
        accountOrFolioNumber: String,
        nomineeName: String,
        notes: String
    ) {
        viewModelScope.launch {
            repository.addInvestment(
                InvestmentItem(
                    name = name,
                    description = description,
                    amount = amount,
                    createdDate = createdDate,
                    dueDate = dueDate,
                    dueTimestamp = dueTimestamp,
                    status = status,
                    investmentType = investmentType,
                    platform = platform,
                    accountOrFolioNumber = accountOrFolioNumber,
                    nomineeName = nomineeName,
                    notes = notes
                )
            )
        }
    }

    fun updateInvestment(investment: InvestmentItem) {
        viewModelScope.launch {
            repository.updateInvestment(investment)
        }
    }

    fun deleteInvestment(investment: InvestmentItem) {
        viewModelScope.launch {
            repository.deleteInvestment(investment)
        }
    }

    companion object {
        fun provideFactory(repository: BudgetWiseRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return InvestmentViewModel(repository) as T
                }
            }
    }
}
