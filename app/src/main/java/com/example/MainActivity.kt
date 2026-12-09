package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ActionWorkflow
import com.example.data.model.MainTab
import com.example.ui.screens.DirectoryScreen
import com.example.ui.screens.ImpactExchangeScreen
import com.example.ui.screens.PartnerPortalScreen
import com.example.ui.screens.PartnerRoutingScreen
import com.example.ui.screens.ScannerScreen
import com.example.ui.screens.UpcycleProjectsScreen
import com.example.ui.screens.UpcycleTutorialScreen
import com.example.ui.theme.UpcycleTheme
import com.example.ui.viewmodel.ActiveSubScreen
import com.example.ui.viewmodel.UpcycleViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent BEFORE UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val viewModel: UpcycleViewModel = viewModel()
            val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()

            UpcycleTheme(darkTheme = isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    UpcycleAppShell(viewModel = viewModel)
                }
            }
        }
    }
}

private data class NavDestination(
    val tab: MainTab,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val NAV_DESTINATIONS = listOf(
    NavDestination(MainTab.SCAN, Icons.Filled.CameraAlt, Icons.Outlined.CameraAlt),
    NavDestination(MainTab.ROUTES, Icons.Filled.Storefront, Icons.Outlined.Storefront),
    NavDestination(MainTab.IMPACT, Icons.Filled.BarChart, Icons.Outlined.BarChart),
    NavDestination(MainTab.PARTNERS, Icons.Filled.Tune, Icons.Outlined.Tune)
)

@Composable
private fun UpcycleAppShell(viewModel: UpcycleViewModel) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val activeSubScreen by viewModel.activeSubScreen.collectAsStateWithLifecycle()
    val isDarkMode by viewModel.isDarkMode.collectAsStateWithLifecycle()
    val scanMode by viewModel.scanMode.collectAsStateWithLifecycle()
    val categoryHint by viewModel.categoryHint.collectAsStateWithLifecycle()
    val bulkWeightKg by viewModel.bulkWeightKg.collectAsStateWithLifecycle()
    val bulkQuantityLabel by viewModel.bulkQuantityLabel.collectAsStateWithLifecycle()
    val analysisState by viewModel.analysisState.collectAsStateWithLifecycle()
    val showAnalysisDrawer by viewModel.showAnalysisDrawer.collectAsStateWithLifecycle()
    val partners by viewModel.partners.collectAsStateWithLifecycle()
    val scanRecords by viewModel.scanRecords.collectAsStateWithLifecycle()
    val bookings by viewModel.bookings.collectAsStateWithLifecycle()
    val scrapListings by viewModel.scrapListings.collectAsStateWithLifecycle()
    val impactSummary by viewModel.impactSummary.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearSnackbar()
        }
    }

    val isSubScreenOpen = activeSubScreen !is ActiveSubScreen.None

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp

        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!useNavRail && !isSubScreenOpen) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NAV_DESTINATIONS.forEach { dest ->
                            val isSelected = selectedTab == dest.tab
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.tab.label
                                    )
                                },
                                label = { Text(dest.tab.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("nav_tab_${dest.tab.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (useNavRail && !isSubScreenOpen) {
                    NavigationRail(
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        NAV_DESTINATIONS.forEach { dest ->
                            val isSelected = selectedTab == dest.tab
                            NavigationRailItem(
                                selected = isSelected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = dest.tab.label
                                    )
                                },
                                label = { Text(dest.tab.label, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.testTag("rail_tab_${dest.tab.name.lowercase()}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    when (val sub = activeSubScreen) {
                        is ActiveSubScreen.Reuse -> {
                            val filtered = viewModel.filterPartnersForWorkflow(
                                allPartners = partners,
                                partnerType = "REUSE_NGO",
                                domainCode = sub.analysis?.primaryDomain
                            )
                            PartnerRoutingScreen(
                                workflow = ActionWorkflow.REUSE,
                                analysis = sub.analysis,
                                partners = filtered,
                                onBack = { viewModel.navigateBackSubScreen() },
                                onConfirmBooking = { partner, date, slot, notes ->
                                    viewModel.confirmPickupBooking(
                                        partner = partner,
                                        analysis = sub.analysis,
                                        workflow = ActionWorkflow.REUSE,
                                        dateLabel = date,
                                        timeSlot = slot,
                                        notes = notes
                                    )
                                }
                            )
                        }

                        is ActiveSubScreen.Recycle -> {
                            val filtered = viewModel.filterPartnersForWorkflow(
                                allPartners = partners,
                                partnerType = "RECYCLE_DWCC",
                                domainCode = sub.analysis?.primaryDomain
                            )
                            PartnerRoutingScreen(
                                workflow = ActionWorkflow.RECYCLE,
                                analysis = sub.analysis,
                                partners = filtered,
                                onBack = { viewModel.navigateBackSubScreen() },
                                onConfirmBooking = { partner, date, slot, notes ->
                                    viewModel.confirmPickupBooking(
                                        partner = partner,
                                        analysis = sub.analysis,
                                        workflow = ActionWorkflow.RECYCLE,
                                        dateLabel = date,
                                        timeSlot = slot,
                                        notes = notes
                                    )
                                }
                            )
                        }

                        is ActiveSubScreen.Upcycle -> {
                            UpcycleProjectsScreen(
                                analysis = sub.analysis,
                                onBack = { viewModel.navigateBackSubScreen() },
                                onSelectProject = { project ->
                                    viewModel.openTutorial(sub.analysis, project)
                                }
                            )
                        }

                        is ActiveSubScreen.Tutorial -> {
                            UpcycleTutorialScreen(
                                analysis = sub.analysis,
                                project = sub.project,
                                onBack = { viewModel.navigateBackSubScreen() },
                                onMarkComplete = {
                                    viewModel.completeUpcycleProject(sub.analysis, sub.project)
                                }
                            )
                        }

                        ActiveSubScreen.None -> {
                            when (selectedTab) {
                                MainTab.SCAN -> {
                                    ScannerScreen(
                                        scanMode = scanMode,
                                        categoryHint = categoryHint,
                                        bulkWeightKg = bulkWeightKg,
                                        bulkQuantityLabel = bulkQuantityLabel,
                                        isDarkMode = isDarkMode,
                                        sampleItems = viewModel.sampleScanItems,
                                        analysisState = analysisState,
                                        showAnalysisDrawer = showAnalysisDrawer,
                                        onToggleDarkMode = viewModel::toggleDarkMode,
                                        onSelectMode = viewModel::setScanMode,
                                        onSelectHint = viewModel::setCategoryHint,
                                        onAdjustBulkWeight = viewModel::adjustBulkWeight,
                                        onSelectBulkQuantity = viewModel::setBulkQuantityLabel,
                                        onBitmapCaptured = { bmp -> viewModel.analyzeCapturedBitmap(bmp) },
                                        onSampleClicked = { sample, bmp ->
                                            viewModel.analyzeCapturedBitmap(
                                                bitmap = bmp,
                                                overrideHint = sample.hint,
                                                overrideMode = sample.recommendedMode,
                                                overrideBulkKg = sample.defaultBulkKg,
                                                overrideBulkQty = sample.defaultBulkQty
                                            )
                                        },
                                        onDismissDrawer = viewModel::dismissAnalysisDrawer,
                                        onRetryAnalysis = viewModel::retryLastAnalysis,
                                        onRouteReuse = { result -> viewModel.openReuseWorkflow(result) },
                                        onRouteRecycle = { result -> viewModel.openRecycleWorkflow(result) },
                                        onRouteUpcycle = { result -> viewModel.openUpcycleWorkflow(result) },
                                        onPublishBulkLot = viewModel::publishScannedBulkLot,
                                        onOpenDirectory = { viewModel.selectTab(MainTab.ROUTES) },
                                        onMessage = viewModel::postMessage
                                    )
                                }

                                MainTab.ROUTES -> {
                                    DirectoryScreen(
                                        partners = partners,
                                        isDarkMode = isDarkMode,
                                        onToggleDarkMode = viewModel::toggleDarkMode,
                                        onConfirmBooking = { partner, workflow, date, slot, notes ->
                                            viewModel.confirmPickupBooking(
                                                partner = partner,
                                                analysis = null,
                                                workflow = workflow,
                                                dateLabel = date,
                                                timeSlot = slot,
                                                notes = notes
                                            )
                                        }
                                    )
                                }

                                MainTab.IMPACT -> {
                                    ImpactExchangeScreen(
                                        impactSummary = impactSummary,
                                        scanRecords = scanRecords,
                                        bookings = bookings,
                                        scrapListings = scrapListings,
                                        isDarkMode = isDarkMode,
                                        onToggleDarkMode = viewModel::toggleDarkMode,
                                        onJumpToScanner = { viewModel.selectTab(MainTab.SCAN) },
                                        onPublishManualListing = viewModel::publishManualScrapListing,
                                        onClaimListing = viewModel::claimScrapLot
                                    )
                                }

                                MainTab.PARTNERS -> {
                                    PartnerPortalScreen(
                                        partners = partners,
                                        onToggleAccepting = viewModel::togglePartnerAccepting,
                                        onToggleCategory = viewModel::togglePartnerCategory,
                                        onUpdateUrgentNeed = viewModel::updatePartnerUrgentNeed,
                                        onAddPartner = viewModel::addUserPartner
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
