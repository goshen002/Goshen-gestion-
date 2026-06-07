package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppNotification
import com.example.data.Partner
import com.example.data.SheetPayment
import com.example.ui.MainViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WhatsAppScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val partners by viewModel.partners.collectAsState()
    val allPayments by viewModel.allSheetPayments.collectAsState()
    val notificationsFeed by viewModel.notifications.collectAsState()

    val whatsappLogs = notificationsFeed.filter { it.type == "WHATSAPP" || it.title.contains("WhatsApp", ignoreCase = true) }

    var selectedPartnerId by remember { mutableStateOf<Int?>(null) }
    var templateMessage by remember { mutableStateOf(
        "Bonjour {{nom}},\n\nNous vous rappelons que votre contribution de {{montant}} est arrivée à échéance.\nSolde restant dû : {{reste}}.\n\nMerci de régulariser afin de soutenir l'entreprise.\nGoshen Gestion."
    ) }

    var isMonthlyProgrammed by remember { mutableStateOf(true) }

    val selectedPartner = partners.find { it.id == selectedPartnerId }
    val selectedPartnerPayment = allPayments.find { it.partnerId == selectedPartnerId }

    // Computes variables injection for displaying visual preview
    val resolvedMessage = remember(selectedPartner, selectedPartnerPayment, templateMessage) {
        if (selectedPartner != null && selectedPartnerPayment != null) {
            val balance = selectedPartnerPayment.amountExpected - selectedPartnerPayment.amountPaid
            val expectedStr = viewModel.formatWithCurrency(selectedPartnerPayment.amountExpected)
            val balanceStr = viewModel.formatWithCurrency(balance)
            templateMessage
                .replace("{{nom}}", selectedPartner.name)
                .replace("{{montant}}", expectedStr)
                .replace("{{reste}}", balanceStr)
        } else {
            "Sélectionnez un partenaire ci-dessous pour prévisualiser le message injecté."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            "Relances de Caisse & WhatsApp Business",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            "Configuration des canevas de messages et envois de relance automatiques",
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
            modifier = Modifier.padding(bottom = 12.dp)
        )

        // Switch panel scheduler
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
                Column(modifier = Modifier.weight(1f)) {
                    Text("Planification programmable mensuelle", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Text("Envoyer automatiquement des rappels WhatsApp groupés aux retardataires le 25 de chaque mois.", fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                }
                Switch(
                    checked = isMonthlyProgrammed,
                    onCheckedChange = { isMonthlyProgrammed = it }
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Message Template Area
        OutlinedTextField(
            value = templateMessage,
            onValueChange = { templateMessage = it },
            label = { Text("Modèle de message personnalisé (WhatsApp)") },
            placeholder = { Text("Variables supportées : {{nom}}, {{montant}}, {{reste}}") },
            modifier = Modifier
                .fillMaxWidth()
                .height(115.dp),
            textStyle = TextStyle(fontSize = 12.sp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Select partner to Send to
        var partnerExpanded by remember { mutableStateOf(false) }
        val unpaidPartnersList = partners.filter { p ->
            val pay = allPayments.find { it.partnerId == p.id }
            pay != null && (pay.amountExpected - pay.amountPaid) > 0.0
        }

        ExposedDropdownMenuBox(
            expanded = partnerExpanded,
            onExpandedChange = { partnerExpanded = !partnerExpanded },
            modifier = Modifier.fillMaxWidth()
        ) {
            OutlinedTextField(
                readOnly = true,
                value = selectedPartner?.name ?: "Sélectionner un partenaire à relancer...",
                onValueChange = {},
                label = { Text("Partenaire Débiteur") },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = partnerExpanded) },
                colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                modifier = Modifier.menuAnchor().fillMaxWidth()
            )
            ExposedDropdownMenu(
                expanded = partnerExpanded,
                onDismissRequest = { partnerExpanded = false }
            ) {
                unpaidPartnersList.forEach { partner ->
                    val pPay = allPayments.find { it.partnerId == partner.id }
                    val pBalance = if (pPay != null) pPay.amountExpected - pPay.amountPaid else 0.0
                    DropdownMenuItem(
                        text = { Text("${partner.name} (Solde : " + viewModel.formatWithCurrency(pBalance) + ")") },
                        onClick = {
                            selectedPartnerId = partner.id
                            partnerExpanded = false
                        }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // PARSED PREVIEW CONTAINER
        AnimatedVisibility(visible = selectedPartnerId != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("APPERÇU TEXTE DU MESSAGE :", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(resolvedMessage, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface)

                    Spacer(modifier = Modifier.height(12.dp))

                    // ACTIONS buttons: Trigger real Android WhatsApp intent share!
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (selectedPartner != null) {
                                    scope.launch {
                                        // Save WhatsApp alert dispatched entry to notifications log
                                        viewModel.insertNotification(
                                            title = "Rappel WhatsApp envoyé",
                                            content = "Message envoyé à ${selectedPartner.name} (${selectedPartner.phone}).",
                                            type = "WHATSAPP"
                                        )

                                        // Trigger real WhatsApp intent or standard Android SMS sharing sheet
                                        try {
                                            val formattedNumber = selectedPartner.whatsapp
                                            val uri = Uri.parse("https://api.whatsapp.com/send?phone=$formattedNumber&text=" + Uri.encode(resolvedMessage))
                                            val intent = Intent(Intent.ACTION_VIEW, uri)
                                            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                            context.startActivity(intent)
                                        } catch (e: Exception) {
                                            // Fallback share sheet
                                            val sendIntent = Intent().apply {
                                                action = Intent.ACTION_SEND
                                                putExtra(Intent.EXTRA_TEXT, resolvedMessage)
                                                type = "text/plain"
                                            }
                                            val shareIntent = Intent.createChooser(sendIntent, "Relancer via :")
                                            shareIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                            context.startActivity(shareIntent)
                                        }
                                    }
                                }
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)) // WhatsApp green,
                        ) {
                            Text("Relancer via WhatsApp 🚀", fontSize = 11.sp, color = Color.White)
                        }

                        ElevatedButton(
                            onClick = {
                                scope.launch {
                                    unpaidPartnersList.forEach { p ->
                                        val pPay = allPayments.find { it.partnerId == p.id }
                                        if (pPay != null) {
                                            viewModel.insertNotification(
                                                title = "WhatsApp de masse planifié",
                                                content = "Rappel généré en attente réseau pour ${p.name}.",
                                                type = "WHATSAPP"
                                            )
                                        }
                                    }
                                    Toast.makeText(context, "Campagne WhatsApp de masse programmée (${unpaidPartnersList.size} destinataires)", Toast.LENGTH_LONG).show()
                                }
                            },
                            modifier = Modifier.weight(1.0f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Envoi de masse 📢", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // WhatsApp history list header
        Text("Journal des Relances WhatsApp", fontSize = 13.sp, fontWeight = FontWeight.Bold)

        if (whatsappLogs.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Empty",
                        tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        modifier = Modifier.size(32.dp)
                    )
                    Text("Aucune relance effectuée dans l'historique.", fontSize = 11.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(whatsappLogs) { log ->
                    WhatsAppLogItem(log)
                }
            }
        }
    }
}

@Composable
fun WhatsAppLogItem(notif: AppNotification) {
    val formatter = SimpleDateFormat("dd/MM/yyyy • HH:mm", Locale.FRENCH)
    val dateStr = formatter.format(Date(notif.timestamp))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFFE8FDF0)),
                contentAlignment = Alignment.Center
            ) {
                Text("WA", color = Color(0xFF25D366), fontWeight = FontWeight.Bold, fontSize = 11.sp)
            }

            Spacer(modifier = Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(notif.title, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(notif.content, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                Text(dateStr, fontSize = 9.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f), modifier = Modifier.align(Alignment.End))
            }
        }
    }
}
