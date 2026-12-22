package com.wifilens.app.ui.navigation

import android.net.Uri

sealed class NavRoute(val route: String) {
    data object Home : NavRoute("home")
    data object Scanner : NavRoute("scanner")
    data object Channels : NavRoute("channels")
    data object Monitor : NavRoute("monitor")
    data object Settings : NavRoute("settings")
    data object Diagnostics : NavRoute("diagnostics")
    data object Compare : NavRoute("compare")
    data object History : NavRoute("history")
    data object About : NavRoute("about")
    data object DnsBenchmark : NavRoute("dns_benchmark")
    data object GamingTester : NavRoute("gaming_tester")
    data object DeviceDiscovery : NavRoute("device_discovery")
    data object Assistant : NavRoute("assistant")
    data object PrivacyPolicy : NavRoute("privacy_policy")
    data object TermsOfUse : NavRoute("terms_of_use")
    data object OpenSourceLicenses : NavRoute("open_source_licenses")
    data object NetworkDetail : NavRoute("detail/{bssid}") {
        fun createRoute(bssid: String): String = "detail/${Uri.encode(bssid)}"
    }
}
