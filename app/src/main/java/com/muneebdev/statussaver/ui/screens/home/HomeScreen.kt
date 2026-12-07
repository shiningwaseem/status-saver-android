package com.muneebdev.statussaver.ui.screens.home

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muneebdev.statussaver.domain.model.SourceType
import com.muneebdev.statussaver.domain.model.StatusMedia
import com.muneebdev.statussaver.ui.components.StatusMediaCard
import com.muneebdev.statussaver.ui.components.StatusSelectionActionBar
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@Composable
fun HomeRoute(
    onOpenStory: (
        SourceType,
        HomeMediaFilter,
        Long
    ) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {

    val uiState by
    viewModel
        .uiState
        .collectAsStateWithLifecycle()

    val context =
        LocalContext.current

    val scope =
        rememberCoroutineScope()

    val snackbarHostState =
        remember {
            SnackbarHostState()
        }

    var pendingConnectSource by
    remember {
        mutableStateOf<SourceType?>(
            null
        )
    }

    var pendingSaveMedia by
    remember {
        mutableStateOf<StatusMedia?>(
            null
        )
    }

    var showDisconnectDialog by
    remember {
        mutableStateOf(
            false
        )
    }

    BackHandler(
        enabled =
            uiState.selectionMode
    ) {

        viewModel.clearSelection()
    }

    val folderPicker =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.OpenDocumentTree()
        ) { uri ->

            val sourceType =
                pendingConnectSource

            pendingConnectSource =
                null

            if (
                uri != null &&
                sourceType != null
            ) {

                viewModel.connectFolder(
                    sourceType =
                        sourceType,
                    treeUri =
                        uri.toString()
                )
            }
        }

    val legacyWritePermissionLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.RequestPermission()
        ) { granted ->

            val media =
                pendingSaveMedia

            pendingSaveMedia =
                null

            if (
                granted &&
                media != null
            ) {

                viewModel.saveSingle(
                    media
                )

            } else if (
                !granted
            ) {

                scope.launch {

                    snackbarHostState
                        .showSnackbar(
                            "Storage permission is required to save media on Android 8 and 9."
                        )
                }
            }
        }

    fun saveMedia(
        media: StatusMedia
    ) {

        if (
            media.isSaved
        ) {

            viewModel.saveSingle(
                media
            )

            return
        }

        if (
            Build.VERSION.SDK_INT <=
            Build.VERSION_CODES.P
        ) {

            val permission =
                ContextCompat
                    .checkSelfPermission(
                        context,
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    )

            if (
                permission ==
                PackageManager.PERMISSION_GRANTED
            ) {

                viewModel.saveSingle(
                    media
                )

            } else {

                pendingSaveMedia =
                    media

                legacyWritePermissionLauncher
                    .launch(
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    )
            }

        } else {

            viewModel.saveSingle(
                media
            )
        }
    }

    LaunchedEffect(
        viewModel
    ) {

        viewModel.onScreenVisible()

        viewModel
            .messages
            .collectLatest { message ->

                snackbarHostState
                    .showSnackbar(
                        message =
                            message
                    )
            }
    }

    Box(
        modifier =
            Modifier.fillMaxSize()
    ) {

        HomeScreen(
            uiState =
                uiState,

            onSelectSource = { sourceType ->

                viewModel.selectSource(
                    sourceType
                )
            },

            onMediaFilterSelected = { filter ->

                viewModel.setMediaFilter(
                    filter
                )
            },

            onConnect = { sourceType ->

                pendingConnectSource =
                    sourceType

                folderPicker.launch(
                    viewModel
                        .getPickerInitialUri(
                            sourceType
                        )
                )
            },

            onRefresh = {

                viewModel.refresh()
            },

            onToggleSort = {

                viewModel.toggleSortOrder()
            },

            onToggleFavorite = { media ->

                viewModel.toggleFavorite(
                    media
                )
            },

            onSaveMedia = { media ->

                saveMedia(
                    media
                )
            },

            onShareMedia = { media ->

                viewModel.shareSingle(
                    media
                )
            },

            onShareWhatsApp = { media ->

                viewModel.shareToWhatsApp(
                    media
                )
            },

            onShareWhatsAppBusiness = { media ->

                viewModel.shareToWhatsAppBusiness(
                    media
                )
            },

            onOpenStory =
                onOpenStory,

            onDisconnect = {

                showDisconnectDialog =
                    true
            },

            onStartSelection = { mediaId ->

                viewModel.startSelection(
                    mediaId
                )
            },

            onToggleSelection = { mediaId ->

                viewModel.toggleSelection(
                    mediaId
                )
            },

            onSelectAll = {

                viewModel.selectAll()
            },

            onClearSelection = {

                viewModel.clearSelection()
            },

            onSaveSelected = {

                viewModel.saveSelected()
            },

            onShareSelected = {

                viewModel.shareSelected()
            },

            onFavoriteSelected = {

                viewModel.favoriteSelected()
            },

            onUnfavoriteSelected = {

                viewModel.unfavoriteSelected()
            },

            onDeleteSelectedSaved = {

                viewModel
                    .deleteSelectedSavedCopies()
            }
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

    if (
        showDisconnectDialog
    ) {

        AlertDialog(
            onDismissRequest = {

                showDisconnectDialog =
                    false
            },

            title = {

                Text(
                    text =
                        "Disconnect ${uiState.selectedSource.displayName}?"
                )
            },

            text = {

                Text(
                    text =
                        "Status Saver will stop accessing this folder. Original WhatsApp files will not be deleted."
                )
            },

            confirmButton = {

                Button(
                    onClick = {

                        viewModel
                            .disconnectSelectedSource()

                        showDisconnectDialog =
                            false
                    }
                ) {

                    Text(
                        text =
                            "Disconnect"
                    )
                }
            },

            dismissButton = {

                OutlinedButton(
                    onClick = {

                        showDisconnectDialog =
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
fun HomeScreen(
    uiState: HomeUiState,
    onSelectSource: (SourceType) -> Unit,
    onMediaFilterSelected: (HomeMediaFilter) -> Unit,
    onConnect: (SourceType) -> Unit,
    onRefresh: () -> Unit,
    onToggleSort: () -> Unit,
    onToggleFavorite: (StatusMedia) -> Unit,
    onSaveMedia: (StatusMedia) -> Unit,
    onShareMedia: (StatusMedia) -> Unit,
    onShareWhatsApp: (StatusMedia) -> Unit,
    onShareWhatsAppBusiness: (StatusMedia) -> Unit,
    onOpenStory: (
        SourceType,
        HomeMediaFilter,
        Long
    ) -> Unit,
    onDisconnect: () -> Unit,
    onStartSelection: (Long) -> Unit,
    onToggleSelection: (Long) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onSaveSelected: () -> Unit,
    onShareSelected: () -> Unit,
    onFavoriteSelected: () -> Unit,
    onUnfavoriteSelected: () -> Unit,
    onDeleteSelectedSaved: () -> Unit,
    modifier: Modifier = Modifier
) {

    val sourceTabs =
        listOf(
            SourceType.WHATSAPP,
            SourceType.WHATSAPP_BUSINESS
        )

    val selectedTabIndex =
        when (
            uiState.selectedSource
        ) {

            SourceType.WHATSAPP ->
                0

            SourceType.WHATSAPP_BUSINESS ->
                1
        }

    Column(
        modifier =
            modifier.fillMaxSize()
    ) {

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 20.dp,
                        end = 20.dp,
                        top = 16.dp
                    )
        ) {

            Text(
                text =
                    "Status Saver",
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
                    "Save & share your favorite statuses",
                style =
                    MaterialTheme
                        .typography
                        .bodyMedium,
                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
            )

            Spacer(
                modifier =
                    Modifier.height(
                        18.dp
                    )
            )
        }

        TabRow(
            selectedTabIndex =
                selectedTabIndex
        ) {

            sourceTabs
                .forEachIndexed {
                        index,
                        sourceType ->

                    Tab(
                        selected =
                            selectedTabIndex ==
                                    index,

                        onClick = {

                            onSelectSource(
                                sourceType
                            )
                        },

                        text = {

                            Text(
                                text =
                                    when (
                                        sourceType
                                    ) {

                                        SourceType.WHATSAPP ->
                                            "WhatsApp"

                                        SourceType.WHATSAPP_BUSINESS ->
                                            "WA Business"
                                    }
                            )
                        }
                    )
                }
        }

        val connection =
            uiState.selectedConnection

        if (
            connection == null
        ) {

            DisconnectedSourceContent(
                sourceType =
                    uiState.selectedSource,

                errorMessage =
                    uiState.errorMessage,

                onConnect = {

                    onConnect(
                        uiState.selectedSource
                    )
                },

                modifier =
                    Modifier.weight(
                        1f
                    )
            )

        } else {

            ConnectedSourceContent(
                uiState =
                    uiState,

                folderName =
                    connection.displayName,

                onMediaFilterSelected =
                    onMediaFilterSelected,

                onRefresh =
                    onRefresh,

                onToggleSort =
                    onToggleSort,

                onToggleFavorite =
                    onToggleFavorite,

                onSaveMedia =
                    onSaveMedia,

                onShareMedia =
                    onShareMedia,

                onShareWhatsApp =
                    onShareWhatsApp,

                onShareWhatsAppBusiness =
                    onShareWhatsAppBusiness,

                onOpenStory =
                    onOpenStory,

                onDisconnect =
                    onDisconnect,

                onStartSelection =
                    onStartSelection,

                onToggleSelection =
                    onToggleSelection,

                onSelectAll =
                    onSelectAll,

                onClearSelection =
                    onClearSelection,

                onSaveSelected =
                    onSaveSelected,

                onShareSelected =
                    onShareSelected,

                onFavoriteSelected =
                    onFavoriteSelected,

                onUnfavoriteSelected =
                    onUnfavoriteSelected,

                onDeleteSelectedSaved =
                    onDeleteSelectedSaved,

                modifier =
                    Modifier.weight(
                        1f
                    )
            )
        }
    }
}

@Composable
private fun ConnectedSourceContent(
    uiState: HomeUiState,
    folderName: String,
    onMediaFilterSelected: (HomeMediaFilter) -> Unit,
    onRefresh: () -> Unit,
    onToggleSort: () -> Unit,
    onToggleFavorite: (StatusMedia) -> Unit,
    onSaveMedia: (StatusMedia) -> Unit,
    onShareMedia: (StatusMedia) -> Unit,
    onShareWhatsApp: (StatusMedia) -> Unit,
    onShareWhatsAppBusiness: (StatusMedia) -> Unit,
    onOpenStory: (
        SourceType,
        HomeMediaFilter,
        Long
    ) -> Unit,
    onDisconnect: () -> Unit,
    onStartSelection: (Long) -> Unit,
    onToggleSelection: (Long) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onSaveSelected: () -> Unit,
    onShareSelected: () -> Unit,
    onFavoriteSelected: () -> Unit,
    onUnfavoriteSelected: () -> Unit,
    onDeleteSelectedSaved: () -> Unit,
    modifier: Modifier = Modifier
) {

    var overflowExpanded by
    remember(
        uiState.selectedSource
    ) {
        mutableStateOf(
            false
        )
    }

    val selectedStatuses =
        uiState.selectedStatuses

    Column(
        modifier =
            modifier.fillMaxWidth()
    ) {

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = 16.dp,
                        vertical = 10.dp
                    ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Icon(
                imageVector =
                    Icons.Rounded.CheckCircle,
                contentDescription =
                    "Connected",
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
                            start = 10.dp
                        )
            ) {

                Text(
                    text =
                        "Connected",
                    style =
                        MaterialTheme
                            .typography
                            .titleSmall,
                    fontWeight =
                        FontWeight.SemiBold
                )

                Text(
                    text =
                        folderName,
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

            if (
                !uiState.selectionMode
            ) {

                Box {

                    IconButton(
                        onClick = {

                            overflowExpanded =
                                true
                        }
                    ) {

                        Icon(
                            imageVector =
                                Icons.Rounded.MoreVert,
                            contentDescription =
                                "More options"
                        )
                    }

                    DropdownMenu(
                        expanded =
                            overflowExpanded,

                        onDismissRequest = {

                            overflowExpanded =
                                false
                        }
                    ) {

                        DropdownMenuItem(
                            text = {

                                Text(
                                    text =
                                        "Disconnect"
                                )
                            },

                            onClick = {

                                overflowExpanded =
                                    false

                                onDisconnect()
                            }
                        )
                    }
                }
            }
        }

        if (
            uiState.selectionMode
        ) {

            StatusSelectionActionBar(
                selectedCount =
                    uiState
                        .selectedIds
                        .size,

                totalCount =
                    uiState
                        .statuses
                        .size,

                canSave =
                    selectedStatuses.any {
                            media ->

                        !media.isSaved
                    },

                canFavorite =
                    selectedStatuses.any {
                            media ->

                        !media.isFavorite
                    },

                canUnfavorite =
                    selectedStatuses.any {
                            media ->

                        media.isFavorite
                    },

                canDeleteSaved =
                    selectedStatuses.any {
                            media ->

                        media.isSaved &&
                                !media.savedUri
                                    .isNullOrBlank()
                    },

                onSelectAll =
                    onSelectAll,

                onClear =
                    onClearSelection,

                onSave =
                    onSaveSelected,

                onShare =
                    onShareSelected,

                onFavorite =
                    onFavoriteSelected,

                onUnfavorite =
                    onUnfavoriteSelected,

                onDeleteSaved =
                    onDeleteSelectedSaved
            )

        } else {

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 14.dp,
                            vertical = 4.dp
                        ),

                horizontalArrangement =
                    Arrangement.spacedBy(
                        10.dp
                    )
            ) {

                FilledTonalButton(
                    onClick =
                        onRefresh,

                    enabled =
                        !uiState.isRefreshing,

                    modifier =
                        Modifier.weight(
                            1f
                        )
                ) {

                    if (
                        uiState.isRefreshing
                    ) {

                        CircularProgressIndicator(
                            modifier =
                                Modifier
                                    .height(
                                        18.dp
                                    ),
                            strokeWidth =
                                2.dp
                        )

                    } else {

                        Icon(
                            imageVector =
                                Icons.Rounded.Refresh,
                            contentDescription =
                                null
                        )
                    }

                    Text(
                        modifier =
                            Modifier.padding(
                                start = 6.dp
                            ),

                        text =
                            if (
                                uiState.isRefreshing
                            ) {
                                "Refreshing"
                            } else {
                                "Refresh"
                            }
                    )
                }

                OutlinedButton(
                    onClick =
                        onToggleSort,

                    modifier =
                        Modifier.weight(
                            1f
                        )
                ) {

                    Icon(
                        imageVector =
                            Icons.Rounded.Sort,
                        contentDescription =
                            null
                    )

                    Text(
                        modifier =
                            Modifier.padding(
                                start = 6.dp
                            ),

                        text =
                            uiState
                                .sortOrder
                                .displayName
                    )
                }
            }

            Spacer(
                modifier =
                    Modifier.height(
                        8.dp
                    )
            )

            TabRow(
                selectedTabIndex =
                    uiState
                        .mediaFilter
                        .ordinal
            ) {

                HomeMediaFilter
                    .entries
                    .forEach { filter ->

                        Tab(
                            selected =
                                uiState.mediaFilter ==
                                        filter,

                            onClick = {

                                onMediaFilterSelected(
                                    filter
                                )
                            },

                            text = {

                                Text(
                                    text =
                                        if (
                                            filter ==
                                            HomeMediaFilter.NEW
                                        ) {

                                            "New (${uiState.newStatusCount})"

                                        } else {

                                            filter.displayName
                                        },

                                    fontWeight =
                                        if (
                                            uiState.mediaFilter ==
                                            filter
                                        ) {
                                            FontWeight.SemiBold
                                        } else {
                                            FontWeight.Normal
                                        }
                                )
                            }
                        )
                    }
            }
        }

        Text(
            modifier =
                Modifier.padding(
                    start = 18.dp,
                    end = 18.dp,
                    top = 10.dp,
                    bottom = 8.dp
                ),

            text =
                when (
                    uiState.mediaFilter
                ) {

                    HomeMediaFilter.NEW ->
                        "${uiState.statuses.size} new statuses"

                    else ->
                        "${uiState.statuses.size} statuses"
                },

            style =
                MaterialTheme
                    .typography
                    .labelLarge,

            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant
        )

        when {

            uiState.isRefreshing &&
                    uiState.statuses.isEmpty() -> {

                Box(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(
                                1f
                            ),

                    contentAlignment =
                        Alignment.Center
                ) {

                    CircularProgressIndicator()
                }
            }

            uiState.errorMessage != null &&
                    uiState.statuses.isEmpty() -> {

                StatusErrorState(
                    message =
                        uiState.errorMessage,

                    onRetry =
                        onRefresh,

                    modifier =
                        Modifier.weight(
                            1f
                        )
                )
            }

            uiState.statuses.isEmpty() -> {

                EmptyStatusState(
                    filter =
                        uiState.mediaFilter,

                    onRefresh =
                        onRefresh,

                    modifier =
                        Modifier.weight(
                            1f
                        )
                )
            }

            else -> {

                LazyVerticalGrid(
                    columns =
                        GridCells.Fixed(
                            uiState
                                .gridSize
                                .coerceIn(
                                    2,
                                    3
                                )
                        ),

                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .weight(
                                1f
                            ),

                    contentPadding =
                        PaddingValues(
                            start = 14.dp,
                            end = 14.dp,
                            top = 6.dp,
                            bottom = 22.dp
                        ),

                    horizontalArrangement =
                        Arrangement.spacedBy(
                            12.dp
                        ),

                    verticalArrangement =
                        Arrangement.spacedBy(
                            12.dp
                        )
                ) {

                    items(
                        items =
                            uiState.statuses,

                        key = {
                                media ->

                            media.uri
                        }
                    ) { media ->

                        val isSelected =
                            media.id in
                                    uiState.selectedIds

                        val isSaving =
                            media.id in
                                    uiState.savingIds

                        StatusMediaCard(
                            media =
                                media,

                            selectionMode =
                                uiState.selectionMode,

                            isSelected =
                                isSelected,

                            isSaving =
                                isSaving,

                            showNewBadge =
                                uiState.mediaFilter ==
                                        HomeMediaFilter.NEW,

                            onToggleFavorite = {

                                onToggleFavorite(
                                    media
                                )
                            },

                            onSave = {

                                onSaveMedia(
                                    media
                                )
                            },

                            onShare = {

                                onShareMedia(
                                    media
                                )
                            },

                            onShareWhatsApp = {

                                onShareWhatsApp(
                                    media
                                )
                            },

                            onShareWhatsAppBusiness = {

                                onShareWhatsAppBusiness(
                                    media
                                )
                            },

                            onLongClick = {

                                onStartSelection(
                                    media.id
                                )
                            },

                            onClick = {

                                if (
                                    uiState.selectionMode
                                ) {

                                    onToggleSelection(
                                        media.id
                                    )

                                } else {

                                    onOpenStory(
                                        uiState.selectedSource,
                                        uiState.mediaFilter,
                                        media.id
                                    )
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DisconnectedSourceContent(
    sourceType: SourceType,
    errorMessage: String?,
    onConnect: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(
                    28.dp
                ),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center
    ) {

        Icon(
            imageVector =
                if (
                    errorMessage != null
                ) {
                    Icons.Rounded.FolderOff
                } else {
                    Icons.Rounded.PhotoLibrary
                },

            contentDescription =
                null,

            tint =
                if (
                    errorMessage != null
                ) {
                    MaterialTheme
                        .colorScheme
                        .error
                } else {
                    MaterialTheme
                        .colorScheme
                        .primary
                }
        )

        Spacer(
            modifier =
                Modifier.height(
                    16.dp
                )
        )

        Text(
            text =
                if (
                    errorMessage != null
                ) {
                    "Reconnect Folder"
                } else {
                    "No Status Folder Connected"
                },

            style =
                MaterialTheme
                    .typography
                    .titleLarge,

            fontWeight =
                FontWeight.Bold,

            textAlign =
                TextAlign.Center
        )

        Spacer(
            modifier =
                Modifier.height(
                    8.dp
                )
        )

        Text(
            text =
                errorMessage
                    ?: "Connect ${sourceType.displayName} to view available status photos and videos.",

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
                    22.dp
                )
        )

        Button(
            onClick =
                onConnect
        ) {

            Text(
                text =
                    if (
                        errorMessage != null
                    ) {

                        "Reconnect Folder"

                    } else {

                        when (
                            sourceType
                        ) {

                            SourceType.WHATSAPP ->
                                "Connect WhatsApp"

                            SourceType.WHATSAPP_BUSINESS ->
                                "Connect WA Business"
                        }
                    }
            )
        }
    }
}

@Composable
private fun EmptyStatusState(
    filter: HomeMediaFilter,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(
                    28.dp
                ),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center
    ) {

        Icon(
            imageVector =
                Icons.Rounded.PhotoLibrary,
            contentDescription =
                null,
            tint =
                MaterialTheme
                    .colorScheme
                    .primary
        )

        Spacer(
            modifier =
                Modifier.height(
                    14.dp
                )
        )

        Text(
            text =
                when (
                    filter
                ) {

                    HomeMediaFilter.ALL ->
                        "No Status Media Found"

                    HomeMediaFilter.IMAGES ->
                        "No Images Found"

                    HomeMediaFilter.VIDEOS ->
                        "No Videos Found"

                    HomeMediaFilter.NEW ->
                        "You're All Caught Up"
                },

            style =
                MaterialTheme
                    .typography
                    .titleLarge,

            fontWeight =
                FontWeight.Bold,

            textAlign =
                TextAlign.Center
        )

        Spacer(
            modifier =
                Modifier.height(
                    8.dp
                )
        )

        Text(
            text =
                if (
                    filter ==
                    HomeMediaFilter.NEW
                ) {

                    "There are no unseen statuses right now. New statuses will appear here."

                } else {

                    "Open statuses in WhatsApp first, then return here and refresh."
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
                    18.dp
                )
        )

        FilledTonalButton(
            onClick =
                onRefresh
        ) {

            Icon(
                imageVector =
                    Icons.Rounded.Refresh,
                contentDescription =
                    null
            )

            Text(
                modifier =
                    Modifier.padding(
                        start = 8.dp
                    ),
                text =
                    "Refresh"
            )
        }
    }
}

@Composable
private fun StatusErrorState(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(
                    28.dp
                ),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center
    ) {

        Icon(
            imageVector =
                Icons.Rounded.FolderOff,
            contentDescription =
                null,
            tint =
                MaterialTheme
                    .colorScheme
                    .error
        )

        Spacer(
            modifier =
                Modifier.height(
                    14.dp
                )
        )

        Text(
            text =
                "Unable to Refresh",

            style =
                MaterialTheme
                    .typography
                    .titleLarge,

            fontWeight =
                FontWeight.Bold,

            textAlign =
                TextAlign.Center
        )

        Spacer(
            modifier =
                Modifier.height(
                    8.dp
                )
        )

        Text(
            text =
                message,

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
                    18.dp
                )
        )

        FilledTonalButton(
            onClick =
                onRetry
        ) {

            Text(
                text =
                    "Try Again"
            )
        }
    }
}