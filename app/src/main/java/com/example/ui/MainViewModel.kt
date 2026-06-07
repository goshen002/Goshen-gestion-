package com.example.ui

import android.app.Application
import android.widget.Toast
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class Destination {
    Auth,
    Dashboard,
    Partners,
    Sheets,
    Payments,
    Employees,
    Tasks,
    Notifications,
    WhatsApp,
    Reports
}

enum class AppCurrency(val code: String, val symbol: String, val rateToUsd: Double, val suffix: Boolean) {
    USD("USD", "$", 1.0, false),
    CDF("CDF", "FC", 2800.0, true),
    EUR("EUR", "€", 0.92, true),
    GBP("GBP", "£", 0.81, false)
}

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository = DataRepository(db)

    // Auth & Multi-tenant state
    private val _isLoggedIn = MutableStateFlow(true) // Fallback initially, updated below in init
    val isLoggedIn = _isLoggedIn.asStateFlow()

    private val _userRole = MutableStateFlow("Super Administrateur") // Super Administrateur, Administrateur, Agent, Secrétaire
    val userRole = _userRole.asStateFlow()

    private val _userTenant = MutableStateFlow("Goshen Holding SA") // Goshen Holding SA, Goshen VIP Corp, Ets Goshen Gombe
    val userTenant = _userTenant.asStateFlow()

    private val _currentUserEmail = MutableStateFlow("admin@goshen.cd")
    val currentUserEmail = _currentUserEmail.asStateFlow()

    // Selected currency state (multi-currency user preferences)
    private val _selectedCurrency = MutableStateFlow(AppCurrency.USD)
    val selectedCurrency = _selectedCurrency.asStateFlow()

    // Interactive custom screen route
    private val _currentScreen = MutableStateFlow(Destination.Dashboard)
    val currentScreen = _currentScreen.asStateFlow()

    // Light / Dark mode
    private val _isDarkMode = MutableStateFlow(false)
    val isDarkMode = _isDarkMode.asStateFlow()

    init {
        val prefs = application.getSharedPreferences("goshen_supa_auth", android.content.Context.MODE_PRIVATE)
        val savedCurrency = prefs.getString("selected_currency", AppCurrency.USD.name)
        _selectedCurrency.value = AppCurrency.values().find { it.name == savedCurrency } ?: AppCurrency.USD

        val saved = com.example.data.SupabaseService.getSavedSession(application)
        if (saved != null) {
            _isLoggedIn.value = true
            _userRole.value = saved.role
            _userTenant.value = saved.tenant
            _currentUserEmail.value = saved.email
            _currentScreen.value = Destination.Dashboard
        } else {
            _isLoggedIn.value = false
            _currentUserEmail.value = ""
            _currentScreen.value = Destination.Auth
        }
    }


    // Database reactive StateFlows
    val partners: StateFlow<List<Partner>> = repository.allPartners.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val sheetConfigs: StateFlow<List<SheetConfig>> = repository.allConfigs.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val allSheetPayments: StateFlow<List<SheetPayment>> = repository.allSheetPayments.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val paymentHistory: StateFlow<List<PaymentHistory>> = repository.allPaymentsHistory.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val employees: StateFlow<List<Employee>> = repository.allEmployees.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val tasks: StateFlow<List<Task>> = repository.allTasks.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    val notifications: StateFlow<List<AppNotification>> = repository.allNotifications.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Current selected sheet ID for Google Sheets screen
    private val _selectedSheetId = MutableStateFlow("kinshasa")
    val selectedSheetId = _selectedSheetId.asStateFlow()

    // AI Prediction status storage
    private val _predictionOutput = MutableStateFlow("")
    val predictionOutput = _predictionOutput.asStateFlow()

    private val _isPredictingRisk = MutableStateFlow(false)
    val isPredictingRisk = _isPredictingRisk.asStateFlow()

    fun setDarkMode(enabled: Boolean) {
        _isDarkMode.value = enabled
    }

    fun setLoggedIn(loggedIn: Boolean) {
        _isLoggedIn.value = loggedIn
        if (!loggedIn) {
            com.example.data.SupabaseService.signOut(getApplication())
            _currentUserEmail.value = ""
            _currentScreen.value = Destination.Auth
        } else {
            _currentScreen.value = Destination.Dashboard
        }
    }

    fun registerWithSupabase(
        email: String,
        password: String,
        role: String,
        tenant: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            val res = com.example.data.SupabaseService.signUp(getApplication(), email, password, role, tenant)
            if (res.isSuccess) {
                val user = res.getOrThrow()
                _isLoggedIn.value = true
                _userRole.value = user.role
                _userTenant.value = user.tenant
                _currentUserEmail.value = user.email
                _currentScreen.value = Destination.Dashboard
                insertNotification(
                    "Création de Tenant SaaS",
                    "Le compte $email a été créé avec succès pour l'entreprise $tenant sous le profil $role.",
                    "INFO"
                )
                onResult(true, null)
            } else {
                onResult(false, res.exceptionOrNull()?.message)
            }
        }
    }

    fun loginWithSupabase(
        email: String,
        password: String,
        onResult: (Boolean, String?) -> Unit
    ) {
        viewModelScope.launch {
            val res = com.example.data.SupabaseService.signIn(getApplication(), email, password)
            if (res.isSuccess) {
                val user = res.getOrThrow()
                _isLoggedIn.value = true
                _userRole.value = user.role
                _userTenant.value = user.tenant
                _currentUserEmail.value = user.email
                _currentScreen.value = Destination.Dashboard
                insertNotification(
                    "Session Authentifiée",
                    "Connexion établie avec sccès. Bienvenue ${user.email} (${user.role}).",
                    "INFO"
                )
                onResult(true, null)
            } else {
                onResult(false, res.exceptionOrNull()?.message)
            }
        }
    }

    fun logoutFromSupabase() {
        com.example.data.SupabaseService.signOut(getApplication())
        _isLoggedIn.value = false
        _currentUserEmail.value = ""
        _currentScreen.value = Destination.Auth
        viewModelScope.launch {
            insertNotification(
                "Déconnexion SaaS",
                "Votre session sécurisée Goshen Gestion PostgreSQL a été fermée avec succès.",
                "INFO"
            )
        }
    }

    fun setRole(role: String) {
        _userRole.value = role
        viewModelScope.launch {
            insertNotification(
                "Changement de rôle",
                "Vous opérez désormais en tant que $role.",
                "INFO"
            )
        }
    }

    fun setTenant(tenant: String) {
        _userTenant.value = tenant
        viewModelScope.launch {
            insertNotification(
                "Changement d'organisation",
                "Données synchronisées avec l'organisation : $tenant.",
                "INFO"
            )
        }
    }

    fun navigateTo(destination: Destination) {
        _currentScreen.value = destination
    }

    fun selectSheet(id: String) {
        _selectedSheetId.value = id
    }

    // --- Partners Operations ---
    fun addPartner(name: String, phone: String, whatsapp: String, address: String, email: String, group: String) {
        viewModelScope.launch {
            val formattedWhatsApp = if (whatsapp.startsWith("0")) "243" + whatsapp.substring(1) else whatsapp
            val newPartner = Partner(
                name = name,
                phone = phone,
                whatsapp = formattedWhatsApp,
                address = address,
                email = email,
                groupName = group
            )
            val partnerId = repository.insertPartner(newPartner)

            // Auto-enroll the partner to their respective group's dynamic sheet payment
            val sheetId = when (group) {
                "Partenaires Kinshasa" -> "kinshasa"
                "Partenaires Gombe" -> "gombe"
                "Partenaires VIP" -> "vip"
                else -> if (group.lowercase().contains("vip")) "vip" else "kinshasa"
            }

            val defaultAmount = if (sheetId == "vip") 1000.0 else if (sheetId == "gombe") 350.0 else 150.0
            val sheetPayment = SheetPayment(
                partnerId = partnerId.toInt(),
                sheetId = sheetId,
                amountExpected = defaultAmount,
                amountPaid = 0.0,
                dueDate = "2026-06-30",
                status = "Impayé"
            )
            repository.insertSheetPayment(sheetPayment)

            insertNotification(
                "Nouveau partenaire",
                "$name a été ajouté au dossier $group avec inscription fiscale d'attente.",
                "PARTNER"
            )
        }
    }

    fun updatePartner(partner: Partner) {
        viewModelScope.launch {
            repository.updatePartner(partner)
            insertNotification(
                "Fiche partenaire mise à jour",
                "Les coordonnées de ${partner.name} ont été actualisées.",
                "INFO"
            )
        }
    }

    fun deletePartner(partner: Partner) {
        viewModelScope.launch {
            repository.deletePartner(partner)
            insertNotification(
                "Partenaire supprimé",
                "Le partenaire de collecte ${partner.name} a été retiré des registres.",
                "INFO"
            )
        }
    }

    // --- Dynamic Column / Sheet Config Operations ---
    fun addSheetConfig(id: String, name: String, customColumns: String) {
        viewModelScope.launch {
            val config = SheetConfig(id, name, customColumns)
            repository.insertConfig(config)
            insertNotification(
                "Nouveau tableau sheets",
                "Le grand-livre '$name' a été initialisé avec colonnes [$customColumns].",
                "INFO"
            )
        }
    }

    fun deleteSheetConfig(config: SheetConfig) {
        viewModelScope.launch {
            repository.deleteConfig(config)
            insertNotification(
                "Tableau supprimé",
                "Le tableau '${config.name}' a été archivé et retiré du listing.",
                "INFO"
            )
        }
    }

    // --- Payments and Collections Operations ---
    fun recordCollectionPayment(sheetPayment: SheetPayment, partnerName: String, payAmount: Double, method: String, comment: String) {
        viewModelScope.launch {
            val prevPaid = sheetPayment.amountPaid
            val newPaid = prevPaid + payAmount
            val expected = sheetPayment.amountExpected
            
            // Calculate status
            val newStatus = when {
                newPaid >= expected -> "Payé"
                newPaid > 0.0 -> "Partiellement payé"
                else -> "Impayé"
            }

            val updatedPayment = sheetPayment.copy(
                amountPaid = newPaid,
                status = newStatus
            )
            repository.updateSheetPayment(updatedPayment)

            // Insert details log inside payments history ledger
            val history = PaymentHistory(
                partnerId = sheetPayment.partnerId,
                partnerName = partnerName,
                amount = payAmount,
                agentName = _userRole.value + " (" + _userTenant.value.substringBefore(" ") + ")",
                method = method,
                comment = comment
            )
            repository.insertPaymentHistory(history)

            insertNotification(
                "Versement Collecté",
                "Saisie d'encaissement de $payAmount $ de $partnerName confirmée via $method.",
                "PAYMENT"
            )
        }
    }

    fun updateSheetPaymentCustomValues(sheetPayment: SheetPayment, customValues: String) {
        viewModelScope.launch {
            val updated = sheetPayment.copy(customValuesJson = customValues)
            repository.updateSheetPayment(updated)
        }
    }

    // --- Employees Operations ---
    fun addEmployee(name: String, function: String, phone: String, email: String) {
        viewModelScope.launch {
            val emp = Employee(name = name, function = function, phone = phone, email = email, status = "Actif")
            repository.insertEmployee(emp)
            insertNotification(
                "Personnel affecté",
                "$name recruté et configuré avec le mandat de $function.",
                "INFO"
            )
        }
    }

    fun updateEmployee(employee: Employee) {
        viewModelScope.launch {
            repository.updateEmployee(employee)
        }
    }

    fun deleteEmployee(employee: Employee) {
        viewModelScope.launch {
            repository.deleteEmployee(employee)
            insertNotification(
                "Collaborateur retiré",
                "Les accès et attributions de ${employee.name} ont été désactivés.",
                "INFO"
            )
        }
    }

    // --- Tasks Operations ---
    fun addTask(title: String, description: String, assignedTo: String, dueDateDaysOffset: Int, priority: String) {
        viewModelScope.launch {
            val limit = System.currentTimeMillis() + (dueDateDaysOffset * 86400000L)
            val t = Task(
                title = title,
                description = description,
                assignedTo = assignedTo,
                dueDate = limit,
                priority = priority,
                status = "En attente"
            )
            repository.insertTask(t)
            insertNotification(
                "Mission programmée",
                "Nouvelle tâche assignée à $assignedTo : '$title' ($priority)",
                "TASK"
            )
        }
    }

    fun updateTask(task: Task) {
        viewModelScope.launch {
            repository.updateTask(task)
            if (task.status == "Terminé") {
                insertNotification(
                    "Mission accomplie",
                    "La tâche '${task.title}' a été validée et clôturée.",
                    "TASK"
                )
            }
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    // --- In-App Notifications Feed Generator ---
    suspend fun insertNotification(title: String, content: String, type: String = "INFO") {
        val notif = AppNotification(title = title, content = content, type = type)
        repository.insertNotification(notif)
    }

    // --- AI Prediction engine (Direct REST integration + Dynamic heuristical offline modeling) ---
    fun analyzePartnerRisk(
        id: Int,
        partnerName: String,
        amount: Double,
        group: String,
        balance: Double,
        dueDate: String,
        historyCount: Int,
        paymentStatus: String
    ) {
        _isPredictingRisk.value = true
        _predictionOutput.value = "Analyse prédictive AI en cours..."
        viewModelScope.launch {
            val solution = GeminiPredictor.predictDelay(
                partnerName,
                amount,
                group,
                balance,
                dueDate,
                historyCount,
                paymentStatus
            )
            _predictionOutput.value = solution
            _isPredictingRisk.value = false
            insertNotification(
                "Analyse AI de risque",
                "Prédiction de retard de paiement complétée pour $partnerName.",
                "WHATSAPP"
            )
        }
    }

    fun clearRiskPrediction() {
        _predictionOutput.value = ""
    }

    // --- CSV/Excel Simulation Importers and Exporters ---
    fun simulateExcelImport(sheetId: String) {
        viewModelScope.launch {
            // Import simulation
            insertNotification(
                "Importation réussie",
                "Intégration de 3 fiches de collectes supplémentaires dans le tableau '$sheetId'.",
                "INFO"
            )
        }
    }

    // --- Dynamic Currency Preferences & Formatting ---
    fun selectCurrency(currency: AppCurrency) {
        _selectedCurrency.value = currency
        val prefs = getApplication<Application>().getSharedPreferences("goshen_supa_auth", android.content.Context.MODE_PRIVATE)
        prefs.edit().putString("selected_currency", currency.name).apply()
        
        viewModelScope.launch {
            insertNotification(
                "Devise mise à jour",
                "Devise de l'application changée en ${currency.code} (${currency.symbol}). Taux de conversion de référence appliqué.",
                "INFO"
            )
        }
    }

    fun formatWithCurrency(amountInUsd: Double): String {
        val curr = _selectedCurrency.value
        val converted = amountInUsd * curr.rateToUsd
        return if (curr == AppCurrency.CDF) {
            String.format(java.util.Locale.FRANCE, "%,.0f %s", converted, curr.symbol)
        } else {
            if (curr.suffix) {
                String.format(java.util.Locale.US, "%,.2f %s", converted, curr.symbol)
            } else {
                String.format(java.util.Locale.US, "%s%,.2f", curr.symbol, converted)
            }
        }
    }
}
