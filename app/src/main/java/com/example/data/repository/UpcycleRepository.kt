package com.example.data.repository

import android.graphics.Bitmap
import com.example.data.ai.GeminiVisionAnalyzer
import com.example.data.local.BengaluruSeedData
import com.example.data.local.PartnerEntity
import com.example.data.local.PickupBookingEntity
import com.example.data.local.ScanRecordEntity
import com.example.data.local.ScrapListingEntity
import com.example.data.local.ThemePreferences
import com.example.data.local.UpcycleDatabase
import com.example.data.model.AiAnalysisResult
import com.example.data.model.CategoryHint
import com.example.data.model.ScanMode
import kotlinx.coroutines.flow.Flow

class UpcycleRepository(
    private val database: UpcycleDatabase,
    private val visionAnalyzer: GeminiVisionAnalyzer,
    private val themePreferences: ThemePreferences
) {
    val scanRecords: Flow<List<ScanRecordEntity>> = database.scanRecordDao().observeAllScans()
    val partners: Flow<List<PartnerEntity>> = database.partnerDao().observeAllPartners()
    val bookings: Flow<List<PickupBookingEntity>> = database.pickupBookingDao().observeAllBookings()
    val scrapListings: Flow<List<ScrapListingEntity>> = database.scrapListingDao().observeAllListings()
    val isDarkMode: Flow<Boolean> = themePreferences.isDarkMode

    suspend fun ensureSeeded() {
        if (database.partnerDao().countPartners() == 0) {
            database.partnerDao().insertAll(BengaluruSeedData.initialPartners())
        }
        if (database.scrapListingDao().countListings() == 0) {
            database.scrapListingDao().insertAll(BengaluruSeedData.initialScrapListings())
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        themePreferences.setDarkMode(enabled)
    }

    suspend fun analyzeBitmap(
        bitmap: Bitmap,
        categoryHint: CategoryHint,
        scanMode: ScanMode,
        bulkWeightKg: Double?,
        bulkQuantityLabel: String
    ): AiAnalysisResult {
        return visionAnalyzer.analyzeItem(
            bitmap = bitmap,
            categoryHint = categoryHint,
            scanMode = scanMode,
            bulkWeightKg = bulkWeightKg,
            bulkQuantityLabel = bulkQuantityLabel
        )
    }

    suspend fun recordDivertedAction(record: ScanRecordEntity) {
        database.scanRecordDao().insertScan(record)
    }

    suspend fun bookPickup(
        booking: PickupBookingEntity,
        materialCategory: String,
        condition: String,
        scanMode: ScanMode,
        hazardWarning: Boolean
    ) {
        database.pickupBookingDao().insertBooking(booking)
        database.scanRecordDao().insertScan(
            ScanRecordEntity(
                itemName = booking.itemName,
                materialCategory = materialCategory,
                condition = condition,
                weightKg = booking.weightKg,
                workflow = booking.workflow,
                scanMode = scanMode.name,
                partnerOrProjectName = booking.partnerName,
                hazardWarning = hazardWarning
            )
        )
    }

    suspend fun updatePartner(partner: PartnerEntity) {
        database.partnerDao().updatePartner(partner)
    }

    suspend fun addPartner(partner: PartnerEntity) {
        database.partnerDao().insertPartner(partner)
    }

    suspend fun publishScrapListing(
        listing: ScrapListingEntity,
        alsoLogScan: Boolean = true
    ) {
        database.scrapListingDao().insertListing(listing)
        if (alsoLogScan) {
            database.scanRecordDao().insertScan(
                ScanRecordEntity(
                    itemName = listing.title,
                    materialCategory = listing.materialCategory,
                    condition = "Workshop Bulk Offcut",
                    weightKg = listing.weightKg,
                    workflow = "EXCHANGE",
                    scanMode = ScanMode.B2B_BULK.name,
                    partnerOrProjectName = listing.locationArea,
                    hazardWarning = false
                )
            )
        }
    }

    suspend fun claimScrapListing(listing: ScrapListingEntity, claimerName: String) {
        database.scrapListingDao().claimListing(listing.id, claimerName)
        database.scanRecordDao().insertScan(
            ScanRecordEntity(
                itemName = listing.title,
                materialCategory = listing.materialCategory,
                condition = "B2B Claimed Lot",
                weightKg = listing.weightKg,
                workflow = "EXCHANGE",
                scanMode = ScanMode.B2B_BULK.name,
                partnerOrProjectName = claimerName,
                hazardWarning = false
            )
        )
    }
}
