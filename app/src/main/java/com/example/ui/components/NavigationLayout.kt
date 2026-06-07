package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.Destination
import com.example.ui.MainViewModel
import com.example.ui.AppCurrency

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationLayout(
    viewModel: MainViewModel,
    content: @Composable () -> Unit
) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val isDarkMode by viewModel.isDarkMode.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val userTenant by viewModel.userTenant.collectAsState()
    val notificationList by viewModel.notifications.collectAsState()
    val selectedCurrency by viewModel.selectedCurrency.collectAsState()
    
    val configuration = LocalConfiguration.current
    val isTablet = configuration.screenWidthDp >= 600

    var showTenantDialog by remember { mutableStateOf(false) }
    var showRoleDialog by remember { mutableStateOf(false) }
    var showCurrencyDialog by remember { mutableStateOf(false) }

    // List of navigation modules with descriptive titles, icons, and categories
    val navItems = listOf(
        NavigationItem("Dashboard", Destination.Dashboard, Icons.Default.Home),
        NavigationItem("Partenaires", Destination.Partners, Icons.Default.Person),
        NavigationItem("Mode Tableaux Sheets", Destination.Sheets, Icons.Default.List),
        NavigationItem("Paiements", Destination.Payments, Icons.Default.Star),
        NavigationItem("Rappels WhatsApp", Destination.WhatsApp, Icons.Default.Share),
        NavigationItem("Employés", Destination.Employees, Icons.Default.Face),
        NavigationItem("Tâches", Destination.Tasks, Icons.Default.DateRange),
        NavigationItem("Rapports & Stats", Destination.Reports, Icons.Default.Menu),
        NavigationItem("Notifications Feed", Destination.Notifications, Icons.Default.Notifications)
    )

    if (currentScreen == Destination.Auth) {
        Box(modifier = Modifier.fillMaxSize()) {
            content()
        }
    } else {
        Row(modifier = Modifier.fillMaxSize()) {
            // SIDEBAR DRAWER (Shown on Tablets, or as desktop simulation always readable)
            if (isTablet) {
                Column(
                    modifier = Modifier
                        .width(260.dp)
                        .fillMaxHeight()
                        .background(MaterialTheme.colorScheme.primaryContainer)
                        .padding(12.dp)
                ) {
                    // Organization / Workspace Header Switcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.4f))
                            .clickable { showTenantDialog = true }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = userTenant.take(2).uppercase(),
                                color = MaterialTheme.colorScheme.onPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = userTenant,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "SaaS Workspace ▾",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Title
                    Text(
                        text = "GOSHEN GESTION",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 8.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Navigation items list
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                    ) {
                        navItems.forEach { item ->
                            val isSelected = currentScreen == item.destination
                            NavigationRow(
                                title = item.title,
                                icon = item.icon,
                                isSelected = isSelected,
                                onClick = { viewModel.navigateTo(item.destination) }
                            )
                        }
                    }

                    Divider(color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(8.dp))

                    // Role Chip Switcher
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f))
                            .clickable { showRoleDialog = true }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Lock,
                            contentDescription = "Role info",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Rôle: $userRole",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Permissions SaaS ▾",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Currency Preference Row in Sidebar for instant switching page-wide
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f))
                            .clickable { showCurrencyDialog = true }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Currency Choice",
                            tint = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Text(
                                text = "Devise: ${selectedCurrency.code} (${selectedCurrency.symbol})",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "cliquez pour modifier ▾",
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.8f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Dark Mode Toggle & Log Out
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { viewModel.setDarkMode(!isDarkMode) }) {
                            Icon(
                                imageVector = if (isDarkMode) Icons.Default.Refresh else Icons.Default.Settings,
                                contentDescription = "Mode Theme",
                                tint = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        
                        Text(
                            text = if (isDarkMode) "Nuit" else "Jour",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                        )

                        TextButton(
                            onClick = { viewModel.logoutFromSupabase() },
                            colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Logout", modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Quitter", fontSize = 12.sp)
                        }
                    }
                }
            }

            // PRIMARY BODY WINDOW (Responsive top action bar + custom page container)
            Column(modifier = Modifier.weight(1f)) {
                // Top Custom Command Bar
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = when (currentScreen) {
                                    Destination.Dashboard -> "Tableau de Bord Intel"
                                    Destination.Partners -> "Fichiers Partenaires"
                                    Destination.Sheets -> "Grand-Livre Google Sheets"
                                    Destination.Payments -> "Historique des Encaissements"
                                    Destination.WhatsApp -> "Module WhatsApp Marketing"
                                    Destination.Employees -> "Équipes et Rôles"
                                    Destination.Tasks -> "Gestionnaire de Tâches"
                                    Destination.Reports -> "Générateur d'Analyses"
                                    Destination.Notifications -> "Journal d'Audit"
                                    else -> "Goshen Gestion"
                                },
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "$userTenant • Rôle : $userRole",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
                            )
                        }
                    },
                    actions = {
                        // Quick switch icons for compact screens (phones)
                        if (!isTablet) {
                            IconButton(onClick = { showTenantDialog = true }) {
                                Icon(Icons.Default.Menu, contentDescription = "Switch Tenant")
                            }
                            IconButton(onClick = { showRoleDialog = true }) {
                                Icon(Icons.Default.Lock, contentDescription = "Switch Role")
                            }
                        }

                        // Quick currency pill in TopAppBar
                        Box(
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.8f))
                                .clickable { showCurrencyDialog = true }
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Devise: ${selectedCurrency.symbol}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }

                        // Notifications Icon with badge counter
                        Box(
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .clickable { viewModel.navigateTo(Destination.Notifications) }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications log",
                                modifier = Modifier
                                    .size(26.dp)
                                    .padding(2.dp)
                            )
                            val unpaidNotifsCount = notificationList.size
                            if (unpaidNotifsCount > 0) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .background(Color.Red, shape = CircleShape)
                                        .align(Alignment.TopEnd),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = unpaidNotifsCount.toString(),
                                        color = Color.White,
                                        fontSize = 8.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        
                        // Theme toggler for phones
                        if (!isTablet) {
                            IconButton(onClick = { viewModel.setDarkMode(!isDarkMode) }) {
                                Icon(
                                    imageVector = if (isDarkMode) Icons.Default.Refresh else Icons.Default.Settings,
                                    contentDescription = "Toggle Dark Mode",
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )

                // PRIMARY SCANNABLE DRAW AREA
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    content()
                }

                // BOTTOM NAV FOR COMPACT PHONE LAYOUTS
                if (!isTablet) {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 8.dp,
                        windowInsets = WindowInsets.navigationBars
                    ) {
                        // Show main four tabs on bottom bar
                        val bottomNavs = listOf(
                            NavigationItem("Intel", Destination.Dashboard, Icons.Default.Home),
                            NavigationItem("Partenaires", Destination.Partners, Icons.Default.Person),
                            NavigationItem("Sheets", Destination.Sheets, Icons.Default.List),
                            NavigationItem("Paiements", Destination.Payments, Icons.Default.Star),
                            NavigationItem("WhatsApp", Destination.WhatsApp, Icons.Default.Share)
                        )
                        bottomNavs.forEach { item ->
                            val isSelected = currentScreen == item.destination
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { viewModel.navigateTo(item.destination) },
                                icon = { Icon(item.icon, contentDescription = item.title) },
                                label = { Text(item.title, fontSize = 9.sp, maxLines = 1, overflow = TextOverflow.Ellipsis) }
                            )
                        }
                    }
                }
            }
        }
    }

    // Tenant Switcher Dialog
    if (showTenantDialog) {
        AlertDialog(
            onDismissRequest = { showTenantDialog = false },
            title = { Text("Sélectionner l'Entreprise SaaS") },
            text = {
                Column {
                    listOf("Goshen Holding SA", "Goshen VIP Corp", "Ets Goshen Gombe").forEach { tenant ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    viewModel.setTenant(tenant)
                                    showTenantDialog = false
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (userTenant == tenant) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Box(modifier = Modifier.padding(14.dp)) {
                                Text(tenant, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showTenantDialog = false }) {
                    Text("Fermer")
                }
            }
        )
    }

    // Role Switcher Dialog
    if (showRoleDialog) {
        AlertDialog(
            onDismissRequest = { showRoleDialog = false },
            title = { Text("Gérer les Utilisateurs et Rôles") },
            text = {
                Column {
                    Text(
                        "Permissions accordées selon le rôle sélectionné :",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                    listOf("Super Administrateur", "Administrateur", "Agent", "Secrétaire").forEach { role ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    viewModel.setRole(role)
                                    showRoleDialog = false
                                },
                            colors = CardDefaults.cardColors(
                                containerColor = if (userRole == role) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceVariant
                            )
                        ) {
                            Box(modifier = Modifier.padding(14.dp)) {
                                Column {
                                    Text(role, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                    Text(
                                        text = when(role) {
                                            "Super Administrateur" -> "Accès total y compris suppression, exports et configuration système."
                                            "Administrateur" -> "Gestion opérationnelle complète, édition partenaires et approbations de paiement."
                                            "Agent" -> "Enregistrement de collectes sur le terrain et rappels individuels uniquement."
                                            else -> "Secrétariat, édition de rapports, gestion de tâches et préparation des listes."
                                        },
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showRoleDialog = false }) {
                    Text("Fermer")
                }
            }
        )
    }

    // Currency Switcher Dialog
    if (showCurrencyDialog) {
        AlertDialog(
            onDismissRequest = { showCurrencyDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = "Devises préférées",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Devise Préférée", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                }
            },
            text = {
                Column {
                    Text(
                        "Configurez votre devise d'affichage préférée. Les valeurs financières seront automatiquement converties aux taux de référence.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                        modifier = Modifier.padding(bottom = 12.dp)
                    )
                    AppCurrency.values().forEach { currency ->
                        val isSelected = selectedCurrency == currency
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable {
                                    viewModel.selectCurrency(currency)
                                    showCurrencyDialog = false
                                },
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
                            ),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = "${currency.code} (${currency.symbol})", 
                                        fontWeight = FontWeight.Bold, 
                                        fontSize = 14.sp,
                                        color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = when(currency) {
                                            AppCurrency.USD -> "Dollar Américain (Devise pivot default)"
                                            AppCurrency.CDF -> "Franc Congolais (Taux indicatif : 1$ = 2800 FC)"
                                            AppCurrency.EUR -> "Euro de l'Union Européenne (Taux : 1$ = 0.92 €)"
                                            else -> "Livre Sterling (Taux indicatif : 1$ = 0.81 £)"
                                        },
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                    )
                                }
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showCurrencyDialog = false }) {
                    Text("Fermer", fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun NavigationRow(
    title: String,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(
                if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                else Color.Transparent
            )
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = title,
            tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            fontSize = 13.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

data class NavigationItem(
    val title: String,
    val destination: Destination,
    val icon: ImageVector
)
