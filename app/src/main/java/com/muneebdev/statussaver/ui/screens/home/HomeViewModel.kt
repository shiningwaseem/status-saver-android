package com.muneebdev.statussaver.ui.screens.home

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muneebdev.statussaver.domain.model.FolderConnection
import com.muneebdev.statussaver.domain.model.MediaType
import com.muneebdev.statussaver.domain.model.SortOrder
import com.muneebdev.statussaver.domain.model.SourceType
import com.muneebdev.statussaver.domain.model.StatusMedia
import com.muneebdev.statussaver.domain.model.UserSettings
import com.muneebdev.statussaver.domain.repository.FolderAccessRepository
import com.muneebdev.statussaver.domain.repository.FolderRepository
import com.muneebdev.statussaver.domain.repository.SettingsRepository
import com.muneebdev.statussaver.domain.repository.StatusRepository
import com.muneebdev.statussaver.domain.usecase.ScanStatusesResult
import com.muneebdev.statussaver.domain.usecase.ScanStatusesUseCase
import com.muneebdev.statussaver.storage.DirectShareManager
import com.muneebdev.statussaver.storage.DirectShareResult
import com.muneebdev.statussaver.storage.DirectShareTarget
import com.muneebdev.statussaver.storage.MediaBulkActionManager
import com.muneebdev.statussaver.storage.SeenStatusStore
import com.muneebdev.statussaver.storage.StatusFolderInitialUri
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class HomeMediaFilter(
    val displayName: String
) {

    ALL(
        "All"
    ),

    IMAGES(
        "Images"
    ),

    VIDEOS(
        "Videos"
    ),

    NEW(
        "New"
    )
}

data class HomeUiState(
    val connections:
    Map<SourceType, FolderConnection> =
        emptyMap(),
    val selectedSource:
    SourceType =
        SourceType.WHATSAPP,
    val statuses:
    List<StatusMedia> =
        emptyList(),
    val sortOrder:
    SortOrder =
        SortOrder.NEWEST_FIRST,
    val mediaFilter:
    HomeMediaFilter =
        HomeMediaFilter.ALL,
    val newStatusCount:
    Int =
        0,
    val gridSize:
    Int =
        2,
    val autoRefresh:
    Boolean =
        true,
    val isRefreshing:
    Boolean =
        false,
    val errorMessage:
    String? =
        null,
    val selectedIds:
    Set<Long> =
        emptySet(),
    val savingIds:
    Set<Long> =
        emptySet()
) {

    fun connectionFor(
        sourceType: SourceType
    ): FolderConnection? {

        return connections[
            sourceType
        ]
    }

    val selectedConnection:
            FolderConnection?
        get() =
            connectionFor(
                selectedSource
            )

    val selectionMode:
            Boolean
        get() =
            selectedIds.isNotEmpty()

    val selectedStatuses:
            List<StatusMedia>
        get() =
            statuses.filter {
                    media ->

                media.id in
                        selectedIds
            }
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val folderRepository:
    FolderRepository,
    private val folderAccessRepository:
    FolderAccessRepository,
    private val statusRepository:
    StatusRepository,
    private val settingsRepository:
    SettingsRepository,
    private val scanStatusesUseCase:
    ScanStatusesUseCase,
    private val statusFolderInitialUri:
    StatusFolderInitialUri,
    private val bulkActionManager:
    MediaBulkActionManager,
    private val seenStatusStore:
    SeenStatusStore,
    private val directShareManager:
    DirectShareManager
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(
            HomeUiState()
        )

    val uiState =
        _uiState.asStateFlow()

    private val _messages =
        MutableSharedFlow<String>(
            extraBufferCapacity =
                2
        )

    val messages:
            Flow<String> =
        _messages.asSharedFlow()

    private var whatsappStatuses:
            List<StatusMedia> =
        emptyList()

    private var businessStatuses:
            List<StatusMedia> =
        emptyList()

    private var whatsappSeenUris:
            Set<String> =
        emptySet()

    private var businessSeenUris:
            Set<String> =
        emptySet()

    private var currentSettings =
        UserSettings()

    private var settingsLoaded =
        false

    init {

        observeSettings()
        observeFolderConnections()
        observeWhatsAppStatuses()
        observeBusinessStatuses()
        observeSeenStatuses()
        validateStoredConnections()
    }

    private fun observeSettings() {

        viewModelScope.launch {

            settingsRepository
                .observeSettings()
                .collectLatest {
                        settings ->

                    val previousAutoRefresh =
                        currentSettings
                            .autoRefresh

                    val wasLoaded =
                        settingsLoaded

                    currentSettings =
                        settings

                    _uiState.update {
                            current ->

                        current.copy(
                            sortOrder =
                                settings
                                    .sortOrder,
                            gridSize =
                                settings
                                    .gridSize
                                    .coerceIn(
                                        2,
                                        3
                                    ),
                            autoRefresh =
                                settings
                                    .autoRefresh
                        )
                    }

                    publishSelectedStatuses()

                    settingsLoaded =
                        true

                    if (
                        wasLoaded &&
                        !previousAutoRefresh &&
                        settings.autoRefresh
                    ) {

                        val source =
                            _uiState
                                .value
                                .selectedSource

                        val connection =
                            folderRepository
                                .getConnection(
                                    source
                                )

                        if (
                            connection != null
                        ) {

                            performScan(
                                source
                            )
                        }
                    }
                }
        }
    }

    private fun observeFolderConnections() {

        viewModelScope.launch {

            folderRepository
                .observeAll()
                .collectLatest {
                        connections ->

                    _uiState.update {
                            current ->

                        current.copy(
                            connections =
                                connections
                                    .associateBy {
                                            connection ->

                                        connection
                                            .sourceType
                                    }
                        )
                    }
                }
        }
    }

    private fun observeWhatsAppStatuses() {

        viewModelScope.launch {

            statusRepository
                .observeBySource(
                    SourceType.WHATSAPP
                )
                .collectLatest {
                        statuses ->

                    whatsappStatuses =
                        statuses

                    if (
                        statuses.isNotEmpty()
                    ) {

                        seenStatusStore
                            .retainKnownUris(
                                sourceType =
                                    SourceType.WHATSAPP,
                                knownUris =
                                    statuses
                                        .map {
                                                media ->

                                            media.uri
                                        }
                                        .toSet()
                            )
                    }

                    if (
                        _uiState
                            .value
                            .selectedSource ==
                        SourceType.WHATSAPP
                    ) {

                        publishSelectedStatuses()
                    }
                }
        }
    }

    private fun observeBusinessStatuses() {

        viewModelScope.launch {

            statusRepository
                .observeBySource(
                    SourceType.WHATSAPP_BUSINESS
                )
                .collectLatest {
                        statuses ->

                    businessStatuses =
                        statuses

                    if (
                        statuses.isNotEmpty()
                    ) {

                        seenStatusStore
                            .retainKnownUris(
                                sourceType =
                                    SourceType.WHATSAPP_BUSINESS,
                                knownUris =
                                    statuses
                                        .map {
                                                media ->

                                            media.uri
                                        }
                                        .toSet()
                            )
                    }

                    if (
                        _uiState
                            .value
                            .selectedSource ==
                        SourceType.WHATSAPP_BUSINESS
                    ) {

                        publishSelectedStatuses()
                    }
                }
        }
    }

    private fun observeSeenStatuses() {

        viewModelScope.launch {

            seenStatusStore
                .observeSeenUris(
                    SourceType.WHATSAPP
                )
                .collectLatest {
                        uris ->

                    whatsappSeenUris =
                        uris

                    if (
                        _uiState
                            .value
                            .selectedSource ==
                        SourceType.WHATSAPP
                    ) {

                        publishSelectedStatuses()
                    }
                }
        }

        viewModelScope.launch {

            seenStatusStore
                .observeSeenUris(
                    SourceType.WHATSAPP_BUSINESS
                )
                .collectLatest {
                        uris ->

                    businessSeenUris =
                        uris

                    if (
                        _uiState
                            .value
                            .selectedSource ==
                        SourceType.WHATSAPP_BUSINESS
                    ) {

                        publishSelectedStatuses()
                    }
                }
        }
    }

    fun onScreenVisible() {

        if (
            !currentSettings
                .autoRefresh
        ) {

            return
        }

        viewModelScope.launch {

            val source =
                _uiState
                    .value
                    .selectedSource

            val connection =
                folderRepository
                    .getConnection(
                        source
                    )

            if (
                connection != null
            ) {

                performScan(
                    source
                )
            }
        }
    }

    fun selectSource(
        sourceType: SourceType
    ) {

        if (
            _uiState
                .value
                .selectedSource ==
            sourceType
        ) {

            return
        }

        _uiState.update {
                current ->

            current.copy(
                selectedSource =
                    sourceType,
                errorMessage =
                    null,
                selectedIds =
                    emptySet()
            )
        }

        publishSelectedStatuses()

        if (
            currentSettings
                .autoRefresh
        ) {

            viewModelScope.launch {

                val connection =
                    folderRepository
                        .getConnection(
                            sourceType
                        )

                if (
                    connection != null
                ) {

                    performScan(
                        sourceType
                    )
                }
            }
        }
    }

    fun setMediaFilter(
        filter: HomeMediaFilter
    ) {

        if (
            _uiState
                .value
                .mediaFilter ==
            filter
        ) {

            return
        }

        _uiState.update {
                current ->

            current.copy(
                mediaFilter =
                    filter,
                selectedIds =
                    emptySet()
            )
        }

        publishSelectedStatuses()
    }

    fun getPickerInitialUri(
        sourceType: SourceType
    ): Uri? {

        val existingConnection =
            _uiState
                .value
                .connectionFor(
                    sourceType
                )

        if (
            existingConnection != null
        ) {

            return runCatching {

                Uri.parse(
                    existingConnection
                        .treeUri
                )

            }.getOrElse {

                statusFolderInitialUri
                    .getInitialUri(
                        sourceType
                    )
            }
        }

        return statusFolderInitialUri
            .getInitialUri(
                sourceType
            )
    }

    fun connectFolder(
        sourceType: SourceType,
        treeUri: String
    ) {

        viewModelScope.launch {

            val existingConnection =
                folderRepository
                    .getConnection(
                        sourceType
                    )

            val permissionResult =
                folderAccessRepository
                    .persistReadAccess(
                        treeUri
                    )

            if (
                permissionResult
                    .isFailure
            ) {

                _messages.emit(
                    "Folder access could not be saved. Please try again."
                )

                return@launch
            }

            val displayName =
                folderAccessRepository
                    .getDisplayName(
                        treeUri
                    )

            val saveResult =
                runCatching {

                    folderRepository
                        .saveConnection(
                            FolderConnection(
                                id =
                                    sourceType
                                        .databaseId
                                        .toLong(),
                                sourceType =
                                    sourceType,
                                treeUri =
                                    treeUri,
                                displayName =
                                    displayName,
                                connectedAt =
                                    System
                                        .currentTimeMillis(),
                                lastCheckedAt =
                                    System
                                        .currentTimeMillis()
                            )
                        )
                }

            if (
                saveResult
                    .isFailure
            ) {

                folderAccessRepository
                    .releasePersistedAccess(
                        treeUri
                    )

                _messages.emit(
                    "Could not save the folder connection."
                )

                return@launch
            }

            if (
                existingConnection != null &&
                existingConnection.treeUri !=
                treeUri
            ) {

                folderAccessRepository
                    .releasePersistedAccess(
                        existingConnection
                            .treeUri
                    )
            }

            _uiState.update {
                    current ->

                current.copy(
                    selectedSource =
                        sourceType,
                    errorMessage =
                        null,
                    selectedIds =
                        emptySet()
                )
            }

            publishSelectedStatuses()

            _messages.emit(
                "${sourceType.displayName} connected."
            )

            performScan(
                sourceType
            )
        }
    }

    fun disconnectSelectedSource() {

        disconnectFolder(
            _uiState
                .value
                .selectedSource
        )
    }

    private fun disconnectFolder(
        sourceType: SourceType
    ) {

        viewModelScope.launch {

            val connection =
                folderRepository
                    .getConnection(
                        sourceType
                    )
                    ?: return@launch

            folderAccessRepository
                .releasePersistedAccess(
                    connection
                        .treeUri
                )

            folderRepository
                .removeConnection(
                    sourceType
                )

            statusRepository
                .clearTemporaryStatuses(
                    sourceType
                )

            _uiState.update {
                    current ->

                current.copy(
                    errorMessage =
                        null,
                    selectedIds =
                        emptySet()
                )
            }

            _messages.emit(
                "${sourceType.displayName} disconnected."
            )
        }
    }

    fun refresh() {

        viewModelScope.launch {

            performScan(
                _uiState
                    .value
                    .selectedSource
            )
        }
    }

    fun toggleSortOrder() {

        val nextSort =
            when (
                _uiState
                    .value
                    .sortOrder
            ) {

                SortOrder.NEWEST_FIRST ->
                    SortOrder.OLDEST_FIRST

                SortOrder.OLDEST_FIRST ->
                    SortOrder.NEWEST_FIRST
            }

        val updatedSettings =
            currentSettings.copy(
                sortOrder =
                    nextSort
            )

        currentSettings =
            updatedSettings

        _uiState.update {
                current ->

            current.copy(
                sortOrder =
                    nextSort
            )
        }

        publishSelectedStatuses()

        viewModelScope.launch {

            settingsRepository
                .saveSettings(
                    updatedSettings
                )
        }
    }

    fun toggleFavorite(
        media: StatusMedia
    ) {

        viewModelScope.launch {

            statusRepository
                .setFavorite(
                    uri =
                        media.uri,
                    isFavorite =
                        !media.isFavorite
                )
        }
    }

    /*
     * SINGLE SAVE
     *
     * - Same status already saved ho to
     *   duplicate copy nahi banegi.
     * - Saving ke waqt savingIds mein media ID
     *   add hoti hai, jisse Home card spinner
     *   show kar sakta hai.
     */
    fun saveSingle(
        media: StatusMedia
    ) {

        if (
            media.isSaved
        ) {

            viewModelScope.launch {

                _messages.emit(
                    "Already saved."
                )
            }

            return
        }

        if (
            media.id in
            _uiState
                .value
                .savingIds
        ) {

            return
        }

        _uiState.update {
                current ->

            current.copy(
                savingIds =
                    current
                        .savingIds +
                            media.id
            )
        }

        viewModelScope.launch {

            try {

                val result =
                    bulkActionManager
                        .saveSelected(
                            listOf(
                                media
                            )
                        )

                _messages.emit(
                    result.message
                )

            } finally {

                _uiState.update {
                        current ->

                    current.copy(
                        savingIds =
                            current
                                .savingIds -
                                    media.id
                    )
                }
            }
        }
    }

    /*
     * NORMAL ANDROID SHARE
     */
    fun shareSingle(
        media: StatusMedia
    ) {

        val result =
            bulkActionManager
                .shareSelected(
                    listOf(
                        media
                    )
                )

        viewModelScope.launch {

            _messages.emit(
                result.message
            )
        }
    }

    /*
     * DIRECT WHATSAPP SHARE
     */
    fun shareToWhatsApp(
        media: StatusMedia
    ) {

        val result =
            directShareManager
                .share(
                    media =
                        media,
                    target =
                        DirectShareTarget
                            .WHATSAPP
                )

        handleDirectShareResult(
            result
        )
    }

    /*
     * DIRECT WHATSAPP BUSINESS SHARE
     */
    fun shareToWhatsAppBusiness(
        media: StatusMedia
    ) {

        val result =
            directShareManager
                .share(
                    media =
                        media,
                    target =
                        DirectShareTarget
                            .WHATSAPP_BUSINESS
                )

        handleDirectShareResult(
            result
        )
    }

    private fun handleDirectShareResult(
        result: DirectShareResult
    ) {

        viewModelScope.launch {

            when (
                result
            ) {

                DirectShareResult.Success -> {
                    // Target app opened successfully.
                }

                is DirectShareResult.AppNotInstalled -> {

                    val message =
                        when (
                            result.target
                        ) {

                            DirectShareTarget.WHATSAPP ->
                                "WhatsApp is not installed."

                            DirectShareTarget.WHATSAPP_BUSINESS ->
                                "WhatsApp Business is not installed."
                        }

                    _messages.emit(
                        message
                    )
                }

                is DirectShareResult.Failure -> {

                    _messages.emit(
                        result.message
                    )
                }
            }
        }
    }

    fun startSelection(
        mediaId: Long
    ) {

        if (
            _uiState
                .value
                .statuses
                .none {
                        media ->

                    media.id ==
                            mediaId
                }
        ) {

            return
        }

        _uiState.update {
                current ->

            current.copy(
                selectedIds =
                    current
                        .selectedIds +
                            mediaId
            )
        }
    }

    fun toggleSelection(
        mediaId: Long
    ) {

        _uiState.update {
                current ->

            val nextIds =
                if (
                    mediaId in
                    current.selectedIds
                ) {

                    current
                        .selectedIds -
                            mediaId

                } else {

                    current
                        .selectedIds +
                            mediaId
                }

            current.copy(
                selectedIds =
                    nextIds
            )
        }
    }

    fun selectAll() {

        _uiState.update {
                current ->

            current.copy(
                selectedIds =
                    current
                        .statuses
                        .map {
                                media ->

                            media.id
                        }
                        .toSet()
            )
        }
    }

    fun clearSelection() {

        _uiState.update {
                current ->

            current.copy(
                selectedIds =
                    emptySet()
            )
        }
    }

    fun saveSelected() {

        val selected =
            _uiState
                .value
                .selectedStatuses

        if (
            selected.isEmpty()
        ) {

            return
        }

        viewModelScope.launch {

            val result =
                bulkActionManager
                    .saveSelected(
                        selected
                    )

            _messages.emit(
                result.message
            )

            clearSelection()
        }
    }

    fun shareSelected() {

        val selected =
            _uiState
                .value
                .selectedStatuses

        if (
            selected.isEmpty()
        ) {

            return
        }

        val result =
            bulkActionManager
                .shareSelected(
                    selected
                )

        viewModelScope.launch {

            _messages.emit(
                result.message
            )
        }

        clearSelection()
    }

    fun favoriteSelected() {

        val selected =
            _uiState
                .value
                .selectedStatuses

        if (
            selected.isEmpty()
        ) {

            return
        }

        viewModelScope.launch {

            val result =
                bulkActionManager
                    .setFavoriteSelected(
                        media =
                            selected,
                        isFavorite =
                            true
                    )

            _messages.emit(
                result.message
            )

            clearSelection()
        }
    }

    fun unfavoriteSelected() {

        val selected =
            _uiState
                .value
                .selectedStatuses

        if (
            selected.isEmpty()
        ) {

            return
        }

        viewModelScope.launch {

            val result =
                bulkActionManager
                    .setFavoriteSelected(
                        media =
                            selected,
                        isFavorite =
                            false
                    )

            _messages.emit(
                result.message
            )

            clearSelection()
        }
    }

    fun deleteSelectedSavedCopies() {

        val selected =
            _uiState
                .value
                .selectedStatuses

        if (
            selected.isEmpty()
        ) {

            return
        }

        viewModelScope.launch {

            val result =
                bulkActionManager
                    .deleteSavedCopies(
                        selected
                    )

            _messages.emit(
                result.message
            )

            clearSelection()
        }
    }

    private fun publishSelectedStatuses() {

        val source =
            _uiState
                .value
                .selectedSource

        val sourceStatuses =
            when (
                source
            ) {

                SourceType.WHATSAPP ->
                    whatsappStatuses

                SourceType.WHATSAPP_BUSINESS ->
                    businessStatuses
            }

        val seenUris =
            when (
                source
            ) {

                SourceType.WHATSAPP ->
                    whatsappSeenUris

                SourceType.WHATSAPP_BUSINESS ->
                    businessSeenUris
            }

        val sortedStatuses =
            when (
                _uiState
                    .value
                    .sortOrder
            ) {

                SortOrder.NEWEST_FIRST -> {

                    sourceStatuses
                        .sortedByDescending {
                                media ->

                            media.dateModified
                        }
                }

                SortOrder.OLDEST_FIRST -> {

                    sourceStatuses
                        .sortedBy {
                                media ->

                            media.dateModified
                        }
                }
            }

        val newCount =
            sortedStatuses
                .count {
                        media ->

                    media.uri !in
                            seenUris
                }

        val filteredStatuses =
            when (
                _uiState
                    .value
                    .mediaFilter
            ) {

                HomeMediaFilter.ALL -> {

                    sortedStatuses
                }

                HomeMediaFilter.IMAGES -> {

                    sortedStatuses
                        .filter {
                                media ->

                            media.mediaType ==
                                    MediaType.IMAGE
                        }
                }

                HomeMediaFilter.VIDEOS -> {

                    sortedStatuses
                        .filter {
                                media ->

                            media.mediaType ==
                                    MediaType.VIDEO
                        }
                }

                HomeMediaFilter.NEW -> {

                    sortedStatuses
                        .filter {
                                media ->

                            media.uri !in
                                    seenUris
                        }
                }
            }

        val validIds =
            filteredStatuses
                .map {
                        media ->

                    media.id
                }
                .toSet()

        _uiState.update {
                current ->

            current.copy(
                statuses =
                    filteredStatuses,
                newStatusCount =
                    newCount,
                selectedIds =
                    current
                        .selectedIds
                        .intersect(
                            validIds
                        )
            )
        }
    }

    private suspend fun performScan(
        sourceType: SourceType
    ) {

        if (
            _uiState
                .value
                .isRefreshing
        ) {

            return
        }

        _uiState.update {
                current ->

            current.copy(
                isRefreshing =
                    true,
                errorMessage =
                    null
            )
        }

        try {

            when (
                val result =
                    scanStatusesUseCase(
                        sourceType
                    )
            ) {

                is ScanStatusesResult.Success -> {

                    _uiState.update {
                            current ->

                        current.copy(
                            errorMessage =
                                null
                        )
                    }
                }

                ScanStatusesResult.NotConnected -> {

                    _uiState.update {
                            current ->

                        current.copy(
                            errorMessage =
                                null
                        )
                    }
                }

                ScanStatusesResult.PermissionLost -> {

                    _uiState.update {
                            current ->

                        current.copy(
                            errorMessage =
                                "Folder access is no longer available. Please reconnect.",
                            selectedIds =
                                emptySet()
                        )
                    }
                }

                is ScanStatusesResult.Failure -> {

                    _uiState.update {
                            current ->

                        current.copy(
                            errorMessage =
                                result.message
                        )
                    }
                }
            }

        } finally {

            _uiState.update {
                    current ->

                current.copy(
                    isRefreshing =
                        false
                )
            }
        }
    }

    private fun validateStoredConnections() {

        viewModelScope.launch {

            currentSettings =
                settingsRepository
                    .getSettings()

            _uiState.update {
                    current ->

                current.copy(
                    sortOrder =
                        currentSettings
                            .sortOrder,
                    gridSize =
                        currentSettings
                            .gridSize
                            .coerceIn(
                                2,
                                3
                            ),
                    autoRefresh =
                        currentSettings
                            .autoRefresh
                )
            }

            SourceType
                .entries
                .forEach {
                        sourceType ->

                    val connection =
                        folderRepository
                            .getConnection(
                                sourceType
                            )
                            ?: return@forEach

                    val readable =
                        folderAccessRepository
                            .isTreeReadable(
                                connection
                                    .treeUri
                            )

                    if (
                        !readable
                    ) {

                        folderRepository
                            .removeConnection(
                                sourceType
                            )
                    }
                }

            if (
                currentSettings
                    .autoRefresh
            ) {

                val whatsappConnection =
                    folderRepository
                        .getConnection(
                            SourceType.WHATSAPP
                        )

                if (
                    whatsappConnection != null
                ) {

                    performScan(
                        SourceType.WHATSAPP
                    )
                }
            }
        }
    }
}