package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        ScanRecordEntity::class,
        PartnerEntity::class,
        PickupBookingEntity::class,
        ScrapListingEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class UpcycleDatabase : RoomDatabase() {
    abstract fun scanRecordDao(): ScanRecordDao
    abstract fun partnerDao(): PartnerDao
    abstract fun pickupBookingDao(): PickupBookingDao
    abstract fun scrapListingDao(): ScrapListingDao

    companion object {
        @Volatile
        private var INSTANCE: UpcycleDatabase? = null

        fun getInstance(context: Context): UpcycleDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    UpcycleDatabase::class.java,
                    "upcycle_local_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}

object BengaluruSeedData {
    fun initialPartners(): List<PartnerEntity> = listOf(
        PartnerEntity(
            name = "Goonj Bengaluru Drop Hub",
            neighborhood = "Hoodi",
            address = "ITPL Main Rd, Near Hoodi Circle, Bengaluru 560048",
            partnerType = "REUSE_NGO",
            distanceKm = 1.4,
            latitude = 12.9916,
            longitude = 77.7163,
            isAccepting = true,
            statusBadge = "Accepting adult clothes & denim today",
            urgentNeed = "Clean heavy cotton denim, school bags & blankets",
            acceptedCategoriesCsv = "TEXTILES,PLASTIC_GLASS",
            acceptingTextiles = true,
            acceptingPlastics = true,
            acceptingEwaste = false,
            acceptingIndustrial = false,
            offersPickup = true,
            scrapRateSummary = "Donation receipt issued",
            phoneNumber = "+91 80 4123 7890"
        ),
        PartnerEntity(
            name = "Whitefield Community Swap Collective",
            neighborhood = "Whitefield",
            address = "ECC Road, Pattandur Agrahara, Whitefield, Bengaluru 560066",
            partnerType = "REUSE_NGO",
            distanceKm = 2.6,
            latitude = 12.9766,
            longitude = 77.7495,
            isAccepting = true,
            statusBadge = "Weekend thrift drive open",
            urgentNeed = "Wearable office wear, kids clothing & clean jars",
            acceptedCategoriesCsv = "TEXTILES,PLASTIC_GLASS,INDUSTRIAL_SCRAP",
            acceptingTextiles = true,
            acceptingPlastics = true,
            acceptingEwaste = false,
            acceptingIndustrial = true,
            offersPickup = true,
            scrapRateSummary = "Community swap credits",
            phoneNumber = "+91 80 4199 2345"
        ),
        PartnerEntity(
            name = "Indiranagar Thrift & Maker Exchange",
            neighborhood = "Indiranagar",
            address = "12th Main Rd, HAL 2nd Stage, Indiranagar, Bengaluru 560038",
            partnerType = "REUSE_NGO",
            distanceKm = 4.9,
            latitude = 12.9718,
            longitude = 77.6412,
            isAccepting = true,
            statusBadge = "Accepting clean craft fabrics & acrylics",
            urgentNeed = "Tailoring offcuts & laser-cut acrylic sheets for students",
            acceptedCategoriesCsv = "TEXTILES,INDUSTRIAL_SCRAP,PLASTIC_GLASS",
            acceptingTextiles = true,
            acceptingPlastics = true,
            acceptingEwaste = false,
            acceptingIndustrial = true,
            offersPickup = true,
            scrapRateSummary = "Direct studio handover",
            phoneNumber = "+91 80 4098 1122"
        ),
        PartnerEntity(
            name = "Hasiru Dala Ward 84 DWCC",
            neighborhood = "Hoodi",
            address = "Mahadevapura Zone DWCC, Hoodi Industrial Area, Bengaluru 560048",
            partnerType = "RECYCLE_DWCC",
            distanceKm = 1.8,
            latitude = 12.9932,
            longitude = 77.7114,
            isAccepting = true,
            statusBadge = "DWCC accepting HDPE, PET & cartons",
            urgentNeed = "Sorted rigid #2 HDPE bottles & clean cardboard bales",
            acceptedCategoriesCsv = "PLASTIC_GLASS,TEXTILES,INDUSTRIAL_SCRAP",
            acceptingTextiles = true,
            acceptingPlastics = true,
            acceptingEwaste = false,
            acceptingIndustrial = true,
            offersPickup = true,
            scrapRateSummary = "₹18–₹34 / kg sorted plastics",
            phoneNumber = "+91 80 4211 6670"
        ),
        PartnerEntity(
            name = "Saahas Zero Waste — Bellandur Hub",
            neighborhood = "Bellandur",
            address = "Outer Ring Road, Green Glen Layout, Bellandur, Bengaluru 560103",
            partnerType = "RECYCLE_DWCC",
            distanceKm = 5.4,
            latitude = 12.9279,
            longitude = 77.6762,
            isAccepting = true,
            statusBadge = "Authorized E-Waste & MLP recovery open",
            urgentNeed = "Circuit boards, cables, adapters & lithium cells",
            acceptedCategoriesCsv = "EWASTE,PLASTIC_GLASS,INDUSTRIAL_SCRAP",
            acceptingTextiles = false,
            acceptingPlastics = true,
            acceptingEwaste = true,
            acceptingIndustrial = true,
            offersPickup = true,
            scrapRateSummary = "₹45–₹160 / kg e-waste & copper",
            phoneNumber = "+91 80 4168 9889"
        ),
        PartnerEntity(
            name = "E-Parisaraa Certified E-Waste Drop",
            neighborhood = "Peenya",
            address = "Peenya Industrial Area Phase 2, Bengaluru 560058",
            partnerType = "RECYCLE_DWCC",
            distanceKm = 9.2,
            latitude = 13.0285,
            longitude = 77.5197,
            isAccepting = true,
            statusBadge = "KSPCB authorized hazardous e-waste unit",
            urgentNeed = "Damaged batteries, PCBs, motors & lab scrap",
            acceptedCategoriesCsv = "EWASTE,INDUSTRIAL_SCRAP",
            acceptingTextiles = false,
            acceptingPlastics = false,
            acceptingEwaste = true,
            acceptingIndustrial = true,
            offersPickup = true,
            scrapRateSummary = "₹60–₹210 / kg PCB & motor scrap",
            phoneNumber = "+91 80 2839 5511"
        ),
        PartnerEntity(
            name = "Koramangala Circular Apparel Bank",
            neighborhood = "Koramangala",
            address = "80 Feet Rd, 4th Block, Koramangala, Bengaluru 560034",
            partnerType = "REUSE_NGO",
            distanceKm = 6.3,
            latitude = 12.9352,
            longitude = 77.6245,
            isAccepting = true,
            statusBadge = "Accepting wearable apparel & linens",
            urgentNeed = "Denim, jackets & cotton bedsheets",
            acceptedCategoriesCsv = "TEXTILES",
            acceptingTextiles = true,
            acceptingPlastics = false,
            acceptingEwaste = false,
            acceptingIndustrial = false,
            offersPickup = true,
            scrapRateSummary = "Verified NGO impact certificate",
            phoneNumber = "+91 80 4145 3399"
        ),
        PartnerEntity(
            name = "HSR Layout Dry-Waste & Polymer Depot",
            neighborhood = "HSR Layout",
            address = "27th Main Rd, Sector 1, HSR Layout, Bengaluru 560102",
            partnerType = "RECYCLE_DWCC",
            distanceKm = 7.1,
            latitude = 12.9121,
            longitude = 77.6446,
            isAccepting = true,
            statusBadge = "Accepting PMMA acrylics & glass bottles",
            urgentNeed = "Clean acrylic offcuts & uncrushed glass containers",
            acceptedCategoriesCsv = "PLASTIC_GLASS,INDUSTRIAL_SCRAP,EWASTE",
            acceptingTextiles = false,
            acceptingPlastics = true,
            acceptingEwaste = true,
            acceptingIndustrial = true,
            offersPickup = true,
            scrapRateSummary = "₹28–₹65 / kg clean PMMA & HDPE",
            phoneNumber = "+91 80 4177 8801"
        )
    )

    fun initialScrapListings(): List<ScrapListingEntity> = listOf(
        ScrapListingEntity(
            title = "15 kg Heavy Cotton & Indigo Denim Offcuts",
            materialCategory = "Heavy Cotton Denim",
            weightKg = 15.0,
            quantityLabel = "3 compressed sacks",
            locationArea = "Hoodi Industrial Area",
            sellerWorkshop = "Kaveri Garment Exports Unit-2",
            priceNote = "Free for schools / NGOs"
        ),
        ScrapListingEntity(
            title = "10 Translucent Laser-Cut PMMA Acrylic Sheets",
            materialCategory = "PMMA Acrylic (3mm–5mm)",
            weightKg = 8.5,
            quantityLabel = "10 assorted offcut sheets",
            locationArea = "Whitefield EPIP Zone",
            sellerWorkshop = "ProtoCraft Fabrication Studio",
            priceNote = "₹35 / kg or Free for makerspaces"
        ),
        ScrapListingEntity(
            title = "24 kg Clean HDPE #2 Industrial Jerrycans",
            materialCategory = "Plastic #2 HDPE",
            weightKg = 24.0,
            quantityLabel = "40 rinsed 5L cans",
            locationArea = "Peenya Stage 2",
            sellerWorkshop = "Deccan Precision Polymers",
            priceNote = "₹26 / kg bulk pickup"
        ),
        ScrapListingEntity(
            title = "12 kg Birch Plywood CNC Router Borders",
            materialCategory = "Engineered Wood Offcuts",
            weightKg = 12.0,
            quantityLabel = "18 clean strips",
            locationArea = "Indiranagar 100ft Rd",
            sellerWorkshop = "Namma Timber & Design Lab",
            priceNote = "Free pickup before Friday"
        )
    )
}
