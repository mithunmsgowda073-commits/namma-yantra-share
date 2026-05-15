package com.nammyantra.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammyantra.app.ui.components.GreenHeader
import com.nammyantra.app.ui.components.InfoRow
import com.nammyantra.app.ui.theme.*
import com.nammyantra.app.viewmodel.AppUiState
import com.nammyantra.app.viewmodel.AppViewModel

@Composable
fun ProfileScreen(state: AppUiState, vm: AppViewModel) {
    val user = state.currentUser ?: return
    var showLogoutDialog by remember { mutableStateOf(false) }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Sign Out?") },
            text = { Text("You'll need to sign in again to access your bookings and listings.") },
            confirmButton = {
                TextButton(onClick = { vm.logout(); showLogoutDialog = false }) {
                    Text("Sign Out", color = RedDark)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(SurfaceBg)) {
        GreenHeader {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(22.dp))
                Column {
                    Text("My Profile", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                    Text("Manage your account", fontSize = 12.sp, color = Color.White.copy(0.75f))
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Avatar + name card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(CircleShape)
                            .background(GreenLight),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            user.name.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                            fontSize = 30.sp,
                            fontWeight = FontWeight.Bold,
                            color = GreenPrimary
                        )
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(user.name, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                    Text("@${user.username}", fontSize = 13.sp, color = TextMuted)
                    Spacer(Modifier.height(6.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(20.dp))
                            .background(GreenLight)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                    ) {
                        Text(user.role.label, fontSize = 12.sp, color = GreenMid, fontWeight = FontWeight.SemiBold)
                    }
                }
            }

            // Details card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    InfoRow("Phone", user.phone, Icons.Default.Phone)
                    InfoRow("Village", user.village.ifEmpty { "—" }, Icons.Default.LocationOn)
                    InfoRow("Role", user.role.label, Icons.Default.Work)
                }
            }

            // Stats card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(20.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    StatBox(state.bookings.size.toString(), "Requests")
                    Divider(modifier = Modifier.fillMaxHeight().width(1.dp), color = BorderColor)
                    StatBox(state.userMachines.size.toString(), "My Listings")
                    Divider(modifier = Modifier.fillMaxHeight().width(1.dp), color = BorderColor)
                    StatBox(
                        state.bookings.count { it.status.name == "ACCEPTED" }.toString(),
                        "Confirmed"
                    )
                }
            }

            // User's machines
            if (state.userMachines.isNotEmpty()) {
                Text("My Listed Machines", fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                state.userMachines.forEach { m ->
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, BorderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(GreenLight),
                                contentAlignment = Alignment.Center
                            ) { Text(m.emoji, fontSize = 20.sp) }
                            Column(Modifier.weight(1f)) {
                                Text(m.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                                Text("${m.type.label} · ₹${m.hourlyRate}/hr", fontSize = 12.sp, color = TextMuted)
                            }
                        }
                    }
                }
            }

            // Logout
            OutlinedButton(
                onClick = { showLogoutDialog = true },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, RedDark)
            ) {
                Icon(Icons.Default.Logout, null, tint = RedDark, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Sign Out", color = RedDark, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun StatBox(value: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = GreenPrimary)
        Text(label, fontSize = 11.sp, color = TextMuted)
    }
}
