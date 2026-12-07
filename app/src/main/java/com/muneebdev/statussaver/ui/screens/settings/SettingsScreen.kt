package com.muneebdev.statussaver.ui.screens.settings

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.RateReview
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muneebdev.statussaver.domain.model.SortOrder
import com.muneebdev.statussaver.domain.model.SourceType
import com.muneebdev.statussaver.domain.model.ThemeMode
import com.muneebdev.statussaver.notification.NewStatusNotificationHelper
import com.muneebdev.statussaver.notification.NewStatusNotificationScheduler
import com.muneebdev.statussaver.ui.components.SectionHeader
import com.muneebdev.statussaver.ui.screens.info.InfoPageType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

@Composable
fun SettingsRoute(
    onOpenInfo: (InfoPageType) -> Unit,
    onReplayTutorial: () -> Unit,
    onOpenStorage: () -> Unit,
    onOpenSecurity: () -> Unit,
    onOpenPremium: () -> Unit,
    privacyOptionsRequired: Boolean,
    onOpenPrivacyChoices: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {

    val uiState by
    viewModel
        .uiState
        .collectAsStateWithLifecycle()

    SettingsScreen(
        uiState = uiState,

        onThemeChanged = { themeMode ->

            viewModel.setThemeMode(
                themeMode
            )
        },

        onGridSizeChanged = { gridSize ->

            viewModel.setGridSize(
                gridSize
            )
        },

        onSortOrderChanged = { sortOrder ->

            viewModel.setSortOrder(
                sortOrder
            )
        },

        onAutoRefreshChanged = { enabled ->

            viewModel.setAutoRefresh(
                enabled
            )
        },

        onReplayTutorial =
            onReplayTutorial,

        onOpenInfo =
            onOpenInfo,

        onOpenStorage =
            onOpenStorage,

        onOpenSecurity =
            onOpenSecurity,

        onOpenPremium =
            onOpenPremium,

        privacyOptionsRequired =
            privacyOptionsRequired,

        onOpenPrivacyChoices =
            onOpenPrivacyChoices
    )
}

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onThemeChanged: (ThemeMode) -> Unit,
    onGridSizeChanged: (Int) -> Unit,
    onSortOrderChanged: (SortOrder) -> Unit,
    onAutoRefreshChanged: (Boolean) -> Unit,
    onReplayTutorial: () -> Unit,
    onOpenInfo: (InfoPageType) -> Unit,
    onOpenStorage: () -> Unit,
    onOpenSecurity: () -> Unit,
    onOpenPremium: () -> Unit,
    privacyOptionsRequired: Boolean,
    onOpenPrivacyChoices: () -> Unit,
    modifier: Modifier = Modifier
) {

    val context =
        LocalContext.current

    val scope =
        rememberCoroutineScope()

    val snackbarHostState =
        remember {
            SnackbarHostState()
        }

    var cacheSizeBytes by
    remember {
        mutableLongStateOf(
            0L
        )
    }

    var notificationsAllowed by
    remember {
        mutableStateOf(
            NewStatusNotificationHelper
                .canShowNotifications(
                    context
                )
        )
    }

    var showThemeDialog by
    remember {
        mutableStateOf(
            false
        )
    }

    var showGridDialog by
    remember {
        mutableStateOf(
            false
        )
    }

    var showSortDialog by
    remember {
        mutableStateOf(
            false
        )
    }

    var showClearCacheDialog by
    remember {
        mutableStateOf(
            false
        )
    }

    val notificationPermissionLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts
                    .RequestPermission()
        ) { granted ->

            notificationsAllowed =
                granted

            if (
                granted
            ) {

                NewStatusNotificationScheduler
                    .schedule(
                        context
                    )

                scope.launch {

                    snackbarHostState
                        .showSnackbar(
                            "New status notifications enabled."
                        )
                }

            } else {

                scope.launch {

                    snackbarHostState
                        .showSnackbar(
                            "Notification permission was not granted."
                        )
                }
            }
        }

    LaunchedEffect(
        Unit
    ) {

        cacheSizeBytes =
            withContext(
                Dispatchers.IO
            ) {

                calculateAppCacheSize(
                    context
                )
            }

        notificationsAllowed =
            NewStatusNotificationHelper
                .canShowNotifications(
                    context
                )
    }

    Box(
        modifier =
            modifier.fillMaxSize()
    ) {

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .verticalScroll(
                        rememberScrollState()
                    )
                    .padding(
                        horizontal = 20.dp,
                        vertical = 16.dp
                    )
        ) {

            Text(
                text =
                    "Settings",
                style =
                    MaterialTheme
                        .typography
                        .headlineMedium,
                fontWeight =
                    FontWeight.Bold
            )

            Text(
                modifier =
                    Modifier.padding(
                        top = 4.dp
                    ),
                text =
                    "Manage Status Saver preferences",
                style =
                    MaterialTheme
                        .typography
                        .bodyLarge,
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
            )

            Spacer(
                modifier =
                    Modifier.height(
                        24.dp
                    )
            )

            SectionHeader(
                title =
                    "Storage",
                subtitle =
                    "Connected folders, saved media, Vault storage and temporary cache"
            )

            FolderStatusRow(
                icon =
                    Icons.Rounded.Smartphone,
                title =
                    "WhatsApp",
                folderName =
                    uiState
                        .connectionFor(
                            SourceType.WHATSAPP
                        )
                        ?.displayName
            )

            FolderStatusRow(
                icon =
                    Icons.Rounded.Business,
                title =
                    "WA Business",
                folderName =
                    uiState
                        .connectionFor(
                            SourceType.WHATSAPP_BUSINESS
                        )
                        ?.displayName
            )

            SettingsActionRow(
                icon =
                    Icons.Rounded.Storage,
                title =
                    "Manage Storage",
                subtitle =
                    "Saved media, large files, cache size and automatic cleanup",
                onClick =
                    onOpenStorage
            )

            SettingsActionRow(
                icon =
                    Icons.Rounded.DeleteSweep,
                title =
                    "Clear Cache",
                subtitle =
                    "Temporary preview/share files · ${formatCacheSize(cacheSizeBytes)}",
                onClick = {

                    showClearCacheDialog =
                        true
                }
            )

            Spacer(
                modifier =
                    Modifier.height(
                        22.dp
                    )
            )

            SectionHeader(
                title =
                    "Security",
                subtitle =
                    "App Lock, biometrics, Private Vault and permission information"
            )

            SettingsActionRow(
                icon =
                    Icons.Rounded.Lock,
                title =
                    "App Lock & Private Vault",
                subtitle =
                    "6-digit PIN, fingerprint/face unlock and encrypted private media",
                onClick =
                    onOpenSecurity
            )

            SettingsActionRow(
                icon =
                    Icons.Rounded.Security,
                title =
                    "Permissions",
                subtitle =
                    "Folder access, notifications, biometrics, storage and privacy",
                onClick = {

                    onOpenInfo(
                        InfoPageType.PERMISSIONS
                    )
                }
            )

            Spacer(
                modifier =
                    Modifier.height(
                        22.dp
                    )
            )

            SectionHeader(
                title =
                    "Notifications"
            )

            SettingsActionRow(
                icon =
                    Icons.Rounded.NotificationsActive,
                title =
                    "New Status Notifications",
                subtitle =
                    notificationStatusText(
                        context =
                            context,
                        allowed =
                            notificationsAllowed
                    ),
                onClick = {

                    when {

                        Build.VERSION.SDK_INT <
                                Build.VERSION_CODES.TIRAMISU -> {

                            notificationsAllowed =
                                NewStatusNotificationHelper
                                    .canShowNotifications(
                                        context
                                    )

                            if (
                                notificationsAllowed
                            ) {

                                scope.launch {

                                    snackbarHostState
                                        .showSnackbar(
                                            "Notifications are enabled. Background checks run approximately every 15 minutes."
                                        )
                                }

                            } else {

                                openAppNotificationSettings(
                                    context
                                )
                            }
                        }

                        notificationsAllowed -> {

                            openAppNotificationSettings(
                                context
                            )
                        }

                        ContextCompat
                            .checkSelfPermission(
                                context,
                                Manifest.permission.POST_NOTIFICATIONS
                            ) !=
                                PackageManager.PERMISSION_GRANTED -> {

                            notificationPermissionLauncher
                                .launch(
                                    Manifest.permission.POST_NOTIFICATIONS
                                )
                        }

                        else -> {

                            openAppNotificationSettings(
                                context
                            )
                        }
                    }
                }
            )

            Spacer(
                modifier =
                    Modifier.height(
                        22.dp
                    )
            )

            SectionHeader(
                title =
                    "Appearance & Display"
            )

            SettingsActionRow(
                icon =
                    Icons.Rounded.DarkMode,
                title =
                    "Theme",
                subtitle =
                    uiState
                        .settings
                        .themeMode
                        .displayName,
                onClick = {

                    showThemeDialog =
                        true
                }
            )

            SettingsActionRow(
                icon =
                    Icons.Rounded.GridView,
                title =
                    "Grid Size",
                subtitle =
                    "${uiState.settings.gridSize.coerceIn(2, 3)} columns",
                onClick = {

                    showGridDialog =
                        true
                }
            )

            SettingsActionRow(
                icon =
                    Icons.Rounded.Sort,
                title =
                    "Default Sort",
                subtitle =
                    uiState
                        .settings
                        .sortOrder
                        .displayName,
                onClick = {

                    showSortDialog =
                        true
                }
            )

            SettingsSwitchRow(
                icon =
                    Icons.Rounded.Refresh,
                title =
                    "Auto Refresh",
                subtitle =
                    "Automatically refresh a connected status source",
                checked =
                    uiState
                        .settings
                        .autoRefresh,
                onCheckedChange =
                    onAutoRefreshChanged
            )

            Spacer(
                modifier =
                    Modifier.height(
                        22.dp
                    )
            )

            SectionHeader(
                title =
                    "Help & Information"
            )

            SettingsActionRow(
                icon =
                    Icons.Rounded.HelpOutline,
                title =
                    "How It Works",
                subtitle =
                    "Complete guide to statuses, saving, Stories and Private Vault",
                onClick = {

                    onOpenInfo(
                        InfoPageType.HOW_IT_WORKS
                    )
                }
            )

            SettingsActionRow(
                icon =
                    Icons.Rounded.Star,
                title =
                    "FAQs",
                subtitle =
                    "Answers about storage, security, Vault and privacy",
                onClick = {

                    onOpenInfo(
                        InfoPageType.FAQS
                    )
                }
            )

            SettingsActionRow(
                icon =
                    Icons.Rounded.Info,
                title =
                    "About App",
                subtitle =
                    "Current features and app information",
                onClick = {

                    onOpenInfo(
                        InfoPageType.ABOUT
                    )
                }
            )

            SettingsActionRow(
                icon =
                    Icons.Rounded.Policy,
                title =
                    "Privacy & Terms",
                subtitle =
                    "Privacy, encrypted storage, data handling and Terms of Use",
                onClick = {

                    onOpenInfo(
                        InfoPageType.PRIVACY_TERMS
                    )
                }
            )

            /*
             * Google UMP requires a visible
             * privacy-options entry point only
             * when the SDK reports REQUIRED.
             */
            if (
                privacyOptionsRequired
            ) {

                SettingsActionRow(
                    icon =
                        Icons.Rounded.Policy,
                    title =
                        "Privacy Choices",
                    subtitle =
                        "Manage advertising consent and privacy choices",
                    onClick =
                        onOpenPrivacyChoices
                )
            }

            Spacer(
                modifier =
                    Modifier.height(
                        22.dp
                    )
            )

            SectionHeader(
                title =
                    "Support Status Saver"
            )

            SettingsActionRow(
                icon =
                    Icons.Rounded.RateReview,
                title =
                    "Rate App",
                subtitle =
                    "Rate Status Saver on Google Play",
                onClick = {

                    val opened =
                        openRateApp(
                            context
                        )

                    if (
                        !opened
                    ) {

                        scope.launch {

                            snackbarHostState
                                .showSnackbar(
                                    "Unable to open the Play Store."
                                )
                        }
                    }
                }
            )

            SettingsActionRow(
                icon =
                    Icons.Rounded.Share,
                title =
                    "Share App",
                subtitle =
                    "Share Status Saver with friends",
                onClick = {

                    val shared =
                        shareApp(
                            context
                        )

                    if (
                        !shared
                    ) {

                        scope.launch {

                            snackbarHostState
                                .showSnackbar(
                                    "Unable to open the share menu."
                                )
                        }
                    }
                }
            )

            Spacer(
                modifier =
                    Modifier.height(
                        22.dp
                    )
            )

            SectionHeader(
                title =
                    "Premium"
            )

            SettingsActionRow(
                icon =
                    Icons.Rounded.WorkspacePremium,
                title =
                    "Remove Ads",
                subtitle =
                    "Lifetime Premium · one-time purchase",
                onClick =
                    onOpenPremium
            )

            SettingsActionRow(
                icon =
                    Icons.Rounded.Restore,
                title =
                    "Restore Purchase",
                subtitle =
                    "Restore Premium from Google Play",
                onClick =
                    onOpenPremium
            )

            Spacer(
                modifier =
                    Modifier.height(
                        22.dp
                    )
            )

            SectionHeader(
                title =
                    "Tutorial"
            )

            SettingsActionRow(
                icon =
                    Icons.Rounded.Refresh,
                title =
                    "Replay Tutorial",
                subtitle =
                    "View the app tour again",
                onClick =
                    onReplayTutorial
            )

            Spacer(
                modifier =
                    Modifier.height(
                        28.dp
                    )
            )

            Text(
                text =
                    "Status Saver – Save & Share",
                style =
                    MaterialTheme
                        .typography
                        .bodySmall,
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
            )

            Text(
                modifier =
                    Modifier.padding(
                        top = 3.dp
                    ),
                text =
                    "Version 1.0.0",
                style =
                    MaterialTheme
                        .typography
                        .bodySmall,
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
            )

            Spacer(
                modifier =
                    Modifier.height(
                        30.dp
                    )
            )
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

    if (
        showThemeDialog
    ) {

        ThemeSelectionDialog(
            selected =
                uiState
                    .settings
                    .themeMode,
            onSelected = { themeMode ->

                onThemeChanged(
                    themeMode
                )

                showThemeDialog =
                    false
            },
            onDismiss = {

                showThemeDialog =
                    false
            }
        )
    }

    if (
        showGridDialog
    ) {

        GridSizeDialog(
            selected =
                uiState
                    .settings
                    .gridSize,
            onSelected = { gridSize ->

                onGridSizeChanged(
                    gridSize
                )

                showGridDialog =
                    false
            },
            onDismiss = {

                showGridDialog =
                    false
            }
        )
    }

    if (
        showSortDialog
    ) {

        SortSelectionDialog(
            selected =
                uiState
                    .settings
                    .sortOrder,
            onSelected = { sortOrder ->

                onSortOrderChanged(
                    sortOrder
                )

                showSortDialog =
                    false
            },
            onDismiss = {

                showSortDialog =
                    false
            }
        )
    }

    if (
        showClearCacheDialog
    ) {

        AlertDialog(
            onDismissRequest = {

                showClearCacheDialog =
                    false
            },
            title = {

                Text(
                    text =
                        "Clear App Cache?"
                )
            },
            text = {

                Text(
                    text =
                        "Current cache: ${formatCacheSize(cacheSizeBytes)}\n\nThis removes temporary cached files, including temporary Vault preview/share files that are currently eligible for deletion. Saved statuses, Favorites, encrypted Private Vault items, settings and connected WhatsApp folders are not intentionally deleted."
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        showClearCacheDialog =
                            false

                        scope.launch {

                            val success =
                                withContext(
                                    Dispatchers.IO
                                ) {

                                    clearAppCache(
                                        context
                                    )
                                }

                            if (
                                success
                            ) {

                                cacheSizeBytes =
                                    0L

                            } else {

                                cacheSizeBytes =
                                    withContext(
                                        Dispatchers.IO
                                    ) {

                                        calculateAppCacheSize(
                                            context
                                        )
                                    }
                            }

                            snackbarHostState
                                .showSnackbar(
                                    if (
                                        success
                                    ) {

                                        "Cache cleared successfully."

                                    } else {

                                        "Some cache files could not be removed."
                                    }
                                )
                        }
                    }
                ) {

                    Text(
                        text =
                            "Clear Cache"
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {

                        showClearCacheDialog =
                            false
                    }
                ) {

                    Text(
                        text =
                            "Cancel"
                    )
                }
            }
        )
    }
}

@Composable
private fun ThemeSelectionDialog(
    selected: ThemeMode,
    onSelected: (ThemeMode) -> Unit,
    onDismiss: () -> Unit
) {

    AlertDialog(
        onDismissRequest =
            onDismiss,
        title = {

            Text(
                text =
                    "Choose Theme"
            )
        },
        text = {

            Column {

                ThemeMode.entries
                    .forEach { themeMode ->

                        SelectionRow(
                            title =
                                themeMode.displayName,
                            selected =
                                selected ==
                                        themeMode,
                            onClick = {

                                onSelected(
                                    themeMode
                                )
                            }
                        )
                    }
            }
        },
        confirmButton = {

            TextButton(
                onClick =
                    onDismiss
            ) {

                Text(
                    text =
                        "Close"
                )
            }
        }
    )
}

@Composable
private fun GridSizeDialog(
    selected: Int,
    onSelected: (Int) -> Unit,
    onDismiss: () -> Unit
) {

    AlertDialog(
        onDismissRequest =
            onDismiss,
        title = {

            Text(
                text =
                    "Grid Size"
            )
        },
        text = {

            Column {

                SelectionRow(
                    title =
                        "2 columns",
                    selected =
                        selected == 2,
                    onClick = {

                        onSelected(
                            2
                        )
                    }
                )

                SelectionRow(
                    title =
                        "3 columns",
                    selected =
                        selected == 3,
                    onClick = {

                        onSelected(
                            3
                        )
                    }
                )
            }
        },
        confirmButton = {

            TextButton(
                onClick =
                    onDismiss
            ) {

                Text(
                    text =
                        "Close"
                )
            }
        }
    )
}

@Composable
private fun SortSelectionDialog(
    selected: SortOrder,
    onSelected: (SortOrder) -> Unit,
    onDismiss: () -> Unit
) {

    AlertDialog(
        onDismissRequest =
            onDismiss,
        title = {

            Text(
                text =
                    "Default Sort"
            )
        },
        text = {

            Column {

                SortOrder.entries
                    .forEach { sortOrder ->

                        SelectionRow(
                            title =
                                sortOrder.displayName,
                            selected =
                                selected ==
                                        sortOrder,
                            onClick = {

                                onSelected(
                                    sortOrder
                                )
                            }
                        )
                    }
            }
        },
        confirmButton = {

            TextButton(
                onClick =
                    onDismiss
            ) {

                Text(
                    text =
                        "Close"
                )
            }
        }
    )
}

@Composable
private fun SelectionRow(
    title: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(
                    onClick =
                        onClick
                )
                .padding(
                    vertical = 8.dp
                ),
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        RadioButton(
            selected =
                selected,
            onClick =
                onClick
        )

        Text(
            modifier =
                Modifier.padding(
                    start = 8.dp
                ),
            text =
                title
        )
    }
}

@Composable
private fun FolderStatusRow(
    icon: ImageVector,
    title: String,
    folderName: String?
) {

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 14.dp
                ),
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Icon(
            imageVector =
                icon,
            contentDescription =
                null,
            tint =
                MaterialTheme
                    .colorScheme
                    .primary
        )

        Column(
            modifier =
                Modifier
                    .weight(
                        1f
                    )
                    .padding(
                        start = 16.dp
                    )
        ) {

            Text(
                text =
                    title,
                style =
                    MaterialTheme
                        .typography
                        .titleMedium
            )

            Text(
                modifier =
                    Modifier.padding(
                        top = 2.dp
                    ),
                text =
                    if (
                        folderName != null
                    ) {

                        "Connected · $folderName"

                    } else {

                        "Not connected"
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
        }
    }

    HorizontalDivider(
        color =
            MaterialTheme
                .colorScheme
                .surfaceVariant
    )
}

@Composable
private fun SettingsActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(
                    onClick =
                        onClick
                )
                .padding(
                    vertical = 14.dp
                ),
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Icon(
            imageVector =
                icon,
            contentDescription =
                null,
            tint =
                MaterialTheme
                    .colorScheme
                    .primary
        )

        Column(
            modifier =
                Modifier
                    .weight(
                        1f
                    )
                    .padding(
                        start = 16.dp
                    )
        ) {

            Text(
                text =
                    title,
                style =
                    MaterialTheme
                        .typography
                        .titleMedium
            )

            Text(
                modifier =
                    Modifier.padding(
                        top = 2.dp
                    ),
                text =
                    subtitle,
                style =
                    MaterialTheme
                        .typography
                        .bodyMedium,
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
            )
        }
    }

    HorizontalDivider(
        color =
            MaterialTheme
                .colorScheme
                .surfaceVariant
    )
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 14.dp
                ),
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Icon(
            imageVector =
                icon,
            contentDescription =
                null,
            tint =
                MaterialTheme
                    .colorScheme
                    .primary
        )

        Column(
            modifier =
                Modifier
                    .weight(
                        1f
                    )
                    .padding(
                        start = 16.dp,
                        end = 12.dp
                    )
        ) {

            Text(
                text =
                    title,
                style =
                    MaterialTheme
                        .typography
                        .titleMedium
            )

            Text(
                modifier =
                    Modifier.padding(
                        top = 2.dp
                    ),
                text =
                    subtitle,
                style =
                    MaterialTheme
                        .typography
                        .bodyMedium,
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
            )
        }

        Switch(
            checked =
                checked,
            onCheckedChange =
                onCheckedChange
        )
    }

    HorizontalDivider(
        color =
            MaterialTheme
                .colorScheme
                .surfaceVariant
    )
}

private fun notificationStatusText(
    context: Context,
    allowed: Boolean
): String {

    return if (
        allowed
    ) {

        "Enabled · checks approximately every 15 minutes"

    } else if (
        Build.VERSION.SDK_INT >=
        Build.VERSION_CODES.TIRAMISU
    ) {

        "Tap to allow new status notifications"

    } else {

        "Notifications are disabled in Android settings"
    }
}

private fun openAppNotificationSettings(
    context: Context
) {

    runCatching {

        val intent =
            Intent(
                Settings.ACTION_APP_NOTIFICATION_SETTINGS
            ).apply {

                putExtra(
                    Settings.EXTRA_APP_PACKAGE,
                    context.packageName
                )
            }

        context.startActivity(
            intent
        )
    }
}

private fun calculateAppCacheSize(
    context: Context
): Long {

    var total =
        directorySize(
            context.cacheDir
        )

    val externalCache =
        context.externalCacheDir

    if (
        externalCache != null
    ) {

        total +=
            directorySize(
                externalCache
            )
    }

    return total
}

private fun directorySize(
    file: File
): Long {

    if (
        !file.exists()
    ) {

        return 0L
    }

    if (
        file.isFile
    ) {

        return file.length()
    }

    return file
        .listFiles()
        ?.sumOf { child ->

            directorySize(
                child
            )
        }
        ?: 0L
}

private fun formatCacheSize(
    bytes: Long
): String {

    if (
        bytes <= 0L
    ) {

        return "0 MB"
    }

    val megabytes =
        bytes.toDouble() /
                (
                        1024.0 *
                                1024.0
                        )

    return String.format(
        Locale.US,
        "%.2f MB",
        megabytes
    )
}

private fun clearAppCache(
    context: Context
): Boolean {

    return runCatching {

        context
            .cacheDir
            .listFiles()
            ?.forEach { file ->

                file.deleteRecursively()
            }

        context
            .externalCacheDir
            ?.listFiles()
            ?.forEach { file ->

                file.deleteRecursively()
            }

        true

    }.getOrDefault(
        false
    )
}

private fun openRateApp(
    context: Context
): Boolean {

    val packageName =
        context.packageName

    return try {

        val marketIntent =
            Intent(
                Intent.ACTION_VIEW,
                Uri.parse(
                    "market://details?id=$packageName"
                )
            )

        context.startActivity(
            marketIntent
        )

        true

    } catch (
        _: ActivityNotFoundException
    ) {

        try {

            val browserIntent =
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse(
                        "https://play.google.com/store/apps/details?id=$packageName"
                    )
                )

            context.startActivity(
                browserIntent
            )

            true

        } catch (
            _: Throwable
        ) {

            false
        }

    } catch (
        _: Throwable
    ) {

        false
    }
}

private fun shareApp(
    context: Context
): Boolean {

    return try {

        val packageName =
            context.packageName

        val playStoreUrl =
            "https://play.google.com/store/apps/details?id=$packageName"

        val shareText =
            """
            Try Status Saver – Save & Share.

            Save, organize and share WhatsApp status photos and videos.

            $playStoreUrl
            """.trimIndent()

        val intent =
            Intent(
                Intent.ACTION_SEND
            ).apply {

                type =
                    "text/plain"

                putExtra(
                    Intent.EXTRA_SUBJECT,
                    "Status Saver – Save & Share"
                )

                putExtra(
                    Intent.EXTRA_TEXT,
                    shareText
                )
            }

        context.startActivity(
            Intent.createChooser(
                intent,
                "Share Status Saver"
            )
        )

        true

    } catch (
        _: Throwable
    ) {

        false
    }
}