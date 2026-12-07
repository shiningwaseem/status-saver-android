package com.muneebdev.statussaver.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton


data class BillingUiState(

    val isConnected: Boolean = false,

    val isLoading: Boolean = true,

    val isPremium: Boolean = false,


    /*
     * Monthly subscription
     */

    val monthlyProductDetails:
    ProductDetails? = null,

    val monthlyOfferToken:
    String? = null,

    val monthlyPrice:
    String? = null,


    /*
     * Yearly subscription
     */

    val yearlyProductDetails:
    ProductDetails? = null,

    val yearlyOfferToken:
    String? = null,

    val yearlyPrice:
    String? = null,


    /*
     * Lifetime purchase
     */

    val lifetimeProductDetails:
    ProductDetails? = null,

    val lifetimeOfferToken:
    String? = null,

    val lifetimePrice:
    String? = null
)


@Singleton
class BillingManager @Inject constructor(

    @ApplicationContext
    private val context: Context,

    private val premiumStore:
    PremiumStore

) : PurchasesUpdatedListener {


    private val _state =
        MutableStateFlow(
            BillingUiState(
                isPremium =
                    premiumStore
                        .isPremium
                        .value
            )
        )


    val state =
        _state.asStateFlow()


    private val _messages =
        MutableSharedFlow<String>(
            extraBufferCapacity = 8
        )


    val messages =
        _messages.asSharedFlow()


    @Volatile
    private var connecting =
        false


    @Volatile
    private var subscriptionQueryFinished =
        false


    @Volatile
    private var lifetimeQueryFinished =
        false


    /*
     * =========================================================
     * BILLING CLIENT
     * =========================================================
     */

    private val billingClient =
        BillingClient
            .newBuilder(
                context
            )
            .setListener(
                this
            )
            .enablePendingPurchases(

                PendingPurchasesParams
                    .newBuilder()
                    .enableOneTimeProducts()
                    .build()
            )
            .enableAutoServiceReconnection()
            .build()


    init {

        connect()
    }


    /*
     * =========================================================
     * CONNECT TO GOOGLE PLAY
     * =========================================================
     */

    private fun connect() {

        if (
            billingClient.isReady
        ) {

            onBillingConnected()

            return
        }


        if (
            connecting
        ) {

            return
        }


        connecting =
            true


        _state.value =
            _state
                .value
                .copy(
                    isLoading =
                        true
                )


        billingClient.startConnection(

            object :
                BillingClientStateListener {


                override fun onBillingSetupFinished(
                    billingResult:
                    BillingResult
                ) {

                    connecting =
                        false


                    if (
                        billingResult.responseCode ==
                        BillingClient
                            .BillingResponseCode
                            .OK
                    ) {

                        onBillingConnected()

                    } else {

                        _state.value =
                            _state
                                .value
                                .copy(
                                    isConnected =
                                        false,
                                    isLoading =
                                        false
                                )


                        _messages.tryEmit(

                            billingResult
                                .debugMessage
                                .takeIf {
                                    it.isNotBlank()
                                }
                                ?: "Google Play Billing is unavailable."
                        )
                    }
                }


                override fun onBillingServiceDisconnected() {

                    connecting =
                        false


                    _state.value =
                        _state
                            .value
                            .copy(
                                isConnected =
                                    false
                            )
                }
            }
        )
    }


    private fun onBillingConnected() {

        _state.value =
            _state
                .value
                .copy(
                    isConnected =
                        true
                )


        queryAllProductDetails()


        restorePurchases(
            showMessage =
                false
        )
    }


    /*
     * =========================================================
     * PRODUCT DETAILS
     * =========================================================
     */

    private fun queryAllProductDetails() {

        if (
            !billingClient.isReady
        ) {

            return
        }


        subscriptionQueryFinished =
            false


        lifetimeQueryFinished =
            false


        _state.value =
            _state
                .value
                .copy(
                    isLoading =
                        true
                )


        querySubscriptionProductDetails()

        queryLifetimeProductDetails()
    }


    /*
     * =========================================================
     * MONTHLY + YEARLY SUBSCRIPTION
     * =========================================================
     */

    private fun querySubscriptionProductDetails() {

        val product =
            QueryProductDetailsParams
                .Product
                .newBuilder()
                .setProductId(
                    PREMIUM_SUBSCRIPTION_PRODUCT_ID
                )
                .setProductType(
                    BillingClient
                        .ProductType
                        .SUBS
                )
                .build()


        val params =
            QueryProductDetailsParams
                .newBuilder()
                .setProductList(
                    listOf(
                        product
                    )
                )
                .build()


        billingClient.queryProductDetailsAsync(
            params
        ) {
                billingResult,
                queryResult ->


            if (
                billingResult.responseCode !=
                BillingClient
                    .BillingResponseCode
                    .OK
            ) {

                subscriptionQueryFinished =
                    true

                updateLoadingState()

                return@queryProductDetailsAsync
            }


            val subscriptionDetails =
                queryResult
                    .productDetailsList
                    .firstOrNull {
                        it.productId ==
                                PREMIUM_SUBSCRIPTION_PRODUCT_ID
                    }


            /*
             * Prefer base plan itself
             * offerId == null.
             *
             * If Google returns another eligible
             * offer, fall back to matching base plan.
             */

            val monthlyOffer =
                subscriptionDetails
                    ?.subscriptionOfferDetails
                    ?.firstOrNull {

                        it.basePlanId ==
                                MONTHLY_BASE_PLAN_ID &&
                                it.offerId == null
                    }
                    ?:
                    subscriptionDetails
                        ?.subscriptionOfferDetails
                        ?.firstOrNull {

                            it.basePlanId ==
                                    MONTHLY_BASE_PLAN_ID
                        }


            val yearlyOffer =
                subscriptionDetails
                    ?.subscriptionOfferDetails
                    ?.firstOrNull {

                        it.basePlanId ==
                                YEARLY_BASE_PLAN_ID &&
                                it.offerId == null
                    }
                    ?:
                    subscriptionDetails
                        ?.subscriptionOfferDetails
                        ?.firstOrNull {

                            it.basePlanId ==
                                    YEARLY_BASE_PLAN_ID
                        }


            val monthlyPrice =
                monthlyOffer
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.lastOrNull()
                    ?.formattedPrice


            val yearlyPrice =
                yearlyOffer
                    ?.pricingPhases
                    ?.pricingPhaseList
                    ?.lastOrNull()
                    ?.formattedPrice


            _state.value =
                _state
                    .value
                    .copy(

                        monthlyProductDetails =
                            subscriptionDetails,

                        monthlyOfferToken =
                            monthlyOffer
                                ?.offerToken,

                        monthlyPrice =
                            monthlyPrice,


                        yearlyProductDetails =
                            subscriptionDetails,

                        yearlyOfferToken =
                            yearlyOffer
                                ?.offerToken,

                        yearlyPrice =
                            yearlyPrice
                    )


            subscriptionQueryFinished =
                true


            updateLoadingState()
        }
    }


    /*
     * =========================================================
     * LIFETIME ONE-TIME PURCHASE
     * =========================================================
     */

    private fun queryLifetimeProductDetails() {

        val product =
            QueryProductDetailsParams
                .Product
                .newBuilder()
                .setProductId(
                    LIFETIME_PRODUCT_ID
                )
                .setProductType(
                    BillingClient
                        .ProductType
                        .INAPP
                )
                .build()


        val params =
            QueryProductDetailsParams
                .newBuilder()
                .setProductList(
                    listOf(
                        product
                    )
                )
                .build()


        billingClient.queryProductDetailsAsync(
            params
        ) {
                billingResult,
                queryResult ->


            if (
                billingResult.responseCode !=
                BillingClient
                    .BillingResponseCode
                    .OK
            ) {

                lifetimeQueryFinished =
                    true

                updateLoadingState()

                return@queryProductDetailsAsync
            }


            val lifetimeDetails =
                queryResult
                    .productDetailsList
                    .firstOrNull {

                        it.productId ==
                                LIFETIME_PRODUCT_ID
                    }


            val lifetimeOffer =
                lifetimeDetails
                    ?.oneTimePurchaseOfferDetailsList
                    ?.firstOrNull()


            _state.value =
                _state
                    .value
                    .copy(

                        lifetimeProductDetails =
                            lifetimeDetails,

                        lifetimeOfferToken =
                            lifetimeOffer
                                ?.offerToken,

                        lifetimePrice =
                            lifetimeOffer
                                ?.formattedPrice
                    )


            lifetimeQueryFinished =
                true


            updateLoadingState()
        }
    }


    private fun updateLoadingState() {

        if (
            subscriptionQueryFinished &&
            lifetimeQueryFinished
        ) {

            _state.value =
                _state
                    .value
                    .copy(
                        isLoading =
                            false
                    )
        }
    }


    /*
     * =========================================================
     * MONTHLY PURCHASE
     * =========================================================
     */

    fun launchMonthlyPurchase(
        activity: Activity
    ) {

        launchSubscriptionPurchase(
            activity =
                activity,
            basePlanId =
                MONTHLY_BASE_PLAN_ID
        )
    }


    /*
     * =========================================================
     * YEARLY PURCHASE
     * =========================================================
     */

    fun launchYearlyPurchase(
        activity: Activity
    ) {

        launchSubscriptionPurchase(
            activity =
                activity,
            basePlanId =
                YEARLY_BASE_PLAN_ID
        )
    }


    /*
     * =========================================================
     * SUBSCRIPTION PURCHASE
     * =========================================================
     */

    private fun launchSubscriptionPurchase(
        activity: Activity,
        basePlanId: String
    ) {

        if (
            premiumStore
                .isPremium
                .value
        ) {

            _messages.tryEmit(
                "Premium is already active."
            )

            return
        }


        if (
            !billingClient.isReady
        ) {

            _messages.tryEmit(
                "Connecting to Google Play..."
            )

            connect()

            return
        }


        val currentState =
            _state.value


        val productDetails =
            when (
                basePlanId
            ) {

                MONTHLY_BASE_PLAN_ID ->
                    currentState
                        .monthlyProductDetails

                YEARLY_BASE_PLAN_ID ->
                    currentState
                        .yearlyProductDetails

                else ->
                    null
            }


        val offerToken =
            when (
                basePlanId
            ) {

                MONTHLY_BASE_PLAN_ID ->
                    currentState
                        .monthlyOfferToken

                YEARLY_BASE_PLAN_ID ->
                    currentState
                        .yearlyOfferToken

                else ->
                    null
            }


        if (
            productDetails == null ||
            offerToken.isNullOrBlank()
        ) {

            _messages.tryEmit(
                "This subscription plan is not available yet."
            )

            queryAllProductDetails()

            return
        }


        val productParams =
            BillingFlowParams
                .ProductDetailsParams
                .newBuilder()
                .setProductDetails(
                    productDetails
                )
                .setOfferToken(
                    offerToken
                )
                .build()


        val billingFlowParams =
            BillingFlowParams
                .newBuilder()
                .setProductDetailsParamsList(
                    listOf(
                        productParams
                    )
                )
                .build()


        val result =
            billingClient
                .launchBillingFlow(
                    activity,
                    billingFlowParams
                )


        if (
            result.responseCode !=
            BillingClient
                .BillingResponseCode
                .OK
        ) {

            _messages.tryEmit(

                result
                    .debugMessage
                    .takeIf {
                        it.isNotBlank()
                    }
                    ?: "Unable to start subscription purchase."
            )
        }
    }


    /*
     * =========================================================
     * LIFETIME PURCHASE
     * =========================================================
     */

    fun launchLifetimePurchase(
        activity: Activity
    ) {

        if (
            premiumStore
                .isPremium
                .value
        ) {

            _messages.tryEmit(
                "Premium is already active."
            )

            return
        }


        if (
            !billingClient.isReady
        ) {

            _messages.tryEmit(
                "Connecting to Google Play..."
            )

            connect()

            return
        }


        val details =
            _state
                .value
                .lifetimeProductDetails


        if (
            details == null
        ) {

            _messages.tryEmit(
                "Lifetime Premium is not available yet."
            )

            queryAllProductDetails()

            return
        }


        val productParamsBuilder =
            BillingFlowParams
                .ProductDetailsParams
                .newBuilder()
                .setProductDetails(
                    details
                )


        _state
            .value
            .lifetimeOfferToken
            ?.takeIf {
                it.isNotBlank()
            }
            ?.let {
                    offerToken ->

                productParamsBuilder
                    .setOfferToken(
                        offerToken
                    )
            }


        val billingFlowParams =
            BillingFlowParams
                .newBuilder()
                .setProductDetailsParamsList(
                    listOf(
                        productParamsBuilder
                            .build()
                    )
                )
                .build()


        val result =
            billingClient
                .launchBillingFlow(
                    activity,
                    billingFlowParams
                )


        if (
            result.responseCode !=
            BillingClient
                .BillingResponseCode
                .OK
        ) {

            _messages.tryEmit(

                result
                    .debugMessage
                    .takeIf {
                        it.isNotBlank()
                    }
                    ?: "Unable to start Lifetime Premium purchase."
            )
        }
    }


    /*
     * =========================================================
     * RESTORE PURCHASES
     * =========================================================
     */

    fun restorePurchases(
        showMessage: Boolean = true
    ) {

        if (
            !billingClient.isReady
        ) {

            if (
                showMessage
            ) {

                _messages.tryEmit(
                    "Connecting to Google Play..."
                )
            }

            connect()

            return
        }


        var inAppFinished =
            false

        var subscriptionsFinished =
            false


        var inAppSucceeded =
            false

        var subscriptionsSucceeded =
            false


        var inAppPurchases:
                List<Purchase> =
            emptyList()


        var subscriptionPurchases:
                List<Purchase> =
            emptyList()


        fun finishRestoreIfReady() {

            if (
                !inAppFinished ||
                !subscriptionsFinished
            ) {

                return
            }


            /*
             * Do not revoke local entitlement if
             * Google Play could not complete both
             * online ownership checks.
             */

            if (
                !inAppSucceeded ||
                !subscriptionsSucceeded
            ) {

                if (
                    showMessage
                ) {

                    _messages.tryEmit(
                        "Unable to fully verify purchases right now."
                    )
                }

                return
            }


            val lifetimePurchase =
                inAppPurchases
                    .firstOrNull {
                            purchase ->

                        purchase.products
                            .contains(
                                LIFETIME_PRODUCT_ID
                            ) &&
                                purchase.purchaseState ==
                                Purchase
                                    .PurchaseState
                                    .PURCHASED
                    }


            val subscriptionPurchase =
                subscriptionPurchases
                    .firstOrNull {
                            purchase ->

                        purchase.products
                            .contains(
                                PREMIUM_SUBSCRIPTION_PRODUCT_ID
                            ) &&
                                purchase.purchaseState ==
                                Purchase
                                    .PurchaseState
                                    .PURCHASED
                    }


            val activePurchases =
                listOfNotNull(
                    lifetimePurchase,
                    subscriptionPurchase
                )


            if (
                activePurchases.isNotEmpty()
            ) {

                setPremium(
                    true
                )


                activePurchases
                    .forEach {
                            purchase ->

                        acknowledgePurchaseIfNeeded(
                            purchase =
                                purchase,
                            emitSuccessMessage =
                                false
                        )
                    }


                if (
                    showMessage
                ) {

                    _messages.tryEmit(
                        "Premium purchase restored."
                    )
                }

            } else {

                setPremium(
                    false
                )


                if (
                    showMessage
                ) {

                    _messages.tryEmit(
                        "No active Premium purchase was found."
                    )
                }
            }
        }


        /*
         * One-time purchases
         */

        val inAppParams =
            QueryPurchasesParams
                .newBuilder()
                .setProductType(
                    BillingClient
                        .ProductType
                        .INAPP
                )
                .build()


        billingClient.queryPurchasesAsync(
            inAppParams
        ) {
                billingResult,
                purchases ->


            inAppFinished =
                true


            inAppSucceeded =
                billingResult.responseCode ==
                        BillingClient
                            .BillingResponseCode
                            .OK


            if (
                inAppSucceeded
            ) {

                inAppPurchases =
                    purchases
            }


            finishRestoreIfReady()
        }


        /*
         * Subscriptions
         */

        val subscriptionsParams =
            QueryPurchasesParams
                .newBuilder()
                .setProductType(
                    BillingClient
                        .ProductType
                        .SUBS
                )
                .build()


        billingClient.queryPurchasesAsync(
            subscriptionsParams
        ) {
                billingResult,
                purchases ->


            subscriptionsFinished =
                true


            subscriptionsSucceeded =
                billingResult.responseCode ==
                        BillingClient
                            .BillingResponseCode
                            .OK


            if (
                subscriptionsSucceeded
            ) {

                subscriptionPurchases =
                    purchases
            }


            finishRestoreIfReady()
        }
    }


    /*
     * =========================================================
     * PURCHASE CALLBACK
     * =========================================================
     */

    override fun onPurchasesUpdated(
        billingResult: BillingResult,
        purchases: MutableList<Purchase>?
    ) {

        when (
            billingResult.responseCode
        ) {

            BillingClient
                .BillingResponseCode
                .OK -> {


                purchases
                    ?.forEach {
                            purchase ->

                        processPurchase(
                            purchase
                        )
                    }
            }


            BillingClient
                .BillingResponseCode
                .USER_CANCELED -> {

                _messages.tryEmit(
                    "Purchase cancelled."
                )
            }


            BillingClient
                .BillingResponseCode
                .ITEM_ALREADY_OWNED -> {

                restorePurchases()
            }


            else -> {

                _messages.tryEmit(

                    billingResult
                        .debugMessage
                        .takeIf {
                            it.isNotBlank()
                        }
                        ?: "Purchase could not be completed."
                )
            }
        }
    }


    /*
     * =========================================================
     * PROCESS PURCHASE
     * =========================================================
     */

    private fun processPurchase(
        purchase: Purchase
    ) {

        val isPremiumProduct =
            purchase.products
                .contains(
                    PREMIUM_SUBSCRIPTION_PRODUCT_ID
                ) ||
                    purchase.products
                        .contains(
                            LIFETIME_PRODUCT_ID
                        )


        if (
            !isPremiumProduct
        ) {

            return
        }


        when (
            purchase.purchaseState
        ) {

            Purchase
                .PurchaseState
                .PURCHASED -> {


                setPremium(
                    true
                )


                acknowledgePurchaseIfNeeded(
                    purchase =
                        purchase,
                    emitSuccessMessage =
                        true
                )
            }


            Purchase
                .PurchaseState
                .PENDING -> {

                _messages.tryEmit(
                    "Payment is pending. Premium will activate after Google Play confirms payment."
                )
            }


            else -> {

                /*
                 * No entitlement activation.
                 */
            }
        }
    }


    /*
     * =========================================================
     * ACKNOWLEDGE PURCHASE
     * =========================================================
     */

    private fun acknowledgePurchaseIfNeeded(
        purchase: Purchase,
        emitSuccessMessage: Boolean
    ) {

        if (
            purchase.isAcknowledged
        ) {

            if (
                emitSuccessMessage
            ) {

                _messages.tryEmit(
                    "Premium activated. Ads removed."
                )
            }

            return
        }


        val params =
            AcknowledgePurchaseParams
                .newBuilder()
                .setPurchaseToken(
                    purchase.purchaseToken
                )
                .build()


        billingClient.acknowledgePurchase(
            params
        ) {
                billingResult ->


            if (
                billingResult.responseCode ==
                BillingClient
                    .BillingResponseCode
                    .OK
            ) {

                if (
                    emitSuccessMessage
                ) {

                    _messages.tryEmit(
                        "Premium activated. Ads removed."
                    )
                }

            } else {

                if (
                    emitSuccessMessage
                ) {

                    _messages.tryEmit(
                        "Purchase received, but acknowledgement is pending."
                    )
                }
            }
        }
    }


    /*
     * =========================================================
     * PREMIUM ENTITLEMENT
     * =========================================================
     */

    private fun setPremium(
        premium: Boolean
    ) {

        premiumStore.setPremium(
            premium
        )


        _state.value =
            _state
                .value
                .copy(
                    isPremium =
                        premium
                )
    }


    companion object {


        /*
         * =====================================================
         * GOOGLE PLAY PRODUCT IDS
         * =====================================================
         */


        /*
         * Subscription product
         *
         * Google Play Console:
         *
         * Product ID:
         * premium_subscription
         */

        const val PREMIUM_SUBSCRIPTION_PRODUCT_ID =
            "premium_subscription"


        /*
         * Subscription base plans
         */

        const val MONTHLY_BASE_PLAN_ID =
            "monthly"


        const val YEARLY_BASE_PLAN_ID =
            "annual"


        /*
         * Lifetime one-time purchase
         */

        const val LIFETIME_PRODUCT_ID =
            "remove_ads_lifetime"
    }
}