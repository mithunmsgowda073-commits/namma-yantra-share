package com.nammyantra.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import com.nammyantra.app.data.Booking
import com.nammyantra.app.data.BookingStatus
import com.nammyantra.app.ui.components.GreenHeader
import com.nammyantra.app.ui.components.SectionLabel
import com.nammyantra.app.ui.theme.*
import com.nammyantra.app.viewmodel.AppUiState
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun BookingsScreen(state: AppUiState) {
    var filter by remember { mutableStateOf<BookingStatus?>(null) }

    val displayed = if (filter == null) state.bookings else state.bookings.filter { it.status == filter }

    Column(modifier = Modifier.fillMaxSize().background(SurfaceBg)) {
        GreenHeader {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.ListAlt, null, tint = Color.White, modifier = Modifier.size(22.dp))
                Column {
                    Text("My Requests", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
                    Text("${state.bookings.size} booking${if (state.bookings.size != 1) "s" else ""}", fontSize = 12.sp, color = Color.White.copy(0.75f))
                }
            }
        }

        // Status filters
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                FilterChip(
                    selected = filter == null,
                    onClick = { filter = null },
                    label = { Text("All (${state.bookings.size})", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GreenPrimary, selectedLabelColor = Color.White,
                        containerColor = Color.White, labelColor = TextMuted
                    ),
                    border = FilterChipDefaults.filterChipBorder(enabled=true, selected=filter==null, borderColor=BorderColor, selectedBorderColor=GreenPrimary)
                )
            }
            items(BookingStatus.values()) { status ->
                val count = state.bookings.count { it.status == status }
                FilterChip(
                    selected = filter == status,
                    onClick = { filter = if (filter == status) null else status },
                    label = { Text("${status.label} ($count)", fontSize = 12.sp) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = GreenPrimary, selectedLabelColor = Color.White,
                        containerColor = Color.White, labelColor = TextMuted
                    ),
                    border = FilterChipDefaults.filterChipBorder(enabled=true, selected=filter==status, borderColor=BorderColor, selectedBorderColor=GreenPrimary)
                )
            }
        }

        if (displayed.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("📋", fontSize = 36.sp)
                    Spacer(Modifier.height(8.dp))
                    Text("No bookings yet", color = TextMuted, fontSize = 14.sp)
                    Text("Browse machines and send a request!", color = TextMuted, fontSize = 12.sp)
                }
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp, bottom = 16.dp)) {
                items(displayed, key = { it.id }) { booking ->
                    BookingCard(booking)
                }
            }
        }
    }
}

@Composable
fun BookingCard(booking: Booking) {
    val (statusBg, statusFg, statusLabel) = when (booking.status) {
        BookingStatus.PENDING  -> Triple(AmberBg, AmberDark, "⏳ Pending")
        BookingStatus.ACCEPTED -> Triple(GreenLight, GreenMid, "✅ Accepted")
        BookingStatus.DECLINED -> Triple(RedLight, RedDark, "❌ Declined")
    }
    val fmt = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())

    Card(
        modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = androidx.compose.foundation.BorderStroke(1.dp, BorderColor),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(GreenLight),
                        contentAlignment = Alignment.Center
                    ) { Text(booking.machineEmoji, fontSize = 20.sp) }
                    Column {
                        Text(booking.machineName, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                        Text(booking.ownerName, fontSize = 12.sp, color = TextMuted)
                    }
                }
                Box(
                    modifier = Modifier.clip(RoundedCornerShape(20.dp)).background(statusBg).padding(horizontal = 10.dp, vertical = 3.dp)
                ) { Text(statusLabel, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = statusFg) }
            }
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text("Duration", fontSize = 11.sp, color = TextMuted)
                    val parts = buildList {
                        if (booking.hours > 0) add("${booking.hours}h")
                        if (booking.days > 0) add("${booking.days}d")
                    }
                    Text(parts.joinToString(" + ").ifEmpty { "—" }, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Total Cost", fontSize = 11.sp, color = TextMuted)
                    Text("₹${booking.totalCost}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = GreenPrimary)
                }
            }
            Spacer(Modifier.height(8.dp))
            Text(fmt.format(Date(booking.timestamp)), fontSize = 11.sp, color = TextMuted)
        }
    }
}
