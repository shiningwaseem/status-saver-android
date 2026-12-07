package com.muneebdev.statussaver.ui.screens.favorites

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
import androidx.compose.material.icons.rounded.Favorite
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
fun FavoritesRoute(
    onOpenPreview: (Long) -> Unit,
    viewModel: FavoritesViewModel = hiltViewModel()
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

        FavoritesScreen(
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

            onSaveSelected = {

                viewModel.saveSelected()
            },

            onShareSelected = {

                viewModel.shareSelected()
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
fun FavoritesScreen(
    uiState: FavoritesUiState,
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
    onSaveSelected: () -> Unit,
    onShareSelected: () -> Unit,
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
                    "Favorites",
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
                    "Statuses you've marked as favorite",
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
                    selectedStatuses.any {
                            media ->

                        !media.isSaved
                    },

                canFavorite =
                    false,

                canUnfavorite =
                    selectedStatuses.isNotEmpty(),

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

                onFavorite = {
                    // Already favorites.
                },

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
                        "${uiState.statuses.size} favorites",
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

            FavoritesEmptyState(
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
private fun FavoritesEmptyState(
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
                Icons.Rounded.Favorite,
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
                "No Favorites Yet",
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
                "Tap the heart on a status to keep it here.",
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