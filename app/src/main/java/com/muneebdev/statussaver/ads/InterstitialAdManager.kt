package com.muneebdev.statussaver.ads

import android.app.Activity
import android.content.Context
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.muneebdev.statussaver.billing.PremiumStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class InterstitialAdManager @Inject constructor(
    @ApplicationContext
    private val context: Context,
    private val premiumStore:
    PremiumStore,
    private val adMobManager:
    AdMobManager,
    private val consentManager:
    ConsentManager
) {

    private val mainHandler =
        Handler(
            Looper.getMainLooper()
        )

    private var interstitialAd:
            InterstitialAd? =
        null

    private var isLoading =
        false

    private var loadedAtElapsed =
        0L

    private var qualifyingActionCount =
        0

    private var lastShownAtElapsed =
        0L

    private val _isShowing =
        MutableStateFlow(
            false
        )

    val isShowing =
        _isShowing.asStateFlow()

    /*
     * ConsentManager/AdsViewModel calls this
     * whenever UMP eligibility changes.
     */
    fun onConsentEligibilityChanged(
        canRequestAds: Boolean
    ) {

        runOnMain {

            if (
                !canRequestAds
            ) {

                interstitialAd =
                    null

                loadedAtElapsed =
                    0L

                qualifyingActionCount =
                    0

                return@runOnMain
            }

            preload()
        }
    }

    fun preload() {

        runOnMain {

            /*
             * HARD GATE:
             *
             * No interstitial request is made
             * until UMP says ads may be requested.
             */
            if (
                !consentManager
                    .canRequestAdsNow()
            ) {

                interstitialAd =
                    null

                loadedAtElapsed =
                    0L

                return@runOnMain
            }

            if (
                premiumStore
                    .isPremium
                    .value
            ) {

                interstitialAd =
                    null

                loadedAtElapsed =
                    0L

                return@runOnMain
            }

            if (
                interstitialAd !=
                null &&
                isLoadedAdFresh()
            ) {

                return@runOnMain
            }

            if (
                interstitialAd !=
                null &&
                !isLoadedAdFresh()
            ) {

                interstitialAd =
                    null

                loadedAtElapsed =
                    0L
            }

            if (
                isLoading
            ) {

                return@runOnMain
            }

            adMobManager
                .initialize()

            isLoading =
                true

            val request =
                AdRequest
                    .Builder()
                    .build()

            InterstitialAd
                .load(
                    context,
                    AdMobManager
                        .TEST_INTERSTITIAL_AD_UNIT_ID,
                    request,
                    object :
                        InterstitialAdLoadCallback() {

                        override fun onAdLoaded(
                            ad: InterstitialAd
                        ) {

                            isLoading =
                                false

                            /*
                             * Consent or Premium state
                             * might have changed while
                             * the network request was
                             * in progress.
                             */
                            if (
                                !consentManager
                                    .canRequestAdsNow() ||
                                premiumStore
                                    .isPremium
                                    .value
                            ) {

                                interstitialAd =
                                    null

                                loadedAtElapsed =
                                    0L

                                return
                            }

                            interstitialAd =
                                ad

                            loadedAtElapsed =
                                SystemClock
                                    .elapsedRealtime()
                        }

                        override fun onAdFailedToLoad(
                            loadAdError:
                            LoadAdError
                        ) {

                            isLoading =
                                false

                            interstitialAd =
                                null

                            loadedAtElapsed =
                                0L
                        }
                    }
                )
        }
    }

    fun showBeforeMainNavigation(
        activity: Activity,
        onComplete: () -> Unit
    ) {

        runOnMain {

            var completed =
                false

            fun completeOnce() {

                if (
                    completed
                ) {

                    return
                }

                completed =
                    true

                onComplete()
            }

            /*
             * UMP bypass:
             * navigation continues normally.
             */
            if (
                !consentManager
                    .canRequestAdsNow()
            ) {

                completeOnce()

                return@runOnMain
            }

            /*
             * Premium bypass.
             */
            if (
                premiumStore
                    .isPremium
                    .value
            ) {

                interstitialAd =
                    null

                loadedAtElapsed =
                    0L

                completeOnce()

                return@runOnMain
            }

            qualifyingActionCount +=
                1

            val now =
                SystemClock
                    .elapsedRealtime()

            val enoughActions =
                qualifyingActionCount >=
                        ACTIONS_REQUIRED

            val enoughTime =
                lastShownAtElapsed ==
                        0L ||
                        now -
                        lastShownAtElapsed >=
                        MIN_INTERVAL_MS

            if (
                !enoughActions ||
                !enoughTime
            ) {

                preload()

                completeOnce()

                return@runOnMain
            }

            if (
                !isLoadedAdFresh()
            ) {

                interstitialAd =
                    null

                loadedAtElapsed =
                    0L
            }

            val ad =
                interstitialAd

            /*
             * Never hold navigation while
             * waiting for an ad to load.
             */
            if (
                ad ==
                null
            ) {

                preload()

                completeOnce()

                return@runOnMain
            }

            interstitialAd =
                null

            loadedAtElapsed =
                0L

            ad.fullScreenContentCallback =
                object :
                    FullScreenContentCallback() {

                    override fun onAdShowedFullScreenContent() {

                        _isShowing.value =
                            true

                        qualifyingActionCount =
                            0

                        lastShownAtElapsed =
                            SystemClock
                                .elapsedRealtime()
                    }

                    override fun onAdDismissedFullScreenContent() {

                        _isShowing.value =
                            false

                        completeOnce()

                        preload()
                    }

                    override fun onAdFailedToShowFullScreenContent(
                        adError: AdError
                    ) {

                        _isShowing.value =
                            false

                        completeOnce()

                        preload()
                    }
                }

            /*
             * Set before show() so App Lock
             * doesn't treat the Google fullscreen
             * Activity/UI as leaving the app.
             */
            _isShowing.value =
                true

            try {

                ad.show(
                    activity
                )

            } catch (
                throwable: Throwable
            ) {

                _isShowing.value =
                    false

                preload()

                completeOnce()
            }
        }
    }

    fun isShowingNow():
            Boolean {

        return _isShowing
            .value
    }

    private fun isLoadedAdFresh():
            Boolean {

        if (
            interstitialAd ==
            null ||
            loadedAtElapsed <=
            0L
        ) {

            return false
        }

        val age =
            SystemClock
                .elapsedRealtime() -
                    loadedAtElapsed

        return age <
                MAX_LOADED_AD_AGE_MS
    }

    private fun runOnMain(
        action: () -> Unit
    ) {

        if (
            Looper.myLooper() ==
            Looper.getMainLooper()
        ) {

            action()

        } else {

            mainHandler.post(
                action
            )
        }
    }

    companion object {

        /*
         * Interstitial after 5 real
         * main-tab transitions.
         */
        private const val ACTIONS_REQUIRED =
            5

        /*
         * Minimum gap between successful
         * interstitial displays.
         */
        private const val MIN_INTERVAL_MS =
            3L * 60L * 1000L

        /*
         * Prevent stale cached ads.
         */
        private const val MAX_LOADED_AD_AGE_MS =
            55L * 60L * 1000L
    }
}