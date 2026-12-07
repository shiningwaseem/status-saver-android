package com.muneebdev.statussaver.ui.ads

import android.app.Activity
import androidx.lifecycle.ViewModel
import com.muneebdev.statussaver.ads.AdMobManager
import com.muneebdev.statussaver.ads.ConsentManager
import com.muneebdev.statussaver.ads.InterstitialAdManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class AdsViewModel @Inject constructor(
    private val adMobManager:
    AdMobManager,
    private val interstitialAdManager:
    InterstitialAdManager,
    private val consentManager:
    ConsentManager
) : ViewModel() {

    val isPremium =
        adMobManager.isPremium

    val consentState =
        consentManager.state

    private val _canRequestAds =
        MutableStateFlow(
            false
        )

    val canRequestAds =
        _canRequestAds.asStateFlow()

    /*
     * Called from the Activity-backed
     * navigation host after App Lock has
     * been passed.
     */
    fun gatherConsent(
        activity: Activity
    ) {

        consentManager
            .gatherConsent(
                activity =
                    activity
            ) {

                syncAdAvailability()
            }
    }

    /*
     * Used by PHASE 19D.2 Settings
     * Privacy Choices entry point.
     */
    fun showPrivacyOptions(
        activity: Activity,
        onComplete:
            (String?) -> Unit = {}
    ) {

        consentManager
            .showPrivacyOptionsForm(
                activity =
                    activity
            ) {
                    error ->

                /*
                 * User may have changed their
                 * consent choices.
                 *
                 * Immediately update banner and
                 * interstitial eligibility.
                 */
                syncAdAvailability()

                onComplete(
                    error
                )
            }
    }

    fun showInterstitialBeforeMainNavigation(
        activity: Activity,
        onComplete: () -> Unit
    ) {

        /*
         * Consent not ready / ads not allowed:
         * never block navigation.
         */
        if (
            !_canRequestAds
                .value
        ) {

            onComplete()

            return
        }

        interstitialAdManager
            .showBeforeMainNavigation(
                activity =
                    activity,
                onComplete =
                    onComplete
            )
    }

    /*
     * Google full-screen ad or UMP consent
     * form should not trigger our App Lock.
     */
    fun shouldSuppressAppLockForAd():
            Boolean {

        return interstitialAdManager
            .isShowingNow() ||
                consentManager
                    .isConsentUiActiveNow()
    }

    private fun syncAdAvailability() {

        val allowed =
            consentManager
                .canRequestAdsNow()

        if (
            allowed
        ) {

            /*
             * Mobile Ads SDK initialization and
             * first ad preload happen ONLY after
             * UMP allows ad requests.
             */
            adMobManager
                .initialize()
        }

        _canRequestAds.value =
            allowed

        interstitialAdManager
            .onConsentEligibilityChanged(
                allowed
            )
    }
}