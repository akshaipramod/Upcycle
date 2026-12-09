package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_records")
data class ScanRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemName: String,
    val materialCategory: String,
    val condition: String,
    val weightKg: Double,
    val workflow: String, // REUSE, RECYCLE, UPCYCLE, EXCHANGE
    val scanMode: String, // CONSUMER, B2B_BULK
    val partnerOrProjectName: String,
    val hazardWarning: Boolean,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "partners")
data class PartnerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val neighborhood: String,
    val address: String,
    val partnerType: String, // REUSE_NGO or RECYCLE_DWCC
    val distanceKm: Double,
    val latitude: Double,
    val longitude: Double,
    val isAccepting: Boolean,
    val statusBadge: String,
    val urgentNeed: String,
    val acceptedCategoriesCsv: String, // e.g., "TEXTILES,PLASTIC_GLASS,EWASTE,INDUSTRIAL_SCRAP"
    val acceptingTextiles: Boolean,
    val acceptingPlastics: Boolean,
    val acceptingEwaste: Boolean,
    val acceptingIndustrial: Boolean,
    val offersPickup: Boolean,
    val scrapRateSummary: String,
    val phoneNumber: String,
    val isUserAdded: Boolean = false
)

@Entity(tableName = "pickup_bookings")
data class PickupBookingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val partnerId: Long,
    val partnerName: String,
    val itemName: String,
    val weightKg: Double,
    val workflow: String,
    val dateLabel: String,
    val timeSlot: String,
    val pickupNotes: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "scrap_listings")
data class ScrapListingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val materialCategory: String,
    val weightKg: Double,
    val quantityLabel: String,
    val locationArea: String,
    val sellerWorkshop: String,
    val priceNote: String,
    val isClaimed: Boolean = false,
    val claimedBy: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
