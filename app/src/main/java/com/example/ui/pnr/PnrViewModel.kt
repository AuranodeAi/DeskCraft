package com.example.ui.pnr

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.PnrRecord
import com.example.data.network.RailwayApiService
import com.example.data.repository.BudgetWiseRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class PnrViewModel(private val repository: BudgetWiseRepository) : ViewModel() {

    // 3-state sorting cycle:
    // 0 = default (Latest to Oldest - Descending)
    // 1 = first click (Latest to Oldest - Descending)
    // 2 = second click (Oldest to Latest - Ascending)
    // third click returns to 0
    private val _sortCycleState = MutableStateFlow(0)
    val sortCycleState: StateFlow<Int> = _sortCycleState.asStateFlow()

    // Default sorting: Latest Journey Date to Oldest (Descending)
    private val _isDateSortAscending = MutableStateFlow(false)
    val isDateSortAscending: StateFlow<Boolean> = _isDateSortAscending.asStateFlow()

    private val _searchFilter = MutableStateFlow("")
    val searchFilter: StateFlow<String> = _searchFilter.asStateFlow()

    private val _isFetching = MutableStateFlow(false)
    val isFetching: StateFlow<Boolean> = _isFetching.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _successMessage = MutableStateFlow<String?>(null)
    val successMessage: StateFlow<String?> = _successMessage.asStateFlow()

    val pnrList: StateFlow<List<PnrRecord>> = _isDateSortAscending.flatMapLatest { ascending ->
        if (ascending) repository.allPnrAscending else repository.allPnrDescending
    }.combine(_searchFilter) { list, query ->
        if (query.isBlank()) {
            list
        } else {
            val q = query.trim().lowercase()
            list.filter {
                it.pnrNumber.contains(q) ||
                        it.trainNumber.lowercase().contains(q) ||
                        it.trainName.lowercase().contains(q) ||
                        it.fromStation.lowercase().contains(q) ||
                        it.toStation.lowercase().contains(q) ||
                        it.journeyDate.contains(q)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun cycleDateSort() {
        val next = (_sortCycleState.value + 1) % 3
        _sortCycleState.value = next
        _isDateSortAscending.value = (next == 2)
    }

    fun resetDateSort() {
        _sortCycleState.value = 0
        _isDateSortAscending.value = false
    }

    fun toggleDateSort() {
        cycleDateSort()
    }

    fun setSearchFilter(query: String) {
        _searchFilter.value = query
    }

    fun clearMessages() {
        _errorMessage.value = null
        _successMessage.value = null
    }

    fun fetchAndSavePnr(pnrNumber: String) {
        val clean = pnrNumber.trim().filter { it.isDigit() }
        if (clean.length != 10) {
            _errorMessage.value = "Please enter a valid 10-digit Indian Railway PNR number."
            return
        }

        viewModelScope.launch {
            _isFetching.value = true
            _errorMessage.value = null
            _successMessage.value = null

            val result = RailwayApiService.fetchPnrStatus(clean)
            result.onSuccess { record ->
                repository.savePnrRecord(record)
                _successMessage.value = "Fetched & saved PNR ${record.pnrNumber} (${record.trainName}) successfully!"
            }.onFailure { error ->
                _errorMessage.value = error.localizedMessage ?: "Failed to fetch PNR status from railway API."
            }
            _isFetching.value = false
        }
    }

    fun deletePnr(record: PnrRecord) {
        viewModelScope.launch {
            repository.deletePnrRecord(record)
            _successMessage.value = "PNR ${record.pnrNumber} removed from table."
        }
    }

    fun refreshPnr(record: PnrRecord) {
        viewModelScope.launch {
            _isFetching.value = true
            val result = RailwayApiService.fetchPnrStatus(record.pnrNumber)
            result.onSuccess { updated ->
                repository.savePnrRecord(updated.copy(id = record.id))
                _successMessage.value = "Status refreshed for PNR ${record.pnrNumber}."
            }.onFailure {
                _errorMessage.value = "Could not refresh PNR ${record.pnrNumber}."
            }
            _isFetching.value = false
        }
    }

    companion object {
        fun provideFactory(repository: BudgetWiseRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return PnrViewModel(repository) as T
                }
            }
    }
}
