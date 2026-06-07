package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.Destination
import com.example.ui.MainViewModel

@Composable
fun DashboardScreen(viewModel: MainViewModel) {
    val partners by viewModel.partners.collectAsState()
    val allSheetPayments by viewModel.allSheetPayments.collectAsState()
    val employees by viewModel.employees.collectAsState()
    val tasks by viewModel.tasks.collectAsState()

    // Dynamically calculate metrics based on database
    val totalPartners = partners.size
    val totalExpected = allSheetPayments.sumOf { it.amountExpected }
    val totalCollected = allSheetPayments.sumOf { it.amountPaid }
    val totalRemaining = totalExpected - totalCollected
    val activeAgentsCount = employees.filter { it.status == "Actif" && it.function == "Agent" }.size
    val activeTasksCount = tasks.filter { it.status != "Terminé" }.size
    val unpaidPartnersCount = allSheetPayments.filter { it.status == "Impayé" }.size

    val textPrimaryColor = MaterialTheme.colorScheme.onSurface

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Hello Greeting Banner
        Text(
            text = "Performance de Collecte",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Chiffres Clés Consolidés pour juin 2026",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // KPI METRIC CARDS GRID
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DashboardKpiCard(
                title = "Partenaires",
                value = totalPartners.toString(),
                subtitle = "Total Inscrit",
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                subtitleColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                icon = Icons.Default.Person,
                modifier = Modifier.weight(1f)
            )

            DashboardKpiCard(
                title = "Impayés",
                value = unpaidPartnersCount.toString(),
                subtitle = "Rappels Requis",
                containerColor = MaterialTheme.colorScheme.errorContainer,
                contentColor = MaterialTheme.colorScheme.onErrorContainer,
                subtitleColor = MaterialTheme.colorScheme.onErrorContainer.copy(alpha = 0.8f),
                icon = Icons.Default.List,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            DashboardKpiCard(
                title = "Attendu",
                value = viewModel.formatWithCurrency(totalExpected),
                subtitle = "Objectif Total",
                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
                icon = Icons.Default.DateRange,
                modifier = Modifier.weight(1f)
            )

            DashboardKpiCard(
                title = "Collecté",
                value = viewModel.formatWithCurrency(totalCollected),
                subtitle = "+12% vs mois dernier",
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                subtitleColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f),
                icon = Icons.Default.Star,
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Balance Due Widget
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("SOLDE RESTANT DU", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                    Text(viewModel.formatWithCurrency(totalRemaining), fontSize = 22.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.error)
                    Text("Taux de collecte: ${if(totalExpected > 0) ((totalCollected / totalExpected) * 100).toInt() else 0}%", fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                }

                // Progress Indicator Ring
                val progress = if (totalExpected > 0) (totalCollected / totalExpected).toFloat() else 0f
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(54.dp)) {
                    CircularProgressIndicator(
                        progress = { progress },
                        modifier = Modifier.fillMaxSize(),
                        color = Color(0xFF10B981),
                        strokeWidth = 5.dp,
                        trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f)
                    )
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // CHARTS: Canvas Monthly Collections and Partners groups
        Text("Analyses Visuelles et Statistiques", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
        Spacer(modifier = Modifier.height(12.dp))

        // Chart 1: Bar Chart of Collections by Group (Kinshasa, Gombe, VIP)
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            shape = RoundedCornerShape(24.dp),
            border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Collecte par Groupe de Partenaires ($)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(16.dp))

                // Dynamically fetch payments grouped by partner categories
                val kinshasaCollected = allSheetPayments.filter { it.sheetId == "kinshasa" }.sumOf { it.amountPaid }.toFloat()
                val kinshasaExpected = allSheetPayments.filter { it.sheetId == "kinshasa" }.sumOf { it.amountExpected }.toFloat()
                val gombeCollected = allSheetPayments.filter { it.sheetId == "gombe" }.sumOf { it.amountPaid }.toFloat()
                val gombeExpected = allSheetPayments.filter { it.sheetId == "gombe" }.sumOf { it.amountExpected }.toFloat()
                val vipCollected = allSheetPayments.filter { it.sheetId == "vip" }.sumOf { it.amountPaid }.toFloat()
                val vipExpected = allSheetPayments.filter { it.sheetId == "vip" }.sumOf { it.amountExpected }.toFloat()

                val maxVal = maxOf(kinshasaExpected, gombeExpected, vipExpected, 100f)

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                ) {
                    val canvasWidth = size.width
                    val canvasHeight = size.height
                    val barWidth = canvasWidth / 5f

                    // Draw 3 groups of bars: Expected (gray) vs Collected (blue)
                    val groups = listOf(
                        Triple("Kinshasa", kinshasaExpected, kinshasaCollected),
                        Triple("Gombe", gombeExpected, gombeCollected),
                        Triple("VIP", vipExpected, vipCollected)
                    )

                    groups.forEachIndexed { index, (label, expected, collected) ->
                        val startX = (index * (canvasWidth / 3f)) + 30f

                        val expectedBarHeight = (expected / maxVal) * (canvasHeight - 40f)
                        val collectedBarHeight = (collected / maxVal) * (canvasHeight - 40f)

                        // Draw Expected Bar (Light Gray / Secondary)
                        drawRect(
                            color = Color(0xFFE2E2E6),
                            topLeft = Offset(startX, canvasHeight - 24f - expectedBarHeight),
                            size = androidx.compose.ui.geometry.Size(barWidth, expectedBarHeight)
                        )

                        // Draw Collected Bar (Enterprise Navy Blue)
                        drawRect(
                            color = Color(0xFF005FB0),
                            topLeft = Offset(startX + 14f, canvasHeight - 24f - collectedBarHeight),
                            size = androidx.compose.ui.geometry.Size(barWidth, collectedBarHeight)
                        )

                        // Text Render labels
                        drawContext.canvas.nativeCanvas.drawText(
                            label,
                            startX,
                            canvasHeight - 4f,
                            android.graphics.Paint().apply {
                                color = textPrimaryColor.hashCode() // convert color to int
                                textSize = 26f
                                isFakeBoldText = true
                            }
                        )

                        // Draw values on top
                        val chartValueStr = "${viewModel.formatWithCurrency(collected.toDouble())} / ${viewModel.formatWithCurrency(expected.toDouble())}"
                        drawContext.canvas.nativeCanvas.drawText(
                            chartValueStr,
                            startX,
                            canvasHeight - 28f - maxOf(expectedBarHeight, collectedBarHeight),
                            android.graphics.Paint().apply {
                                color = textPrimaryColor.hashCode()
                                textSize = 18f
                            }
                        )
                    }
                }
                
                // Chart legends
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(modifier = Modifier.size(10.dp).background(Color(0xFFE2E2E6)).align(Alignment.CenterVertically))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Attendu", fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterVertically))
                    Spacer(modifier = Modifier.width(16.dp))
                    Box(modifier = Modifier.size(10.dp).background(Color(0xFF005FB0)).align(Alignment.CenterVertically))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Collecté", fontSize = 10.sp, modifier = Modifier.align(Alignment.CenterVertically))
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Secondary Info cards row: Running Items & Active Personnel
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Personnel Opérationnel", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("$activeAgentsCount Agents Actifs", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("Collecteurs sur le terrain", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("Tâches Administratives", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Text("$activeTasksCount Missions", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Text("En cours de traitement", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quick Navigation Triggers to dynamic elements
        Button(
            onClick = { viewModel.navigateTo(Destination.Sheets) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text("Ouvrir le Grand-Livre (Google Sheets)")
        }
        
        Spacer(modifier = Modifier.height(48.dp))
    }
}

@Composable
fun DashboardKpiCard(
    title: String,
    value: String,
    subtitle: String,
    containerColor: Color,
    contentColor: Color,
    subtitleColor: Color,
    icon: ImageVector,
    border: androidx.compose.foundation.BorderStroke? = null,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.height(112.dp),
        shape = RoundedCornerShape(24.dp),
        border = border,
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.uppercase(),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor.copy(alpha = 0.8f),
                    letterSpacing = 0.5.sp
                )
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor.copy(alpha = 0.7f),
                    modifier = Modifier.size(16.dp)
                )
            }
            
            Column {
                Text(
                    text = value,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = subtitleColor,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
