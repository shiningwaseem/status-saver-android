package com.muneebdev.statussaver.ui.screens.saved

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muneebdev.statussaver.domain.model.StatusMedia
import com.muneebdev.statussaver.ui.components.StatusMediaCard
import com.muneebdev.statussaver.ui.components.StatusSelectionActionBar
import kotlinx.coroutines.flow.collectLatest

@Composable
fun SavedRoute(
    onOpenPreview: (Long) -> Unit,
    viewModel: SavedViewModel = hiltViewModel()
) {

    val uiState by
    viewModel
        .uiState
        .collectAsStateWithLifecycle()

    val snackbarHostState =
        remember {
            SnackbarHostState()
        }

    BackHandler(
        enabled =
            uiState.selectionMode
    ) {

        viewModel.clearSelection()
    }

    LaunchedEffect(
        viewModel
    ) {

        viewModel
            .messages
            .collectLatest { message ->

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

        SavedScreen(
            uiState =
                uiState,

            onOpenPreview =
                onOpenPreview,

            onToggleSort = {

                viewModel.toggleSortOrder()
            },

            onToggleFavorite = { media ->

                viewModel.toggleFavorite(
                    media
                )
            },

            onShare = { media ->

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

                viewModel
                    .shareToWhatsAppBusiness(
                        media
                    )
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
}

@Composable
fun SavedScreen(
    uiState: SavedUiState,
    onOpenPreview: (Long) -> Unit,
    onToggleSort: () -> Unit,
    onToggleFavorite: (StatusMedia) -> Unit,
    onShare: (StatusMedia) -> Unit,
    onShareWhatsApp: (StatusMedia) -> Unit,
    onShareWhatsAppBusiness: (StatusMedia) -> Unit,
    onStartSelection: (Long) -> Unit,
    onToggleSelection: (Long) -> Unit,
    onSelectAll: () -> Unit,
    onClearSelection: () -> Unit,
    onShareSelected: () -> Unit,
    onFavoriteSelected: () -> Unit,
    onUnfavoriteSelected: () -> Unit,
    onDeleteSelectedSaved: () -> Unit,
    modifier: Modifier = Modifier
) {

    val selectedStatuses =
        uiState.selectedStatuses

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
                        top = 18.dp,
                        bottom = 10.dp
                    )
        ) {

            Text(
                text =
                    "Saved",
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
                    "Media saved to your device",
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
                    false,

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

                onSave = {
                    // Already saved.
                },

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
                            horizontal = 16.dp,
                            vertical = 6.dp
                        ),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    modifier =
                        Modifier.weight(
                            1f
                        ),
                    text =
                        "${uiState.statuses.size} saved items",
                    style =
                        MaterialTheme
                            .typography
                            .labelLarge,
                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )

                FilledTonalButton(
                    onClick =
                        onToggleSort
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
        }

        Spacer(
            modifier =
                Modifier.height(
                    4.dp
                )
        )

        if (
            uiState.statuses.isEmpty()
        ) {

            SavedEmptyState(
                modifier =
                    Modifier.weight(
                        1f
                    )
            )

        } else {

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
                        top = 8.dp,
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

                    StatusMediaCard(
                        media =
                            media,

                        selectionMode =
                            uiState.selectionMode,

                        isSelected =
                            isSelected,

                        onToggleFavorite = {

                            onToggleFavorite(
                                media
                            )
                        },

                        onShare = {

                            onShare(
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

                                onOpenPreview(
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

@Composable
private fun SavedEmptyState(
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
                Icons.Rounded.Bookmark,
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
                "No Saved Statuses",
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
                "Statuses you download will appear here.",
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
    }
}