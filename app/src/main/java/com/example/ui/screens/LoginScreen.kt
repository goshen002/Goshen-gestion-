package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.MainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(viewModel: MainViewModel) {
    var isSignUp by remember { mutableStateOf(false) }
    var isForgotPassword by remember { mutableStateOf(false) }

    var email by remember { mutableStateOf("admin@goshen.cd") }
    var password by remember { mutableStateOf("goshen2026") }
    var name by remember { mutableStateOf("Botobosindani Henock") }
    var companyName by remember { mutableStateOf("Goshen Holding SA") }
    var selectedRole by remember { mutableStateOf("Super Administrateur") }

    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current

    val roles = listOf("Super Administrateur", "Administrateur", "Agent", "Secrétaire")
    val companies = listOf("Goshen Holding SA", "Goshen VIP Corp", "Ets Goshen Gombe")

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Brand Logo Header
            Card(
                modifier = Modifier.size(72.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "GG",
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Black
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "Goshen Gestion",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Collecte de Fonds SaaS Professionnelle",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = when {
                            isForgotPassword -> "Récupération du mot de passe"
                            isSignUp -> "Créer un compte SaaS"
                            else -> "Connexion Sécurisée"
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    if (!isForgotPassword) {
                        if (isSignUp) {
                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = { Text("Nom complet") },
                                leadingIcon = { Icon(Icons.Default.Person, contentDescription = "User icon") },
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                            )
                        }

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Adresse Email") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Email icon") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        )

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Mot de passe") },
                            leadingIcon = { Icon(Icons.Default.Lock, contentDescription = "Password icon") },
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        )

                        if (isSignUp) {
                            // Slogan company dropdown selection
                            var companyExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = companyExpanded,
                                onExpandedChange = { companyExpanded = !companyExpanded },
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                            ) {
                                OutlinedTextField(
                                    readOnly = true,
                                    value = companyName,
                                    onValueChange = {},
                                    label = { Text("Organisation Entreprise") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = companyExpanded) },
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = companyExpanded,
                                    onDismissRequest = { companyExpanded = false }
                                ) {
                                    companies.forEach { company ->
                                        DropdownMenuItem(
                                            text = { Text(company) },
                                            onClick = {
                                                companyName = company
                                                companyExpanded = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Role selection selection
                            var roleExpanded by remember { mutableStateOf(false) }
                            ExposedDropdownMenuBox(
                                expanded = roleExpanded,
                                onExpandedChange = { roleExpanded = !roleExpanded },
                                modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                            ) {
                                OutlinedTextField(
                                    readOnly = true,
                                    value = selectedRole,
                                    onValueChange = {},
                                    label = { Text("Attribution de rôle") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = roleExpanded) },
                                    colors = ExposedDropdownMenuDefaults.outlinedTextFieldColors(),
                                    modifier = Modifier.menuAnchor().fillMaxWidth()
                                )
                                ExposedDropdownMenu(
                                    expanded = roleExpanded,
                                    onDismissRequest = { roleExpanded = false }
                                ) {
                                    roles.forEach { role ->
                                        DropdownMenuItem(
                                            text = { Text(role) },
                                            onClick = {
                                                selectedRole = role
                                                roleExpanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Forgot Password UI
                        Text(
                            text = "Introduisez l'adresse email rattachée à votre compte. Un lien de réinitialisation sécurisé de mot de passe vous sera expédié.",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )

                        OutlinedTextField(
                            value = email,
                            onValueChange = { email = it },
                            label = { Text("Email professionnels") },
                            leadingIcon = { Icon(Icons.Default.Person, contentDescription = "Email icon") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                            modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                        )
                    }

                    // Supabase configuration indicator bar
                    val isSupaConfigured = com.example.data.SupabaseService.isConfigured()
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .background(
                                        if (isSupaConfigured) androidx.compose.ui.graphics.Color(0xFF10B981) else androidx.compose.ui.graphics.Color(0xFFF59E0B),
                                        shape = RoundedCornerShape(50)
                                    )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isSupaConfigured) "Moteur de sécurité Supabase actif" else "Mode d'Évaluation local",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = if (isSupaConfigured) androidx.compose.ui.graphics.Color(0xFF10B981) else androidx.compose.ui.graphics.Color(0xFFF59E0B)
                            )
                        }
                    }

                    // Dynamic error message notification banner
                    AnimatedVisibility(visible = errorMessage != null) {
                        errorMessage?.let { msg ->
                            Text(
                                text = msg,
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 12.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    Button(
                        onClick = {
                            errorMessage = null
                            if (isForgotPassword) {
                                isLoading = true
                                android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
                                    isLoading = false
                                    android.widget.Toast.makeText(context, "Un email est envoyé à $email pour réinitialiser le mot de passe !", android.widget.Toast.LENGTH_LONG).show()
                                    isForgotPassword = false
                                }, 1500)
                            } else {
                                if (email.isBlank() || password.isBlank()) {
                                    errorMessage = "Le courriel et le mot de passe sont obligatoires."
                                    return@Button
                                }
                                if (password.length < 6) {
                                    errorMessage = "Le mot de passe doit comporter au moins 6 caractères."
                                    return@Button
                                }

                                isLoading = true
                                if (isSignUp) {
                                    viewModel.registerWithSupabase(email, password, selectedRole, companyName) { success, err ->
                                        isLoading = false
                                        if (success) {
                                            android.widget.Toast.makeText(context, "Tenant Goshen initialisé avec succès !", android.widget.Toast.LENGTH_SHORT).show()
                                        } else {
                                            errorMessage = err ?: "Une erreur est survenue."
                                        }
                                    }
                                } else {
                                    viewModel.loginWithSupabase(email, password) { success, err ->
                                        isLoading = false
                                        if (success) {
                                            android.widget.Toast.makeText(context, "Accès autorisé Goshen Gestion !", android.widget.Toast.LENGTH_SHORT).show()
                                        } else {
                                            errorMessage = err ?: "Identifiants ou connexion invalides."
                                        }
                                    }
                                }
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                text = when {
                                    isForgotPassword -> "Expédier le lien"
                                    isSignUp -> "Finaliser l'Inscription"
                                    else -> "S'authentifier"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                        }
                    }


                    Spacer(modifier = Modifier.height(12.dp))

                    // Secondary switches
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        if (!isForgotPassword) {
                            TextButton(onClick = { isForgotPassword = true }) {
                                Text("Mot de passe perdu ?", fontSize = 11.sp)
                            }
                            TextButton(onClick = { isSignUp = !isSignUp }) {
                                Text(
                                    text = if (isSignUp) "Déjà un compte ? Login" else "Nouveau ? Créer un tenant",
                                    fontSize = 11.sp
                                )
                            }
                        } else {
                            TextButton(onClick = { isForgotPassword = false }) {
                                Text("Retour à la connexion", fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Goshen Gestion SaaS v1.0.0 © 2026. Code Sécurisé PostgreSQL & Supabase Engine Intégré.",
                fontSize = 9.sp,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                textAlign = TextAlign.Center
            )
        }
    }
}
