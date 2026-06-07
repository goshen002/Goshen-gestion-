package com.example.ui.screens

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Partner
import com.example.data.SheetConfig
import com.example.data.SheetPayment
import com.example.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SheetsScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val partners by viewModel.partners.collectAsState()
    val configs by viewModel.sheetConfigs.collectAsState()
    val allPayments by viewModel.allSheetPayments.collectAsState()
    val activeId by viewModel.selectedSheetId.collectAsState()
    val userRole by viewModel.userRole.collectAsState()
    val selectedCurrency by viewModel.selectedCurrency.collectAsState()

    // AI Prediction status from View Model
    val predictionOutput by viewModel.predictionOutput.collectAsState()
    val isPredictingRisk by viewModel.isPredictingRisk.collectAsState()

    var showAddColumnDialog by remember { mutableStateOf(false) }
    var showRecordPaymentDialog by remember { mutableStateOf(false) }
    var selectedRecordForPayment by remember { mutableStateOf<Pair<SheetPayment, Partner>?>(null) }

    // Forms input
    var newColName by remember { mutableStateOf("") }
    var payAmountInput by remember { mutableStateOf("") }
    var payMethodInput by remember { mutableStateOf("M-Pesa") }
    var payCommentInput by remember { mutableStateOf("") }

    val activeConfig = configs.find { it.id == activeId } ?: configs.firstOrNull()
    val activePayments = allPayments.filter { it.sheetId == (activeConfig?.id ?: "") }

    // Column headers list
    val customColumns = activeConfig?.customColumnsJson?.split(",")?.filter { it.isNotBlank() } ?: emptyList()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // AI Advice box toggles
        if (predictionOutput.isNotEmpty()) {
            Card(
                modifier = Modifier
                    .fillWriteOutStatePrompt()
                    .padding(bottom = 12.dp)
                    .clickable { viewModel.clearRiskPrediction() },
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)),
                border = borderFocusedStyle()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("💡 IA GOSHEN PREDICT ANALYTICS", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        Icon(Icons.Default.Close, contentDescription = "Close", modifier = Modifier.size(14.dp))
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(predictionOutput, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)
                }
            }
        }

        // Active Sheet Switching Chips (Notion / Google Sheets style tab selector)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            configs.forEach { config ->
                val isSelected = config.id == activeId
                ElevatedFilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectSheet(config.id) },
                    label = { Text(config.name, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Actions Header sub bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${activePayments.size} Fiches de perception actives",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )

            if (userRole != "Agent" && activeConfig != null) {
                TextButton(onClick = { showAddColumnDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add Column", modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Ajouter une colonne", fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // SHEETS GRID SYSTEM (Horizontal scroll for tabular data)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f), RoundedCornerShape(8.dp))
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Table Columns Header Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
                        .padding(vertical = 10.dp)
                ) {
                    TableCell(text = "Nom Partenaire", width = 160.dp, isHeader = true)
                    TableCell(text = "Montant Attendu", width = 120.dp, isHeader = true)
                    TableCell(text = "Montant Payé", width = 110.dp, isHeader = true)
                    TableCell(text = "Solde Du", width = 110.dp, isHeader = true)
                    TableCell(text = "Date Limite", width = 110.dp, isHeader = true)
                    TableCell(text = "Statut", width = 130.dp, isHeader = true)
                    
                    // Dynamic custom columns render
                    customColumns.forEach { col ->
                        TableCell(text = col, width = 120.dp, isHeader = true)
                    }

                    TableCell(text = "IA / Actions", width = 140.dp, isHeader = true)
                }

                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))

                // Table Rows
                if (activePayments.isEmpty()) {
                    Box(
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Aucun partenaire enregistré dans ce grand livre.", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                    }
                } else {
                    LazyColumn(modifier = Modifier.weight(1f)) {
                        items(activePayments) { payment ->
                            val partner = partners.find { it.id == payment.partnerId }
                            if (partner != null) {
                                SheetDataRow(
                                    payment = payment,
                                    partner = partner,
                                    customColumns = customColumns,
                                    isPredicting = isPredictingRisk,
                                    viewModel = viewModel,
                                    onRecordCollectionClick = {
                                        selectedRecordForPayment = Pair(payment, partner)
                                        payAmountInput = (payment.amountExpected - payment.amountPaid).coerceAtLeast(0.0).toString()
                                        payCommentInput = ""
                                        showRecordPaymentDialog = true
                                    },
                                    onAiPredictClick = {
                                        // Trigger IA payment prediction utilizing Direct REST/Fallback mechanism
                                        viewModel.analyzePartnerRisk(
                                            id = partner.id,
                                            partnerName = partner.name,
                                            amount = payment.amountExpected,
                                            group = partner.groupName,
                                            balance = payment.amountExpected - payment.amountPaid,
                                            dueDate = payment.dueDate,
                                            historyCount = 2, // simulation
                                            paymentStatus = payment.status
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Add custom column dialog
    if (showAddColumnDialog && activeConfig != null) {
        AlertDialog(
            onDismissRequest = { showAddColumnDialog = false },
            title = { Text("Nouvelle Colonne Configurable") },
            text = {
                Column {
                    Text("Ajoutez un critère d'évaluation personnalisé pour le tableau '${activeConfig.name}':", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = newColName,
                        onValueChange = { newColName = it },
                        label = { Text("Nom de la colonne") },
                        placeholder = { Text("Ex: Secteur d'activité, Sponsor, etc.") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newColName.isNotBlank()) {
                            val newMeta = if (activeConfig.customColumnsJson.isBlank()) newColName else activeConfig.customColumnsJson + "," + newColName
                            viewModel.addSheetConfig(activeConfig.id, activeConfig.name, newMeta)
                            showAddColumnDialog = false
                            newColName = ""
                            Toast.makeText(context, "Colonne ajoutée au tableau", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Ajouter")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddColumnDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    // Record Payment Encaissement Dialog
    if (showRecordPaymentDialog && selectedRecordForPayment != null) {
        val (payment, partner) = selectedRecordForPayment!!
        
        AlertDialog(
            onDismissRequest = { showRecordPaymentDialog = false },
            title = { Text("Saisir un encaissement") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("Partenaire : ${partner.name}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Montant attendu restant : " + viewModel.formatWithCurrency(payment.amountExpected - payment.amountPaid), fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f))
                    
                    OutlinedTextField(
                        value = payAmountInput,
                        onValueChange = { payAmountInput = it },
                        label = { Text("Montant à verser (${selectedCurrency.symbol})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Method Dropdown field
                    var methodExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = methodExpanded,
                        onExpandedChange = { methodExpanded = !methodExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            readOnly = true,
                            value = payMethodInput,
                            onValueChange = {},
                            label = { Text("Méthode de Paiement") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = methodExpanded) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = methodExpanded,
                            onDismissRequest = { methodExpanded = false }
                        ) {
                            listOf("M-Pesa", "Orange Money", "Airtel Money", "Cash", "Banque").forEach { method ->
                                DropdownMenuItem(
                                    text = { Text(method) },
                                    onClick = {
                                        payMethodInput = method
                                        methodExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = payCommentInput,
                        onValueChange = { payCommentInput = it },
                        label = { Text("Commentaire / Réf de transaction") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amt = payAmountInput.toDoubleOrNull()
                        if (amt != null && amt > 0.0) {
                            viewModel.recordCollectionPayment(
                                payment,
                                partner.name,
                                amt,
                                payMethodInput,
                                payCommentInput
                            )
                            showRecordPaymentDialog = false
                            Toast.makeText(context, "Paiement de " + viewModel.formatWithCurrency(amt) + " validé avec succès", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Montant invalide", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Valider l'encaissement")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRecordPaymentDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
fun SheetDataRow(
    payment: SheetPayment,
    partner: Partner,
    customColumns: List<String>,
    isPredicting: Boolean,
    viewModel: MainViewModel,
    onRecordCollectionClick: () -> Unit,
    onAiPredictClick: () -> Unit
) {
    val balance = payment.amountExpected - payment.amountPaid

    // Parse custom values parsed from notation string: "key:value;key2:value2"
    val valMap = payment.customValuesJson.split(";").filter { it.contains(":") }.associate {
        val split = it.split(":")
        split[0].trim() to split[1].trim()
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .border(0.5.dp, MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TableCell(text = partner.name, width = 160.dp, isBold = true)
        TableCell(text = viewModel.formatWithCurrency(payment.amountExpected), width = 120.dp)
        TableCell(text = viewModel.formatWithCurrency(payment.amountPaid), width = 110.dp)
        TableCell(text = viewModel.formatWithCurrency(balance), width = 110.dp, color = if (balance > 0.0) Color.Red else Color.Black)
        TableCell(text = payment.dueDate, width = 110.dp)

        // Status chip
        Box(
            modifier = Modifier
                .width(130.dp)
                .padding(horizontal = 6.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        when (payment.status) {
                            "Payé" -> Color(0xFFD1FAE5) // Green
                            "Partiellement payé" -> Color(0xFFFEF3C7) // Yellow
                            else -> Color(0xFFFEE2E2) // Red
                        }
                    )
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = payment.status,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = when (payment.status) {
                        "Payé" -> Color(0xFF047857)
                        "Partiellement payé" -> Color(0xFFB45309)
                        else -> Color(0xFFB91C1C)
                    }
                )
            }
        }

        // Render dynamic custom column cells
        customColumns.forEach { col ->
            val vStr = valMap[col] ?: "-"
            TableCell(text = vStr, width = 120.dp)
        }

        // Action Cells: Saisir un versement + IA Risk Analysis
        Row(
            modifier = Modifier.width(140.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onRecordCollectionClick,
                colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Icon(Icons.Default.Star, contentDescription = "Saisir", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
            }

            IconButton(
                onClick = onAiPredictClick,
                colors = IconButtonDefaults.iconButtonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Predire IA", modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.secondary)
            }
        }
    }
}

@Composable
fun TableCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    isHeader: Boolean = false,
    isBold: Boolean = false,
    color: Color = Color.Unspecified
) {
    Box(
        modifier = Modifier
            .width(width)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = text,
            fontSize = if (isHeader) 11.sp else 12.sp,
            fontWeight = if (isHeader) FontWeight.Black else if (isBold) FontWeight.Bold else FontWeight.Normal,
            color = if (isHeader) MaterialTheme.colorScheme.primary else color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun Modifier.fillWriteOutStatePrompt(): Modifier = fillMaxWidth()
private fun borderFocusedStyle(): androidx.compose.foundation.BorderStroke {
    return androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF005FB0).copy(alpha = 0.3f))
}
