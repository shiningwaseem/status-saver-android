package com.muneebdev.statussaver.ads

import android.app.Activity
import android.content.Context
import com.google.android.ump.ConsentInformation
import com.google.android.ump.ConsentRequestParameters
import com.google.android.ump.UserMessagingPlatform
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

data class ConsentUiState(
    val updateComplete: Boolean = false,
    val canRequestAds: Boolean = false,
    val privacyOptionsRequired: Boolean = false,
    val isConsentUiActive: Boolean = false,
    val lastError: String? = null
)

@Singleton
class ConsentManager @Inject constructor(

    @ApplicationContext
    context: Context

) {

    /*
     * =========================================================
     * GOOGLE UMP CONSENT INFORMATION
     * =========================================================
     */

    private val consentInformation:
            ConsentInformation =
        UserMessagingPlatform
            .getConsentInformation(
                context
            )


    /*
     * =========================================================
     * UI STATE
     * =========================================================
     */

    private val _state =
        MutableStateFlow(
            ConsentUiState(
                canRequestAds =
                    consentInformation
                        .canRequestAds(),

                privacyOptionsRequired =
                    isPrivacyOptionsRequiredNow()
            )
        )


    val state =
        _state
            .asStateFlow()


    /*
     * =========================================================
     * OPTIONAL ERROR EVENTS
     * =========================================================
     */

    private val _errors =
        MutableSharedFlow<String>(
            extraBufferCapacity =
                1
        )


    val errors: Flow<String> =
        _errors
            .asSharedFlow()


    /*
     * =========================================================
     * REQUEST COORDINATION
     * =========================================================
     *
     * Prevent multiple simultaneous UMP requests during the
     * same application process.
     */

    private val callbackLock =
        Any()


    private val pendingCallbacks =
        mutableListOf<
                    (Boolean) -> Unit
                >()


    @Volatile
    private var requestStarted =
        false


    @Volatile
    private var requestFinished =
        false


    /*
     * =========================================================
     * GATHER CONSENT
     * =========================================================
     *
     * Should be called when the application starts.
     *
     * Flow:
     *
     * 1. Refresh consent information from Google.
     * 2. Google decides whether consent is required.
     * 3. If required, the published AdMob CMP form is shown.
     * 4. Ads are only allowed when canRequestAds() is true.
     *
     * No fake geography is used here.
     * No test-device configuration is used here.
     * No consent reset is used here.
     */

    fun gatherConsent(
        activity: Activity,
        onComplete: (Boolean) -> Unit
    ) {

        var shouldStartRequest =
            false


        var immediateResult:
                Boolean? =
            null


        synchronized(
            callbackLock
        ) {

            /*
             * Consent has already been processed during
             * this application process.
             */

            if (
                requestFinished
            ) {

                immediateResult =
                    consentInformation
                        .canRequestAds()

            } else {

                /*
                 * Store callback so multiple callers can
                 * safely wait for the same UMP request.
                 */

                pendingCallbacks
                    .add(
                        onComplete
                    )


                if (
                    !requestStarted
                ) {

                    requestStarted =
                        true

                    shouldStartRequest =
                        true
                }
            }
        }


        /*
         * Request previously completed.
         */

        if (
            immediateResult != null
        ) {

            onComplete(
                immediateResult ==
                        true
            )

            return
        }


        /*
         * Another caller already started UMP.
         */

        if (
            !shouldStartRequest
        ) {

            return
        }


        /*
         * Mark consent UI/process active.
         */

        _state.value =
            _state
                .value
                .copy(
                    updateComplete =
                        false,

                    isConsentUiActive =
                        true,

                    lastError =
                        null
                )


        /*
         * =====================================================
         * PRODUCTION CONSENT PARAMETERS
         * =====================================================
         *
         * UMP automatically determines the user's location
         * and whether European consent requirements apply.
         */

        val parameters =
            ConsentRequestParameters
                .Builder()
                .build()


        /*
         * =====================================================
         * REFRESH CONSENT INFORMATION
         * =====================================================
         */

        consentInformation
            .requestConsentInfoUpdate(

                activity,

                parameters,


                /*
                 * =================================================
                 * CONSENT INFO SUCCESS
                 * =================================================
                 */

                {

                    updateStateFromSdk(
                        updateComplete =
                            false,

                        isConsentUiActive =
                            true,

                        error =
                            null
                    )


                    /*
                     * If consent is required, Google loads and
                     * displays the published AdMob message.
                     *
                     * If consent is not required, this callback
                     * completes without displaying a form.
                     */

                    UserMessagingPlatform
                        .loadAndShowConsentFormIfRequired(
                            activity
                        ) {
                                formError ->


                            val error =
                                formError
                                    ?.message


                            if (
                                !error
                                    .isNullOrBlank()
                            ) {

                                _errors
                                    .tryEmit(
                                        error
                                    )
                            }


                            finishConsentGathering(
                                error =
                                    error
                            )
                        }
                },


                /*
                 * =================================================
                 * CONSENT INFO ERROR
                 * =================================================
                 *
                 * A previous valid consent state may still
                 * allow ads, therefore canRequestAds() is
                 * checked before callbacks are completed.
                 */

                {
                        requestError ->


                    val error =
                        requestError
                            .message


                    if (
                        error.isNotBlank()
                    ) {

                        _errors
                            .tryEmit(
                                error
                            )
                    }


                    finishConsentGathering(
                        error =
                            error
                    )
                }
            )
    }


    /*
     * =========================================================
     * SHOW PRIVACY OPTIONS
     * =========================================================
     *
     * Used from Settings when Google requires users to have
     * access to privacy choices after initial consent.
     */

    fun showPrivacyOptionsForm(
        activity: Activity,
        onComplete:
            (String?) -> Unit
    ) {

        /*
         * Do nothing when Google says privacy options
         * are not required for this user.
         */

        if (
            !isPrivacyOptionsRequiredNow()
        ) {

            onComplete(
                null
            )

            return
        }


        _state.value =
            _state
                .value
                .copy(
                    isConsentUiActive =
                        true,

                    lastError =
                        null
                )


        UserMessagingPlatform
            .showPrivacyOptionsForm(
                activity
            ) {
                    formError ->


                val error =
                    formError
                        ?.message


                if (
                    !error
                        .isNullOrBlank()
                ) {

                    _errors
                        .tryEmit(
                            error
                        )
                }


                updateStateFromSdk(
                    updateComplete =
                        true,

                    isConsentUiActive =
                        false,

                    error =
                        error
                )


                onComplete(
                    error
                )
            }
    }


    /*
     * =========================================================
     * CURRENT ADS PERMISSION
     * =========================================================
     */

    fun canRequestAdsNow():
            Boolean {

        return consentInformation
            .canRequestAds()
    }


    /*
     * =========================================================
     * PRIVACY OPTIONS REQUIREMENT
     * =========================================================
     */

    fun isPrivacyOptionsRequiredNow():
            Boolean {

        return consentInformation
            .privacyOptionsRequirementStatus ==
                ConsentInformation
                    .PrivacyOptionsRequirementStatus
                    .REQUIRED
    }


    /*
     * =========================================================
     * CONSENT UI STATE
     * =========================================================
     */

    fun isConsentUiActiveNow():
            Boolean {

        return _state
            .value
            .isConsentUiActive
    }


    /*
     * =========================================================
     * FINISH CONSENT REQUEST
     * =========================================================
     */

    private fun finishConsentGathering(
        error: String?
    ) {

        val canRequestAds =
            consentInformation
                .canRequestAds()


        updateStateFromSdk(
            updateComplete =
                true,

            isConsentUiActive =
                false,

            error =
                error
        )


        /*
         * Complete every caller waiting for the same
         * consent request.
         */

        val callbacks =
            synchronized(
                callbackLock
            ) {

                requestFinished =
                    true

                requestStarted =
                    false


                pendingCallbacks
                    .toList()
                    .also {

                        pendingCallbacks
                            .clear()
                    }
            }


        callbacks
            .forEach {
                    callback ->

                callback(
                    canRequestAds
                )
            }
    }


    /*
     * =========================================================
     * REFRESH STATE FROM UMP SDK
     * =========================================================
     */

    private fun updateStateFromSdk(
        updateComplete: Boolean,
        isConsentUiActive: Boolean,
        error: String?
    ) {

        _state.value =
            ConsentUiState(

                updateComplete =
                    updateComplete,

                canRequestAds =
                    consentInformation
                        .canRequestAds(),

                privacyOptionsRequired =
                    isPrivacyOptionsRequiredNow(),

                isConsentUiActive =
                    isConsentUiActive,

                lastError =
                    error
            )
    }
}