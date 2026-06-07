package com.example.data

import kotlinx.coroutines.flow.Flow

class DataRepository(private val db: AppDatabase) {

    val allPartners: Flow<List<Partner>> = db.partnerDao().getAllPartners()
    val allConfigs: Flow<List<SheetConfig>> = db.sheetConfigDao().getAllConfigs()
    val allSheetPayments: Flow<List<SheetPayment>> = db.sheetPaymentDao().getAllSheetPayments()
    val allPaymentsHistory: Flow<List<PaymentHistory>> = db.paymentHistoryDao().getAllPaymentsHistory()
    val allEmployees: Flow<List<Employee>> = db.employeeDao().getAllEmployees()
    val allTasks: Flow<List<Task>> = db.taskDao().getAllTasks()
    val allNotifications: Flow<List<AppNotification>> = db.appNotificationDao().getAllNotifications()

    fun getPaymentsBySheet(sheetId: String): Flow<List<SheetPayment>> {
        return db.sheetPaymentDao().getPaymentsBySheet(sheetId)
    }

    suspend fun insertPartner(partner: Partner): Long {
        return db.partnerDao().insertPartner(partner)
    }

    suspend fun updatePartner(partner: Partner) {
        db.partnerDao().updatePartner(partner)
    }

    suspend fun deletePartner(partner: Partner) {
        db.partnerDao().deletePartner(partner)
    }

    suspend fun insertConfig(config: SheetConfig) {
        db.sheetConfigDao().insertConfig(config)
    }

    suspend fun deleteConfig(config: SheetConfig) {
        db.sheetConfigDao().deleteConfig(config)
    }

    suspend fun insertSheetPayment(payment: SheetPayment) {
        db.sheetPaymentDao().insertSheetPayment(payment)
    }

    suspend fun updateSheetPayment(payment: SheetPayment) {
        db.sheetPaymentDao().updateSheetPayment(payment)
    }

    suspend fun deleteSheetPayment(id: Int) {
        db.sheetPaymentDao().deleteSheetPayment(id)
    }

    suspend fun insertPaymentHistory(history: PaymentHistory) {
        db.paymentHistoryDao().insertPayment(history)
    }

    suspend fun insertEmployee(employee: Employee) {
        db.employeeDao().insertEmployee(employee)
    }

    suspend fun updateEmployee(employee: Employee) {
        db.employeeDao().updateEmployee(employee)
    }

    suspend fun deleteEmployee(employee: Employee) {
        db.employeeDao().deleteEmployee(employee)
    }

    suspend fun insertTask(task: Task) {
        db.taskDao().insertTask(task)
    }

    suspend fun updateTask(task: Task) {
        db.taskDao().updateTask(task)
    }

    suspend fun deleteTask(task: Task) {
        db.taskDao().deleteTask(task)
    }

    suspend fun insertNotification(notification: AppNotification) {
        db.appNotificationDao().insertNotification(notification)
    }
}
