package com.nammasanthe.ledger.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.nammasanthe.ledger.data.local.entity.Customer
import kotlinx.coroutines.flow.Flow

@Dao
interface CustomerDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: Customer): Long

    @Update
    suspend fun updateCustomer(customer: Customer)

    @Query("SELECT * FROM customers ORDER BY name ASC")
    fun getAllCustomers(): Flow<List<Customer>>

    @Query("SELECT * FROM customers WHERE id = :id")
    fun getCustomerById(id: Int): Flow<Customer?>

    @Query("SELECT * FROM customers WHERE name LIKE '%' || :searchQuery || '%' ORDER BY name ASC")
    fun searchCustomers(searchQuery: String): Flow<List<Customer>>
    
    @Query("SELECT SUM(pendingDues) FROM customers")
    fun getTotalPendingDues(): Flow<Double?>
    
    @Query("SELECT SUM(totalCredit) FROM customers")
    fun getTotalCreditGiven(): Flow<Double?>
}
