package com.muneebdev.statussaver.ui.screens.story

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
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
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import com.muneebdev.statussaver.domain.model.MediaType
import com.muneebdev.statussaver.domain.model.StatusMedia
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

@Composable
fun StoryViewerRoute(
    onBack: () -> Unit,
    viewModel: StoryViewerViewModel = hiltViewModel()
) {

    val uiState by
    viewModel
        .uiState
        .collectAsStateWithLifecycle()

    val snackbarHostState =
        remember {
            SnackbarHostState()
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

    StoryViewerScreen(
        uiState =
            uiState,

        snackbarHostState =
            snackbarHostState,

        onBack =
            onBack,

        onSeen = { media ->

            viewModel.markSeen(
                media
            )
        },

        onToggleFavorite = { media ->

            viewModel.toggleFavorite(
                media
            )
        },

        onSave = { media ->

            viewModel.save(
                media
            )
        },

        onShare = { media ->

            viewModel.share(
                media
            )
        },

        onShareWhatsApp = { media ->

            viewModel.shareWhatsApp(
                media
            )
        },

        onShareWhatsAppBusiness = { media ->

            viewModel.shareWhatsAppBusiness(
                media
            )
        }
    )
}

@OptIn(
    ExperimentalFoundationApi::class
)
@Composable
fun StoryViewerScreen(
    uiState: StoryViewerUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onSeen: (StatusMedia) -> Unit,
    onToggleFavorite: (StatusMedia) -> Unit,
    onSave: (StatusMedia) -> Unit,
    onShare: (StatusMedia) -> Unit,
    onShareWhatsApp: (StatusMedia) -> Unit,
    onShareWhatsAppBusiness: (StatusMedia) -> Unit
) {

    val context =
        LocalContext.current

    val scope =
        rememberCoroutineScope()

    var pendingSaveMedia by
    remember {
        mutableStateOf<StatusMedia?>(
            null
        )
    }

    var showUnfavoriteDialogFor by
    remember {
        mutableStateOf<StatusMedia?>(
            null
        )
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

                onSave(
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

            onSave(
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

                onSave(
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

            onSave(
                media
            )
        }
    }

    Surface(
        modifier =
            Modifier.fillMaxSize(),
        color =
            Color.Black
    ) {

        when {

            uiState.isLoading -> {

                Box(
                    modifier =
                        Modifier.fillMaxSize(),
                    contentAlignment =
                        Alignment.Center
                ) {

                    CircularProgressIndicator()
                }
            }

            uiState.items.isEmpty() -> {

                Box(
                    modifier =
                        Modifier.fillMaxSize(),
                    contentAlignment =
                        Alignment.Center
                ) {

                    Text(
                        text =
                            "No statuses available.",
                        color =
                            Color.White
                    )
                }
            }

            else -> {

                StoryPager(
                    uiState =
                        uiState,

                    onBack =
                        onBack,

                    onSeen =
                        onSeen,

                    onFavoriteClick = { media ->

                        if (
                            media.isFavorite
                        ) {

                            showUnfavoriteDialogFor =
                                media

                        } else {

                            onToggleFavorite(
                                media
                            )
                        }
                    },

                    onSave = { media ->

                        saveMedia(
                            media
                        )
                    },

                    onShare =
                        onShare,

                    onShareWhatsApp =
                        onShareWhatsApp,

                    onShareWhatsAppBusiness =
                        onShareWhatsAppBusiness,

                    snackbarHostState =
                        snackbarHostState
                )
            }
        }
    }

    val unfavoriteMedia =
        showUnfavoriteDialogFor

    if (
        unfavoriteMedia != null
    ) {

        AlertDialog(
            onDismissRequest = {

                showUnfavoriteDialogFor =
                    null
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

                        showUnfavoriteDialogFor =
                            null

                        onToggleFavorite(
                            unfavoriteMedia
                        )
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

                        showUnfavoriteDialogFor =
                            null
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

@OptIn(
    ExperimentalFoundationApi::class
)
@Composable
private fun StoryPager(
    uiState: StoryViewerUiState,
    onBack: () -> Unit,
    onSeen: (StatusMedia) -> Unit,
    onFavoriteClick: (StatusMedia) -> Unit,
    onSave: (StatusMedia) -> Unit,
    onShare: (StatusMedia) -> Unit,
    onShareWhatsApp: (StatusMedia) -> Unit,
    onShareWhatsAppBusiness: (StatusMedia) -> Unit,
    snackbarHostState: SnackbarHostState
) {

    val items =
        uiState.items

    val pagerState =
        rememberPagerState(
            initialPage =
                uiState
                    .startIndex
                    .coerceIn(
                        0,
                        items.lastIndex
                    ),

            pageCount = {
                items.size
            }
        )

    val scope =
        rememberCoroutineScope()

    val lifecycleResumed =
        rememberLifecycleResumed()

    var currentProgress by
    remember {
        mutableFloatStateOf(
            0f
        )
    }

    var currentPositionMs by
    remember {
        mutableLongStateOf(
            0L
        )
    }

    var currentDurationMs by
    remember {
        mutableLongStateOf(
            0L
        )
    }

    val currentIndex =
        pagerState
            .currentPage
            .coerceIn(
                0,
                items.lastIndex
            )

    val currentMedia =
        items[
            currentIndex
        ]

    val isSaving =
        currentMedia.id in
                uiState.savingIds

    var shareMenuExpanded by
    remember(
        currentMedia.id
    ) {
        mutableStateOf(
            false
        )
    }

    LaunchedEffect(
        currentIndex,
        currentMedia.uri
    ) {

        currentProgress =
            0f

        currentPositionMs =
            0L

        currentDurationMs =
            0L

        shareMenuExpanded =
            false

        onSeen(
            currentMedia
        )
    }

    fun goNext() {

        if (
            currentIndex <
            items.lastIndex
        ) {

            scope.launch {

                pagerState
                    .animateScrollToPage(
                        currentIndex + 1
                    )
            }

        } else {

            onBack()
        }
    }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(
                    Color.Black
                )
    ) {

        HorizontalPager(
            state =
                pagerState,

            modifier =
                Modifier.fillMaxSize()
        ) { page ->

            val media =
                items[
                    page
                ]

            if (
                page ==
                currentIndex
            ) {

                StoryMediaContent(
                    media =
                        media,

                    playbackActive =
                        lifecycleResumed,

                    onProgress = { progress ->

                        currentProgress =
                            progress
                                .coerceIn(
                                    0f,
                                    1f
                                )
                    },

                    onPlaybackTime = {
                            position,
                            duration ->

                        currentPositionMs =
                            position

                        currentDurationMs =
                            duration
                    },

                    onFinished = {

                        goNext()
                    }
                )

            } else {

                StoryStaticPreview(
                    media =
                        media
                )
            }
        }

        StoryProgressBars(
            itemCount =
                items.size,

            currentIndex =
                currentIndex,

            currentProgress =
                currentProgress,

            modifier =
                Modifier
                    .align(
                        Alignment.TopCenter
                    )
                    .statusBarsPadding()
                    .padding(
                        start = 10.dp,
                        end = 10.dp,
                        top = 8.dp
                    )
        )

        Row(
            modifier =
                Modifier
                    .align(
                        Alignment.TopCenter
                    )
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(
                        start = 8.dp,
                        end = 8.dp,
                        top = 22.dp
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
                        Icons.Rounded.Close,
                    contentDescription =
                        "Close",
                    tint =
                        Color.White
                )
            }

            Text(
                text =
                    uiState
                        .sourceType
                        .displayName,

                color =
                    Color.White,

                fontWeight =
                    FontWeight.SemiBold,

                maxLines =
                    1,

                overflow =
                    TextOverflow.Ellipsis,

                modifier =
                    Modifier.weight(
                        1f
                    )
            )

            Text(
                text =
                    "${currentIndex + 1}/${items.size}",

                color =
                    Color.White
                        .copy(
                            alpha = 0.85f
                        )
            )
        }

        if (
            currentMedia.mediaType ==
            MediaType.VIDEO &&
            currentDurationMs > 0L
        ) {

            VideoPlaybackProgress(
                positionMs =
                    currentPositionMs,

                durationMs =
                    currentDurationMs,

                progress =
                    currentProgress,

                modifier =
                    Modifier
                        .align(
                            Alignment.BottomCenter
                        )
                        .navigationBarsPadding()
                        .padding(
                            start = 18.dp,
                            end = 18.dp,
                            bottom = 82.dp
                        )
            )
        }

        Row(
            modifier =
                Modifier
                    .align(
                        Alignment.BottomCenter
                    )
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(
                        horizontal = 12.dp,
                        vertical = 14.dp
                    ),

            horizontalArrangement =
                Arrangement.spacedBy(
                    8.dp
                ),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            FilledTonalButton(
                modifier =
                    Modifier.weight(
                        1f
                    ),

                onClick = {

                    onFavoriteClick(
                        currentMedia
                    )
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
                        null
                )

                Spacer(
                    modifier =
                        Modifier.size(
                            6.dp
                        )
                )

                Text(
                    text =
                        "Favorite"
                )
            }

            FilledTonalButton(
                modifier =
                    Modifier.weight(
                        1f
                    ),

                enabled =
                    !isSaving,

                onClick = {

                    if (
                        !currentMedia.isSaved
                    ) {

                        onSave(
                            currentMedia
                        )

                    } else {

                        onSave(
                            currentMedia
                        )
                    }
                }
            ) {

                when {

                    isSaving -> {

                        CircularProgressIndicator(
                            modifier =
                                Modifier.size(
                                    20.dp
                                ),
                            strokeWidth =
                                2.dp
                        )
                    }

                    currentMedia.isSaved -> {

                        Icon(
                            imageVector =
                                Icons.Rounded.DownloadDone,
                            contentDescription =
                                "Saved"
                        )
                    }

                    else -> {

                        Icon(
                            imageVector =
                                Icons.Rounded.Download,
                            contentDescription =
                                "Save"
                        )
                    }
                }

                Spacer(
                    modifier =
                        Modifier.size(
                            6.dp
                        )
                )

                Text(
                    text =
                        when {

                            isSaving ->
                                "Saving"

                            currentMedia.isSaved ->
                                "Saved"

                            else ->
                                "Save"
                        }
                )
            }

            Box {

                IconButton(
                    onClick = {

                        shareMenuExpanded =
                            true
                    }
                ) {

                    Icon(
                        imageVector =
                            Icons.Rounded.Share,
                        contentDescription =
                            "Share options",
                        tint =
                            Color.White
                    )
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
                        leadingIcon = {

                            Icon(
                                imageVector =
                                    Icons.Rounded.Share,
                                contentDescription =
                                    null
                            )
                        },

                        text = {

                            Text(
                                text =
                                    "Share"
                            )
                        },

                        onClick = {

                            shareMenuExpanded =
                                false

                            onShare(
                                currentMedia
                            )
                        }
                    )

                    DropdownMenuItem(
                        leadingIcon = {

                            Icon(
                                imageVector =
                                    Icons.Rounded.Chat,
                                contentDescription =
                                    null
                            )
                        },

                        text = {

                            Text(
                                text =
                                    "WhatsApp"
                            )
                        },

                        onClick = {

                            shareMenuExpanded =
                                false

                            onShareWhatsApp(
                                currentMedia
                            )
                        }
                    )

                    DropdownMenuItem(
                        leadingIcon = {

                            Icon(
                                imageVector =
                                    Icons.Rounded.Business,
                                contentDescription =
                                    null
                            )
                        },

                        text = {

                            Text(
                                text =
                                    "WA Business"
                            )
                        },

                        onClick = {

                            shareMenuExpanded =
                                false

                            onShareWhatsAppBusiness(
                                currentMedia
                            )
                        }
                    )
                }
            }
        }

        SnackbarHost(
            hostState =
                snackbarHostState,

            modifier =
                Modifier
                    .align(
                        Alignment.BottomCenter
                    )
                    .navigationBarsPadding()
                    .padding(
                        bottom = 128.dp
                    )
        )
    }
}

@Composable
private fun rememberLifecycleResumed(): Boolean {

    val lifecycleOwner =
        LocalLifecycleOwner.current

    var resumed by
    remember(
        lifecycleOwner
    ) {

        mutableStateOf(
            lifecycleOwner
                .lifecycle
                .currentState
                .isAtLeast(
                    Lifecycle.State.RESUMED
                )
        )
    }

    DisposableEffect(
        lifecycleOwner
    ) {

        val observer =
            LifecycleEventObserver {
                    _,
                    _ ->

                resumed =
                    lifecycleOwner
                        .lifecycle
                        .currentState
                        .isAtLeast(
                            Lifecycle.State.RESUMED
                        )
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
        }
    }

    return resumed
}

@Composable
private fun VideoPlaybackProgress(
    positionMs: Long,
    durationMs: Long,
    progress: Float,
    modifier: Modifier = Modifier
) {

    Surface(
        modifier =
            modifier.fillMaxWidth(),

        shape =
            RoundedCornerShape(
                12.dp
            ),

        color =
            Color.Black
                .copy(
                    alpha = 0.55f
                )
    ) {

        Column(
            modifier =
                Modifier.padding(
                    horizontal = 12.dp,
                    vertical = 8.dp
                )
        ) {

            LinearProgressIndicator(
                progress = {
                    progress
                        .coerceIn(
                            0f,
                            1f
                        )
                },

                modifier =
                    Modifier.fillMaxWidth()
            )

            Spacer(
                modifier =
                    Modifier.height(
                        5.dp
                    )
            )

            Row(
                modifier =
                    Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.SpaceBetween
            ) {

                Text(
                    text =
                        formatPlaybackTime(
                            positionMs
                        ),

                    color =
                        Color.White,

                    style =
                        androidx.compose.material3
                            .MaterialTheme
                            .typography
                            .labelSmall
                )

                Text(
                    text =
                        formatPlaybackTime(
                            durationMs
                        ),

                    color =
                        Color.White,

                    style =
                        androidx.compose.material3
                            .MaterialTheme
                            .typography
                            .labelSmall
                )
            }
        }
    }
}

@Composable
private fun StoryProgressBars(
    itemCount: Int,
    currentIndex: Int,
    currentProgress: Float,
    modifier: Modifier = Modifier
) {

    Row(
        modifier =
            modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.spacedBy(
                4.dp
            )
    ) {

        repeat(
            itemCount
        ) { index ->

            val progress =
                when {

                    index <
                            currentIndex -> {

                        1f
                    }

                    index ==
                            currentIndex -> {

                        currentProgress
                    }

                    else -> {

                        0f
                    }
                }

            Box(
                modifier =
                    Modifier
                        .weight(
                            1f
                        )
                        .height(
                            3.dp
                        )
                        .background(
                            color =
                                Color.White
                                    .copy(
                                        alpha = 0.30f
                                    ),

                            shape =
                                RoundedCornerShape(
                                    50
                                )
                        )
            ) {

                Box(
                    modifier =
                        Modifier
                            .fillMaxHeight()
                            .fillMaxWidth(
                                progress
                                    .coerceIn(
                                        0f,
                                        1f
                                    )
                            )
                            .background(
                                color =
                                    Color.White,

                                shape =
                                    RoundedCornerShape(
                                        50
                                    )
                            )
                )
            }
        }
    }
}

@Composable
private fun StoryMediaContent(
    media: StatusMedia,
    playbackActive: Boolean,
    onProgress: (Float) -> Unit,
    onPlaybackTime: (
        Long,
        Long
    ) -> Unit,
    onFinished: () -> Unit
) {

    val displayUri =
        media.savedUri
            ?.takeIf {
                    uri ->

                uri.isNotBlank()
            }
            ?: media.uri

    when (
        media.mediaType
    ) {

        MediaType.IMAGE -> {

            StoryImage(
                uri =
                    displayUri,

                fileName =
                    media.fileName,

                playbackActive =
                    playbackActive,

                onProgress =
                    onProgress,

                onFinished =
                    onFinished
            )
        }

        MediaType.VIDEO -> {

            StoryVideo(
                uri =
                    displayUri,

                playbackActive =
                    playbackActive,

                onProgress =
                    onProgress,

                onPlaybackTime =
                    onPlaybackTime,

                onFinished =
                    onFinished
            )
        }
    }
}

@Composable
private fun StoryImage(
    uri: String,
    fileName: String,
    playbackActive: Boolean,
    onProgress: (Float) -> Unit,
    onFinished: () -> Unit
) {

    val durationMs =
        5_000L

    var elapsedMs by
    remember(
        uri
    ) {
        mutableLongStateOf(
            0L
        )
    }

    var finishSent by
    remember(
        uri
    ) {
        mutableStateOf(
            false
        )
    }

    LaunchedEffect(
        uri,
        playbackActive
    ) {

        if (
            !playbackActive
        ) {

            return@LaunchedEffect
        }

        while (
            isActive &&
            elapsedMs <
            durationMs
        ) {

            delay(
                50L
            )

            if (
                playbackActive
            ) {

                elapsedMs =
                    (
                            elapsedMs +
                                    50L
                            )
                        .coerceAtMost(
                            durationMs
                        )

                onProgress(
                    elapsedMs
                        .toFloat() /
                            durationMs
                                .toFloat()
                )
            }
        }

        if (
            elapsedMs >=
            durationMs &&
            !finishSent
        ) {

            finishSent =
                true

            onProgress(
                1f
            )

            onFinished()
        }
    }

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
                .background(
                    Color.Black
                ),

        contentScale =
            ContentScale.Fit
    )
}

@Composable
private fun StoryVideo(
    uri: String,
    playbackActive: Boolean,
    onProgress: (Float) -> Unit,
    onPlaybackTime: (
        Long,
        Long
    ) -> Unit,
    onFinished: () -> Unit
) {

    val context =
        LocalContext.current

    val lifecycleOwner =
        LocalLifecycleOwner.current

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
                        false
                }
        }

    var userPaused by
    remember(
        uri
    ) {
        mutableStateOf(
            false
        )
    }

    var finishSent by
    remember(
        uri
    ) {
        mutableStateOf(
            false
        )
    }

    val latestUserPaused by
    rememberUpdatedState(
        userPaused
    )

    val latestPlaybackActive by
    rememberUpdatedState(
        playbackActive
    )

    val shouldPlay =
        playbackActive &&
                !userPaused

    /*
     * HARD LIFECYCLE PLAYBACK PROTECTION
     *
     * ON_PAUSE / ON_STOP / ON_DESTROY:
     * force pause + playWhenReady false.
     *
     * ON_RESUME:
     * only resume when user ne manually Pause nahi kiya.
     */
    DisposableEffect(
        lifecycleOwner,
        player
    ) {

        val observer =
            LifecycleEventObserver {
                    _,
                    event ->

                when (
                    event
                ) {

                    Lifecycle.Event.ON_RESUME -> {

                        if (
                            !latestUserPaused &&
                            latestPlaybackActive
                        ) {

                            player.playWhenReady =
                                true

                            player.play()
                        }
                    }

                    Lifecycle.Event.ON_PAUSE,
                    Lifecycle.Event.ON_STOP,
                    Lifecycle.Event.ON_DESTROY -> {

                        player.playWhenReady =
                            false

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
        }
    }

    /*
     * SECOND PROTECTION LAYER
     */
    LaunchedEffect(
        player,
        shouldPlay
    ) {

        if (
            shouldPlay
        ) {

            player.playWhenReady =
                true

            player.play()

        } else {

            player.playWhenReady =
                false

            player.pause()
        }
    }

    /*
     * Player destroy protection.
     */
    DisposableEffect(
        player
    ) {

        onDispose {

            player.playWhenReady =
                false

            player.pause()

            player.stop()

            player.release()
        }
    }

    /*
     * Actual playback position + duration.
     */
    LaunchedEffect(
        player,
        uri
    ) {

        while (
            isActive
        ) {

            val duration =
                player.duration

            val validDuration =
                duration > 0L &&
                        duration !=
                        C.TIME_UNSET

            if (
                validDuration
            ) {

                val position =
                    player
                        .currentPosition
                        .coerceIn(
                            0L,
                            duration
                        )

                val progress =
                    position
                        .toFloat() /
                            duration
                                .toFloat()

                onProgress(
                    progress
                        .coerceIn(
                            0f,
                            1f
                        )
                )

                onPlaybackTime(
                    position,
                    duration
                )
            }

            if (
                player.playbackState ==
                Player.STATE_ENDED &&
                !finishSent
            ) {

                finishSent =
                    true

                if (
                    validDuration
                ) {

                    onPlaybackTime(
                        duration,
                        duration
                    )
                }

                onProgress(
                    1f
                )

                onFinished()

                break
            }

            delay(
                50L
            )
        }
    }

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(
                    Color.Black
                )
    ) {

        AndroidView(
            factory = {
                    androidContext ->

                PlayerView(
                    androidContext
                ).apply {

                    this.player =
                        player

                    useController =
                        false

                    keepScreenOn =
                        false
                }
            },

            update = {
                    playerView ->

                playerView.player =
                    player

                playerView.keepScreenOn =
                    false
            },

            modifier =
                Modifier.fillMaxSize()
        )

        Surface(
            modifier =
                Modifier
                    .align(
                        Alignment.Center
                    )
                    .size(
                        66.dp
                    ),

            shape =
                CircleShape,

            color =
                Color.Black
                    .copy(
                        alpha = 0.52f
                    )
        ) {

            IconButton(
                modifier =
                    Modifier.fillMaxSize(),

                onClick = {

                    if (
                        userPaused
                    ) {

                        userPaused =
                            false

                        if (
                            playbackActive
                        ) {

                            player.playWhenReady =
                                true

                            player.play()
                        }

                    } else {

                        userPaused =
                            true

                        player.playWhenReady =
                            false

                        player.pause()
                    }
                }
            ) {

                Icon(
                    imageVector =
                        if (
                            shouldPlay
                        ) {
                            Icons.Rounded.Pause
                        } else {
                            Icons.Rounded.PlayArrow
                        },

                    contentDescription =
                        if (
                            shouldPlay
                        ) {
                            "Pause video"
                        } else {
                            "Play video"
                        },

                    modifier =
                        Modifier.size(
                            38.dp
                        ),

                    tint =
                        Color.White
                )
            }
        }
    }
}

@Composable
private fun StoryStaticPreview(
    media: StatusMedia
) {

    val displayUri =
        media.savedUri
            ?.takeIf {
                    uri ->

                uri.isNotBlank()
            }
            ?: media.uri

    when (
        media.mediaType
    ) {

        MediaType.IMAGE -> {

            AsyncImage(
                model =
                    Uri.parse(
                        displayUri
                    ),

                contentDescription =
                    media.fileName,

                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(
                            Color.Black
                        ),

                contentScale =
                    ContentScale.Fit
            )
        }

        MediaType.VIDEO -> {

            Box(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .background(
                            Color.Black
                        ),

                contentAlignment =
                    Alignment.Center
            ) {

                Icon(
                    imageVector =
                        Icons.Rounded.Videocam,

                    contentDescription =
                        null,

                    tint =
                        Color.White,

                    modifier =
                        Modifier.size(
                            64.dp
                        )
                )
            }
        }
    }
}

private fun formatPlaybackTime(
    milliseconds: Long
): String {

    val totalSeconds =
        (
                milliseconds /
                        1_000L
                )
            .coerceAtLeast(
                0L
            )

    val hours =
        totalSeconds /
                3_600L

    val minutes =
        (
                totalSeconds %
                        3_600L
                ) /
                60L

    val seconds =
        totalSeconds %
                60L

    return if (
        hours > 0L
    ) {

        "%d:%02d:%02d".format(
            hours,
            minutes,
            seconds
        )

    } else {

        "%d:%02d".format(
            minutes,
            seconds
        )
    }
}