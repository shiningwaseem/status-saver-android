package com.muneebdev.statussaver.ui.screens.vault

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import com.muneebdev.statussaver.domain.model.MediaType
import com.muneebdev.statussaver.storage.formatStorageBytes
import kotlinx.coroutines.flow.collectLatest
import java.io.File

@Composable
fun VaultPreviewRoute(
    onBack: () -> Unit,
    viewModel: VaultPreviewViewModel = hiltViewModel()
) {

    val uiState by
    viewModel
        .uiState
        .collectAsStateWithLifecycle()

    val snackbarHostState =
        remember {
            SnackbarHostState()
        }

    BackHandler {

        onBack()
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

    /*
     * Preview route close hote hi decrypted
     * temporary preview file delete kar dete hain.
     *
     * FLAG_SECURE yahan manage nahi hota.
     * Screenshot protection StatusSaverNavHost
     * centrally control karta hai.
     */
    DisposableEffect(
        viewModel
    ) {

        onDispose {

            viewModel
                .cleanupPreviewFile()
        }
    }

    Box(
        modifier =
            Modifier.fillMaxSize()
    ) {

        VaultPreviewScreen(
            uiState =
                uiState,
            onBack =
                onBack,
            onRetry =
                viewModel::retry,
            onShare =
                viewModel::shareNormally,
            onShareWhatsApp =
                viewModel::shareToWhatsApp,
            onShareWhatsAppBusiness =
                viewModel::shareToWhatsAppBusiness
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
fun VaultPreviewScreen(
    uiState: VaultPreviewUiState,
    onBack: () -> Unit,
    onRetry: () -> Unit,
    onShare: () -> Unit,
    onShareWhatsApp: () -> Unit,
    onShareWhatsAppBusiness: () -> Unit,
    modifier: Modifier = Modifier
) {

    var shareMenuExpanded by
    remember {
        mutableStateOf(
            false
        )
    }

    Column(
        modifier =
            modifier
                .fillMaxSize()
                .background(
                    Color.Black
                )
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
                        "Back",
                    tint =
                        Color.White
                )
            }

            Column(
                modifier =
                    Modifier.weight(
                        1f
                    )
            ) {

                Text(
                    text =
                        uiState
                            .item
                            ?.fileName
                            ?: "Private Vault",
                    maxLines =
                        1,
                    overflow =
                        TextOverflow.Ellipsis,
                    color =
                        Color.White,
                    fontWeight =
                        FontWeight.SemiBold
                )

                uiState.item
                    ?.let {
                            item ->

                        Text(
                            text =
                                "${formatStorageBytes(item.sizeBytes)} · Encrypted Vault",
                            style =
                                MaterialTheme
                                    .typography
                                    .labelSmall,
                            color =
                                Color.LightGray
                        )
                    }
            }

            Box {

                IconButton(
                    enabled =
                        uiState.item !=
                                null &&
                                !uiState.isLoading &&
                                !uiState.isSharing,
                    onClick = {

                        shareMenuExpanded =
                            true
                    }
                ) {

                    if (
                        uiState.isSharing
                    ) {

                        CircularProgressIndicator(
                            modifier =
                                Modifier.size(
                                    22.dp
                                ),
                            strokeWidth =
                                2.dp,
                            color =
                                Color.White
                        )

                    } else {

                        Icon(
                            imageVector =
                                Icons.Rounded.Share,
                            contentDescription =
                                "Share",
                            tint =
                                Color.White
                        )
                    }
                }

                DropdownMenu(
                    expanded =
                        shareMenuExpanded,
                    onDismissRequest = {

                        shareMenuExpanded =
                            false
                    }
                ) {

                    DropdownMenuItem(
                        text = {

                            Text(
                                "Share"
                            )
                        },
                        onClick = {

                            shareMenuExpanded =
                                false

                            onShare()
                        }
                    )

                    DropdownMenuItem(
                        text = {

                            Text(
                                "WhatsApp"
                            )
                        },
                        onClick = {

                            shareMenuExpanded =
                                false

                            onShareWhatsApp()
                        }
                    )

                    DropdownMenuItem(
                        text = {

                            Text(
                                "WA Business"
                            )
                        },
                        onClick = {

                            shareMenuExpanded =
                                false

                            onShareWhatsAppBusiness()
                        }
                    )
                }
            }

            Icon(
                modifier =
                    Modifier.padding(
                        end = 8.dp
                    ),
                imageVector =
                    Icons.Rounded.Lock,
                contentDescription =
                    "Protected",
                tint =
                    Color.White
            )
        }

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

            when {

                uiState.isLoading -> {

                    Column(
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        CircularProgressIndicator()

                        Text(
                            modifier =
                                Modifier.padding(
                                    top = 14.dp
                                ),
                            text =
                                "Decrypting securely…",
                            color =
                                Color.White
                        )
                    }
                }

                uiState.errorMessage !=
                        null -> {

                    Column(
                        modifier =
                            Modifier.padding(
                                28.dp
                            ),
                        horizontalAlignment =
                            Alignment.CenterHorizontally
                    ) {

                        Text(
                            text =
                                "Unable to Open Media",
                            color =
                                Color.White,
                            style =
                                MaterialTheme
                                    .typography
                                    .titleLarge,
                            fontWeight =
                                FontWeight.Bold
                        )

                        Text(
                            modifier =
                                Modifier.padding(
                                    top = 8.dp
                                ),
                            text =
                                uiState.errorMessage,
                            color =
                                Color.LightGray
                        )

                        Button(
                            modifier =
                                Modifier.padding(
                                    top = 18.dp
                                ),
                            onClick =
                                onRetry
                        ) {

                            Text(
                                "Retry"
                            )
                        }
                    }
                }

                uiState.item !=
                        null &&
                        uiState.tempFilePath !=
                        null -> {

                    when (
                        uiState.item.mediaType
                    ) {

                        MediaType.IMAGE -> {

                            VaultImagePreview(
                                filePath =
                                    uiState.tempFilePath
                            )
                        }

                        MediaType.VIDEO -> {

                            VaultVideoPreview(
                                filePath =
                                    uiState.tempFilePath
                            )
                        }
                    }
                }
            }
        }

        Surface(
            color =
                Color.Black
        ) {

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = 18.dp,
                            vertical = 12.dp
                        ),
                horizontalArrangement =
                    Arrangement.Center,
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Icon(
                    imageVector =
                        Icons.Rounded.Lock,
                    contentDescription =
                        null,
                    tint =
                        Color.LightGray,
                    modifier =
                        Modifier.size(
                            16.dp
                        )
                )

                Text(
                    modifier =
                        Modifier.padding(
                            start = 6.dp
                        ),
                    text =
                        "Encrypted Vault · secure temporary preview",
                    color =
                        Color.LightGray,
                    style =
                        MaterialTheme
                            .typography
                            .labelSmall
                )
            }
        }
    }
}

@Composable
private fun VaultImagePreview(
    filePath: String
) {

    val file =
        remember(
            filePath
        ) {

            File(
                filePath
            )
        }

    AsyncImage(
        model =
            file,
        contentDescription =
            "Vault image",
        modifier =
            Modifier.fillMaxSize(),
        contentScale =
            ContentScale.Fit
    )
}

@Composable
private fun VaultVideoPreview(
    filePath: String
) {

    val context =
        LocalContext.current

    val lifecycleOwner =
        LocalLifecycleOwner.current

    val player =
        remember(
            filePath
        ) {

            ExoPlayer
                .Builder(
                    context
                )
                .build()
                .apply {

                    setMediaItem(
                        MediaItem.fromUri(
                            Uri.fromFile(
                                File(
                                    filePath
                                )
                            )
                        )
                    )

                    prepare()

                    playWhenReady =
                        true
                }
        }

    DisposableEffect(
        player,
        lifecycleOwner
    ) {

        val observer =
            LifecycleEventObserver {
                    _,
                    event ->

                when (
                    event
                ) {

                    Lifecycle.Event.ON_RESUME -> {

                        player.play()
                    }

                    Lifecycle.Event.ON_PAUSE,
                    Lifecycle.Event.ON_STOP -> {

                        player.pause()

                        player.playWhenReady =
                            false
                    }

                    Lifecycle.Event.ON_DESTROY -> {

                        player.pause()
                    }

                    else -> Unit
                }
            }

        lifecycleOwner
            .lifecycle
            .addObserver(
                observer
            )

        onDispose {

            lifecycleOwner
                .lifecycle
                .removeObserver(
                    observer
                )

            player.pause()
            player.stop()
            player.release()
        }
    }

    AndroidView(
        factory = {
                playerContext ->

            PlayerView(
                playerContext
            ).apply {

                this.player =
                    player

                useController =
                    true

                keepScreenOn =
                    false
            }
        },
        update = {
                playerView ->

            playerView.player =
                player
        },
        modifier =
            Modifier.fillMaxSize()
    )
}