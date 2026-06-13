package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel

@Composable
fun ReportsScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val partners by viewModel.partners.collectAsState()
    val allPayments by viewModel.allSheetPayments.collectAsState()
    val historyList by viewModel.paymentHistory.collectAsState()

    var activeTabReport by remember { mutableStateOf("Impayés") } // "Impayés" or "Agents"

    // Computes unpaid list items
    val unpaidItems = allPayments.filter { (it.amountExpected - it.amountPaid) > 0.0 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Form compilation triggers
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.2f))
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text("Génération d'Audits Consolidés", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("PDF", "Excel", "CSV").forEach { fmt ->
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    Toast.makeText(context, "Téléchargement du rapport Goshen_Perception_Mensuel.${fmt.lowercase()} démarré !", Toast.LENGTH_SHORT).show()
                                }
                                .padding(vertical = 10.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                                Text(fmt, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Tab Row Switcher "Liste des Impayés" / "Performance des Agents"
        Row(modifier = Modifier.fillMaxWidth()) {
            listOf("Impayés", "Performance Agents").forEach { t ->
                val isSelected = activeTabReport == t
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { activeTabReport = t },
                    shape = RoundedCornerShape(12.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                    )
                ) {
                    Box(modifier = Modifier.fillMaxWidth().padding(10.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = t,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Render sections
        if (activeTabReport == "Impayés") {
            // Unpaid list Section
            Text("Liste nominative des impayés (Juin 2026)", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))

            if (unpaidItems.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Aucun relance requise. Les encaissements sont à jour !", fontSize = 12.sp)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(unpaidItems) { pPay ->
                        val pInfo = partners.find { it.id == pPay.partnerId }
                        if (pInfo != null) {
                            val solde = pPay.amountExpected - pPay.amountPaid
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(pInfo.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                        Text("${pInfo.phone} • ${pInfo.groupName}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                                    }

                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(viewModel.formatWithCurrency(solde) + " de solde dû", fontWeight = FontWeight.Bold, color = Color.Red, fontSize = 13.sp)
                                        Text("Échéance: ${pPay.dueDate}", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            // Agent performances visualization with canvas
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text("Performance des Agents de Collecte", fontSize = 13.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 6.dp))
                Text("Montants validés par agent ce mois-ci", fontSize = 11.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f))

                Spacer(modifier = Modifier.height(14.dp))

                // Compile Agent collection records
                val gloireSum = historyList.filter { it.agentName.contains("Gloire") || it.agentName.contains("Agent") }.sumOf { it.amount }.toFloat()
                val sarahSum = historyList.filter { it.agentName.contains("Sarah") || it.agentName.contains("Secrétaire") }.sumOf { it.amount }.toFloat()
                val superSum = historyList.filter { it.agentName.contains("Super") || it.agentName.contains("Admin") }.sumOf { it.amount }.toFloat()

                val totalSum = gloireSum + sarahSum + superSum
                val textPrimaryColor = MaterialTheme.colorScheme.onSurface

                // Canvas Pie Chart or Horizontal progress bars
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Volume collecté cumulé : " + viewModel.formatWithCurrency(totalSum.toDouble()), fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.height(16.dp))

                        // Render Agent 1 bar
                        AgentProgressBar(name = "Gloire Kabasele (Agent)", amtText = viewModel.formatWithCurrency(gloireSum.toDouble()), ratio = if(totalSum > 0) gloireSum / totalSum else 0f)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Render Agent 2 bar
                        AgentProgressBar(name = "Sarah Kimba (Secrétariat)", amtText = viewModel.formatWithCurrency(sarahSum.toDouble()), ratio = if(totalSum > 0) sarahSum / totalSum else 0f)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Render Agent 3 bar
                        AgentProgressBar(name = "Contrôle Administratif", amtText = viewModel.formatWithCurrency(superSum.toDouble()), ratio = if(totalSum > 0) superSum / totalSum else 0f)
                    }
                }
            }
        }
    }
}

@Composable
fun AgentProgressBar(name: String, amtText: String, ratio: Float) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(name, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text("$amtText (${(ratio * 100).toInt()}%)", fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { ratio },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = Color(0xFF10B981),
            trackColor = MaterialTheme.colorScheme.surfaceVariant
        )
    }
}
