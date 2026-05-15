package com.nammyantra.app.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammyantra.app.data.Machine
import com.nammyantra.app.ui.components.*
import com.nammyantra.app.ui.theme.*
import com.nammyantra.app.viewmodel.AppViewModel

@Composable
fun DetailScreen(
    machine: Machine,
    userLat: Double?,
    userLng: Double?,
    vm: AppViewModel,
    onBack: () -> Unit,
    onBooked: () -> Unit
) {
    val context = LocalContext.current
    var hours by remember { mutableStateOf(4f) }
    var days by remember { mutableStateOf(0f) }
    val total = (hours.toInt() * machine.hourlyRate) + (days.toInt() * machine.dailyRate)

    Column(modifier = Modifier.fillMaxSize().background(SurfaceBg)) {
        // ── Header ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(GreenPrimary)
                .padding(start = 16.dp, end = 16.dp, top = 52.dp, bottom = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.White.copy(0.2f))
            ) {
                Icon(Icons.Default.ArrowBack, null, tint = Color.White)
            }
            Column {
                Text(machine.name, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                Text(machine.village, fontSize = 12.sp, color = Color.White.copy(0.75f))
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Hero emoji
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(GreenLight),
                contentAlignment = Alignment.Center
            ) {
                Text(machine.emoji, fontSize = 72.sp)
            }
            Spacer(Modifier.height(16.dp))

            // Availability & rating
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AvailabilityBadge(machine.isAvailable)
                Text(machine.fmtDistance(userLat, userLng), fontSize = 12.sp, color = TextMuted)
            }
            Spacer(Modifier.height(14.dp))

            // Info card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Surface),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    InfoRow("Owner", machine.ownerName, Icons.Default.Person)
                    InfoRow("Phone", machine.ownerPhone, Icons.Default.Phone)
                    InfoRow("Village", machine.village, Icons.Default.LocationOn)
                    InfoRow("Type", machine.type.label, Icons.Default.Agriculture)
                    InfoRow("Condition", machine.condition, Icons.Default.Star)
                    InfoRow("Last Service", machine.lastServiceDate, Icons.Default.Build)
                    InfoRow("Hourly Rate", "₹${machine.hourlyRate}/hr", Icons.Default.Timer)
                    InfoRow("Daily Rate", "₹${machine.dailyRate}/day", Icons.Default.CalendarToday)
                }
            }
            Spacer(Modifier.height(14.dp))

            // Cost calculator
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Surface),
                border = BorderStroke(1.dp, BorderColor),
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    SectionLabel("Cost Calculator")
                    Spacer(Modifier.height(14.dp))

                    // Hours slider
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Hours", fontSize = 12.sp, color = TextMuted, modifier = Modifier.width(48.dp))
                        Slider(
                            value = hours,
                            onValueChange = { hours = it },
                            valueRange = 0f..24f,
                            steps = 23,
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(activeTrackColor = GreenPrimary, thumbColor = GreenPrimary)
                        )
                        Text("${hours.toInt()}h", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(40.dp))
                    }

                    // Days slider
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Days", fontSize = 12.sp, color = TextMuted, modifier = Modifier.width(48.dp))
                        Slider(
                            value = days,
                            onValueChange = { days = it },
                            valueRange = 0f..30f,
                            steps = 29,
                            modifier = Modifier.weight(1f),
                            colors = SliderDefaults.colors(activeTrackColor = GreenPrimary, thumbColor = GreenPrimary)
                        )
                        Text("${days.toInt()}d", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.width(40.dp))
                    }

                    Spacer(Modifier.height(4.dp))
                    Divider(color = BorderColor)
                    Spacer(Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text("Estimated Total", fontSize = 13.sp, color = TextMuted)
                        Text("₹$total", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = GreenPrimary)
                    }
                }
            }
            Spacer(Modifier.height(14.dp))

            // Action buttons
            if (machine.isAvailable) {
                Button(
                    onClick = {
                        vm.book(machine, hours.toInt(), days.toInt())
                        onBooked()
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
                ) {
                    Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Send Booking Request", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = AmberBg),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Warning, null, tint = AmberDark)
                        Text("Currently unavailable — contact owner for schedule", fontSize = 13.sp, color = AmberDark)
                    }
                }
            }
            Spacer(Modifier.height(10.dp))

            // Call owner button
            OutlinedButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${machine.ownerPhone}"))
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, GreenPrimary)
            ) {
                Icon(Icons.Default.Call, null, tint = GreenPrimary, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Call Owner", fontWeight = FontWeight.SemiBold, fontSize = 15.sp, color = GreenPrimary)
            }
            Spacer(Modifier.height(20.dp))
        }
    }
}
