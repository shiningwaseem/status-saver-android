package com.muneebdev.statussaver.security

import android.content.Context
import android.util.Base64
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import javax.inject.Inject
import javax.inject.Singleton

data class AppLockState(
    val configured: Boolean = false,
    val enabled: Boolean = false,
    val locked: Boolean = false,
    val biometricEnabled: Boolean = false
)

@Singleton
class AppLockManager @Inject constructor(
    @ApplicationContext
    context: Context
) {

    private val preferences =
        context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )

    private val _state =
        MutableStateFlow(
            loadInitialState()
        )

    val state =
        _state.asStateFlow()

    fun isPinValidFormat(
        pin: String
    ): Boolean {

        return pin.length ==
                PIN_LENGTH &&
                pin.all {
                        character ->

                    character.isDigit()
                }
    }

    fun setPin(
        pin: String
    ): Boolean {

        if (
            !isPinValidFormat(
                pin
            )
        ) {

            return false
        }

        saveNewPin(
            pin =
                pin,
            biometricEnabled =
                false
        )

        return true
    }

    fun verifyPin(
        pin: String
    ): Boolean {

        if (
            !isPinValidFormat(
                pin
            )
        ) {

            return false
        }

        val saltText =
            preferences.getString(
                KEY_SALT,
                null
            )
                ?: return false

        val hashText =
            preferences.getString(
                KEY_HASH,
                null
            )
                ?: return false

        val salt =
            runCatching {

                Base64.decode(
                    saltText,
                    Base64.NO_WRAP
                )

            }.getOrNull()
                ?: return false

        val expectedHash =
            runCatching {

                Base64.decode(
                    hashText,
                    Base64.NO_WRAP
                )

            }.getOrNull()
                ?: return false

        val actualHash =
            hashPin(
                pin =
                    pin,
                salt =
                    salt
            )

        return MessageDigest.isEqual(
            expectedHash,
            actualHash
        )
    }

    fun unlock(
        pin: String
    ): Boolean {

        if (
            !verifyPin(
                pin
            )
        ) {

            return false
        }

        _state.value =
            _state.value.copy(
                locked =
                    false
            )

        return true
    }

    fun unlockWithBiometric():
            Boolean {

        val current =
            _state.value

        if (
            !current.configured ||
            !current.enabled ||
            !current.biometricEnabled
        ) {

            return false
        }

        _state.value =
            current.copy(
                locked =
                    false
            )

        return true
    }

    fun setBiometricEnabled(
        enabled: Boolean
    ): Boolean {

        val current =
            _state.value

        if (
            enabled &&
            (
                    !current.configured ||
                            !current.enabled
                    )
        ) {

            return false
        }

        preferences
            .edit()
            .putBoolean(
                KEY_BIOMETRIC_ENABLED,
                enabled
            )
            .apply()

        _state.value =
            current.copy(
                biometricEnabled =
                    enabled
            )

        return true
    }

    fun lockIfEnabled() {

        val current =
            _state.value

        if (
            current.enabled &&
            current.configured
        ) {

            _state.value =
                current.copy(
                    locked =
                        true
                )
        }
    }

    fun changePin(
        currentPin: String,
        newPin: String
    ): Boolean {

        if (
            !verifyPin(
                currentPin
            )
        ) {

            return false
        }

        if (
            !isPinValidFormat(
                newPin
            )
        ) {

            return false
        }

        saveNewPin(
            pin =
                newPin,
            biometricEnabled =
                _state
                    .value
                    .biometricEnabled
        )

        return true
    }

    fun resetPinAfterDeviceAuthentication(
        newPin: String
    ): Boolean {

        if (
            !isPinValidFormat(
                newPin
            )
        ) {

            return false
        }

        if (
            !_state
                .value
                .configured
        ) {

            return false
        }

        saveNewPin(
            pin =
                newPin,
            biometricEnabled =
                _state
                    .value
                    .biometricEnabled
        )

        return true
    }

    fun removeAppLock(
        currentPin: String
    ): Boolean {

        if (
            !verifyPin(
                currentPin
            )
        ) {

            return false
        }

        preferences
            .edit()
            .remove(
                KEY_SALT
            )
            .remove(
                KEY_HASH
            )
            .putBoolean(
                KEY_ENABLED,
                false
            )
            .putBoolean(
                KEY_BIOMETRIC_ENABLED,
                false
            )
            .apply()

        _state.value =
            AppLockState(
                configured =
                    false,
                enabled =
                    false,
                locked =
                    false,
                biometricEnabled =
                    false
            )

        return true
    }

    private fun saveNewPin(
        pin: String,
        biometricEnabled: Boolean
    ) {

        val salt =
            ByteArray(
                SALT_SIZE_BYTES
            ).also {

                SecureRandom()
                    .nextBytes(
                        it
                    )
            }

        val hash =
            hashPin(
                pin =
                    pin,
                salt =
                    salt
            )

        preferences
            .edit()
            .putString(
                KEY_SALT,
                Base64.encodeToString(
                    salt,
                    Base64.NO_WRAP
                )
            )
            .putString(
                KEY_HASH,
                Base64.encodeToString(
                    hash,
                    Base64.NO_WRAP
                )
            )
            .putBoolean(
                KEY_ENABLED,
                true
            )
            .putBoolean(
                KEY_BIOMETRIC_ENABLED,
                biometricEnabled
            )
            .apply()

        _state.value =
            AppLockState(
                configured =
                    true,
                enabled =
                    true,
                locked =
                    false,
                biometricEnabled =
                    biometricEnabled
            )
    }

    private fun loadInitialState():
            AppLockState {

        val hasSalt =
            !preferences
                .getString(
                    KEY_SALT,
                    null
                )
                .isNullOrBlank()

        val hasHash =
            !preferences
                .getString(
                    KEY_HASH,
                    null
                )
                .isNullOrBlank()

        val configured =
            hasSalt &&
                    hasHash

        val enabled =
            configured &&
                    preferences
                        .getBoolean(
                            KEY_ENABLED,
                            false
                        )

        val biometricEnabled =
            enabled &&
                    preferences
                        .getBoolean(
                            KEY_BIOMETRIC_ENABLED,
                            false
                        )

        return AppLockState(
            configured =
                configured,
            enabled =
                enabled,
            locked =
                enabled,
            biometricEnabled =
                biometricEnabled
        )
    }

    private fun hashPin(
        pin: String,
        salt: ByteArray
    ): ByteArray {

        val specification =
            PBEKeySpec(
                pin.toCharArray(),
                salt,
                PBKDF2_ITERATIONS,
                HASH_SIZE_BITS
            )

        return try {

            SecretKeyFactory
                .getInstance(
                    "PBKDF2WithHmacSHA256"
                )
                .generateSecret(
                    specification
                )
                .encoded

        } finally {

            specification.clearPassword()
        }
    }

    companion object {

        const val PIN_LENGTH =
            6

        private const val PREFS_NAME =
            "app_lock_security"

        private const val KEY_SALT =
            "pin_salt"

        private const val KEY_HASH =
            "pin_hash"

        private const val KEY_ENABLED =
            "app_lock_enabled"

        private const val KEY_BIOMETRIC_ENABLED =
            "biometric_unlock_enabled"

        private const val SALT_SIZE_BYTES =
            32

        private const val PBKDF2_ITERATIONS =
            120_000

        private const val HASH_SIZE_BITS =
            256
    }
}