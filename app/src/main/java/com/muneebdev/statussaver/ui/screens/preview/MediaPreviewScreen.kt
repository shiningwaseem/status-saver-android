package com.muneebdev.statussaver.ui.screens.preview

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import com.muneebdev.statussaver.domain.model.MediaType
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@OptIn(
    ExperimentalMaterial3Api::class
)
@Composable
fun MediaPreviewRoute(
    onBack: () -> Unit,
    viewModel:
    MediaPreviewViewModel =
        hiltViewModel()
) {

    val media by
    viewModel
        .media
        .collectAsStateWithLifecycle()

    val context =
        LocalContext.current

    val snackbarHostState =
        remember {
            SnackbarHostState()
        }

    val scope =
        rememberCoroutineScope()

    var showDeleteDialog by
    remember {
        mutableStateOf(
            false
        )
    }

    var showUnfavoriteDialog by
    remember {
        mutableStateOf(
            false
        )
    }

    val legacyWritePermissionLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts
                    .RequestPermission()
        ) {
                granted ->

            if (
                granted
            ) {

                viewModel.save()

            } else {

                scope.launch {

                    snackbarHostState
                        .showSnackbar(
                            "Storage permission is required to save media on Android 8 and 9."
                        )
                }
            }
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

    fun saveStatus() {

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

                viewModel.save()

            } else {

                legacyWritePermissionLauncher
                    .launch(
                        Manifest.permission.WRITE_EXTERNAL_STORAGE
                    )
            }

        } else {

            viewModel.save()
        }
    }

    val currentMedia =
        media

    val displayUri =
        currentMedia
            ?.savedUri
            ?.takeIf {
                    uri ->
                uri.isNotBlank()
            }
            ?: currentMedia
                ?.uri

    Scaffold(
        modifier =
            Modifier.fillMaxSize(),
        snackbarHost = {

            SnackbarHost(
                hostState =
                    snackbarHostState
            )
        },
        topBar = {

            TopAppBar(
                title = {

                    Text(
                        text =
                            currentMedia
                                ?.fileName
                                ?: "Preview",
                        maxLines =
                            1
                    )
                },
                navigationIcon = {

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
                },
                actions = {

                    if (
                        currentMedia != null
                    ) {

                        IconButton(
                            onClick = {

                                if (
                                    currentMedia.isFavorite
                                ) {

                                    showUnfavoriteDialog =
                                        true

                                } else {

                                    viewModel
                                        .toggleFavorite()
                                }
                            }
                        ) {

                            Icon(
                                imageVector =
                                    if (
                                        currentMedia.isFavorite
                                    ) {
                                        Icons.Rounded.Favorite
                                    } else {
                                        Icons.Rounded.FavoriteBorder
                                    },
                                contentDescription =
                                    "Favorite"
                            )
                        }

                        IconButton(
                            onClick = {

                                viewModel.share()
                            }
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Rounded.Share,
                                contentDescription =
                                    "Share"
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {

            if (
                currentMedia != null
            ) {

                PreviewBottomActions(
                    isSaved =
                        currentMedia.isSaved,
                    onSave = {

                        saveStatus()
                    },
                    onShare = {

                        viewModel.share()
                    },
                    onDelete = {

                        showDeleteDialog =
                            true
                    }
                )
            }
        }
    ) {
            innerPadding ->

        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        innerPadding
                    ),
            contentAlignment =
                Alignment.Center
        ) {

            when {

                currentMedia == null -> {

                    Text(
                        text =
                            "Loading preview…",
                        color =
                            MaterialTheme
                                .colorScheme
                                .onSurfaceVariant
                    )
                }

                displayUri == null -> {

                    Text(
                        text =
                            "Media is not available."
                    )
                }

                currentMedia.mediaType ==
                        MediaType.IMAGE -> {

                    ZoomableImage(
                        uri =
                            displayUri,
                        fileName =
                            currentMedia.fileName
                    )
                }

                currentMedia.mediaType ==
                        MediaType.VIDEO -> {

                    VideoPreview(
                        uri =
                            displayUri
                    )
                }
            }
        }
    }

    if (
        showDeleteDialog
    ) {

        AlertDialog(
            onDismissRequest = {

                showDeleteDialog =
                    false
            },
            title = {

                Text(
                    text =
                        "Delete Saved Copy?"
                )
            },
            text = {

                Text(
                    text =
                        "Are you sure you want to delete this saved copy from your device? The original WhatsApp status will not be deleted."
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        showDeleteDialog =
                            false

                        viewModel
                            .deleteSavedCopy()
                    }
                ) {

                    Text(
                        text =
                            "Yes, Delete"
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {

                        showDeleteDialog =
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

    if (
        showUnfavoriteDialog
    ) {

        AlertDialog(
            onDismissRequest = {

                showUnfavoriteDialog =
                    false
            },
            title = {

                Text(
                    text =
                        "Remove from Favorites?"
                )
            },
            text = {

                Text(
                    text =
                        "Are you sure you want to remove this status from Favorites?"
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        showUnfavoriteDialog =
                            false

                        viewModel
                            .toggleFavorite()
                    }
                ) {

                    Text(
                        text =
                            "Yes, Remove"
                    )
                }
            },
            dismissButton = {

                TextButton(
                    onClick = {

                        showUnfavoriteDialog =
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
private fun PreviewBottomActions(
    isSaved: Boolean,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onDelete: () -> Unit
) {

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 14.dp,
                    vertical = 10.dp
                ),
        horizontalArrangement =
            Arrangement.spacedBy(
                10.dp
            )
    ) {

        Button(
            onClick =
                onSave,
            modifier =
                Modifier.weight(
                    1f
                )
        ) {

            Icon(
                imageVector =
                    Icons.Rounded.SaveAlt,
                contentDescription =
                    null
            )

            Text(
                modifier =
                    Modifier.padding(
                        start = 6.dp
                    ),
                text =
                    if (
                        isSaved
                    ) {
                        "Saved"
                    } else {
                        "Save"
                    }
            )
        }

        Button(
            onClick =
                onShare,
            modifier =
                Modifier.weight(
                    1f
                )
        ) {

            Icon(
                imageVector =
                    Icons.Rounded.Share,
                contentDescription =
                    null
            )

            Text(
                modifier =
                    Modifier.padding(
                        start = 6.dp
                    ),
                text =
                    "Share"
            )
        }

        if (
            isSaved
        ) {

            IconButton(
                onClick =
                    onDelete
            ) {

                Icon(
                    imageVector =
                        Icons.Rounded.Delete,
                    contentDescription =
                        "Delete saved copy",
                    tint =
                        MaterialTheme
                            .colorScheme
                            .error
                )
            }
        }
    }
}

@Composable
private fun ZoomableImage(
    uri: String,
    fileName: String
) {

    var scale by
    remember {
        mutableFloatStateOf(
            1f
        )
    }

    var offset by
    remember {
        mutableStateOf(
            Offset.Zero
        )
    }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .pointerInput(
                    uri
                ) {

                    detectTransformGestures {
                            _,
                            pan,
                            zoom,
                            _ ->

                        val newScale =
                            (
                                    scale *
                                            zoom
                                    )
                                .coerceIn(
                                    1f,
                                    5f
                                )

                        scale =
                            newScale

                        offset =
                            if (
                                newScale <=
                                1f
                            ) {

                                Offset.Zero

                            } else {

                                offset +
                                        pan
                            }
                    }
                }
    ) {

        AsyncImage(
            model =
                Uri.parse(
                    uri
                ),
            contentDescription =
                fileName,
            modifier =
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {

                        scaleX =
                            scale

                        scaleY =
                            scale

                        translationX =
                            offset.x

                        translationY =
                            offset.y
                    },
            contentScale =
                ContentScale.Fit
        )
    }
}

@Composable
private fun VideoPreview(
    uri: String
) {

    val context =
        LocalContext.current

    val player =
        remember(
            uri
        ) {

            ExoPlayer
                .Builder(
                    context
                )
                .build()
                .apply {

                    setMediaItem(
                        MediaItem
                            .fromUri(
                                Uri.parse(
                                    uri
                                )
                            )
                    )

                    prepare()

                    playWhenReady =
                        true
                }
        }

    DisposableEffect(
        player
    ) {

        onDispose {

            player.release()
        }
    }

    AndroidView(
        factory = {
                androidContext ->

            PlayerView(
                androidContext
            ).apply {

                this.player =
                    player

                useController =
                    true
            }
        },
        modifier =
            Modifier.fillMaxSize()
    )
}