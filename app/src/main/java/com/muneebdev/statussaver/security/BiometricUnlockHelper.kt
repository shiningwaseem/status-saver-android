package com.muneebdev.statussaver.security

import android.app.Activity
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import androidx.annotation.RequiresApi

object BiometricUnlockHelper {

    fun authenticate(
        activity: Activity,
        title: String,
        subtitle: String,
        negativeButtonText: String,
        onSuccess: () -> Unit,
        onAuthenticationFailed: () -> Unit,
        onError: (String) -> Unit,
        onNegative: () -> Unit
    ) {

        if (
            Build.VERSION.SDK_INT <
            Build.VERSION_CODES.P
        ) {

            onError(
                "Biometric unlock requires Android 9 or later."
            )

            return
        }

        authenticateApi28(
            activity =
                activity,
            title =
                title,
            subtitle =
                subtitle,
            negativeButtonText =
                negativeButtonText,
            onSuccess =
                onSuccess,
            onAuthenticationFailed =
                onAuthenticationFailed,
            onError =
                onError,
            onNegative =
                onNegative
        )
    }

    @RequiresApi(
        Build.VERSION_CODES.P
    )
    private fun authenticateApi28(
        activity: Activity,
        title: String,
        subtitle: String,
        negativeButtonText: String,
        onSuccess: () -> Unit,
        onAuthenticationFailed: () -> Unit,
        onError: (String) -> Unit,
        onNegative: () -> Unit
    ) {

        val executor =
            activity.mainExecutor

        var negativeButtonPressed =
            false

        val prompt =
            try {

                BiometricPrompt
                    .Builder(
                        activity
                    )
                    .setTitle(
                        title
                    )
                    .setSubtitle(
                        subtitle
                    )
                    .setNegativeButton(
                        negativeButtonText,
                        executor
                    ) {
                            _,
                            _ ->

                        negativeButtonPressed =
                            true

                        onNegative()
                    }
                    .build()

            } catch (
                throwable: Throwable
            ) {

                onError(
                    throwable.message
                        ?: "Unable to start biometric authentication."
                )

                return
            }

        val cancellationSignal =
            CancellationSignal()

        try {

            prompt.authenticate(
                cancellationSignal,
                executor,
                object :
                    BiometricPrompt.AuthenticationCallback() {

                    override fun onAuthenticationSucceeded(
                        result:
                        BiometricPrompt.AuthenticationResult?
                    ) {

                        super.onAuthenticationSucceeded(
                            result
                        )

                        onSuccess()
                    }

                    override fun onAuthenticationFailed() {

                        super.onAuthenticationFailed()

                        onAuthenticationFailed()
                    }

                    override fun onAuthenticationError(
                        errorCode: Int,
                        errString: CharSequence?
                    ) {

                        super.onAuthenticationError(
                            errorCode,
                            errString
                        )

                        if (
                            negativeButtonPressed
                        ) {

                            return
                        }

                        val message =
                            errString
                                ?.toString()
                                ?.takeIf {
                                    it.isNotBlank()
                                }
                                ?: "Biometric authentication unavailable."

                        onError(
                            message
                        )
                    }
                }
            )

        } catch (
            throwable: Throwable
        ) {

            onError(
                throwable.message
                    ?: "Unable to start biometric authentication."
            )
        }
    }
}