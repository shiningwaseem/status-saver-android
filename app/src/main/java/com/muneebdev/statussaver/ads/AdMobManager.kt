package com.muneebdev.statussaver.ads

import android.content.Context
import com.google.android.gms.ads.MobileAds
import com.muneebdev.statussaver.BuildConfig
import com.muneebdev.statussaver.billing.PremiumStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AdMobManager @Inject constructor(
    @ApplicationContext
    private val context: Context,
    private val premiumStore:
    PremiumStore
) {

    val isPremium:
            StateFlow<Boolean> =
        premiumStore.isPremium

    @Volatile
    private var initialized =
        false


    /*
     * =========================================================
     * INITIALIZE GOOGLE MOBILE ADS SDK
     * =========================================================
     */

    fun initialize() {

        if (
            initialized
        ) {

            return
        }


        synchronized(
            this
        ) {

            if (
                initialized
            ) {

                return
            }


            MobileAds.initialize(
                context
            )


            initialized =
                true
        }
    }


    /*
     * =========================================================
     * PREMIUM / ADS CHECK
     * =========================================================
     */

    fun shouldShowAds():
            Boolean {

        return !premiumStore
            .isPremium
            .value
    }


    companion object {

        /*
         * =====================================================
         * GOOGLE OFFICIAL TEST IDS
         * =====================================================
         *
         * Used automatically in DEBUG builds.
         *
         * Never generates real advertiser traffic.
         */

        private const val GOOGLE_TEST_BANNER_AD_UNIT_ID =
            "ca-app-pub-3940256099942544/6300978111"


        private const val GOOGLE_TEST_INTERSTITIAL_AD_UNIT_ID =
            "ca-app-pub-3940256099942544/1033173712"


        /*
         * =====================================================
         * STATUS SAVER REAL PRODUCTION IDS
         * =====================================================
         *
         * Used automatically in RELEASE builds / Play Store AAB.
         */

        private const val PRODUCTION_BANNER_AD_UNIT_ID =
            "YOUR_ADMOB_UNIT_ID"


        private const val PRODUCTION_INTERSTITIAL_AD_UNIT_ID =
            "YOUR_ADMOB_UNIT_ID"


        /*
         * =====================================================
         * ACTIVE BANNER AD UNIT
         * =====================================================
         *
         * Existing project code can continue referencing:
         *
         * AdMobManager.TEST_BANNER_AD_UNIT_ID
         *
         * DEBUG:
         * Google official test banner
         *
         * RELEASE:
         * Status Saver real banner
         */

        val TEST_BANNER_AD_UNIT_ID:
                String
            get() =
                if (
                    BuildConfig.DEBUG
                ) {

                    GOOGLE_TEST_BANNER_AD_UNIT_ID

                } else {

                    PRODUCTION_BANNER_AD_UNIT_ID
                }


        /*
         * =====================================================
         * ACTIVE INTERSTITIAL AD UNIT
         * =====================================================
         *
         * Existing project code can continue referencing:
         *
         * AdMobManager.TEST_INTERSTITIAL_AD_UNIT_ID
         *
         * DEBUG:
         * Google official test interstitial
         *
         * RELEASE:
         * Status Saver real interstitial
         */

        val TEST_INTERSTITIAL_AD_UNIT_ID:
                String
            get() =
                if (
                    BuildConfig.DEBUG
                ) {

                    GOOGLE_TEST_INTERSTITIAL_AD_UNIT_ID

                } else {

                    PRODUCTION_INTERSTITIAL_AD_UNIT_ID
                }
    }
}