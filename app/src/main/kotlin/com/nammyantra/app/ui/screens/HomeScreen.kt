package com.nammyantra.app.ui.screens

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import com.nammyantra.app.data.Machine
import com.nammyantra.app.data.MachineType
import com.nammyantra.app.ui.components.*
import com.nammyantra.app.ui.theme.*
import com.nammyantra.app.viewmodel.AppUiState
import com.nammyantra.app.viewmodel.AppViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    state: AppUiState,
    vm: AppViewModel,
    onMachineClick: (Machine) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().background(SurfaceBg)) {
        // ── Header ──
        GreenHeader {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("🚜", fontSize = 22.sp)
                Column {
                    Text("Namma Yantra", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = Color.White)
                    Text("Farm Machinery Rentals", fontSize = 11.sp, color = Color.White.copy(0.75f))
                }
            }
            Spacer(Modifier.height(10.dp))
            // Location pill
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.White.copy(0.18f))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.LocationOn, null, tint = Color.White, modifier = Modifier.size(14.dp))
                Text(state.locationLabel, fontSize = 12.sp, color = Color.White)
            }
        }

        // ── Search ──
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Surface)
                .border(1.dp, BorderColor, RoundedCornerShape(10.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Default.Search, null, tint = TextMuted, modifier = Modifier.size(18.dp))
            BasicTextField(
                value = state.searchQuery,
                onValueChange = { vm.setSearch(it) },
                modifier = Modifier.weight(1f),
                singleLine = true,
                textStyle = androidx.compose.ui.text.TextStyle(fontSize = 14.sp, color = TextPrimary),
                decorationBox = { inner ->
                    if (state.searchQuery.isEmpty()) Text("Search machines, villages…", fontSize = 14.sp, color = TextMuted)
                    inner()
                }
            )
            if (state.searchQuery.isNotEmpty()) {
                IconButton(onClick = { vm.setSearch("") }, modifier = Modifier.size(18.dp)) {
                    Icon(Icons.Default.Close, null, tint = TextMuted)
                }
            }
        }

        // ── Filter chips ──
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            items(MachineType.values()) { type ->
                FilterChip(
                    selected = state.activeFilter == type,
                    onClick = { vm.setFilter(type) },
                    label = { Text("${type.emoji} ${type.label}", fontSize = 12.sp, fontWeight = FontWeight.Medium) },
                    shape = RoundedCornerShape(20.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GreenPrimary,
                        selectedLabelColor = Color.White,
                        containerColor = Surface,
                        labelColor = TextMuted
                    ),
                    border = FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = state.activeFilter == type,
                        borderColor = BorderColor,
                        selectedBorderColor = GreenPrimary
                    )
                )
            }
        }

        // ── Machine list ──
        val filtered = state.filteredMachines
        if (filtered.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("🔍", fontSize = 36.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("No machines found", color = TextMuted, fontSize = 14.sp)
                }
            }
        } else {
            SectionLabel(
                "${filtered.size} machine${if (filtered.size != 1) "s" else ""} near you",
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
            )
            LazyColumn(
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(filtered, key = { it.id }) { machine ->
                    MachineCard(
                        machine = machine,
                        userLat = state.userLat,
                        userLng = state.userLng,
                        onClick = { onMachineClick(machine) }
                    )
                }
            }
        }
    }
}
