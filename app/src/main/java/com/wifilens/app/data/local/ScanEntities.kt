package com.wifilens.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "scan_sessions")
data class ScanSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestampMillis: Long,
    val networkCount: Int,
    val strongestRssiDbm: Int?,
    val connectedSsid: String?
)

@Entity(
    tableName = "scanned_networks",
    foreignKeys = [
        ForeignKey(
            entity = ScanSessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("sessionId"), Index("bssid")]
)
data class ScannedNetworkEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val sessionId: Long,
    val ssid: String,
    val isHidden: Boolean,
    val bssid: String,
    val rssiDbm: Int,
    val frequencyMhz: Int,
    val band: String,
    val channel: Int?,
    val channelWidthMhz: Int?,
    val security: String,
    val capabilities: String,
    val timestampMillis: Long
)

@Entity(tableName = "favorite_networks")
data class FavoriteNetworkEntity(
    @PrimaryKey
    val bssid: String,
    val ssid: String,
    val addedAtMillis: Long
)
