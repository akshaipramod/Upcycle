package com.example.data.model

import androidx.annotation.DrawableRes

enum class ScanMode(val label: String) {
    CONSUMER("Consumer"),
    B2B_BULK("B2B / Bulk")
}

enum class CategoryHint(val label: String, val domainCode: String) {
    AUTO("Auto Detect", "AUTO"),
    TEXTILES("Textiles", "TEXTILES"),
    PLASTIC_GLASS("Plastics & Glass", "PLASTIC_GLASS"),
    EWASTE("E-Waste", "EWASTE"),
    INDUSTRIAL_SCRAP("Workshop Scrap", "INDUSTRIAL_SCRAP")
}

enum class ActionWorkflow(val label: String) {
    REUSE("Reuse"),
    RECYCLE("Recycle"),
    UPCYCLE("Upcycle"),
    EXCHANGE("B2B Exchange")
}

enum class PartnerType(val label: String) {
    REUSE_NGO("NGO / Swap Hub"),
    RECYCLE_DWCC("DWCC / Recycler")
}

data class UpcycleProject(
    val title: String,
    val difficulty: String,
    val timeMinutes: Int,
    val toolsNeeded: List<String>,
    val steps: List<String>
)

data class AiAnalysisResult(
    val itemName: String,
    val materialCategory: String,
    val primaryDomain: String,
    val condition: String,
    val estimatedWeightKg: Double,
    val estimatedScrapValuePerKgInr: Int,
    val hazardWarning: Boolean,
    val hazardNote: String,
    val upcycleProjects: List<UpcycleProject>,
    val scanMode: ScanMode = ScanMode.CONSUMER,
    val bulkQuantityLabel: String = ""
)

data class SampleScanItem(
    val id: String,
    val title: String,
    val subtitle: String,
    val hint: CategoryHint,
    val recommendedMode: ScanMode,
    val defaultBulkKg: Double,
    val defaultBulkQty: String,
    @DrawableRes val drawableRes: Int
)

data class ImpactSummary(
    val totalScans: Int = 0,
    val totalKgDiverted: Double = 0.0,
    val reuseKg: Double = 0.0,
    val recycleKg: Double = 0.0,
    val upcycleKg: Double = 0.0,
    val exchangeKg: Double = 0.0,
    val co2SavedKg: Double = 0.0
)

enum class MainTab(val label: String) {
    SCAN("Scan"),
    ROUTES("Directory"),
    IMPACT("Impact & B2B"),
    PARTNERS("Partner Portal")
}
