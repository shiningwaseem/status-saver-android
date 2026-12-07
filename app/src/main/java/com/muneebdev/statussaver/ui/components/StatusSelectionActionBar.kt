package com.muneebdev.statussaver.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.SaveAlt
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

private data class SelectionAction(
    val key: String,
    val label: String,
    val icon: ImageVector,
    val onClick: () -> Unit
)

@Composable
fun StatusSelectionActionBar(
    selectedCount: Int,
    totalCount: Int,
    canSave: Boolean,
    canFavorite: Boolean,
    canUnfavorite: Boolean,
    canDeleteSaved: Boolean,
    onSelectAll: () -> Unit,
    onClear: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onFavorite: () -> Unit,
    onUnfavorite: () -> Unit,
    onDeleteSaved: () -> Unit,
    modifier: Modifier = Modifier
) {

    var showUnfavoriteDialog by
    remember {
        mutableStateOf(
            false
        )
    }

    var showDeleteDialog by
    remember {
        mutableStateOf(
            false
        )
    }

    val actions =
        buildList {

            if (
                canSave
            ) {

                add(
                    SelectionAction(
                        key =
                            "save",
                        label =
                            "Save",
                        icon =
                            Icons.Rounded.SaveAlt,
                        onClick =
                            onSave
                    )
                )
            }

            add(
                SelectionAction(
                    key =
                        "share",
                    label =
                        "Share",
                    icon =
                        Icons.Rounded.Share,
                    onClick =
                        onShare
                )
            )

            if (
                canFavorite
            ) {

                add(
                    SelectionAction(
                        key =
                            "favorite",
                        label =
                            "Favorite",
                        icon =
                            Icons.Rounded.Favorite,
                        onClick =
                            onFavorite
                    )
                )
            }

            if (
                canUnfavorite
            ) {

                add(
                    SelectionAction(
                        key =
                            "unfavorite",
                        label =
                            "Unfavorite",
                        icon =
                            Icons.Rounded.FavoriteBorder,
                        onClick = {

                            showUnfavoriteDialog =
                                true
                        }
                    )
                )
            }

            if (
                canDeleteSaved
            ) {

                add(
                    SelectionAction(
                        key =
                            "delete",
                        label =
                            "Delete Saved",
                        icon =
                            Icons.Rounded.Delete,
                        onClick = {

                            showDeleteDialog =
                                true
                        }
                    )
                )
            }
        }

    Column(
        modifier =
            modifier.fillMaxWidth()
    ) {

        androidx.compose.foundation.layout.Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        start = 16.dp,
                        end = 8.dp,
                        top = 8.dp,
                        bottom = 4.dp
                    ),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text =
                    "$selectedCount selected",
                style =
                    MaterialTheme
                        .typography
                        .titleMedium,
                modifier =
                    Modifier.weight(
                        1f
                    )
            )

            if (
                selectedCount <
                totalCount
            ) {

                TextButton(
                    onClick =
                        onSelectAll
                ) {

                    Text(
                        text =
                            "Select All"
                    )
                }
            }

            IconButton(
                onClick =
                    onClear
            ) {

                Icon(
                    imageVector =
                        Icons.Rounded.Close,
                    contentDescription =
                        "Clear selection"
                )
            }
        }

        LazyRow(
            modifier =
                Modifier.fillMaxWidth(),
            contentPadding =
                PaddingValues(
                    horizontal = 14.dp,
                    vertical = 6.dp
                ),
            horizontalArrangement =
                Arrangement.spacedBy(
                    8.dp
                )
        ) {

            items(
                items =
                    actions,
                key = {
                        action ->
                    action.key
                }
            ) { action ->

                FilledTonalButton(
                    onClick =
                        action.onClick
                ) {

                    Icon(
                        imageVector =
                            action.icon,
                        contentDescription =
                            null
                    )

                    Text(
                        modifier =
                            Modifier.padding(
                                start = 6.dp
                            ),
                        text =
                            action.label
                    )
                }
            }
        }

        HorizontalDivider()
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
                        "Are you sure you want to remove the selected statuses from Favorites?"
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        showUnfavoriteDialog =
                            false

                        onUnfavorite()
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
                        "Delete Saved Copies?"
                )
            },
            text = {

                Text(
                    text =
                        "Are you sure? This will delete the selected saved copies from your device. Original WhatsApp statuses will not be deleted."
                )
            },
            confirmButton = {

                TextButton(
                    onClick = {

                        showDeleteDialog =
                            false

                        onDeleteSaved()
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
}