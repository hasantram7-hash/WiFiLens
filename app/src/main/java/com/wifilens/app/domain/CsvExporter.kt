package com.wifilens.app.domain

import com.wifilens.app.data.local.ScannedNetworkEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object CsvExporter {

    private const val HEADER =
        "Timestamp (ISO-8601),SSID,Hidden,BSSID,RSSI (dBm),Frequency (MHz),Band,Channel,Channel Width (MHz),Security"

    fun export(networks: List<ScannedNetworkEntity>): String {
        val formatter = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val sb = StringBuilder()
        sb.appendLine(HEADER)
        for (item in networks) {
            val ts = formatter.format(Date(item.timestampMillis))
            val row = listOf(
                escapeCsv(ts),
                escapeCsv(item.ssid),
                item.isHidden.toString(),
                escapeCsv(item.bssid),
                item.rssiDbm.toString(),
                item.frequencyMhz.toString(),
                escapeCsv(item.band),
                item.channel?.toString().orEmpty(),
                item.channelWidthMhz?.toString().orEmpty(),
                escapeCsv(item.security)
            ).joinToString(",")
            sb.appendLine(row)
        }
        return sb.toString()
    }

    internal fun escapeCsv(value: String): String {
        val needsQuotes = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        return if (needsQuotes) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }
}
