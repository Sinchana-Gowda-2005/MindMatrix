package com.nammasanthe.ledger.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.nammasanthe.ledger.data.local.entity.Customer
import com.nammasanthe.ledger.data.local.entity.TransactionType
import com.nammasanthe.ledger.domain.repository.LedgerRepository
import com.nammasanthe.ledger.domain.repository.AiService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LedgerViewModel(
    private val repository: LedgerRepository,
    private val aiService: AiService = AiService()
) : ViewModel() {

    val allCustomers = repository.allCustomers.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    // Dashboard Totals
    val totalPendingDues = repository.totalPendingDues.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    val totalCreditGiven = repository.totalCreditGiven.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    val todayCredit = repository.getTodayCredit().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)
    val todaySales = repository.getTodaySales().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0.0)

    val searchResults = combine(repository.allCustomers, _searchQuery) { customers, query ->
        if (query.isBlank()) {
            customers
        } else {
            customers.filter { it.name.contains(query, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun addCustomer(name: String, phone: String, onComplete: (Int) -> Unit) {
        viewModelScope.launch {
            val id = repository.addCustomer(name, phone)
            onComplete(id.toInt())
        }
    }

    fun addTransaction(customer: Customer, amount: Double, type: TransactionType) {
        viewModelScope.launch {
            repository.addTransaction(customer.id, amount, type)
            repository.updateCustomerBalance(customer, amount, type)
        }
    }
    
    fun getCustomerById(id: Int) = repository.getCustomerById(id)
    
    fun getTransactionsForCustomer(id: Int) = repository.getCustomerTransactions(id)

    suspend fun getAiAnswer(query: String): String {
        val totalPending = totalPendingDues.value ?: 0.0
        val salesToday = todaySales.value ?: 0.0
        val context = "Today's Total Sales: ₹${salesToday}\nTotal Pending Dues (Outstanding): ₹${totalPending}"
        return aiService.getAnswer(query, context)
    }
}

class LedgerViewModelFactory(private val repository: LedgerRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(LedgerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return LedgerViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
