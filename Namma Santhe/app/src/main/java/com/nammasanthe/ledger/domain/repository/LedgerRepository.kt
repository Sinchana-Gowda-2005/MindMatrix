package com.nammasanthe.ledger.domain.repository

import com.nammasanthe.ledger.data.local.dao.CustomerDao
import com.nammasanthe.ledger.data.local.dao.TransactionDao
import com.nammasanthe.ledger.data.local.entity.Customer
import com.nammasanthe.ledger.data.local.entity.Transaction
import com.nammasanthe.ledger.data.local.entity.TransactionType
import kotlinx.coroutines.flow.Flow
import java.util.Calendar

class LedgerRepository(
    private val customerDao: CustomerDao,
    private val transactionDao: TransactionDao
) {
    val allCustomers: Flow<List<Customer>> = customerDao.getAllCustomers()
    val totalPendingDues: Flow<Double?> = customerDao.getTotalPendingDues()
    val totalCreditGiven: Flow<Double?> = customerDao.getTotalCreditGiven()
    
    fun getTodayCredit(): Flow<Double?> {
        return transactionDao.getTodayCredit(getStartOfDay())
    }
    
    fun getTodaySales(): Flow<Double?> {
        return transactionDao.getTodaySales(getStartOfDay())
    }

    suspend fun addCustomer(name: String, phone: String): Long {
        val customer = Customer(name = name, phone = phone)
        return customerDao.insertCustomer(customer)
    }
    
    fun searchCustomers(query: String): Flow<List<Customer>> {
        return customerDao.searchCustomers(query)
    }

    fun getCustomerById(id: Int): Flow<Customer?> {
        return customerDao.getCustomerById(id)
    }

    fun getCustomerTransactions(customerId: Int): Flow<List<Transaction>> {
        return transactionDao.getTransactionsForCustomer(customerId)
    }

    suspend fun addTransaction(customerId: Int, amount: Double, type: TransactionType, notes: String = "") {
        // 1. Add Transaction
        val transaction = Transaction(
            customerId = customerId,
            amount = amount,
            type = type,
            timestamp = System.currentTimeMillis(),
            notes = notes
        )
        transactionDao.insertTransaction(transaction)

        // 2. Update Customer Balance
        // We can't use the Flow directly here to get the current customer, so we need a one-off query or we just pass the current customer.
        // For simplicity, let's just make the ViewModel handle fetching the current customer and updating, OR we can add a suspend function to DAO.
    }
    
    suspend fun updateCustomerBalance(customer: Customer, amount: Double, type: TransactionType) {
        val newCredit = if (type == TransactionType.CREDIT) customer.totalCredit + amount else customer.totalCredit
        val newPaid = if (type == TransactionType.PAYMENT) customer.totalPaid + amount else customer.totalPaid
        val newPending = newCredit - newPaid
        
        val updatedCustomer = customer.copy(
            totalCredit = newCredit,
            totalPaid = newPaid,
            pendingDues = newPending
        )
        customerDao.updateCustomer(updatedCustomer)
    }

    private fun getStartOfDay(): Long {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.HOUR_OF_DAY, 0)
        calendar.set(Calendar.MINUTE, 0)
        calendar.set(Calendar.SECOND, 0)
        calendar.set(Calendar.MILLISECOND, 0)
        return calendar.timeInMillis
    }
}
