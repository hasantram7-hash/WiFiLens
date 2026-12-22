package com.wifilens.app.di

import android.content.Context
import com.wifilens.app.ads.ConsentAndAdsManager
import com.wifilens.app.data.local.AppDatabase
import com.wifilens.app.data.local.PreferencesManager
import com.wifilens.app.data.repository.DiagnosticsRepository
import com.wifilens.app.data.repository.GamingToolkitRepository
import com.wifilens.app.data.repository.HistoryRepository
import com.wifilens.app.data.repository.WifiRepository
import com.wifilens.app.data.wifi.WifiScannerDataSource

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: AppDatabase = AppDatabase.getInstance(appContext)
    val preferencesManager: PreferencesManager = PreferencesManager(appContext)
    val wifiScannerDataSource: WifiScannerDataSource = WifiScannerDataSource(appContext)

    val wifiRepository: WifiRepository = WifiRepository(
        context = appContext,
        dataSource = wifiScannerDataSource,
        scanDao = database.scanDao(),
        preferencesManager = preferencesManager
    )

    val diagnosticsRepository: DiagnosticsRepository = DiagnosticsRepository(appContext)
    val gamingToolkitRepository: GamingToolkitRepository = GamingToolkitRepository()
    val historyRepository: HistoryRepository = HistoryRepository(database.scanDao())
    val consentAndAdsManager: ConsentAndAdsManager = ConsentAndAdsManager(appContext)
}
