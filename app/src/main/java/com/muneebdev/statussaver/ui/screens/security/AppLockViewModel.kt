package com.muneebdev.statussaver.ui.screens.security

import androidx.lifecycle.ViewModel
import com.muneebdev.statussaver.security.AppLockManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject

@HiltViewModel
class AppLockViewModel @Inject constructor(
    private val appLockManager:
    AppLockManager
) : ViewModel() {

    val state =
        appLockManager.state

    private val _messages =
        MutableSharedFlow<String>(
            extraBufferCapacity =
                2
        )

    val messages:
            Flow<String> =
        _messages.asSharedFlow()

    fun unlock(
        pin: String
    ): Boolean {

        val success =
            appLockManager.unlock(
                pin
            )

        if (
            !success
        ) {

            _messages.tryEmit(
                "Incorrect PIN."
            )
        }

        return success
    }

    fun unlockWithBiometric():
            Boolean {

        val success =
            appLockManager
                .unlockWithBiometric()

        if (
            !success
        ) {

            _messages.tryEmit(
                "Biometric unlock is not enabled."
            )
        }

        return success
    }

    fun enableBiometricAfterAuthentication():
            Boolean {

        val success =
            appLockManager
                .setBiometricEnabled(
                    true
                )

        if (
            success
        ) {

            _messages.tryEmit(
                "Biometric unlock enabled."
            )

        } else {

            _messages.tryEmit(
                "Enable App Lock before using biometric unlock."
            )
        }

        return success
    }

    fun disableBiometric() {

        appLockManager
            .setBiometricEnabled(
                false
            )

        _messages.tryEmit(
            "Biometric unlock disabled."
        )
    }

    fun createPin(
        pin: String,
        confirmPin: String
    ): Boolean {

        if (
            pin !=
            confirmPin
        ) {

            _messages.tryEmit(
                "PINs do not match."
            )

            return false
        }

        if (
            !appLockManager
                .isPinValidFormat(
                    pin
                )
        ) {

            _messages.tryEmit(
                "PIN must contain exactly 6 digits."
            )

            return false
        }

        val success =
            appLockManager
                .setPin(
                    pin
                )

        if (
            success
        ) {

            _messages.tryEmit(
                "App Lock enabled."
            )
        }

        return success
    }

    fun changePin(
        currentPin: String,
        newPin: String,
        confirmPin: String
    ): Boolean {

        if (
            newPin !=
            confirmPin
        ) {

            _messages.tryEmit(
                "PINs do not match."
            )

            return false
        }

        if (
            !appLockManager
                .isPinValidFormat(
                    newPin
                )
        ) {

            _messages.tryEmit(
                "New PIN must contain exactly 6 digits."
            )

            return false
        }

        val success =
            appLockManager
                .changePin(
                    currentPin =
                        currentPin,
                    newPin =
                        newPin
                )

        _messages.tryEmit(
            if (
                success
            ) {
                "PIN changed successfully."
            } else {
                "Current PIN is incorrect."
            }
        )

        return success
    }

    fun resetPinAfterRecovery(
        newPin: String,
        confirmPin: String
    ): Boolean {

        if (
            newPin !=
            confirmPin
        ) {

            _messages.tryEmit(
                "PINs do not match."
            )

            return false
        }

        if (
            !appLockManager
                .isPinValidFormat(
                    newPin
                )
        ) {

            _messages.tryEmit(
                "PIN must contain exactly 6 digits."
            )

            return false
        }

        val success =
            appLockManager
                .resetPinAfterDeviceAuthentication(
                    newPin
                )

        _messages.tryEmit(
            if (
                success
            ) {
                "PIN reset successfully."
            } else {
                "Unable to reset PIN."
            }
        )

        return success
    }

    fun removeAppLock(
        currentPin: String
    ): Boolean {

        val success =
            appLockManager
                .removeAppLock(
                    currentPin
                )

        _messages.tryEmit(
            if (
                success
            ) {
                "App Lock removed."
            } else {
                "Incorrect PIN."
            }
        )

        return success
    }

    fun lockIfEnabled() {

        appLockManager
            .lockIfEnabled()
    }

    fun showMessage(
        message: String
    ) {

        _messages.tryEmit(
            message
        )
    }
}