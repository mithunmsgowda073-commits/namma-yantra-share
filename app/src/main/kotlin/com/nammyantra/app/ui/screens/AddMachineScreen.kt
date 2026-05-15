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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nammyantra.app.data.MachineType
import com.nammyantra.app.ui.components.GreenHeader
import com.nammyantra.app.ui.theme.*
import com.nammyantra.app.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddMachineScreen(vm: AppViewModel, onAdded: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(MachineType.TRACTOR) }
    var hourlyRate by remember { mutableStateOf("") }
    var dailyRate by remember { mutableStateOf("") }
    var village by remember { mutableStateOf("") }
    var condition by remember { mutableStateOf("Good") }
    var errorMsg by remember { mutableStateOf("") }

    val conditions = listOf("Excellent", "Good", "Fair")

    Column(modifier = Modifier.fillMaxSize().background(SurfaceBg)) {
        GreenHeader {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Default.AddCircle, null, tint = Color.White, modifier = Modifier.size(22.dp))
                Column {
                    Text("List Your Machine", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                    Text("Add a new listing for other farmers", fontSize = 12.sp, color = Color.White.copy(0.75f))
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (errorMsg.isNotEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = RedLight),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(errorMsg, color = RedDark, modifier = Modifier.padding(12.dp), fontSize = 13.sp)
                }
            }

            // Machine name
            OutlinedTextField(
                value = name, onValueChange = { name = it },
                label = { Text("Machine Name") },
                leadingIcon = { Icon(Icons.Default.Agriculture, null) },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Type
            Text("Machine Type", fontSize = 13.sp, color = TextMuted)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                MachineType.values().filter { it != MachineType.ALL }.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        row.forEach { t ->
                            FilterChip(
                                selected = type == t,
                                onClick = { type = t },
                                label = { Text("${t.emoji} ${t.label}", fontSize = 12.sp) },
                                modifier = Modifier.weight(1f),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = GreenPrimary,
                                    selectedLabelColor = Color.White
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true, selected = type == t,
                                    borderColor = BorderColor, selectedBorderColor = GreenPrimary
                                )
                            )
                        }
                    }
                }
            }

            // Rates
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = hourlyRate, onValueChange = { hourlyRate = it },
                    label = { Text("₹/hour") },
                    leadingIcon = { Icon(Icons.Default.Timer, null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
                OutlinedTextField(
                    value = dailyRate, onValueChange = { dailyRate = it },
                    label = { Text("₹/day") },
                    leadingIcon = { Icon(Icons.Default.CalendarToday, null) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true, modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Village
            OutlinedTextField(
                value = village, onValueChange = { village = it },
                label = { Text("Village / Taluk") },
                leadingIcon = { Icon(Icons.Default.LocationOn, null) },
                singleLine = true, modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            )

            // Condition
            Text("Condition", fontSize = 13.sp, color = TextMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                conditions.forEach { c ->
                    FilterChip(
                        selected = condition == c,
                        onClick = { condition = c },
                        label = { Text(c, fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = GreenPrimary,
                            selectedLabelColor = Color.White
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true, selected = condition == c,
                            borderColor = BorderColor, selectedBorderColor = GreenPrimary
                        )
                    )
                }
            }

            Spacer(Modifier.height(4.dp))
            Button(
                onClick = {
                    vm.addMachine(name, type, hourlyRate, dailyRate, village, condition) {
                        errorMsg = it
                    }
                    if (errorMsg.isEmpty()) {
                        name = ""; hourlyRate = ""; dailyRate = ""; village = ""
                        onAdded()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary)
            ) {
                Icon(Icons.Default.Save, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Save Listing", fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
