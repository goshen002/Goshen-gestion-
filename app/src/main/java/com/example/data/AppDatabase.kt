package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        Partner::class,
        SheetConfig::class,
        SheetPayment::class,
        PaymentHistory::class,
        Employee::class,
        Task::class,
        AppNotification::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun partnerDao(): PartnerDao
    abstract fun sheetConfigDao(): SheetConfigDao
    abstract fun sheetPaymentDao(): SheetPaymentDao
    abstract fun paymentHistoryDao(): PaymentHistoryDao
    abstract fun employeeDao(): EmployeeDao
    abstract fun taskDao(): TaskDao
    abstract fun appNotificationDao(): AppNotificationDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "goshen_gestion_database"
                )
                .addCallback(DatabaseCallback())
                .build()
                INSTANCE = instance
                instance
            }
        }

        private class DatabaseCallback : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                INSTANCE?.let { database ->
                    CoroutineScope(Dispatchers.IO).launch {
                        populateDatabase(database)
                    }
                }
            }

            private suspend fun populateDatabase(db: AppDatabase) {
                // 1. Initial configurations values
                val configs = listOf(
                    SheetConfig("kinshasa", "Partenaires Kinshasa", "Secteur,Sponsor"),
                    SheetConfig("gombe", "Partenaires Gombe", "Type Bureau,Priorité"),
                    SheetConfig("vip", "Partenaires VIP", "Protocole,Catégorie")
                )
                configs.forEach { db.sheetConfigDao().insertConfig(it) }

                // 2. Add partners
                val partners = listOf(
                    Partner(1, "Jean Kipulu", "0812345678", "243812345678", "Avenue Bandundu 12, Gombe", "jean.kipulu@gmail.com", "Partenaires Gombe"),
                    Partner(2, "Mamie Nzuzi", "0898765432", "243898765432", "Route de Matadi 104, Ngaliema", "nzuzi.mamie@outlook.sn", "Partenaires Kinshasa"),
                    Partner(3, "Baudouin Mpoy", "0822223344", "243822223344", "Boulevard du 30 Juin, Gombe", "mpoy.b@goshencorp.cd", "Partenaires VIP"),
                    Partner(4, "Alphonsine Koko", "0855556677", "243855556677", "Rondpoint Kintambo Magasin", "alpho.koko@gmail.com", "Partenaires Kinshasa"),
                    Partner(5, "David Kasongo", "0991112233", "243991112233", "Avenue de la Justice, Gombe", "david.kas@outlook.com", "Partenaires Gombe")
                )
                partners.forEach { db.partnerDao().insertPartner(it) }

                // 3. Add sheet payments details (linking partners to sheet configs)
                val payments = listOf(
                    SheetPayment(1, 1, "gombe", 500.0, 500.0, "2026-06-15", "Payé", "Type Bureau:Privé;Priorité:Haute"),
                    SheetPayment(2, 2, "kinshasa", 200.0, 50.0, "2026-06-20", "Partiellement payé", "Secteur:Commerce;Sponsor:Ets Alon"),
                    SheetPayment(3, 3, "vip", 1500.0, 0.0, "2026-06-10", "Impayé", "Protocole:Specifique;Catégorie:Platine"),
                    SheetPayment(4, 4, "kinshasa", 150.0, 150.0, "2026-06-25", "Payé", "Secteur:Santé;Sponsor:Fondation K"),
                    SheetPayment(5, 5, "gombe", 400.0, 100.0, "2026-06-18", "Partiellement payé", "Type Bureau:Corporate;Priorité:Moyenne")
                )
                payments.forEach { db.sheetPaymentDao().insertSheetPayment(it) }

                // 4. Create historic payments ledger
                val histories = listOf(
                    PaymentHistory(1, 1, "Jean Kipulu", System.currentTimeMillis() - 86400000 * 2, 500.0, "Gloire Kabasele", "M-Pesa", "Cotisation intégrale mensuelle validée"),
                    PaymentHistory(2, 2, "Mamie Nzuzi", System.currentTimeMillis() - 86400000 * 4, 50.0, "Gloire Kabasele", "Cash", "Acompte d'entrée"),
                    PaymentHistory(3, 4, "Alphonsine Koko", System.currentTimeMillis() - 86400000 * 1, 150.0, "Sarah Kimba", "Banque", "Transfert Rawbank validé"),
                    PaymentHistory(4, 5, "David Kasongo", System.currentTimeMillis(), 100.0, "Gloire Kabasele", "Orange Money", "Premier paiement de juin")
                )
                histories.forEach { db.paymentHistoryDao().insertPayment(it) }

                // 5. App employees
                val employees = listOf(
                    Employee(1, "Botobosindani Henock", "Super Administrateur", "0819900011", "henock@goshen.cd", "Actif"),
                    Employee(2, "Sarah Kimba", "Secrétaire", "0895500022", "sarah.k@goshen.cd", "Actif"),
                    Employee(3, "Gloire Kabasele", "Agent", "0823300033", "gloire.kab@goshen.cd", "Actif"),
                    Employee(4, "Anny Lukoki", "Agent", "0834400044", "anny.l@goshen.cd", "Inactif")
                )
                employees.forEach { db.employeeDao().insertEmployee(it) }

                // 6. Assigned Tasks
                val tasks = listOf(
                    Task(1, "Relance des VIP", "Contacter Baudouin Mpoy pour sa contribution Platine de 1500$", "Sarah Kimba", System.currentTimeMillis() + 86400000 * 1, "Haute", "En cours"),
                    Task(2, "Vérification mobile money", "Faire le point des règlements Orange Money et M-Pesa du mois", "Gloire Kabasele", System.currentTimeMillis() + 86400000 * 3, "Moyenne", "En attente"),
                    Task(3, "Importation des nouveaux", "Intégrer les fiches de collecte venant de l'agence Gombe VIP", "Sarah Kimba", System.currentTimeMillis() - 86400000 * 1, "Basse", "Terminé")
                )
                tasks.forEach { db.taskDao().insertTask(it) }

                // 7. Initial notifications feed
                val notifications = listOf(
                    AppNotification(1, "Nouveau paiement enregistré", "Paiement de 100.00 $ par David Kasongo via Orange Money.", System.currentTimeMillis(), "PAYMENT"),
                    AppNotification(2, "Tâche assignée", "Sarah Kimba assignée à 'Relance des VIP'. Échéance demain.", System.currentTimeMillis() - 3600000, "TASK"),
                    AppNotification(3, "Nouveau partenaire", "Mamie Nzuzi a été ajoutée avec succès au groupe Kinshasa.", System.currentTimeMillis() - 7200000, "PARTNER"),
                    AppNotification(4, "Collecte démarrée", "La campagne de collecte de Fin Juin est officiellement planifiée.", System.currentTimeMillis() - 86400000, "INFO")
                )
                notifications.forEach { db.appNotificationDao().insertNotification(it) }
            }
        }
    }
}
