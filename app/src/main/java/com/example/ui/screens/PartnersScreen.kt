package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Partner
import com.example.ui.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartnersScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val partners by viewModel.partners.collectAsState()
    val userRole by viewModel.userRole.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedGroupFilter by remember { mutableStateOf("Tous") }

    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var partnerToEdit by remember { mutableStateOf<Partner?>(null) }

    // Form inputs state
    var inputName by remember { mutableStateOf("") }
    var inputPhone by remember { mutableStateOf("") }
    var inputWhatsApp by remember { mutableStateOf("") }
    var inputAddress by remember { mutableStateOf("") }
    var inputEmail by remember { mutableStateOf("") }
    var inputGroup by remember { mutableStateOf("Partenaires Kinshasa") }

    val groupList = listOf("Partenaires Kinshasa", "Partenaires Gombe", "Partenaires VIP")

    // Filtered list computed reactively
    val filteredPartners = partners.filter { partner ->
        val matchesSearch = partner.name.lowercase().contains(searchQuery.lowercase()) ||
                partner.phone.contains(searchQuery) ||
                partner.email.lowercase().contains(searchQuery.lowercase())
        
        val matchesGroup = selectedGroupFilter == "Tous" || partner.groupName == selectedGroupFilter
        matchesSearch && matchesGroup
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Command Area: Search, Filters, and New Action button
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Rechercher un partenaire...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Saisir nom") },
                modifier = Modifier.weight(1f),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
                )
            )

            // Restricted action to Super Admin, Admin, and Secrétaire
            if (userRole != "Agent") {
                FloatingActionButton(
                    onClick = {
                        inputName = ""
                        inputPhone = ""
                        inputWhatsApp = "243"
                        inputAddress = ""
                        inputEmail = ""
                        inputGroup = "Partenaires Kinshasa"
                        showAddDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(54.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Partner")
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Group filters row switcher button lists
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf("Tous", "Partenaires Kinshasa", "Partenaires Gombe", "Partenaires VIP").forEach { group ->
                FilterChip(
                    selected = selectedGroupFilter == group,
                    onClick = { selectedGroupFilter = group },
                    label = { 
                        Text(
                            text = when(group) {
                                "Partenaires Kinshasa" -> "Kinshasa"
                                "Partenaires Gombe" -> "Gombe"
                                "Partenaires VIP" -> "VIP"
                                else -> "Tous"
                            },
                            fontSize = 11.sp
                        ) 
                    },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primary,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Excel/CSV Simulated Utilities Buttons Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(
                onClick = {
                    viewModel.simulateExcelImport(selectedGroupFilter)
                    Toast.makeText(context, "Mise en correspondance Excel complétée - 3 partenaires importés", Toast.LENGTH_SHORT).show()
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Import icon", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Importer Excel/CSV", fontSize = 11.sp)
            }

            FilledTonalButton(
                onClick = {
                    Toast.makeText(context, "Fichier Goshen_Gestion_Export_${selectedGroupFilter}.csv généré dans le cache d'envoi", Toast.LENGTH_LONG).show()
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp)
            ) {
                Icon(Icons.Default.Send, contentDescription = "Export icon", modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Exporter Excel/CSV", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // PARTNERS LAZYCOLUMN MASTER LIST
        if (filteredPartners.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Warning,
                        contentDescription = "Empty state",
                        tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("Aucun partenaire enregistré dans ce groupe.", fontSize = 13.sp, color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f))
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredPartners) { partner ->
                    PartnerListItemCard(
                        partner = partner,
                        userRole = userRole,
                        onEditClick = {
                            partnerToEdit = partner
                            inputName = partner.name
                            inputPhone = partner.phone
                            inputWhatsApp = partner.whatsapp
                            inputAddress = partner.address
                            inputEmail = partner.email
                            inputGroup = partner.groupName
                            showEditDialog = true
                        },
                        onDeleteClick = {
                            viewModel.deletePartner(partner)
                            Toast.makeText(context, "${partner.name} retiré", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }

    // ADD DIALOG WINDOW
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Ajouter un Partenaire", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputName,
                        onValueChange = { inputName = it },
                        label = { Text("Nom complet") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = inputPhone,
                        onValueChange = { inputPhone = it },
                        label = { Text("Numéro Téléphone") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = inputWhatsApp,
                        onValueChange = { inputWhatsApp = it },
                        label = { Text("Code International WhatsApp") },
                        placeholder = { Text("Ex: 243812345678") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = inputEmail,
                        onValueChange = { inputEmail = it },
                        label = { Text("Adresse Email") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = inputAddress,
                        onValueChange = { inputAddress = it },
                        label = { Text("Adresse Physique") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Group Selection Dropdown
                    var groupExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = groupExpanded,
                        onExpandedChange = { groupExpanded = !groupExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            readOnly = true,
                            value = inputGroup,
                            onValueChange = {},
                            label = { Text("Groupe d'affectation") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = groupExpanded) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = groupExpanded,
                            onDismissRequest = { groupExpanded = false }
                        ) {
                            groupList.forEach { group ->
                                DropdownMenuItem(
                                    text = { Text(group) },
                                    onClick = {
                                        inputGroup = group
                                        groupExpanded = false
                                    }
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (inputName.isNotBlank() && inputPhone.isNotBlank()) {
                            viewModel.addPartner(
                                inputName, inputPhone, inputWhatsApp,
                                inputAddress, inputEmail, inputGroup
                            )
                            showAddDialog = false
                            Toast.makeText(context, "Partenaire enregistré avec succès", Toast.LENGTH_SHORT).show()
                        } else {
                            Toast.makeText(context, "Veuillez remplir le nom et le téléphone", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Ajouter")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    // EDIT DIALOG WINDOW
    if (showEditDialog && partnerToEdit != null) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Modifier une Fiche Partenaire", fontWeight = FontWeight.Bold, fontSize = 18.sp) },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputName,
                        onValueChange = { inputName = it },
                        label = { Text("Nom complet") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = inputPhone,
                        onValueChange = { inputPhone = it },
                        label = { Text("Numéro Téléphone") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = inputWhatsApp,
                        onValueChange = { inputWhatsApp = it },
                        label = { Text("International WhatsApp (ex: 243...)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = inputEmail,
                        onValueChange = { inputEmail = it },
                        label = { Text("Adresse Email") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = inputAddress,
                        onValueChange = { inputAddress = it },
                        label = { Text("Adresse Physique") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (inputName.isNotBlank() && inputPhone.isNotBlank()) {
                            val updated = partnerToEdit!!.copy(
                                name = inputName,
                                phone = inputPhone,
                                whatsapp = inputWhatsApp,
                                address = inputAddress,
                                email = inputEmail,
                                groupName = inputGroup
                            )
                            viewModel.updatePartner(updated)
                            showEditDialog = false
                            Toast.makeText(context, "Modifications enregistrées", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Enregistrer")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
fun PartnerListItemCard(
    partner: Partner,
    userRole: String,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.FRENCH)
    val creationDate = formatter.format(Date(partner.createdAt))

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icon Badge
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Main Info Content
            Column(modifier = Modifier.weight(1f)) {
                Text(partner.name, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
                Text(
                    text = "${partner.phone} • WhatsApp: ${partner.whatsapp}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = "Email: ${partner.email} • Inscrit le: $creationDate",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                Row(
                    modifier = Modifier.padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Badge(containerColor = MaterialTheme.colorScheme.primaryContainer) {
                        Text(partner.groupName.substringAfter("Partenaires "), fontSize = 9.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }

                    Badge(containerColor = Color(0xFFD1FAE5)) { // soft active green
                        Text(partner.status, fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF047857))
                    }
                }
            }

            // Command triggers (Restricted to non-Agents)
            if (userRole != "Agent") {
                Row {
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                    }

                    // Delete only allowed for Super Administrateur / Administrateur
                    if (userRole == "Super Administrateur" || userRole == "Administrateur") {
                        IconButton(onClick = onDeleteClick) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
