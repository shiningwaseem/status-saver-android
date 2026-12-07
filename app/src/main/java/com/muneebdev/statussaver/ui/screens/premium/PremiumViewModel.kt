package com.muneebdev.statussaver.ui.screens.premium

import android.app.Activity
import androidx.lifecycle.ViewModel
import com.muneebdev.statussaver.billing.BillingManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject


@HiltViewModel
class PremiumViewModel @Inject constructor(

    private val billingManager:
    BillingManager

) : ViewModel() {


    val state =
        billingManager.state


    val messages =
        billingManager.messages


    /*
     * =========================================================
     * MONTHLY
     * =========================================================
     */

    fun purchaseMonthly(
        activity: Activity
    ) {

        billingManager
            .launchMonthlyPurchase(
                activity
            )
    }


    /*
     * =========================================================
     * YEARLY
     * =========================================================
     */

    fun purchaseYearly(
        activity: Activity
    ) {

        billingManager
            .launchYearlyPurchase(
                activity
            )
    }


    /*
     * =========================================================
     * LIFETIME
     * =========================================================
     */

    fun purchaseLifetime(
        activity: Activity
    ) {

        billingManager
            .launchLifetimePurchase(
                activity
            )
    }


    /*
     * =========================================================
     * RESTORE
     * =========================================================
     */

    fun restorePurchase() {

        billingManager
            .restorePurchases(
                showMessage =
                    true
            )
    }
}