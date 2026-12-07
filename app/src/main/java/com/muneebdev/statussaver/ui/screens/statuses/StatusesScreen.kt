package com.muneebdev.statussaver.ui.screens.statuses

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.FolderOff
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Sort
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muneebdev.statussaver.ui.components.StatusMediaCard

@Composable
fun StatusesRoute(
    onBack: () -> Unit,
    viewModel:
    StatusesViewModel =
        hiltViewModel()
) {

    val uiState by
    viewModel
        .uiState
        .collectAsStateWithLifecycle()

    StatusesScreen(
        uiState =
            uiState,
        onBack =
            onBack,
        onRefresh = {

            viewModel.refresh()
        },
        onToggleSort = {

            viewModel
                .toggleSortOrder()
        },
        onToggleFavorite = {
                media ->

            viewModel
                .toggleFavorite(
                    media
                )
        }
    )
}

@OptIn(
    ExperimentalMaterial3Api::class
)
@Composable
fun StatusesScreen(
    uiState:
    StatusesUiState,
    onBack:
        () -> Unit,
    onRefresh:
        () -> Unit,
    onToggleSort:
        () -> Unit,
    onToggleFavorite:
        (
        com.muneebdev.statussaver
        .domain.model.StatusMedia
    ) -> Unit,
    modifier:
    Modifier =
        Modifier
) {

    Scaffold(
        modifier =
            modifier.fillMaxSize(),
        topBar = {

            TopAppBar(
                title = {

                    Column {

                        Text(
                            text =
                                uiState
                                    .sourceType
                                    .displayName,
                            fontWeight =
                                FontWeight.Bold
                        )

                        Text(
                            text =
                                "${uiState.statuses.size} statuses · ${uiState.sortOrder.displayName}",
                            style =
                                MaterialTheme
                                    .typography
                                    .labelMedium,
                            color =
                                MaterialTheme
                                    .colorScheme
                                    .onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {

                    IconButton(
                        onClick =
                            onBack
                    ) {

                        Icon(
                            imageVector =
                                Icons.Rounded
                                    .ArrowBack,
                            contentDescription =
                                "Back"
                        )
                    }
                },
                actions = {

                    IconButton(
                        onClick =
                            onToggleSort
                    ) {

                        Icon(
                            imageVector =
                                Icons.Rounded
                                    .Sort,
                            contentDescription =
                                "Change sort order"
                        )
                    }

                    IconButton(
                        onClick =
                            onRefresh,
                        enabled =
                            !uiState
                                .isRefreshing
                    ) {

                        Icon(
                            imageVector =
                                Icons.Rounded
                                    .Refresh,
                            contentDescription =
                                "Refresh"
                        )
                    }
                }
            )
        }
    ) { innerPadding ->

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        innerPadding
                    )
        ) {

            when {

                uiState.isRefreshing &&
                        uiState.statuses.isEmpty() -> {

                    LoadingState(
                        modifier =
                            Modifier.align(
                                Alignment.Center
                            )
                    )
                }

                uiState.errorMessage != null &&
                        uiState.statuses.isEmpty() -> {

                    ErrorState(
                        message =
                            uiState
                                .errorMessage,
                        onRefresh =
                            onRefresh,
                        modifier =
                            Modifier.align(
                                Alignment.Center
                            )
                    )
                }

                uiState.statuses.isEmpty() -> {

                    EmptyState(
                        onRefresh =
                            onRefresh,
                        modifier =
                            Modifier.align(
                                Alignment.Center
                            )
                    )
                }

                else -> {

                    LazyVerticalGrid(
                        columns =
                            GridCells.Adaptive(
                                minSize =
                                    150.dp
                            ),
                        modifier =
                            Modifier.fillMaxSize(),
                        contentPadding =
                            androidx.compose.foundation
                                .layout.PaddingValues(
                                    14.dp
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

                            StatusMediaCard(
                                media =
                                    media,
                                onToggleFavorite = {

                                    onToggleFavorite(
                                        media
                                    )
                                }
                            )
                        }
                    }

                    if (
                        uiState.isRefreshing
                    ) {

                        CircularProgressIndicator(
                            modifier =
                                Modifier
                                    .align(
                                        Alignment.TopCenter
                                    )
                                    .padding(
                                        top = 12.dp
                                    )
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LoadingState(
    modifier: Modifier = Modifier
) {

    Column(
        modifier =
            modifier.padding(
                24.dp
            ),
        horizontalAlignment =
            Alignment.CenterHorizontally,
        verticalArrangement =
            Arrangement.spacedBy(
                14.dp
            )
    ) {

        CircularProgressIndicator()

        Text(
            text =
                "Scanning status media…",
            style =
                MaterialTheme
                    .typography
                    .bodyLarge
        )
    }
}

@Composable
private fun EmptyState(
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier =
            modifier.padding(
                28.dp
            ),
        horizontalAlignment =
            Alignment.CenterHorizontally,
        verticalArrangement =
            Arrangement.spacedBy(
                12.dp
            )
    ) {

        Icon(
            imageVector =
                Icons.Rounded
                    .PhotoLibrary,
            contentDescription =
                null,
            tint =
                MaterialTheme
                    .colorScheme
                    .primary
        )

        Text(
            text =
                "No Status Media Found",
            style =
                MaterialTheme
                    .typography
                    .titleLarge,
            fontWeight =
                FontWeight.Bold,
            textAlign =
                TextAlign.Center
        )

        Text(
            text =
                "Open statuses in WhatsApp first, then return here and refresh. If needed, check that you selected the correct status folder.",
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

        FilledTonalButton(
            onClick =
                onRefresh
        ) {

            Icon(
                imageVector =
                    Icons.Rounded
                        .Refresh,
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
private fun ErrorState(
    message: String,
    onRefresh: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier =
            modifier.padding(
                28.dp
            ),
        horizontalAlignment =
            Alignment.CenterHorizontally,
        verticalArrangement =
            Arrangement.spacedBy(
                12.dp
            )
    ) {

        Icon(
            imageVector =
                Icons.Rounded
                    .FolderOff,
            contentDescription =
                null,
            tint =
                MaterialTheme
                    .colorScheme
                    .error
        )

        Text(
            text =
                "Folder Access Problem",
            style =
                MaterialTheme
                    .typography
                    .titleLarge,
            fontWeight =
                FontWeight.Bold,
            textAlign =
                TextAlign.Center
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

        FilledTonalButton(
            onClick =
                onRefresh
        ) {

            Text(
                text =
                    "Try Again"
            )
        }
    }
}