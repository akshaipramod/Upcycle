package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PartnerEntity
import com.example.data.model.ActionWorkflow
import com.example.data.model.CategoryHint
import com.example.ui.components.BookPickupModalSheet
import com.example.ui.components.openGoogleMapsDirections

@Composable
fun DirectoryScreen(
    partners: List<PartnerEntity>,
    isDarkMode: Boolean,
    onToggleDarkMode: () -> Unit,
    onConfirmBooking: (PartnerEntity, ActionWorkflow, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var selectedTypeFilter by remember { mutableStateOf("ALL") } // ALL, REUSE_NGO, RECYCLE_DWCC
    var selectedCategory by remember { mutableStateOf(CategoryHint.AUTO) }
    var bookingPartner by remember { mutableStateOf<PartnerEntity?>(null) }

    val filteredPartners = remember(partners, selectedTypeFilter, selectedCategory) {
        partners.filter { partner ->
            val typeMatch = selectedTypeFilter == "ALL" || partner.partnerType == selectedTypeFilter
            val catMatch = when (selectedCategory) {
                CategoryHint.AUTO -> true
                CategoryHint.TEXTILES -> partner.acceptingTextiles
                CategoryHint.PLASTIC_GLASS -> partner.acceptingPlastics
                CategoryHint.EWASTE -> partner.acceptingEwaste
                CategoryHint.INDUSTRIAL_SCRAP -> partner.acceptingIndustrial
            }
            typeMatch && catMatch
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Bengaluru Partners",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${partners.count { it.isAccepting }} of ${partners.size} hubs accepting drop-offs live",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = onToggleDarkMode) {
                Icon(
                    imageVector = if (isDarkMode) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                    contentDescription = "Toggle theme"
                )
            }
        }

        // Type filter chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf(
                "ALL" to "All Hubs",
                "REUSE_NGO" to "Reuse NGOs",
                "RECYCLE_DWCC" to "DWCC & E-Waste"
            ).forEach { (key, label) ->
                FilterChip(
                    selected = selectedTypeFilter == key,
                    onClick = { selectedTypeFilter = key },
                    label = { Text(label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier.testTag("directory_filter_${key.lowercase()}")
                )
            }
        }

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(CategoryHint.entries) { hint ->
                FilterChip(
                    selected = selectedCategory == hint,
                    onClick = { selectedCategory = hint },
                    label = { Text(hint.label, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filteredPartners, key = { it.id }) { partner ->
                PartnerRoutingCard(
                    partner = partner,
                    isRecycle = partner.partnerType == "RECYCLE_DWCC",
                    onBookPickup = { bookingPartner = partner },
                    onDirections = { openGoogleMapsDirections(context, partner) }
                )
            }
            item { Spacer(modifier = Modifier.width(8.dp)) }
        }
    }

    bookingPartner?.let { partner ->
        val workflow = if (partner.partnerType == "RECYCLE_DWCC") ActionWorkflow.RECYCLE else ActionWorkflow.REUSE
        BookPickupModalSheet(
            partner = partner,
            itemName = if (selectedCategory == CategoryHint.AUTO) "Sorted Drop-off Bundle" else "${selectedCategory.label} Bundle",
            weightKg = 2.0,
            workflow = workflow,
            onDismiss = { bookingPartner = null },
            onConfirm = { date, slot, notes ->
                onConfirmBooking(partner, workflow, date, slot, notes)
                bookingPartner = null
            }
        )
    }
}
