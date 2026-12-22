package com.wifilens.app.ads

import android.app.Activity
import android.content.Context
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.rewarded.RewardedAd
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.gms.ads.rewardedinterstitial.RewardedInterstitialAdLoadCallback
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import com.wifilens.app.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Coordinates Google UMP consent and AdMob SDK initialization.
 * - MobileAds is initialized ONLY when consentInformation.canRequestAds() is true.
 * - Never blocks app functionality when offline, consent fails, or ads fail to load.
 */
class ConsentAndAdsManager(context: Context) {

    private val appContext = context.applicationContext
    private val consentInformation: ConsentInformation =
        UserMessagingPlatform.getConsentInformation(appContext)
    private val isMobileAdsInitialized = AtomicBoolean(false)

    private val _canRequestAds = MutableStateFlow(false)
    val canRequestAds: StateFlow<Boolean> = _canRequestAds.asStateFlow()

    private val _isPrivacyOptionsRequired = MutableStateFlow(false)
    val isPrivacyOptionsRequired: StateFlow<Boolean> = _isPrivacyOptionsRequired.asStateFlow()

    private var rewardedAd: RewardedAd? = null
    private var rewardedInterstitialAd: RewardedInterstitialAd? = null

    fun gatherConsentAndInitialize(activity: Activity) {
        val params = ConsentRequestParameters.Builder().build()
        consentInformation.requestConsentInfoUpdate(
            activity,
            params,
            {
                UserMessagingPlatform.loadAndShowConsentFormIfRequired(activity) {
                    syncConsentState()
                }
            },
            {
                // Network/offline error: sync current state and never crash the app
                syncConsentState()
            }
        )
        if (consentInformation.canRequestAds()) {
            syncConsentState()
        }
    }

    fun showPrivacyOptionsForm(activity: Activity, onDismissed: () -> Unit = {}) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity) {
            syncConsentState()
            onDismissed()
        }
    }

    private fun syncConsentState() {
        val canRequest = consentInformation.canRequestAds()
        _canRequestAds.value = canRequest
        _isPrivacyOptionsRequired.value =
            consentInformation.privacyOptionsRequirementStatus ==
                ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED

        if (canRequest && isMobileAdsInitialized.compareAndSet(false, true)) {
            try {
                MobileAds.initialize(appContext) {
                    preloadRewardedAd()
                    preloadRewardedInterstitialAd()
                }
            } catch (_: Exception) {
                isMobileAdsInitialized.set(false)
            }
        }
    }

    fun preloadRewardedAd() {
        if (!_canRequestAds.value || rewardedAd != null) return
        val request = AdRequest.Builder().build()
        RewardedAd.load(
            appContext,
            BuildConfig.ADMOB_REWARDED_UNIT_ID,
            request,
            object : RewardedAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedAd) {
                    rewardedAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedAd = null
                }
            }
        )
    }

    fun showRewardedAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit = {}
    ) {
        val ad = rewardedAd
        if (ad == null) {
            preloadRewardedAd()
            onUnavailable()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedAd = null
                preloadRewardedAd()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedAd = null
                preloadRewardedAd()
                onUnavailable()
            }
        }
        ad.show(activity) { onRewardEarned() }
    }

    fun preloadRewardedInterstitialAd() {
        if (!_canRequestAds.value || rewardedInterstitialAd != null) return
        val request = AdRequest.Builder().build()
        RewardedInterstitialAd.load(
            appContext,
            BuildConfig.ADMOB_REWARDED_INTERSTITIAL_UNIT_ID,
            request,
            object : RewardedInterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: RewardedInterstitialAd) {
                    rewardedInterstitialAd = ad
                }

                override fun onAdFailedToLoad(error: LoadAdError) {
                    rewardedInterstitialAd = null
                }
            }
        )
    }

    fun showRewardedInterstitialAd(
        activity: Activity,
        onRewardEarned: () -> Unit,
        onUnavailable: () -> Unit = {}
    ) {
        val ad = rewardedInterstitialAd
        if (ad == null) {
            preloadRewardedInterstitialAd()
            onUnavailable()
            return
        }
        ad.fullScreenContentCallback = object : FullScreenContentCallback() {
            override fun onAdDismissedFullScreenContent() {
                rewardedInterstitialAd = null
                preloadRewardedInterstitialAd()
            }

            override fun onAdFailedToShowFullScreenContent(error: AdError) {
                rewardedInterstitialAd = null
                preloadRewardedInterstitialAd()
                onUnavailable()
            }
        }
        ad.show(activity) { onRewardEarned() }
    }
}
