package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PartnerDao {
    @Query("SELECT * FROM partners ORDER BY name ASC")
    fun getAllPartners(): Flow<List<Partner>>

    @Query("SELECT * FROM partners WHERE id = :id")
    suspend fun getPartnerById(id: Int): Partner?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartner(partner: Partner): Long

    @Update
    suspend fun updatePartner(partner: Partner)

    @Delete
    suspend fun deletePartner(partner: Partner)
}

@Dao
interface SheetConfigDao {
    @Query("SELECT * FROM sheet_configs ORDER BY name ASC")
    fun getAllConfigs(): Flow<List<SheetConfig>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConfig(config: SheetConfig)

    @Delete
    suspend fun deleteConfig(config: SheetConfig)
}

@Dao
interface SheetPaymentDao {
    @Query("SELECT * FROM sheet_payments WHERE sheetId = :sheetId")
    fun getPaymentsBySheet(sheetId: String): Flow<List<SheetPayment>>

    @Query("SELECT * FROM sheet_payments")
    fun getAllSheetPayments(): Flow<List<SheetPayment>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSheetPayment(payment: SheetPayment)

    @Update
    suspend fun updateSheetPayment(payment: SheetPayment)

    @Query("DELETE FROM sheet_payments WHERE id = :id")
    suspend fun deleteSheetPayment(id: Int)
}

@Dao
interface PaymentHistoryDao {
    @Query("SELECT * FROM payment_history ORDER BY date DESC")
    fun getAllPaymentsHistory(): Flow<List<PaymentHistory>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentHistory)
}

@Dao
interface EmployeeDao {
    @Query("SELECT * FROM employees ORDER BY name ASC")
    fun getAllEmployees(): Flow<List<Employee>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEmployee(employee: Employee)

    @Update
    suspend fun updateEmployee(employee: Employee)

    @Delete
    suspend fun deleteEmployee(employee: Employee)
}

@Dao
interface TaskDao {
    @Query("SELECT * FROM tasks ORDER BY dueDate ASC")
    fun getAllTasks(): Flow<List<Task>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: Task)

    @Update
    suspend fun updateTask(task: Task)

    @Delete
    suspend fun deleteTask(task: Task)
}

@Dao
interface AppNotificationDao {
    @Query("SELECT * FROM app_notifications ORDER BY timestamp DESC LIMIT 50")
    fun getAllNotifications(): Flow<List<AppNotification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: AppNotification)
}
