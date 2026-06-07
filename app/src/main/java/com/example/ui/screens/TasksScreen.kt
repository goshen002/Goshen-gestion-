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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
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
import com.example.data.Task
import com.example.ui.MainViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(viewModel: MainViewModel) {
    val context = LocalContext.current
    val tasksList by viewModel.tasks.collectAsState()
    val employees by viewModel.employees.collectAsState()

    var showAddTaskDialog by remember { mutableStateOf(false) }

    // Inputs
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var assignedTo by remember { mutableStateOf("") }
    var offsetDays by remember { mutableStateOf("3") }
    var priority by remember { mutableStateOf("Moyenne") }

    val priorities = listOf("Haute", "Moyenne", "Basse")

    // Sort by status En cours -> En attente -> Terminé
    val orderedTasks = tasksList.sortedWith(compareBy {
        when(it.status) {
            "En cours" -> 0
            "En attente" -> 1
            else -> 2
        }
    })

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Form commands header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "Missions et Relances en cours",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            Button(onClick = {
                title = ""
                desc = ""
                assignedTo = employees.firstOrNull()?.name ?: "Sarah Kimba"
                offsetDays = "3"
                priority = "Moyenne"
                showAddTaskDialog = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Saisir")
                Spacer(modifier = Modifier.width(4.dp))
                Text("Nouvelle Tâche", fontSize = 11.sp)
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        if (orderedTasks.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Default.Warning, contentDescription = "Empty", tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f), modifier = Modifier.size(40.dp))
                    Text("Aucune mission active.", fontSize = 12.sp)
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(orderedTasks) { task ->
                    TaskCheckListItemCard(
                        task = task,
                        onStatusChange = { nextStatus ->
                            viewModel.updateTask(task.copy(status = nextStatus))
                            Toast.makeText(context, "Tâche mise à jour : $nextStatus", Toast.LENGTH_SHORT).show()
                        },
                        onDeleteClick = {
                            viewModel.deleteTask(task)
                            Toast.makeText(context, "Tâche retirée", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }
    }

    // Add Task Dialog
    if (showAddTaskDialog) {
        AlertDialog(
            onDismissRequest = { showAddTaskDialog = false },
            title = { Text("Assigner une mission") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Intitulé de la tâche") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = desc,
                        onValueChange = { desc = it },
                        label = { Text("Description des consignes") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Employee assignment switcher
                    var assigneeExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = assigneeExpanded,
                        onExpandedChange = { assigneeExpanded = !assigneeExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            readOnly = true,
                            value = assignedTo,
                            onValueChange = {},
                            label = { Text("Collaborateur assigné") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = assigneeExpanded) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = assigneeExpanded,
                            onDismissRequest = { assigneeExpanded = false }
                        ) {
                            employees.forEach { emp ->
                                DropdownMenuItem(
                                    text = { Text("${emp.name} (${emp.function})") },
                                    onClick = {
                                        assignedTo = emp.name
                                        assigneeExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = offsetDays,
                        onValueChange = { offsetDays = it },
                        label = { Text("Nombre de jours limite") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    // Priority menu
                    var priExpanded by remember { mutableStateOf(false) }
                    ExposedDropdownMenuBox(
                        expanded = priExpanded,
                        onExpandedChange = { priExpanded = !priExpanded },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            readOnly = true,
                            value = priority,
                            onValueChange = {},
                            label = { Text("Niveau de priorité") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = priExpanded) },
                            colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                            modifier = Modifier.menuAnchor().fillMaxWidth()
                        )
                        ExposedDropdownMenu(
                            expanded = priExpanded,
                            onDismissRequest = { priExpanded = false }
                        ) {
                            priorities.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text(p) },
                                    onClick = {
                                        priority = p
                                        priExpanded = false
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
                        val days = offsetDays.toIntOrNull() ?: 3
                        if (title.isNotBlank()) {
                            viewModel.addTask(title, desc, assignedTo, days, priority)
                            showAddTaskDialog = false
                            Toast.makeText(context, "Tâche affectée à $assignedTo", Toast.LENGTH_SHORT).show()
                        }
                    }
                ) {
                    Text("Affecter")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddTaskDialog = false }) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
fun TaskCheckListItemCard(
    task: Task,
    onStatusChange: (String) -> Unit,
    onDeleteClick: () -> Unit
) {
    val formatter = SimpleDateFormat("dd MMM yyyy", Locale.FRENCH)
    val limitText = formatter.format(Date(task.dueDate))
    
    // Check if task deadline is close (less than 2 days in the future or expired!)
    val isNearDeadline = task.dueDate < (System.currentTimeMillis() + 86400000L * 2) && task.status != "Terminé"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        task.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (task.status == "Terminé") MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "Assigné : ${task.assignedTo}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }

                // Priority Badge
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            when (task.priority) {
                                "Haute" -> Color(0xFFFEE2E2)
                                "Moyenne" -> Color(0xFFFEF3C7)
                                else -> Color(0xFFE0F2FE)
                            }
                        )
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = task.priority,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = when (task.priority) {
                            "Haute" -> Color(0xFFB91C1C)
                            "Moyenne" -> Color(0xFFD97706)
                            else -> Color(0xFF0369A1)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))
            Text(
                task.description,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Deadline Alert info
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (isNearDeadline) Icons.Default.Warning else Icons.Default.Add,
                        contentDescription = "Deadline warning icon",
                        tint = if (isNearDeadline) Color.Red else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f),
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Échéance : $limitText ${if (isNearDeadline) "⚠️ URGENT" else ""}",
                        fontSize = 10.sp,
                        fontWeight = if (isNearDeadline) FontWeight.Bold else FontWeight.Normal,
                        color = if (isNearDeadline) Color.Red else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Task toggle buttons status mapping: ToDo -> InProgress -> Complete
                    when (task.status) {
                        "En attente" -> {
                            TextButton(onClick = { onStatusChange("En cours") }) {
                                Text("Démarrer", fontSize = 11.sp)
                            }
                        }
                        "En cours" -> {
                            TextButton(
                                onClick = { onStatusChange("Terminé") },
                                colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFF047857))
                            ) {
                                Icon(Icons.Default.Check, contentDescription = "Done", modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("Clôturer", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                        else -> {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFFD1FAE5))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text("Mission Validée ✓", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = Color(0xFF047857))
                            }
                        }
                    }

                    IconButton(onClick = onDeleteClick) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete task", tint = Color.LightGray, modifier = Modifier.size(14.dp))
                    }
                }
            }
        }
    }
}
