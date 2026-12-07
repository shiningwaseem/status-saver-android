package com.muneebdev.statussaver.ui.components

import android.content.ContentResolver
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.Chat
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.DownloadDone
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.muneebdev.statussaver.domain.model.MediaType
import com.muneebdev.statussaver.domain.model.StatusMedia
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private data class VideoThumbnailData(
    val bitmap: Bitmap?,
    val durationMs: Long?
)

private enum class MediaAvailability {
    CHECKING,
    AVAILABLE,
    UNAVAILABLE
}

@OptIn(
    ExperimentalFoundationApi::class
)
@Composable
fun StatusMediaCard(
    media: StatusMedia,
    onToggleFavorite: () -> Unit,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {},
    onSave: (() -> Unit)? = null,
    onShare: (() -> Unit)? = null,
    onShareWhatsApp: (() -> Unit)? = null,
    onShareWhatsAppBusiness: (() -> Unit)? = null,
    isSaving: Boolean = false,
    selectionMode: Boolean = false,
    isSelected: Boolean = false,
    showNewBadge: Boolean = false
) {

    var showUnfavoriteDialog by
    remember(
        media.id,
        media.isFavorite
    ) {
        mutableStateOf(
            false
        )
    }

    var shareMenuExpanded by
    remember {
        mutableStateOf(
            false
        )
    }

    /*
     * Prefer the saved copy if one exists.
     *
     * If media was never downloaded then the original
     * WhatsApp status URI is used.
     */
    val displayUri =
        media.savedUri
            ?.takeIf {
                it.isNotBlank()
            }
            ?: media.uri


    /*
     * Check that the underlying media still exists.
     *
     * WhatsApp statuses are temporary. A Favorite entry
     * may remain in Room even after WhatsApp removes the
     * original file.
     */
    val mediaAvailability =
        rememberMediaAvailability(
            uri =
                displayUri
        )

    val mediaCanBeOpened =
        mediaAvailability ==
                MediaAvailability.AVAILABLE


    Card(
        modifier =
            modifier
                .fillMaxWidth(),

        shape =
            RoundedCornerShape(
                16.dp
            ),

        colors =
            CardDefaults
                .cardColors(
                    containerColor =
                        MaterialTheme
                            .colorScheme
                            .surface
                ),

        elevation =
            CardDefaults
                .cardElevation(
                    defaultElevation =
                        if (
                            isSelected
                        ) {

                            6.dp

                        } else {

                            2.dp
                        }
                ),

        border =
            if (
                isSelected
            ) {

                BorderStroke(
                    width =
                        3.dp,

                    color =
                        MaterialTheme
                            .colorScheme
                            .primary
                )

            } else {

                null
            }
    ) {

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
        ) {


            /*
             * =================================================
             * MEDIA
             * =================================================
             */

            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .aspectRatio(
                            0.82f
                        )
                        .clip(
                            RoundedCornerShape(
                                topStart =
                                    16.dp,

                                topEnd =
                                    16.dp
                            )
                        )
                        .combinedClickable(

                            onClick = {

                                /*
                                 * Do not open Preview with a
                                 * dead / expired URI.
                                 */
                                if (
                                    mediaCanBeOpened
                                ) {

                                    onClick()
                                }
                            },

                            /*
                             * Long press still works so user
                             * can select/remove an expired
                             * Favorite.
                             */
                            onLongClick =
                                onLongClick
                        )
            ) {

                when (
                    mediaAvailability
                ) {

                    MediaAvailability.CHECKING -> {

                        CheckingMediaPlaceholder()
                    }


                    MediaAvailability.UNAVAILABLE -> {

                        UnavailableMediaPlaceholder(
                            mediaType =
                                media.mediaType
                        )
                    }


                    MediaAvailability.AVAILABLE -> {

                        when (
                            media.mediaType
                        ) {

                            MediaType.IMAGE -> {

                                ImageStatusThumbnail(
                                    uri =
                                        displayUri,

                                    fileName =
                                        media.fileName
                                )
                            }


                            MediaType.VIDEO -> {

                                VideoStatusThumbnail(
                                    uri =
                                        displayUri
                                )
                            }
                        }
                    }
                }
            }


            /*
             * =================================================
             * ACTION ROW
             * =================================================
             */

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal =
                                7.dp,

                            vertical =
                                7.dp
                        ),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(
                        2.dp
                    )
            ) {


                /*
                 * MEDIA TYPE
                 */

                Surface(
                    shape =
                        RoundedCornerShape(
                            8.dp
                        ),

                    color =
                        MaterialTheme
                            .colorScheme
                            .surfaceVariant
                ) {

                    Icon(
                        modifier =
                            Modifier
                                .padding(
                                    6.dp
                                )
                                .size(
                                    17.dp
                                ),

                        imageVector =
                            when (
                                media.mediaType
                            ) {

                                MediaType.IMAGE ->
                                    Icons
                                        .Rounded
                                        .Image

                                MediaType.VIDEO ->
                                    Icons
                                        .Rounded
                                        .Videocam
                            },

                        contentDescription =
                            media
                                .mediaType
                                .name,

                        tint =
                            MaterialTheme
                                .colorScheme
                                .primary
                    )
                }


                /*
                 * NEW BADGE
                 */

                if (
                    showNewBadge
                ) {

                    Surface(
                        shape =
                            RoundedCornerShape(
                                8.dp
                            ),

                        color =
                            MaterialTheme
                                .colorScheme
                                .primary
                    ) {

                        Text(
                            modifier =
                                Modifier
                                    .padding(
                                        horizontal =
                                            6.dp,

                                        vertical =
                                            5.dp
                                    ),

                            text =
                                "NEW",

                            style =
                                MaterialTheme
                                    .typography
                                    .labelSmall,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                MaterialTheme
                                    .colorScheme
                                    .onPrimary
                        )
                    }
                }


                /*
                 * SAVED BADGE
                 */

                if (
                    media.isSaved
                ) {

                    Icon(
                        modifier =
                            Modifier
                                .padding(
                                    start =
                                        3.dp
                                )
                                .size(
                                    19.dp
                                ),

                        imageVector =
                            Icons
                                .Rounded
                                .CheckCircle,

                        contentDescription =
                            "Saved",

                        tint =
                            MaterialTheme
                                .colorScheme
                                .primary
                    )
                }


                Spacer(
                    modifier =
                        Modifier
                            .weight(
                                1f
                            )
                )


                /*
                 * =================================================
                 * SELECTION MODE
                 * =================================================
                 */

                if (
                    selectionMode
                ) {

                    Icon(
                        modifier =
                            Modifier
                                .size(
                                    22.dp
                                ),

                        imageVector =
                            Icons
                                .Rounded
                                .CheckCircle,

                        contentDescription =
                            if (
                                isSelected
                            ) {

                                "Selected"

                            } else {

                                "Not selected"
                            },

                        tint =
                            if (
                                isSelected
                            ) {

                                MaterialTheme
                                    .colorScheme
                                    .primary

                            } else {

                                MaterialTheme
                                    .colorScheme
                                    .onSurfaceVariant
                            }
                    )

                } else {


                    /*
                     * =================================================
                     * FAVORITE
                     * =================================================
                     *
                     * Favorite remains enabled even if original
                     * media has expired so the user can Unfavorite.
                     */

                    IconButton(
                        modifier =
                            Modifier
                                .size(
                                    34.dp
                                ),

                        onClick = {

                            if (
                                media.isFavorite
                            ) {

                                showUnfavoriteDialog =
                                    true

                            } else {

                                onToggleFavorite()
                            }
                        }
                    ) {

                        Icon(
                            imageVector =
                                if (
                                    media.isFavorite
                                ) {

                                    Icons
                                        .Rounded
                                        .Favorite

                                } else {

                                    Icons
                                        .Rounded
                                        .FavoriteBorder
                                },

                            contentDescription =
                                if (
                                    media.isFavorite
                                ) {

                                    "Remove from Favorites"

                                } else {

                                    "Add to Favorites"
                                },

                            tint =
                                MaterialTheme
                                    .colorScheme
                                    .primary
                        )
                    }


                    /*
                     * =================================================
                     * SAVE / DOWNLOAD
                     * =================================================
                     */

                    if (
                        onSave != null
                    ) {

                        IconButton(
                            modifier =
                                Modifier
                                    .size(
                                        34.dp
                                    ),

                            enabled =
                                !isSaving &&
                                        mediaCanBeOpened,

                            onClick = {

                                if (
                                    !media.isSaved
                                ) {

                                    onSave()
                                }
                            }
                        ) {

                            when {

                                isSaving -> {

                                    CircularProgressIndicator(
                                        modifier =
                                            Modifier
                                                .size(
                                                    19.dp
                                                ),

                                        color =
                                            MaterialTheme
                                                .colorScheme
                                                .primary,

                                        strokeWidth =
                                            2.dp
                                    )
                                }


                                media.isSaved -> {

                                    Icon(
                                        imageVector =
                                            Icons
                                                .Rounded
                                                .DownloadDone,

                                        contentDescription =
                                            "Already saved",

                                        tint =
                                            MaterialTheme
                                                .colorScheme
                                                .primary
                                    )
                                }


                                else -> {

                                    Icon(
                                        imageVector =
                                            Icons
                                                .Rounded
                                                .Download,

                                        contentDescription =
                                            "Save",

                                        tint =
                                            MaterialTheme
                                                .colorScheme
                                                .primary
                                    )
                                }
                            }
                        }
                    }


                    /*
                     * =================================================
                     * SHARE
                     * =================================================
                     */

                    if (
                        onShare != null ||
                        onShareWhatsApp != null ||
                        onShareWhatsAppBusiness != null
                    ) {

                        Box {

                            IconButton(
                                modifier =
                                    Modifier
                                        .size(
                                            34.dp
                                        ),

                                enabled =
                                    mediaCanBeOpened,

                                onClick = {

                                    shareMenuExpanded =
                                        true
                                }
                            ) {

                                Icon(
                                    imageVector =
                                        Icons
                                            .Rounded
                                            .Share,

                                    contentDescription =
                                        "Share options",

                                    tint =
                                        MaterialTheme
                                            .colorScheme
                                            .primary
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


                                /*
                                 * STANDARD ANDROID SHARE
                                 */

                                if (
                                    onShare != null
                                ) {

                                    DropdownMenuItem(
                                        leadingIcon = {

                                            Icon(
                                                imageVector =
                                                    Icons
                                                        .Rounded
                                                        .Share,

                                                contentDescription =
                                                    null
                                            )
                                        },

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
                                }


                                /*
                                 * WHATSAPP
                                 */

                                if (
                                    onShareWhatsApp != null
                                ) {

                                    DropdownMenuItem(
                                        leadingIcon = {

                                            Icon(
                                                imageVector =
                                                    Icons
                                                        .Rounded
                                                        .Chat,

                                                contentDescription =
                                                    null
                                            )
                                        },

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
                                }


                                /*
                                 * WHATSAPP BUSINESS
                                 */

                                if (
                                    onShareWhatsAppBusiness != null
                                ) {

                                    DropdownMenuItem(
                                        leadingIcon = {

                                            Icon(
                                                imageVector =
                                                    Icons
                                                        .Rounded
                                                        .Business,

                                                contentDescription =
                                                    null
                                            )
                                        },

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
                        }
                    }
                }
            }
        }
    }


    /*
     * =========================================================
     * UNFAVORITE CONFIRMATION
     * =========================================================
     */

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
                    "Remove from Favorites?"
                )
            },

            text = {

                Text(
                    "Are you sure you want to remove this status from Favorites?"
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        showUnfavoriteDialog =
                            false

                        onToggleFavorite()
                    }
                ) {

                    Text(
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
                        "Cancel"
                    )
                }
            }
        )
    }
}


/*
 * =============================================================
 * MEDIA AVAILABILITY
 * =============================================================
 */

@Composable
private fun rememberMediaAvailability(
    uri: String
): MediaAvailability {

    val context =
        LocalContext.current

    val availability by
    produceState(
        initialValue =
            MediaAvailability.CHECKING,

        key1 =
            uri
    ) {

        value =
            withContext(
                Dispatchers.IO
            ) {

                if (
                    uri.isBlank()
                ) {

                    MediaAvailability.UNAVAILABLE

                } else {

                    val isReadable =
                        runCatching {

                            val parsedUri =
                                Uri.parse(
                                    uri
                                )

                            when (
                                parsedUri
                                    .scheme
                                    ?.lowercase()
                            ) {


                                /*
                                 * Android SAF / MediaStore
                                 */

                                ContentResolver
                                    .SCHEME_CONTENT -> {

                                    context
                                        .contentResolver
                                        .openFileDescriptor(
                                            parsedUri,
                                            "r"
                                        )
                                        ?.use {

                                            true
                                        }
                                        ?: false
                                }


                                /*
                                 * file:// URI
                                 */

                                ContentResolver
                                    .SCHEME_FILE -> {

                                    val path =
                                        parsedUri
                                            .path
                                            ?: return@runCatching false

                                    File(
                                        path
                                    ).let {
                                            file ->

                                        file.exists() &&
                                                file.isFile &&
                                                file.canRead()
                                    }
                                }


                                /*
                                 * Plain filesystem path
                                 */

                                null -> {

                                    File(
                                        uri
                                    ).let {
                                            file ->

                                        file.exists() &&
                                                file.isFile &&
                                                file.canRead()
                                    }
                                }


                                /*
                                 * Other supported ContentResolver
                                 * readable URI types.
                                 */

                                else -> {

                                    context
                                        .contentResolver
                                        .openInputStream(
                                            parsedUri
                                        )
                                        ?.use {

                                            true
                                        }
                                        ?: false
                                }
                            }

                        }.getOrDefault(
                            false
                        )


                    if (
                        isReadable
                    ) {

                        MediaAvailability.AVAILABLE

                    } else {

                        MediaAvailability.UNAVAILABLE
                    }
                }
            }
    }

    return availability
}


/*
 * =============================================================
 * CHECKING PLACEHOLDER
 * =============================================================
 */

@Composable
private fun CheckingMediaPlaceholder() {

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(
                    MaterialTheme
                        .colorScheme
                        .surfaceVariant
                ),

        contentAlignment =
            Alignment.Center
    ) {

        CircularProgressIndicator(
            modifier =
                Modifier
                    .size(
                        28.dp
                    ),

            color =
                MaterialTheme
                    .colorScheme
                    .primary,

            strokeWidth =
                3.dp
        )
    }
}


/*
 * =============================================================
 * EXPIRED / REMOVED STATUS
 * =============================================================
 */

@Composable
private fun UnavailableMediaPlaceholder(
    mediaType: MediaType
) {

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(
                    MaterialTheme
                        .colorScheme
                        .surfaceVariant
                )
                .padding(
                    18.dp
                ),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center
    ) {

        Icon(
            imageVector =
                when (
                    mediaType
                ) {

                    MediaType.IMAGE ->
                        Icons
                            .Rounded
                            .Image

                    MediaType.VIDEO ->
                        Icons
                            .Rounded
                            .Videocam
                },

            contentDescription =
                null,

            modifier =
                Modifier
                    .size(
                        48.dp
                    ),

            tint =
                MaterialTheme
                    .colorScheme
                    .primary
        )


        Spacer(
            modifier =
                Modifier
                    .size(
                        12.dp
                    )
        )


        Text(
            text =
                "Status no longer available",

            style =
                MaterialTheme
                    .typography
                    .titleSmall,

            fontWeight =
                FontWeight.Bold,

            color =
                MaterialTheme
                    .colorScheme
                    .onSurface,

            textAlign =
                TextAlign.Center
        )


        Spacer(
            modifier =
                Modifier
                    .size(
                        6.dp
                    )
        )


        Text(
            text =
                "The original status expired or was removed. Save media you want to keep permanently.",

            style =
                MaterialTheme
                    .typography
                    .bodySmall,

            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant,

            textAlign =
                TextAlign.Center
        )
    }
}


/*
 * =============================================================
 * IMAGE THUMBNAIL
 * =============================================================
 */

@Composable
private fun ImageStatusThumbnail(
    uri: String,
    fileName: String
) {

    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(
                    MaterialTheme
                        .colorScheme
                        .surfaceVariant
                )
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
                    .fillMaxSize(),

            contentScale =
                ContentScale.Crop
        )
    }
}


/*
 * =============================================================
 * VIDEO THUMBNAIL
 * =============================================================
 */

@Composable
private fun VideoStatusThumbnail(
    uri: String
) {

    val context =
        LocalContext.current

    val data by
    produceState(
        initialValue =
            VideoThumbnailData(
                bitmap =
                    null,

                durationMs =
                    null
            ),

        key1 =
            uri
    ) {

        value =
            withContext(
                Dispatchers.IO
            ) {

                val retriever =
                    MediaMetadataRetriever()

                try {

                    retriever
                        .setDataSource(
                            context,
                            Uri.parse(
                                uri
                            )
                        )


                    val duration =
                        retriever
                            .extractMetadata(
                                MediaMetadataRetriever
                                    .METADATA_KEY_DURATION
                            )
                            ?.toLongOrNull()


                    val bitmap =
                        retriever
                            .getFrameAtTime(
                                0L,
                                MediaMetadataRetriever
                                    .OPTION_CLOSEST_SYNC
                            )


                    VideoThumbnailData(
                        bitmap =
                            bitmap,

                        durationMs =
                            duration
                    )

                } catch (
                    _: Throwable
                ) {

                    VideoThumbnailData(
                        bitmap =
                            null,

                        durationMs =
                            null
                    )

                } finally {

                    runCatching {

                        retriever
                            .release()
                    }
                }
            }
    }


    Box(
        modifier =
            Modifier
                .fillMaxSize()
                .background(
                    MaterialTheme
                        .colorScheme
                        .surfaceVariant
                )
    ) {

        val bitmap =
            data.bitmap


        if (
            bitmap != null
        ) {

            Image(
                bitmap =
                    bitmap
                        .asImageBitmap(),

                contentDescription =
                    "Video thumbnail",

                modifier =
                    Modifier
                        .fillMaxSize(),

                contentScale =
                    ContentScale.Crop
            )

        } else {

            Icon(
                imageVector =
                    Icons
                        .Rounded
                        .Videocam,

                contentDescription =
                    null,

                modifier =
                    Modifier
                        .size(
                            54.dp
                        )
                        .align(
                            Alignment.Center
                        ),

                tint =
                    MaterialTheme
                        .colorScheme
                        .primary
            )
        }


        val duration =
            data.durationMs


        if (
            duration != null &&
            duration > 0L
        ) {

            Surface(
                modifier =
                    Modifier
                        .align(
                            Alignment.BottomEnd
                        )
                        .padding(
                            7.dp
                        ),

                shape =
                    RoundedCornerShape(
                        8.dp
                    ),

                color =
                    MaterialTheme
                        .colorScheme
                        .surface
                        .copy(
                            alpha =
                                0.85f
                        )
            ) {

                Text(
                    modifier =
                        Modifier
                            .padding(
                                horizontal =
                                    7.dp,

                                vertical =
                                    4.dp
                            ),

                    text =
                        formatDuration(
                            duration
                        ),

                    style =
                        MaterialTheme
                            .typography
                            .labelSmall,

                    fontWeight =
                        FontWeight.SemiBold
                )
            }
        }
    }
}


/*
 * =============================================================
 * VIDEO DURATION
 * =============================================================
 */

private fun formatDuration(
    durationMs: Long
): String {

    val totalSeconds =
        durationMs /
                1_000L

    val minutes =
        totalSeconds /
                60L

    val seconds =
        totalSeconds %
                60L

    return "%d:%02d"
        .format(
            minutes,
            seconds
        )
}