package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanRecordDao {
    @Query("SELECT * FROM scan_records ORDER BY timestamp DESC")
    fun observeAllScans(): Flow<List<ScanRecordEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScan(record: ScanRecordEntity): Long
}

@Dao
interface PartnerDao {
    @Query("SELECT * FROM partners ORDER BY isAccepting DESC, distanceKm ASC")
    fun observeAllPartners(): Flow<List<PartnerEntity>>

    @Query("SELECT COUNT(*) FROM partners")
    suspend fun countPartners(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(partners: List<PartnerEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPartner(partner: PartnerEntity): Long

    @Update
    suspend fun updatePartner(partner: PartnerEntity)
}

@Dao
interface PickupBookingDao {
    @Query("SELECT * FROM pickup_bookings ORDER BY createdAt DESC")
    fun observeAllBookings(): Flow<List<PickupBookingEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooking(booking: PickupBookingEntity): Long
}

@Dao
interface ScrapListingDao {
    @Query("SELECT * FROM scrap_listings ORDER BY isClaimed ASC, createdAt DESC")
    fun observeAllListings(): Flow<List<ScrapListingEntity>>

    @Query("SELECT COUNT(*) FROM scrap_listings")
    suspend fun countListings(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(listings: List<ScrapListingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertListing(listing: ScrapListingEntity): Long

    @Query("UPDATE scrap_listings SET isClaimed = 1, claimedBy = :claimer WHERE id = :id")
    suspend fun claimListing(id: Long, claimer: String)
}
