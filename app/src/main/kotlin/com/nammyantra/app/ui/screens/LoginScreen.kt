package com.nammyantra.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammyantra.app.data.UserRole
import com.nammyantra.app.ui.theme.*
import com.nammyantra.app.viewmodel.AppViewModel

@Composable
fun LoginScreen(vm: AppViewModel) {
    var tab by remember { mutableStateOf(0) } // 0=SignIn, 1=SignUp
    var errorMsg by remember { mutableStateOf("") }

    // Sign-in fields
    var siUsername by remember { mutableStateOf("") }
    var siPassword by remember { mutableStateOf("") }
    var siPwVisible by remember { mutableStateOf(false) }

    // Sign-up fields
    var suName by remember { mutableStateOf("") }
    var suUsername by remember { mutableStateOf("") }
    var suPhone by remember { mutableStateOf("") }
    var suVillage by remember { mutableStateOf("") }
    var suRole by remember { mutableStateOf(UserRole.FARMER) }
    var suPassword by remember { mutableStateOf("") }
    var suConfirm by remember { mutableStateOf("") }
    var suPwVisible by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(GreenPrimary, GreenDark))
            )
    ) {
        // Logo header
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 64.dp, bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("🚜", fontSize = 48.sp)
            Spacer(Modifier.height(8.dp))
            Text("Namma Yantra", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
            Text("Peer-to-peer farm machinery rental", fontSize = 13.sp, color = Color.White.copy(alpha = 0.75f))
        }

        // Card
        Card(
            modifier = Modifier
                .fillMaxSize(),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(24.dp)
            ) {
                // Tabs
                TabRow(
                    selectedTabIndex = tab,
                    containerColor = Color.Transparent,
                    contentColor = GreenPrimary,
                    divider = {}
                ) {
                    Tab(selected = tab == 0, onClick = { tab = 0; errorMsg = "" }) {
                        Text("Sign In", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.SemiBold)
                    }
                    Tab(selected = tab == 1, onClick = { tab = 1; errorMsg = "" }) {
                        Text("Create Account", modifier = Modifier.padding(vertical = 12.dp), fontWeight = FontWeight.SemiBold)
                    }
                }
                Spacer(Modifier.height(24.dp))

                if (errorMsg.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = RedLight),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp)
                    ) {
                        Text(errorMsg, color = RedDark, modifier = Modifier.padding(12.dp), fontSize = 13.sp)
                    }
                }

                if (tab == 0) {
                    // ── Sign In ──
                    OutlinedTextField(
                        value = siUsername,
                        onValueChange = { siUsername = it },
                        label = { Text("Username") },
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = siPassword,
                        onValueChange = { siPassword = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                        trailingIcon = {
                            IconButton(onClick = { siPwVisible = !siPwVisible }) {
                                Icon(if (siPwVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                            }
                        },
                        visualTransformation = if (siPwVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = {
                            vm.signIn(siUsername, siPassword) { errorMsg = it }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                    ) {
                        Text("Sign In →", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                } else {
                    // ── Sign Up ──
                    OutlinedTextField(
                        value = suName, onValueChange = { suName = it },
                        label = { Text("Full Name") },
                        leadingIcon = { Icon(Icons.Default.Badge, null) },
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = suUsername, onValueChange = { suUsername = it },
                        label = { Text("Username") },
                        leadingIcon = { Icon(Icons.Default.Person, null) },
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = suPhone, onValueChange = { suPhone = it },
                        label = { Text("Phone Number") },
                        leadingIcon = { Icon(Icons.Default.Phone, null) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = suVillage, onValueChange = { suVillage = it },
                        label = { Text("Village / Taluk") },
                        leadingIcon = { Icon(Icons.Default.LocationOn, null) },
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    // Role selector
                    Text("I am a:", fontSize = 13.sp, color = TextMuted)
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        UserRole.values().forEach { role ->
                            FilterChip(
                                selected = suRole == role,
                                onClick = { suRole = role },
                                label = { Text(role.label, fontSize = 12.sp) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GreenPrimary,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = suPassword, onValueChange = { suPassword = it },
                        label = { Text("Password") },
                        leadingIcon = { Icon(Icons.Default.Lock, null) },
                        trailingIcon = {
                            IconButton(onClick = { suPwVisible = !suPwVisible }) {
                                Icon(if (suPwVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                            }
                        },
                        visualTransformation = if (suPwVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = suConfirm, onValueChange = { suConfirm = it },
                        label = { Text("Confirm Password") },
                        leadingIcon = { Icon(Icons.Default.LockReset, null) },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true, modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = {
                            vm.signUp(suName, suUsername, suPhone, suVillage, suRole, suPassword, suConfirm) {
                                errorMsg = it
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                    ) {
                        Text("Create Account →", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    }
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}
