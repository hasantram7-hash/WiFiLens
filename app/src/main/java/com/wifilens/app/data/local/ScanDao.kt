package com.wifilens.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ScanDao {

    @Insert
    suspend fun insertSession(session: ScanSessionEntity): Long

    @Insert
    suspend fun insertNetworks(networks: List<ScannedNetworkEntity>)

    @Transaction
    suspend fun insertFullScan(
        session: ScanSessionEntity,
        networks: List<ScannedNetworkEntity>
    ): Long {
        val sessionId = insertSession(session)
        if (networks.isNotEmpty()) {
            insertNetworks(networks.map { it.copy(sessionId = sessionId) })
        }
        return sessionId
    }

    @Query("SELECT * FROM scan_sessions ORDER BY timestampMillis DESC")
    fun observeSessions(): Flow<List<ScanSessionEntity>>

    @Query("SELECT * FROM scanned_networks WHERE sessionId = :sessionId ORDER BY rssiDbm DESC")
    suspend fun getNetworksForSession(sessionId: Long): List<ScannedNetworkEntity>

    @Query("SELECT * FROM scanned_networks ORDER BY timestampMillis DESC LIMIT 500")
    suspend fun getRecentNetworks(): List<ScannedNetworkEntity>

    @Query("SELECT * FROM scanned_networks ORDER BY timestampMillis DESC LIMIT 500")
    fun observeRecentNetworks(): Flow<List<ScannedNetworkEntity>>

    @Query("DELETE FROM scan_sessions WHERE id = :sessionId")
    suspend fun deleteSession(sessionId: Long)

    @Query("DELETE FROM scan_sessions")
    suspend fun clearAllSessions()

    @Query("SELECT * FROM favorite_networks ORDER BY addedAtMillis DESC")
    fun observeFavorites(): Flow<List<FavoriteNetworkEntity>>

    @Query("SELECT bssid FROM favorite_networks")
    fun observeFavoriteBssids(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addFavorite(favorite: FavoriteNetworkEntity)

    @Query("DELETE FROM favorite_networks WHERE bssid = :bssid")
    suspend fun removeFavorite(bssid: String)
}
