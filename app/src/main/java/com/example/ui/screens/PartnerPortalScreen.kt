package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.PartnerEntity
import com.example.ui.components.LiveStatusPill

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PartnerPortalScreen(
    partners: List<PartnerEntity>,
    onToggleAccepting: (PartnerEntity) -> Unit,
    onToggleCategory: (PartnerEntity, String) -> Unit,
    onUpdateUrgentNeed: (PartnerEntity, String, String) -> Unit,
    onAddPartner: (
        name: String,
        neighborhood: String,
        address: String,
        partnerType: String,
        statusBadge: String,
        urgentNeed: String,
        acceptsTextiles: Boolean,
        acceptsPlastics: Boolean,
        acceptsEwaste: Boolean,
        acceptsIndustrial: Boolean
    ) -> Unit
) {
    var editingPartner by remember { mutableStateOf<PartnerEntity?>(null) }
    var showAddPartnerSheet by remember { mutableStateOf(false) }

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
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Partner Portal",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Toggle live acceptance & post urgent needs — updates consumer routes instantly",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { showAddPartnerSheet = true },
                modifier = Modifier.testTag("add_partner_button"),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AddBusiness,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Hub")
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(partners, key = { it.id }) { partner ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = partner.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${partner.neighborhood} • ${if (partner.partnerType == "REUSE_NGO") "NGO / Swap" else "DWCC / Recycler"}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = if (partner.isAccepting) "OPEN" else "PAUSED",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (partner.isAccepting) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                                    fontWeight = FontWeight.Bold
                                )
                                Switch(
                                    checked = partner.isAccepting,
                                    onCheckedChange = { onToggleAccepting(partner) },
                                    modifier = Modifier.testTag("partner_open_switch_${partner.id}")
                                )
                            }
                        }

                        LiveStatusPill(
                            isAccepting = partner.isAccepting,
                            statusText = partner.statusBadge
                        )

                        Text(
                            text = "LIVE ACCEPTED CATEGORIES (TAP TO TOGGLE)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                Triple("TEXTILES", "Textiles", partner.acceptingTextiles),
                                Triple("PLASTIC_GLASS", "Plastics/Glass", partner.acceptingPlastics),
                                Triple("EWASTE", "E-Waste", partner.acceptingEwaste),
                                Triple("INDUSTRIAL_SCRAP", "Workshop Scrap", partner.acceptingIndustrial)
                            ).forEach { (code, label, enabled) ->
                                FilterChip(
                                    selected = enabled,
                                    onClick = { onToggleCategory(partner, code) },
                                    label = {
                                        Text(
                                            text = "$label: ${if (enabled) "ON" else "OFF"}",
                                            style = MaterialTheme.typography.labelSmall
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                                    ),
                                    modifier = Modifier.testTag("partner_${partner.id}_cat_${code.lowercase()}")
                                )
                            }
                        }

                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Campaign,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.tertiary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = partner.urgentNeed.ifBlank { "No urgent need posted." },
                                    style = MaterialTheme.typography.bodySmall,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = { editingPartner = partner },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("edit_urgent_need_${partner.id}"),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Update Live Status / Urgent Need")
                        }
                    }
                }
            }
        }
    }

    editingPartner?.let { partner ->
        EditUrgentNeedDialog(
            partner = partner,
            onDismiss = { editingPartner = null },
            onSave = { badge, urgent ->
                onUpdateUrgentNeed(partner, badge, urgent)
                editingPartner = null
            }
        )
    }

    if (showAddPartnerSheet) {
        AddLocalPartnerSheet(
            onDismiss = { showAddPartnerSheet = false },
            onSave = { name, area, addr, type, badge, need, tex, plas, ew, ind ->
                onAddPartner(name, area, addr, type, badge, need, tex, plas, ew, ind)
                showAddPartnerSheet = false
            }
        )
    }
}

@Composable
private fun EditUrgentNeedDialog(
    partner: PartnerEntity,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var statusBadge by remember(partner) { mutableStateOf(partner.statusBadge) }
    var urgentNeed by remember(partner) { mutableStateOf(partner.urgentNeed) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Live Partner Broadcast") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(partner.name, style = MaterialTheme.typography.titleSmall)
                OutlinedTextField(
                    value = statusBadge,
                    onValueChange = { statusBadge = it },
                    label = { Text("Live Status Badge") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = urgentNeed,
                    onValueChange = { urgentNeed = it },
                    label = { Text("Urgent Need Notice") },
                    maxLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(statusBadge, urgentNeed) },
                modifier = Modifier.testTag("save_urgent_need_button")
            ) {
                Text("Publish Live")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun AddLocalPartnerSheet(
    onDismiss: () -> Unit,
    onSave: (String, String, String, String, String, String, Boolean, Boolean, Boolean, Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var neighborhood by remember { mutableStateOf("Whitefield") }
    var address by remember { mutableStateOf("") }
    var partnerType by remember { mutableStateOf("REUSE_NGO") }
    var statusBadge by remember { mutableStateOf("Accepting clean clothes & dry waste today") }
    var urgentNeed by remember { mutableStateOf("") }
    var acceptsTextiles by remember { mutableStateOf(true) }
    var acceptsPlastics by remember { mutableStateOf(true) }
    var acceptsEwaste by remember { mutableStateOf(false) }
    var acceptsIndustrial by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Add Local Drop-Off Partner", style = MaterialTheme.typography.headlineSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = partnerType == "REUSE_NGO",
                    onClick = { partnerType = "REUSE_NGO" },
                    label = { Text("Reuse NGO / Swap") }
                )
                FilterChip(
                    selected = partnerType == "RECYCLE_DWCC",
                    onClick = { partnerType = "RECYCLE_DWCC" },
                    label = { Text("DWCC / Recycler") }
                )
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Organization / Hub Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = neighborhood,
                onValueChange = { neighborhood = it },
                label = { Text("Neighborhood (e.g. Hoodi, Indiranagar)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("Street Address") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = statusBadge,
                onValueChange = { statusBadge = it },
                label = { Text("Live Status Badge") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = urgentNeed,
                onValueChange = { urgentNeed = it },
                label = { Text("Urgent Need (Optional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(selected = acceptsTextiles, onClick = { acceptsTextiles = !acceptsTextiles }, label = { Text("Textiles") })
                FilterChip(selected = acceptsPlastics, onClick = { acceptsPlastics = !acceptsPlastics }, label = { Text("Plastics/Glass") })
                FilterChip(selected = acceptsEwaste, onClick = { acceptsEwaste = !acceptsEwaste }, label = { Text("E-Waste") })
                FilterChip(selected = acceptsIndustrial, onClick = { acceptsIndustrial = !acceptsIndustrial }, label = { Text("Workshop Scrap") })
            }
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            name.trim(),
                            neighborhood.trim(),
                            address.trim(),
                            partnerType,
                            statusBadge.trim(),
                            urgentNeed.trim(),
                            acceptsTextiles,
                            acceptsPlastics,
                            acceptsEwaste,
                            acceptsIndustrial
                        )
                    }
                },
                enabled = name.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("save_new_partner_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Save Local Partner", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
