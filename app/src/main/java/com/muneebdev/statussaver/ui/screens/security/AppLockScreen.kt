package com.muneebdev.statussaver.ui.screens.security

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.ContextWrapper
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Fingerprint
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muneebdev.statussaver.security.AppLockManager
import com.muneebdev.statussaver.security.AppLockState
import com.muneebdev.statussaver.security.BiometricUnlockHelper
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AppLockGate(
    viewModel:
    AppLockViewModel =
        hiltViewModel()
) {

    val context =
        LocalContext.current

    val activity =
        remember(
            context
        ) {

            context.findSecurityActivity()
        }

    val state by
    viewModel
        .state
        .collectAsStateWithLifecycle()

    var pin by
    remember {
        mutableStateOf(
            ""
        )
    }

    var recoveryAuthenticated by
    remember {
        mutableStateOf(
            false
        )
    }

    var automaticBiometricRequested by
    remember {
        mutableStateOf(
            false
        )
    }

    val snackbarHostState =
        remember {
            SnackbarHostState()
        }

    val deviceAuthenticationLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts
                    .StartActivityForResult()
        ) {
                result ->

            if (
                result.resultCode ==
                Activity.RESULT_OK
            ) {

                recoveryAuthenticated =
                    true

                viewModel.showMessage(
                    "Identity verified. Create a new PIN."
                )

            } else {

                viewModel.showMessage(
                    "Identity verification cancelled."
                )
            }
        }

    fun requestBiometricUnlock() {

        val currentActivity =
            activity

        if (
            currentActivity ==
            null
        ) {

            viewModel.showMessage(
                "Unable to start biometric authentication."
            )

            return
        }

        BiometricUnlockHelper.authenticate(
            activity =
                currentActivity,
            title =
                "Unlock Status Saver",
            subtitle =
                "Use your fingerprint or face",
            negativeButtonText =
                "Use PIN",
            onSuccess = {

                viewModel
                    .unlockWithBiometric()
            },
            onAuthenticationFailed = {

                viewModel.showMessage(
                    "Biometric not recognized. Try again."
                )
            },
            onError = {
                    message ->

                viewModel.showMessage(
                    message
                )
            },
            onNegative = {
                /*
                 * App Lock screen already contains
                 * the 6-digit PIN fallback.
                 */
            }
        )
    }

    LaunchedEffect(
        state.locked,
        state.biometricEnabled
    ) {

        if (
            state.locked &&
            state.biometricEnabled &&
            !automaticBiometricRequested
        ) {

            automaticBiometricRequested =
                true

            requestBiometricUnlock()
        }
    }

    BackHandler(
        enabled =
            true
    ) {
        /*
         * Locked screen cannot be bypassed
         * using the Android Back button.
         */
    }

    LaunchedEffect(
        viewModel
    ) {

        viewModel
            .messages
            .collectLatest {
                    message ->

                snackbarHostState
                    .showSnackbar(
                        message
                    )
            }
    }

    Surface(
        modifier =
            Modifier.fillMaxSize(),
        color =
            MaterialTheme
                .colorScheme
                .background
    ) {

        Box(
            modifier =
                Modifier.fillMaxSize()
        ) {

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .align(
                            Alignment.Center
                        )
                        .padding(
                            horizontal = 32.dp
                        ),
                horizontalAlignment =
                    Alignment.CenterHorizontally
            ) {

                Surface(
                    modifier =
                        Modifier.size(
                            82.dp
                        ),
                    shape =
                        MaterialTheme
                            .shapes
                            .extraLarge,
                    color =
                        MaterialTheme
                            .colorScheme
                            .primaryContainer
                ) {

                    Box(
                        contentAlignment =
                            Alignment.Center
                    ) {

                        Icon(
                            imageVector =
                                if (
                                    state.biometricEnabled
                                ) {
                                    Icons.Rounded.Fingerprint
                                } else {
                                    Icons.Rounded.Lock
                                },
                            contentDescription =
                                null,
                            modifier =
                                Modifier.size(
                                    42.dp
                                ),
                            tint =
                                MaterialTheme
                                    .colorScheme
                                    .onPrimaryContainer
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(
                            22.dp
                        )
                )

                Text(
                    text =
                        "Status Saver Locked",
                    style =
                        MaterialTheme
                            .typography
                            .headlineSmall,
                    fontWeight =
                        FontWeight.Bold
                )

                Text(
                    modifier =
                        Modifier.padding(
                            top = 8.dp
                        ),
                    text =
                        if (
                            state.biometricEnabled
                        ) {

                            "Use your fingerprint, face or 6-digit PIN to continue."

                        } else {

                            "Enter your 6-digit PIN to continue."
                        },
                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium,
                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant,
                    textAlign =
                        TextAlign.Center
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            24.dp
                        )
                )

                PinField(
                    value =
                        pin,
                    label =
                        "6-digit PIN",
                    onValueChange = {

                        pin =
                            it
                    }
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            16.dp
                        )
                )

                Button(
                    modifier =
                        Modifier.fillMaxWidth(),
                    enabled =
                        pin.length ==
                                AppLockManager
                                    .PIN_LENGTH,
                    onClick = {

                        val success =
                            viewModel.unlock(
                                pin
                            )

                        if (
                            !success
                        ) {

                            pin =
                                ""
                        }
                    }
                ) {

                    Icon(
                        imageVector =
                            Icons.Rounded.LockOpen,
                        contentDescription =
                            null
                    )

                    Text(
                        modifier =
                            Modifier.padding(
                                start = 8.dp
                            ),
                        text =
                            "Unlock with PIN"
                    )
                }

                if (
                    state.biometricEnabled
                ) {

                    Spacer(
                        modifier =
                            Modifier.height(
                                10.dp
                            )
                    )

                    FilledTonalButton(
                        modifier =
                            Modifier.fillMaxWidth(),
                        onClick = {

                            requestBiometricUnlock()
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.Rounded.Fingerprint,
                            contentDescription =
                                null
                        )

                        Text(
                            modifier =
                                Modifier.padding(
                                    start = 8.dp
                                ),
                            text =
                                "Use Fingerprint / Face"
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.height(
                            8.dp
                        )
                )

                TextButton(
                    onClick = {

                        startForgotPinRecovery(
                            context =
                                context,
                            onLaunch = {
                                    intent ->

                                deviceAuthenticationLauncher
                                    .launch(
                                        intent
                                    )
                            },
                            onUnavailable = {
                                    message ->

                                viewModel.showMessage(
                                    message
                                )
                            }
                        )
                    }
                ) {

                    Icon(
                        imageVector =
                            Icons.Rounded.RestartAlt,
                        contentDescription =
                            null
                    )

                    Text(
                        modifier =
                            Modifier.padding(
                                start = 6.dp
                            ),
                        text =
                            "Forgot PIN?"
                    )
                }
            }

            SnackbarHost(
                hostState =
                    snackbarHostState,
                modifier =
                    Modifier.align(
                        Alignment.BottomCenter
                    )
            )
        }
    }

    if (
        recoveryAuthenticated
    ) {

        RecoveryPinDialog(
            onDismiss = {

                recoveryAuthenticated =
                    false
            },
            onConfirm = {
                    newPin,
                    confirmPin ->

                val success =
                    viewModel
                        .resetPinAfterRecovery(
                            newPin =
                                newPin,
                            confirmPin =
                                confirmPin
                        )

                if (
                    success
                ) {

                    recoveryAuthenticated =
                        false
                }

                success
            }
        )
    }
}

@Composable
fun SecuritySettingsRoute(
    onBack: () -> Unit,
    onOpenVault: () -> Unit,
    viewModel:
    AppLockViewModel =
        hiltViewModel()
) {

    val context =
        LocalContext.current

    val activity =
        remember(
            context
        ) {

            context.findSecurityActivity()
        }

    val state by
    viewModel
        .state
        .collectAsStateWithLifecycle()

    val snackbarHostState =
        remember {
            SnackbarHostState()
        }

    fun requestEnableBiometric() {

        val currentActivity =
            activity

        if (
            currentActivity ==
            null
        ) {

            viewModel.showMessage(
                "Unable to start biometric authentication."
            )

            return
        }

        BiometricUnlockHelper.authenticate(
            activity =
                currentActivity,
            title =
                "Enable Biometric Unlock",
            subtitle =
                "Verify your fingerprint or face",
            negativeButtonText =
                "Cancel",
            onSuccess = {

                viewModel
                    .enableBiometricAfterAuthentication()
            },
            onAuthenticationFailed = {

                viewModel.showMessage(
                    "Biometric not recognized. Try again."
                )
            },
            onError = {
                    message ->

                viewModel.showMessage(
                    message
                )
            },
            onNegative = {
                /*
                 * User cancelled enable operation.
                 */
            }
        )
    }

    LaunchedEffect(
        viewModel
    ) {

        viewModel
            .messages
            .collectLatest {
                    message ->

                snackbarHostState
                    .showSnackbar(
                        message
                    )
            }
    }

    Box(
        modifier =
            Modifier.fillMaxSize()
    ) {

        SecuritySettingsScreen(
            state =
                state,
            onBack =
                onBack,
            onOpenVault =
                onOpenVault,
            onCreatePin =
                viewModel::createPin,
            onChangePin =
                viewModel::changePin,
            onRemoveLock =
                viewModel::removeAppLock,
            onEnableBiometric = {

                requestEnableBiometric()
            },
            onDisableBiometric =
                viewModel::disableBiometric
        )

        SnackbarHost(
            hostState =
                snackbarHostState,
            modifier =
                Modifier.align(
                    Alignment.BottomCenter
                )
        )
    }
}

@Composable
private fun SecuritySettingsScreen(
    state: AppLockState,
    onBack: () -> Unit,
    onOpenVault: () -> Unit,
    onCreatePin:
        (
        String,
        String
    ) -> Boolean,
    onChangePin:
        (
        String,
        String,
        String
    ) -> Boolean,
    onRemoveLock:
        (String) -> Boolean,
    onEnableBiometric: () -> Unit,
    onDisableBiometric: () -> Unit
) {

    var newPin by
    remember {
        mutableStateOf(
            ""
        )
    }

    var confirmPin by
    remember {
        mutableStateOf(
            ""
        )
    }

    var showChangeDialog by
    remember {
        mutableStateOf(
            false
        )
    }

    var showRemoveDialog by
    remember {
        mutableStateOf(
            false
        )
    }

    Column(
        modifier =
            Modifier.fillMaxSize()
    ) {

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 8.dp,
                        vertical = 8.dp
                    ),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            IconButton(
                onClick =
                    onBack
            ) {

                Icon(
                    imageVector =
                        Icons.Rounded.ArrowBack,
                    contentDescription =
                        "Back"
                )
            }

            Text(
                text =
                    "App Lock & Security",
                style =
                    MaterialTheme
                        .typography
                        .titleLarge,
                fontWeight =
                    FontWeight.Bold
            )
        }

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 20.dp,
                        vertical = 12.dp
                    )
        ) {

            Card(
                modifier =
                    Modifier.fillMaxWidth(),
                colors =
                    CardDefaults.cardColors(
                        containerColor =
                            if (
                                state.enabled
                            ) {

                                MaterialTheme
                                    .colorScheme
                                    .primaryContainer

                            } else {

                                MaterialTheme
                                    .colorScheme
                                    .surfaceVariant
                            }
                    )
            ) {

                Row(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                18.dp
                            ),
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Icon(
                        imageVector =
                            if (
                                state.enabled
                            ) {
                                Icons.Rounded.Lock
                            } else {
                                Icons.Rounded.LockOpen
                            },
                        contentDescription =
                            null
                    )

                    Column(
                        modifier =
                            Modifier
                                .weight(
                                    1f
                                )
                                .padding(
                                    start = 14.dp
                                )
                    ) {

                        Text(
                            text =
                                if (
                                    state.enabled
                                ) {
                                    "App Lock Enabled"
                                } else {
                                    "App Lock Disabled"
                                },
                            fontWeight =
                                FontWeight.Bold
                        )

                        Text(
                            modifier =
                                Modifier.padding(
                                    top = 3.dp
                                ),
                            text =
                                if (
                                    state.enabled
                                ) {

                                    "Status Saver locks again when you leave the app."

                                } else {

                                    "Protect Status Saver using a 6-digit PIN."
                                },
                            style =
                                MaterialTheme
                                    .typography
                                    .bodySmall
                        )
                    }
                }
            }

            Spacer(
                modifier =
                    Modifier.height(
                        24.dp
                    )
            )

            if (
                !state.configured
            ) {

                Text(
                    text =
                        "Create PIN",
                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,
                    fontWeight =
                        FontWeight.Bold
                )

                Text(
                    modifier =
                        Modifier.padding(
                            top = 4.dp,
                            bottom = 16.dp
                        ),
                    text =
                        "Choose a 6-digit PIN. The PIN itself is never stored.",
                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium,
                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )

                PinField(
                    value =
                        newPin,
                    label =
                        "New PIN",
                    onValueChange = {

                        newPin =
                            it
                    }
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            12.dp
                        )
                )

                PinField(
                    value =
                        confirmPin,
                    label =
                        "Confirm PIN",
                    onValueChange = {

                        confirmPin =
                            it
                    }
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            18.dp
                        )
                )

                Button(
                    modifier =
                        Modifier.fillMaxWidth(),
                    enabled =
                        newPin.length ==
                                AppLockManager
                                    .PIN_LENGTH &&
                                confirmPin.length ==
                                AppLockManager
                                    .PIN_LENGTH,
                    onClick = {

                        val success =
                            onCreatePin(
                                newPin,
                                confirmPin
                            )

                        if (
                            success
                        ) {

                            newPin =
                                ""

                            confirmPin =
                                ""
                        }
                    }
                ) {

                    Icon(
                        imageVector =
                            Icons.Rounded.Lock,
                        contentDescription =
                            null
                    )

                    Text(
                        modifier =
                            Modifier.padding(
                                start = 8.dp
                            ),
                        text =
                            "Enable App Lock"
                    )
                }

            } else {

                Text(
                    text =
                        "Biometric Unlock",
                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,
                    fontWeight =
                        FontWeight.Bold
                )

                Text(
                    modifier =
                        Modifier.padding(
                            top = 4.dp,
                            bottom = 12.dp
                        ),
                    text =
                        if (
                            state.biometricEnabled
                        ) {

                            "Fingerprint / face unlock is enabled. Your 6-digit PIN remains available as a backup."

                        } else {

                            "Use your phone's enrolled fingerprint or face to unlock Status Saver."
                        },
                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium,
                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )

                if (
                    state.biometricEnabled
                ) {

                    FilledTonalButton(
                        modifier =
                            Modifier.fillMaxWidth(),
                        onClick =
                            onDisableBiometric
                    ) {

                        Icon(
                            imageVector =
                                Icons.Rounded.Fingerprint,
                            contentDescription =
                                null
                        )

                        Text(
                            modifier =
                                Modifier.padding(
                                    start = 8.dp
                                ),
                            text =
                                "Disable Biometric Unlock"
                        )
                    }

                } else {

                    Button(
                        modifier =
                            Modifier.fillMaxWidth(),
                        onClick =
                            onEnableBiometric
                    ) {

                        Icon(
                            imageVector =
                                Icons.Rounded.Fingerprint,
                            contentDescription =
                                null
                        )

                        Text(
                            modifier =
                                Modifier.padding(
                                    start = 8.dp
                                ),
                            text =
                                "Enable Fingerprint / Face"
                        )
                    }
                }

                Text(
                    modifier =
                        Modifier.padding(
                            top = 7.dp
                        ),
                    text =
                        "Biometric unlock requires Android 9 or later and an enrolled biometric.",
                    style =
                        MaterialTheme
                            .typography
                            .labelSmall,
                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            26.dp
                        )
                )

                Text(
                    text =
                        "Private Vault",
                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,
                    fontWeight =
                        FontWeight.Bold
                )

                Text(
                    modifier =
                        Modifier.padding(
                            top = 4.dp,
                            bottom = 12.dp
                        ),
                    text =
                        "Keep selected photos and videos in encrypted private storage.",
                    style =
                        MaterialTheme
                            .typography
                            .bodyMedium,
                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )

                Button(
                    modifier =
                        Modifier.fillMaxWidth(),
                    onClick =
                        onOpenVault
                ) {

                    Icon(
                        imageVector =
                            Icons.Rounded.Lock,
                        contentDescription =
                            null
                    )

                    Text(
                        modifier =
                            Modifier.padding(
                                start = 8.dp
                            ),
                        text =
                            "Open Private Vault"
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(
                            26.dp
                        )
                )

                Text(
                    text =
                        "App Lock Security",
                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,
                    fontWeight =
                        FontWeight.Bold
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            12.dp
                        )
                )

                FilledTonalButton(
                    modifier =
                        Modifier.fillMaxWidth(),
                    onClick = {

                        showChangeDialog =
                            true
                    }
                ) {

                    Icon(
                        imageVector =
                            Icons.Rounded.Key,
                        contentDescription =
                            null
                    )

                    Text(
                        modifier =
                            Modifier.padding(
                                start = 8.dp
                            ),
                        text =
                            "Change PIN"
                    )
                }

                Spacer(
                    modifier =
                        Modifier.height(
                            10.dp
                        )
                )

                FilledTonalButton(
                    modifier =
                        Modifier.fillMaxWidth(),
                    onClick = {

                        showRemoveDialog =
                            true
                    }
                ) {

                    Icon(
                        imageVector =
                            Icons.Rounded.LockOpen,
                        contentDescription =
                            null
                    )

                    Text(
                        modifier =
                            Modifier.padding(
                                start = 8.dp
                            ),
                        text =
                            "Remove App Lock"
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(
                        26.dp
                    )
            )

            Text(
                text =
                    "Security note",
                fontWeight =
                    FontWeight.Bold
            )

            Text(
                modifier =
                    Modifier.padding(
                        top = 5.dp
                    ),
                text =
                    "Your App Lock PIN is stored only as a salted cryptographic hash. Biometric authentication is handled by Android. Forgot PIN recovery still requires Android device authentication. Private Vault media remains separately encrypted using Android Keystore.",
                style =
                    MaterialTheme
                        .typography
                        .bodySmall,
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
            )
        }
    }

    if (
        showChangeDialog
    ) {

        ChangePinDialog(
            onDismiss = {

                showChangeDialog =
                    false
            },
            onConfirm = {
                    currentPin,
                    newDialogPin,
                    confirmDialogPin ->

                val success =
                    onChangePin(
                        currentPin,
                        newDialogPin,
                        confirmDialogPin
                    )

                if (
                    success
                ) {

                    showChangeDialog =
                        false
                }
            }
        )
    }

    if (
        showRemoveDialog
    ) {

        RemoveLockDialog(
            onDismiss = {

                showRemoveDialog =
                    false
            },
            onConfirm = {
                    currentPin ->

                val success =
                    onRemoveLock(
                        currentPin
                    )

                if (
                    success
                ) {

                    showRemoveDialog =
                        false
                }
            }
        )
    }
}

@Composable
private fun RecoveryPinDialog(
    onDismiss: () -> Unit,
    onConfirm:
        (
        String,
        String
    ) -> Boolean
) {

    var newPin by
    remember {
        mutableStateOf(
            ""
        )
    }

    var confirmPin by
    remember {
        mutableStateOf(
            ""
        )
    }

    AlertDialog(
        onDismissRequest =
            onDismiss,
        title = {

            Text(
                "Create New PIN"
            )
        },
        text = {

            Column {

                Text(
                    text =
                        "Your identity has been verified. Create a new 6-digit App Lock PIN."
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            16.dp
                        )
                )

                PinField(
                    value =
                        newPin,
                    label =
                        "New PIN",
                    onValueChange = {

                        newPin =
                            it
                    }
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            10.dp
                        )
                )

                PinField(
                    value =
                        confirmPin,
                    label =
                        "Confirm New PIN",
                    onValueChange = {

                        confirmPin =
                            it
                    }
                )
            }
        },
        confirmButton = {

            TextButton(
                enabled =
                    newPin.length ==
                            AppLockManager
                                .PIN_LENGTH &&
                            confirmPin.length ==
                            AppLockManager
                                .PIN_LENGTH,
                onClick = {

                    onConfirm(
                        newPin,
                        confirmPin
                    )
                }
            ) {

                Text(
                    "Reset PIN"
                )
            }
        },
        dismissButton = {

            TextButton(
                onClick =
                    onDismiss
            ) {

                Text(
                    "Cancel"
                )
            }
        }
    )
}

@Composable
private fun ChangePinDialog(
    onDismiss: () -> Unit,
    onConfirm:
        (
        String,
        String,
        String
    ) -> Unit
) {

    var currentPin by
    remember {
        mutableStateOf(
            ""
        )
    }

    var newPin by
    remember {
        mutableStateOf(
            ""
        )
    }

    var confirmPin by
    remember {
        mutableStateOf(
            ""
        )
    }

    AlertDialog(
        onDismissRequest =
            onDismiss,
        title = {

            Text(
                "Change PIN"
            )
        },
        text = {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(
                        10.dp
                    )
            ) {

                PinField(
                    value =
                        currentPin,
                    label =
                        "Current PIN",
                    onValueChange = {

                        currentPin =
                            it
                    }
                )

                PinField(
                    value =
                        newPin,
                    label =
                        "New PIN",
                    onValueChange = {

                        newPin =
                            it
                    }
                )

                PinField(
                    value =
                        confirmPin,
                    label =
                        "Confirm New PIN",
                    onValueChange = {

                        confirmPin =
                            it
                    }
                )
            }
        },
        confirmButton = {

            TextButton(
                enabled =
                    currentPin.length ==
                            AppLockManager
                                .PIN_LENGTH &&
                            newPin.length ==
                            AppLockManager
                                .PIN_LENGTH &&
                            confirmPin.length ==
                            AppLockManager
                                .PIN_LENGTH,
                onClick = {

                    onConfirm(
                        currentPin,
                        newPin,
                        confirmPin
                    )
                }
            ) {

                Text(
                    "Change"
                )
            }
        },
        dismissButton = {

            TextButton(
                onClick =
                    onDismiss
            ) {

                Text(
                    "Cancel"
                )
            }
        }
    )
}

@Composable
private fun RemoveLockDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {

    var currentPin by
    remember {
        mutableStateOf(
            ""
        )
    }

    AlertDialog(
        onDismissRequest =
            onDismiss,
        title = {

            Text(
                "Remove App Lock?"
            )
        },
        text = {

            Column {

                Text(
                    text =
                        "Enter your current PIN to remove App Lock. Biometric unlock will also be disabled."
                )

                Spacer(
                    modifier =
                        Modifier.height(
                            14.dp
                        )
                )

                PinField(
                    value =
                        currentPin,
                    label =
                        "Current PIN",
                    onValueChange = {

                        currentPin =
                            it
                    }
                )
            }
        },
        confirmButton = {

            TextButton(
                enabled =
                    currentPin.length ==
                            AppLockManager
                                .PIN_LENGTH,
                onClick = {

                    onConfirm(
                        currentPin
                    )
                }
            ) {

                Text(
                    "Remove"
                )
            }
        },
        dismissButton = {

            TextButton(
                onClick =
                    onDismiss
            ) {

                Text(
                    "Cancel"
                )
            }
        }
    )
}

@Composable
private fun PinField(
    value: String,
    label: String,
    onValueChange: (String) -> Unit
) {

    OutlinedTextField(
        modifier =
            Modifier.fillMaxWidth(),
        value =
            value,
        onValueChange = {
                input ->

            val filtered =
                input
                    .filter {
                            character ->

                        character.isDigit()
                    }
                    .take(
                        AppLockManager
                            .PIN_LENGTH
                    )

            onValueChange(
                filtered
            )
        },
        label = {

            Text(
                label
            )
        },
        singleLine =
            true,
        keyboardOptions =
            KeyboardOptions(
                keyboardType =
                    KeyboardType.NumberPassword
            ),
        visualTransformation =
            PasswordVisualTransformation()
    )
}

private fun startForgotPinRecovery(
    context: Context,
    onLaunch:
        (android.content.Intent) -> Unit,
    onUnavailable:
        (String) -> Unit
) {

    val keyguardManager =
        context.getSystemService(
            Context.KEYGUARD_SERVICE
        ) as? KeyguardManager

    if (
        keyguardManager ==
        null
    ) {

        onUnavailable(
            "Device authentication is unavailable."
        )

        return
    }

    if (
        !keyguardManager
            .isDeviceSecure
    ) {

        onUnavailable(
            "Forgot PIN recovery requires a screen lock on your phone. Set a device PIN, pattern or password in Android Settings first."
        )

        return
    }

    val intent =
        keyguardManager
            .createConfirmDeviceCredentialIntent(
                "Verify it's you",
                "Confirm your phone security to reset the Status Saver PIN."
            )

    if (
        intent ==
        null
    ) {

        onUnavailable(
            "Unable to start device authentication."
        )

        return
    }

    runCatching {

        onLaunch(
            intent
        )

    }.onFailure {

        onUnavailable(
            "Unable to open device authentication."
        )
    }
}

private fun Context.findSecurityActivity():
        Activity? {

    var current =
        this

    while (
        current is
                ContextWrapper
    ) {

        if (
            current is
                    Activity
        ) {

            return current
        }

        current =
            current.baseContext
    }

    return null
}