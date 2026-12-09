package com.example.ui.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.ai.GeminiVisionAnalyzer
import com.example.data.local.PartnerEntity
import com.example.data.local.PickupBookingEntity
import com.example.data.local.ScanRecordEntity
import com.example.data.local.ScrapListingEntity
import com.example.data.local.ThemePreferences
import com.example.data.local.UpcycleDatabase
import com.example.data.model.ActionWorkflow
import com.example.data.model.AiAnalysisResult
import com.example.data.model.CategoryHint
import com.example.data.model.ImpactSummary
import com.example.data.model.MainTab
import com.example.data.model.SampleScanItem
import com.example.data.model.ScanMode
import com.example.data.model.UpcycleProject
import com.example.data.repository.UpcycleRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val TAG = "UpcycleViewModel"

sealed interface AnalysisUiState {
    data object Idle : AnalysisUiState
    data class Analyzing(val previewBitmap: Bitmap?) : AnalysisUiState
    data class Success(val result: AiAnalysisResult, val previewBitmap: Bitmap?) : AnalysisUiState
    data class Error(val message: String, val previewBitmap: Bitmap?) : AnalysisUiState
}

sealed interface ActiveSubScreen {
    data object None : ActiveSubScreen
    data class Reuse(val analysis: AiAnalysisResult?) : ActiveSubScreen
    data class Recycle(val analysis: AiAnalysisResult?) : ActiveSubScreen
    data class Upcycle(val analysis: AiAnalysisResult) : ActiveSubScreen
    data class Tutorial(val analysis: AiAnalysisResult, val project: UpcycleProject) : ActiveSubScreen
}

class UpcycleViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = UpcycleRepository(
        database = UpcycleDatabase.getInstance(application),
        visionAnalyzer = GeminiVisionAnalyzer(),
        themePreferences = ThemePreferences(application)
    )

    val sampleScanItems: List<SampleScanItem> = listOf(
        SampleScanItem(
            id = "sample_denim",
            title = "Denim Jeans",
            subtitle = "Textiles • Torn knee",
            hint = CategoryHint.TEXTILES,
            recommendedMode = ScanMode.CONSUMER,
            defaultBulkKg = 0.7,
            defaultBulkQty = "1 pair",
            drawableRes = R.drawable.img_sample_denim_1796806228994
        ),
        SampleScanItem(
            id = "sample_ewaste",
            title = "Broken PCB + Cell",
            subtitle = "E-Waste • Hazard test",
            hint = CategoryHint.EWASTE,
            recommendedMode = ScanMode.CONSUMER,
            defaultBulkKg = 0.4,
            defaultBulkQty = "1 module",
            drawableRes = R.drawable.img_sample_ewaste_1796806228275
        ),
        SampleScanItem(
            id = "sample_acrylic",
            title = "Acrylic Offcuts",
            subtitle = "B2B Bulk • 10 sheets",
            hint = CategoryHint.INDUSTRIAL_SCRAP,
            recommendedMode = ScanMode.B2B_BULK,
            defaultBulkKg = 8.5,
            defaultBulkQty = "10 acrylic sheets",
            drawableRes = R.drawable.img_sample_acrylic_1796806229014
        )
    )

    val isDarkMode: StateFlow<Boolean> = repository.isDarkMode.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = true
    )

    val partners: StateFlow<List<PartnerEntity>> = repository.partners.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val scanRecords: StateFlow<List<ScanRecordEntity>> = repository.scanRecords.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val bookings: StateFlow<List<PickupBookingEntity>> = repository.bookings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val scrapListings: StateFlow<List<ScrapListingEntity>> = repository.scrapListings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val impactSummary: StateFlow<ImpactSummary> = scanRecords.map { records ->
        val reuseKg = records.filter { it.workflow == ActionWorkflow.REUSE.name }.sumOf { it.weightKg }
        val recycleKg = records.filter { it.workflow == ActionWorkflow.RECYCLE.name }.sumOf { it.weightKg }
        val upcycleKg = records.filter { it.workflow == ActionWorkflow.UPCYCLE.name }.sumOf { it.weightKg }
        val exchangeKg = records.filter { it.workflow == ActionWorkflow.EXCHANGE.name }.sumOf { it.weightKg }
        val totalKg = reuseKg + recycleKg + upcycleKg + exchangeKg
        ImpactSummary(
            totalScans = records.size,
            totalKgDiverted = totalKg,
            reuseKg = reuseKg,
            recycleKg = recycleKg,
            upcycleKg = upcycleKg,
            exchangeKg = exchangeKg,
            co2SavedKg = totalKg * 2.4
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ImpactSummary()
    )

    private val _selectedTab = MutableStateFlow(MainTab.SCAN)
    val selectedTab: StateFlow<MainTab> = _selectedTab.asStateFlow()

    private val _scanMode = MutableStateFlow(ScanMode.CONSUMER)
    val scanMode: StateFlow<ScanMode> = _scanMode.asStateFlow()

    private val _categoryHint = MutableStateFlow(CategoryHint.AUTO)
    val categoryHint: StateFlow<CategoryHint> = _categoryHint.asStateFlow()

    private val _bulkWeightKg = MutableStateFlow(12.0)
    val bulkWeightKg: StateFlow<Double> = _bulkWeightKg.asStateFlow()

    private val _bulkQuantityLabel = MutableStateFlow("10 units / sheets")
    val bulkQuantityLabel: StateFlow<String> = _bulkQuantityLabel.asStateFlow()

    private val _analysisState = MutableStateFlow<AnalysisUiState>(AnalysisUiState.Idle)
    val analysisState: StateFlow<AnalysisUiState> = _analysisState.asStateFlow()

    private val _showAnalysisDrawer = MutableStateFlow(false)
    val showAnalysisDrawer: StateFlow<Boolean> = _showAnalysisDrawer.asStateFlow()

    private val _activeSubScreen = MutableStateFlow<ActiveSubScreen>(ActiveSubScreen.None)
    val activeSubScreen: StateFlow<ActiveSubScreen> = _activeSubScreen.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private var lastAnalyzedBitmap: Bitmap? = null

    init {
        viewModelScope.launch(Dispatchers.IO) {
            repository.ensureSeeded()
        }
    }

    fun selectTab(tab: MainTab) {
        _activeSubScreen.value = ActiveSubScreen.None
        _selectedTab.value = tab
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            repository.setDarkMode(!isDarkMode.value)
        }
    }

    fun setScanMode(mode: ScanMode) {
        _scanMode.value = mode
    }

    fun setCategoryHint(hint: CategoryHint) {
        _categoryHint.value = hint
    }

    fun adjustBulkWeight(deltaKg: Double) {
        _bulkWeightKg.value = (_bulkWeightKg.value + deltaKg).coerceIn(1.0, 1000.0)
    }

    fun setBulkWeight(weightKg: Double) {
        _bulkWeightKg.value = weightKg.coerceIn(0.5, 5000.0)
    }

    fun setBulkQuantityLabel(label: String) {
        _bulkQuantityLabel.value = label
    }

    fun dismissAnalysisDrawer() {
        _showAnalysisDrawer.value = false
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    fun postMessage(message: String) {
        _snackbarMessage.value = message
    }

    fun analyzeCapturedBitmap(
        bitmap: Bitmap,
        overrideHint: CategoryHint? = null,
        overrideMode: ScanMode? = null,
        overrideBulkKg: Double? = null,
        overrideBulkQty: String? = null
    ) {
        val hint = overrideHint ?: _categoryHint.value
        val mode = overrideMode ?: _scanMode.value
        if (overrideHint != null) _categoryHint.value = overrideHint
        if (overrideMode != null) _scanMode.value = overrideMode
        if (overrideBulkKg != null && mode == ScanMode.B2B_BULK) _bulkWeightKg.value = overrideBulkKg
        if (overrideBulkQty != null && mode == ScanMode.B2B_BULK) _bulkQuantityLabel.value = overrideBulkQty

        lastAnalyzedBitmap = bitmap
        _showAnalysisDrawer.value = true
        _analysisState.value = AnalysisUiState.Analyzing(bitmap)

        viewModelScope.launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    repository.analyzeBitmap(
                        bitmap = bitmap,
                        categoryHint = hint,
                        scanMode = mode,
                        bulkWeightKg = if (mode == ScanMode.B2B_BULK) _bulkWeightKg.value else null,
                        bulkQuantityLabel = if (mode == ScanMode.B2B_BULK) _bulkQuantityLabel.value else ""
                    )
                }
                _analysisState.value = AnalysisUiState.Success(result, bitmap)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini vision analysis timed out", e)
                _analysisState.value = AnalysisUiState.Error(
                    message = "Vision analysis timed out. Check your connection and tap Retry.",
                    previewBitmap = bitmap
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Gemini vision analysis failed", e)
                _analysisState.value = AnalysisUiState.Error(
                    message = e.localizedMessage ?: "Unable to analyze item image right now.",
                    previewBitmap = bitmap
                )
            }
        }
    }

    fun retryLastAnalysis() {
        val bitmap = lastAnalyzedBitmap ?: return
        analyzeCapturedBitmap(bitmap)
    }

    fun openReuseWorkflow(analysis: AiAnalysisResult?) {
        _showAnalysisDrawer.value = false
        _activeSubScreen.value = ActiveSubScreen.Reuse(analysis)
    }

    fun openRecycleWorkflow(analysis: AiAnalysisResult?) {
        _showAnalysisDrawer.value = false
        _activeSubScreen.value = ActiveSubScreen.Recycle(analysis)
    }

    fun openUpcycleWorkflow(analysis: AiAnalysisResult) {
        _showAnalysisDrawer.value = false
        _activeSubScreen.value = ActiveSubScreen.Upcycle(analysis)
    }

    fun openTutorial(analysis: AiAnalysisResult, project: UpcycleProject) {
        _activeSubScreen.value = ActiveSubScreen.Tutorial(analysis, project)
    }

    fun navigateBackSubScreen() {
        when (val current = _activeSubScreen.value) {
            is ActiveSubScreen.Tutorial -> {
                _activeSubScreen.value = ActiveSubScreen.Upcycle(current.analysis)
            }
            else -> {
                _activeSubScreen.value = ActiveSubScreen.None
            }
        }
    }

    fun confirmPickupBooking(
        partner: PartnerEntity,
        analysis: AiAnalysisResult?,
        workflow: ActionWorkflow,
        dateLabel: String,
        timeSlot: String,
        notes: String
    ) {
        val itemName = analysis?.itemName ?: "Household / Workshop Drop-off"
        val weightKg = analysis?.estimatedWeightKg ?: 1.5
        val materialCategory = analysis?.materialCategory ?: "Sorted Dry Waste"
        val condition = analysis?.condition ?: "Good / Wearable"
        val mode = analysis?.scanMode ?: _scanMode.value
        val hazard = analysis?.hazardWarning ?: false

        viewModelScope.launch(Dispatchers.IO) {
            repository.bookPickup(
                booking = PickupBookingEntity(
                    partnerId = partner.id,
                    partnerName = partner.name,
                    itemName = itemName,
                    weightKg = weightKg,
                    workflow = workflow.name,
                    dateLabel = dateLabel,
                    timeSlot = timeSlot,
                    pickupNotes = notes
                ),
                materialCategory = materialCategory,
                condition = condition,
                scanMode = mode,
                hazardWarning = hazard
            )
            _snackbarMessage.value = "Pickup booked with ${partner.name} ($dateLabel, $timeSlot) • +${"%.1f".format(weightKg)} kg logged"
        }
    }

    fun completeUpcycleProject(analysis: AiAnalysisResult, project: UpcycleProject) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.recordDivertedAction(
                ScanRecordEntity(
                    itemName = analysis.itemName,
                    materialCategory = analysis.materialCategory,
                    condition = analysis.condition,
                    weightKg = analysis.estimatedWeightKg,
                    workflow = ActionWorkflow.UPCYCLE.name,
                    scanMode = analysis.scanMode.name,
                    partnerOrProjectName = project.title,
                    hazardWarning = analysis.hazardWarning
                )
            )
            _activeSubScreen.value = ActiveSubScreen.None
            _selectedTab.value = MainTab.IMPACT
            _snackbarMessage.value = "Upcycle project completed! +${"%.1f".format(analysis.estimatedWeightKg)} kg diverted from landfill."
        }
    }

    fun publishScannedBulkLot(
        analysis: AiAnalysisResult,
        locationArea: String,
        workshopName: String,
        priceNote: String
    ) {
        val qty = analysis.bulkQuantityLabel.ifBlank { "${"%.1f".format(analysis.estimatedWeightKg)} kg lot" }
        viewModelScope.launch(Dispatchers.IO) {
            repository.publishScrapListing(
                ScrapListingEntity(
                    title = "${"%.1f".format(analysis.estimatedWeightKg)} kg ${analysis.itemName}",
                    materialCategory = analysis.materialCategory,
                    weightKg = analysis.estimatedWeightKg,
                    quantityLabel = qty,
                    locationArea = locationArea.ifBlank { "Hoodi / Whitefield, Bengaluru" },
                    sellerWorkshop = workshopName.ifBlank { "Verified Local Workshop" },
                    priceNote = priceNote.ifBlank { "Free for schools & makerspaces" }
                ),
                alsoLogScan = true
            )
            _showAnalysisDrawer.value = false
            _selectedTab.value = MainTab.IMPACT
            _snackbarMessage.value = "Published to Local Scrap Exchange Board!"
        }
    }

    fun publishManualScrapListing(
        title: String,
        materialCategory: String,
        weightKg: Double,
        quantityLabel: String,
        locationArea: String,
        workshopName: String,
        priceNote: String
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.publishScrapListing(
                ScrapListingEntity(
                    title = title,
                    materialCategory = materialCategory,
                    weightKg = weightKg,
                    quantityLabel = quantityLabel,
                    locationArea = locationArea,
                    sellerWorkshop = workshopName,
                    priceNote = priceNote
                ),
                alsoLogScan = true
            )
            _snackbarMessage.value = "Bulk lot posted to Scrap Exchange Board."
        }
    }

    fun claimScrapLot(listing: ScrapListingEntity, claimerName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.claimScrapListing(
                listing = listing,
                claimerName = claimerName.ifBlank { "Bengaluru Makerspace / Buyer" }
            )
            _snackbarMessage.value = "Claimed '${listing.title}' • +${"%.1f".format(listing.weightKg)} kg diverted!"
        }
    }

    fun togglePartnerAccepting(partner: PartnerEntity) {
        val nextAccepting = !partner.isAccepting
        val updatedBadge = if (nextAccepting) {
            partner.statusBadge.replace("Paused — ", "")
        } else {
            if (partner.statusBadge.startsWith("Paused")) partner.statusBadge else "Paused — Capacity full today"
        }
        viewModelScope.launch(Dispatchers.IO) {
            repository.updatePartner(
                partner.copy(
                    isAccepting = nextAccepting,
                    statusBadge = updatedBadge
                )
            )
        }
    }

    fun togglePartnerCategory(partner: PartnerEntity, domainCode: String) {
        val updated = when (domainCode) {
            "TEXTILES" -> partner.copy(acceptingTextiles = !partner.acceptingTextiles)
            "PLASTIC_GLASS" -> partner.copy(acceptingPlastics = !partner.acceptingPlastics)
            "EWASTE" -> partner.copy(acceptingEwaste = !partner.acceptingEwaste)
            "INDUSTRIAL_SCRAP" -> partner.copy(acceptingIndustrial = !partner.acceptingIndustrial)
            else -> partner
        }
        val categories = buildList {
            if (updated.acceptingTextiles) add("TEXTILES")
            if (updated.acceptingPlastics) add("PLASTIC_GLASS")
            if (updated.acceptingEwaste) add("EWASTE")
            if (updated.acceptingIndustrial) add("INDUSTRIAL_SCRAP")
        }.joinToString(",")
        viewModelScope.launch(Dispatchers.IO) {
            repository.updatePartner(updated.copy(acceptedCategoriesCsv = categories))
        }
    }

    fun updatePartnerUrgentNeed(partner: PartnerEntity, newStatusBadge: String, newUrgentNeed: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updatePartner(
                partner.copy(
                    statusBadge = newStatusBadge.ifBlank { partner.statusBadge },
                    urgentNeed = newUrgentNeed.trim()
                )
            )
            _snackbarMessage.value = "Updated live status for ${partner.name}"
        }
    }

    fun addUserPartner(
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
    ) {
        val categories = buildList {
            if (acceptsTextiles) add("TEXTILES")
            if (acceptsPlastics) add("PLASTIC_GLASS")
            if (acceptsEwaste) add("EWASTE")
            if (acceptsIndustrial) add("INDUSTRIAL_SCRAP")
        }.joinToString(",")
        viewModelScope.launch(Dispatchers.IO) {
            repository.addPartner(
                PartnerEntity(
                    name = name,
                    neighborhood = neighborhood,
                    address = address.ifBlank { "$neighborhood, Bengaluru" },
                    partnerType = partnerType,
                    distanceKm = 2.2,
                    latitude = 12.9716,
                    longitude = 77.5946,
                    isAccepting = true,
                    statusBadge = statusBadge.ifBlank { "Accepting drop-offs today" },
                    urgentNeed = urgentNeed,
                    acceptedCategoriesCsv = categories.ifBlank { "TEXTILES,PLASTIC_GLASS" },
                    acceptingTextiles = acceptsTextiles,
                    acceptingPlastics = acceptsPlastics,
                    acceptingEwaste = acceptsEwaste,
                    acceptingIndustrial = acceptsIndustrial,
                    offersPickup = true,
                    scrapRateSummary = if (partnerType == "RECYCLE_DWCC") "₹20–₹50 / kg est." else "Community drop-off",
                    phoneNumber = "+91 80 4000 1234",
                    isUserAdded = true
                )
            )
            _snackbarMessage.value = "Added local partner '$name' to Bengaluru directory!"
        }
    }

    fun filterPartnersForWorkflow(
        allPartners: List<PartnerEntity>,
        partnerType: String,
        domainCode: String?
    ): List<PartnerEntity> {
        val byType = allPartners.filter { it.partnerType == partnerType }
        if (domainCode.isNullOrBlank() || domainCode == "AUTO") {
            return byType.sortedWith(compareByDescending<PartnerEntity> { it.isAccepting }.thenBy { it.distanceKm })
        }
        val matching = byType.filter { partner ->
            when (domainCode) {
                "TEXTILES" -> partner.acceptingTextiles
                "PLASTIC_GLASS" -> partner.acceptingPlastics
                "EWASTE" -> partner.acceptingEwaste
                "INDUSTRIAL_SCRAP" -> partner.acceptingIndustrial
                else -> true
            }
        }
        val rest = byType.filterNot { it in matching }
        return matching.sortedWith(compareByDescending<PartnerEntity> { it.isAccepting }.thenBy { it.distanceKm }) +
            rest.sortedWith(compareByDescending<PartnerEntity> { it.isAccepting }.thenBy { it.distanceKm })
    }
}
