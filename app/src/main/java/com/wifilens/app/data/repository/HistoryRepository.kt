package com.wifilens.app.data.repository

import com.wifilens.app.data.local.FavoriteNetworkEntity
import com.wifilens.app.data.local.ScanDao
import com.wifilens.app.data.local.ScanSessionEntity
import com.wifilens.app.data.local.ScannedNetworkEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class HistoryRepository(private val scanDao: ScanDao) {

    val sessions: Flow<List<ScanSessionEntity>> = scanDao.observeSessions()
    val favorites: Flow<List<FavoriteNetworkEntity>> = scanDao.observeFavorites()
    val favoriteBssids: Flow<List<String>> = scanDao.observeFavoriteBssids()
    val recentNetworks: Flow<List<ScannedNetworkEntity>> = scanDao.observeRecentNetworks()

    suspend fun getNetworksForSession(sessionId: Long): List<ScannedNetworkEntity> =
        withContext(Dispatchers.IO) { scanDao.getNetworksForSession(sessionId) }

    suspend fun getRecentNetworks(): List<ScannedNetworkEntity> =
        withContext(Dispatchers.IO) { scanDao.getRecentNetworks() }

    suspend fun deleteSession(sessionId: Long) =
        withContext(Dispatchers.IO) { scanDao.deleteSession(sessionId) }

    suspend fun clearAllSessions() =
        withContext(Dispatchers.IO) { scanDao.clearAllSessions() }

    suspend fun removeFavorite(bssid: String) =
        withContext(Dispatchers.IO) { scanDao.removeFavorite(bssid) }
}
