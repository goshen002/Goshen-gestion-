package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "partners")
data class Partner(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val phone: String,
    val whatsapp: String,
    val address: String,
    val email: String,
    val groupName: String, // e.g., "Kinshasa", "Gombe", "VIP"
    val createdAt: Long = System.currentTimeMillis(),
    val status: String = "Actif" // "Actif" or "Inactif"
)

@Entity(tableName = "sheet_configs")
data class SheetConfig(
    @PrimaryKey val id: String, // lowercase identifier e.g. "kinshasa", "gombe", "vip"
    val name: String,
    val customColumnsJson: String = "" // Custom columns separated by commas e.g. "Secteur,Sponsor"
)

@Entity(tableName = "sheet_payments")
data class SheetPayment(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val partnerId: Int,
    val sheetId: String, // links to SheetConfig.id
    val amountExpected: Double,
    val amountPaid: Double,
    val dueDate: String, // YYYY-MM-DD
    val status: String = "Impayé", // "Payé", "Partiel", "Impayé"
    val customValuesJson: String = "" // Custom answers stored as key:value;key2:value2
)

@Entity(tableName = "payment_history")
data class PaymentHistory(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val partnerId: Int,
    val partnerName: String,
    val date: Long = System.currentTimeMillis(),
    val amount: Double,
    val agentName: String,
    val method: String, // "M-Pesa", "Orange Money", "Airtel Money", "Cash", "Banque"
    val comment: String = ""
)

@Entity(tableName = "employees")
data class Employee(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val function: String, // "Super Administrateur", "Administrateur", "Agent", "Secrétaire"
    val phone: String,
    val email: String,
    val status: String = "Actif" // "Actif" or "Inactif"
)

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val description: String,
    val assignedTo: String, // Employee name
    val dueDate: Long,
    val priority: String, // "Haute", "Moyenne", "Basse"
    val status: String = "En attente" // "En attente", "En cours", "Terminé"
)

@Entity(tableName = "app_notifications")
data class AppNotification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val type: String = "INFO" // "PAYMENT", "PARTNER", "TASK", "WHATSAPP"
)
