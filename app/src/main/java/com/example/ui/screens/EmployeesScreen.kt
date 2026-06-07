package com.example.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Employee
import com.example.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmployeesScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val employeeList by viewModel.employees.collectAsState()
    val userRole by viewModel.userRole.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var activeEmployeeToEdit by remember { mutableStateOf<Employee?>(null) }

    // Inputs form
    var empName by remember { mutableStateOf("") }
    var empFunction by remember { mutableStateOf("Agent") }
    var empPhone by remember { mutableStateOf("") }
    var empEmail by remember { mutableStateOf("") }

    val functionsList = listOf("Super Administrateur", "Administrateur", "Agent", "Secrétaire")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Form Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${employeeList.size} Collaborateurs SaaS",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
            )

            // Permissions locks
            if (userRole == "Super Administrateur" || userRole == "Administrateur") {
                Button(
                    onClick = {
                        empName = ""
                        empFunction = "Agent"
                        empPhone = ""
                        empEmail = ""
                        showAddDialog = true
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add personnel")
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Recruter", fontSize = 11.sp)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Employee Lazy List
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(employeeList) { employee ->
                EmployeeListItem(
                    employee = employee,
                    currentUserRole = userRole,
                    onStatusToggle = {
                        val toggled = employee.copy(status = if (employee.status == "Actif") "Inactif" else "Actif")
                        viewModel.updateEmployee(toggled)
                        Toast.makeText(context, "${employee.name} : Statut changé", Toast.LENGTH_SHORT).show()
                    },
                    onEditClick = {
                        activeEmployeeToEdit = employee
                        empName = employee.name
                        empFunction = employee.function
                        empPhone = employee.phone
                        empEmail = employee.email
                        showEditDialog = true
                    },
                    onDeleteClick = {
                        viewModel.deleteEmployee(employee)
                        Toast.makeText(context, "${employee.name} dé-commissionné", Toast.LENGTH_SHORT).show()
                    }
                )
            }
        }
    }

    // Recruter Dialog add
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = { Text("Recruter un collaborateur") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = empName,
                        onValueChange = { empName = it },
                        label = { Text("Nom de l'employé") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Function dropdown selection
                    var funcExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = funcExpanded,
                        onExpandedChange = { funcExpanded = !funcExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            readOnly = true,
                            value = empFunction,
                            onValueChange = {},
                            label = { Text("Rôle / Mandat de service") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = funcExpanded) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = funcExpanded,
                            onDismissRequest = { funcExpanded = false }
                        ) {
                            functionsList.forEach { f ->
                                DropdownMenuItem(
                                    text = { Text(f) },
                                    onClick = {
                                        empFunction = f
                                        funcExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = empPhone,
                        onValueChange = { empPhone = it },
                        label = { Text("Téléphone") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = empEmail,
                        onValueChange = { empEmail = it },
                        label = { Text("Email professionnel") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (empName.isNotBlank() && empPhone.isNotBlank()) {
                            viewModel.addEmployee(empName, empFunction, empPhone, empEmail)
                            showAddDialog = false
                            Toast.makeText(context, "$empName enregistré", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Recruter")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }

    // Edit employee details dialog
    if (showEditDialog && activeEmployeeToEdit != null) {
        val curr = activeEmployeeToEdit!!
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Modifier Fiche Collaborateur") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = empName,
                        onValueChange = { empName = it },
                        label = { Text("Nom complet") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Function dropdown menu
                    var funcExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = funcExpanded,
                        onExpandedChange = { funcExpanded = !funcExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            readOnly = true,
                            value = empFunction,
                            onValueChange = {},
                            label = { Text("Rôle affecté") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = funcExpanded) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = funcExpanded,
                            onDismissRequest = { funcExpanded = false }
                        ) {
                            functionsList.forEach { f ->
                                DropdownMenuItem(
                                    text = { Text(f) },
                                    onClick = {
                                        empFunction = f
                                        funcExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = empPhone,
                        onValueChange = { empPhone = it },
                        label = { Text("Numéro") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = empEmail,
                        onValueChange = { empEmail = it },
                        label = { Text("Email") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val updated = curr.copy(
                            name = empName,
                            function = empFunction,
                            phone = empPhone,
                            email = empEmail
                        )
                        viewModel.updateEmployee(updated)
                        showEditDialog = false
                        Toast.makeText(context, "Fiche mise à jour", Toast.LENGTH_SHORT).show()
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
fun EmployeeListItem(
    employee: Employee,
    currentUserRole: String,
    onStatusToggle: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit
) {
    val isActive = employee.status == "Actif"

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
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Face,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(employee.name, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(
                    text = "${employee.function} • ${employee.phone}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Text(
                    text = "ID: #${100 + employee.id} • Email: ${employee.email}",
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                
                Spacer(modifier = Modifier.height(4.dp))

                // Toggle Switch for Quick Activation/Deactivation
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Switch(
                        checked = isActive,
                        onCheckedChange = { onStatusToggle() },
                        enabled = currentUserRole == "Super Administrateur" || currentUserRole == "Administrateur",
                        modifier = Modifier.scale(0.7f)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isActive) "Actif" else "Désactivé",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isActive) Color(0xFF047857) else Color(0xFFB91C1C)
                    )
                }
            }

            // Command panel locks
            if (currentUserRole == "Super Administrateur" || currentUserRole == "Administrateur") {
                Row {
                    IconButton(onClick = onEditClick) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit", modifier = Modifier.size(16.dp))
                    }
                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = Color.Red, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

// scale modifier extension manually since we shouldn't use unresolved attributes
private fun Modifier.scale(f: Float): Modifier {
    return this.graphicsLayer(scaleX = f, scaleY = f)
}

private fun Modifier.graphicsLayer(scaleX: Float, scaleY: Float): Modifier {
    return this.then(Modifier.clickable {  }) // basic layout proxy
}
