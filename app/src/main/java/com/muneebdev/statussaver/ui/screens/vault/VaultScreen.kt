package com.muneebdev.statussaver.ui.screens.vault

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muneebdev.statussaver.domain.model.MediaType
import com.muneebdev.statussaver.security.VaultItem
import com.muneebdev.statussaver.storage.formatStorageBytes
import kotlinx.coroutines.flow.collectLatest

@Composable
fun VaultRoute(
    onBack: () -> Unit,
    onOpenItem: (String) -> Unit,
    viewModel: VaultViewModel = hiltViewModel()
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
            .collectLatest {
                    message ->

                snackbarHostState
                    .showSnackbar(
                        message
                    )
            }
    }

    VaultScreen(
        uiState =
            uiState,
        snackbarHostState =
            snackbarHostState,
        onBack =
            onBack,
        onOpenItem =
            onOpenItem,
        onToggleSavedSelection =
            viewModel::toggleSavedSelection,
        onSelectAllSaved =
            viewModel::selectAllSaved,
        onClearSavedSelection =
            viewModel::clearSavedSelection,
        onAddSelected =
            viewModel::addSelectedToVault,
        onStartVaultSelection =
            viewModel::startVaultSelection,
        onToggleVaultSelection =
            viewModel::toggleVaultSelection,
        onSelectAllVault =
            viewModel::selectAllVault,
        onClearVaultSelection =
            viewModel::clearVaultSelection,
        onDeleteSelected =
            viewModel::deleteSelectedVaultItems
    )
}

@Composable
fun VaultScreen(
    uiState: VaultUiState,
    snackbarHostState: SnackbarHostState,
    onBack: () -> Unit,
    onOpenItem: (String) -> Unit,
    onToggleSavedSelection: (Long) -> Unit,
    onSelectAllSaved: () -> Unit,
    onClearSavedSelection: () -> Unit,
    onAddSelected: () -> Unit,
    onStartVaultSelection: (String) -> Unit,
    onToggleVaultSelection: (String) -> Unit,
    onSelectAllVault: () -> Unit,
    onClearVaultSelection: () -> Unit,
    onDeleteSelected: () -> Unit,
    modifier: Modifier = Modifier
) {

    var showAddDialog by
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

    BackHandler(
        enabled =
            uiState.selectionMode
    ) {

        onClearVaultSelection()
    }

    Box(
        modifier =
            modifier.fillMaxSize()
    ) {

        if (
            !uiState.appLockConfigured ||
            !uiState.appLockEnabled
        ) {

            VaultRequiresLockScreen(
                onBack =
                    onBack
            )

        } else {

            Column(
                modifier =
                    Modifier.fillMaxSize()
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
                            if (
                                uiState.selectionMode
                            ) {
                                onClearVaultSelection
                            } else {
                                onBack
                            }
                    ) {

                        Icon(
                            imageVector =
                                if (
                                    uiState.selectionMode
                                ) {
                                    Icons.Rounded.Close
                                } else {
                                    Icons.Rounded.ArrowBack
                                },
                            contentDescription =
                                "Back"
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
                                if (
                                    uiState.selectionMode
                                ) {

                                    "${uiState.selectedVaultIds.size} selected"

                                } else {

                                    "Private Vault"
                                },
                            style =
                                MaterialTheme
                                    .typography
                                    .titleLarge,
                            fontWeight =
                                FontWeight.Bold
                        )

                        Text(
                            text =
                                if (
                                    uiState.selectionMode
                                ) {

                                    formatStorageBytes(
                                        uiState.selectedVaultBytes
                                    )

                                } else {

                                    "Encrypted private media"
                                },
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
                        uiState.selectionMode
                    ) {

                        TextButton(
                            onClick =
                                onSelectAllVault
                        ) {

                            Text(
                                "Select All"
                            )
                        }

                        IconButton(
                            enabled =
                                !uiState.isDeleting,
                            onClick = {

                                showDeleteDialog =
                                    true
                            }
                        ) {

                            if (
                                uiState.isDeleting
                            ) {

                                CircularProgressIndicator(
                                    modifier =
                                        Modifier.size(
                                            22.dp
                                        ),
                                    strokeWidth =
                                        2.dp
                                )

                            } else {

                                Icon(
                                    imageVector =
                                        Icons.Rounded.Delete,
                                    contentDescription =
                                        "Delete"
                                )
                            }
                        }

                    } else {

                        IconButton(
                            enabled =
                                !uiState.isAdding,
                            onClick = {

                                showAddDialog =
                                    true
                            }
                        ) {

                            Icon(
                                imageVector =
                                    Icons.Rounded.Add,
                                contentDescription =
                                    "Add to Vault"
                            )
                        }
                    }
                }

                VaultSecurityCard(
                    itemCount =
                        uiState.vaultItems.size,
                    totalBytes =
                        uiState.totalVaultBytes
                )

                if (
                    uiState.vaultItems.isEmpty()
                ) {

                    VaultEmptyState(
                        hasSavedMedia =
                            uiState.savedMedia
                                .isNotEmpty(),
                        onAdd = {

                            showAddDialog =
                                true
                        },
                        modifier =
                            Modifier.weight(
                                1f
                            )
                    )

                } else {

                    LazyColumn(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .weight(
                                    1f
                                )
                    ) {

                        items(
                            items =
                                uiState.vaultItems,
                            key = {
                                    item ->

                                item.id
                            }
                        ) {
                                item ->

                            VaultMediaRow(
                                item =
                                    item,
                                selectionMode =
                                    uiState.selectionMode,
                                isSelected =
                                    item.id in
                                            uiState.selectedVaultIds,
                                onClick = {

                                    if (
                                        uiState.selectionMode
                                    ) {

                                        onToggleVaultSelection(
                                            item.id
                                        )

                                    } else {

                                        onOpenItem(
                                            item.id
                                        )
                                    }
                                },
                                onLongClick = {

                                    onStartVaultSelection(
                                        item.id
                                    )
                                }
                            )
                        }

                        item {

                            Spacer(
                                modifier =
                                    Modifier.height(
                                        30.dp
                                    )
                            )
                        }
                    }
                }
            }
        }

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
        showAddDialog
    ) {

        AddToVaultDialog(
            uiState =
                uiState,
            onDismiss = {

                showAddDialog =
                    false

                onClearSavedSelection()
            },
            onToggleSelection =
                onToggleSavedSelection,
            onSelectAll =
                onSelectAllSaved,
            onAdd = {

                onAddSelected()

                showAddDialog =
                    false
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
                    "Delete from Private Vault?"
                )
            },
            text = {

                Text(
                    "Delete ${uiState.selectedVaultIds.size} encrypted Vault item(s) (${formatStorageBytes(uiState.selectedVaultBytes)})? Their original Saved/WhatsApp media will not be deleted."
                )
            },
            confirmButton = {

                Button(
                    onClick = {

                        showDeleteDialog =
                            false

                        onDeleteSelected()
                    }
                ) {

                    Text(
                        "Delete"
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
                        "Cancel"
                    )
                }
            }
        )
    }
}

@Composable
private fun VaultSecurityCard(
    itemCount: Int,
    totalBytes: Long
) {

    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme
                        .colorScheme
                        .primaryContainer
            )
    ) {

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        16.dp
                    ),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Surface(
                modifier =
                    Modifier.size(
                        48.dp
                    ),
                shape =
                    RoundedCornerShape(
                        14.dp
                    ),
                color =
                    MaterialTheme
                        .colorScheme
                        .primary
            ) {

                Box(
                    contentAlignment =
                        Alignment.Center
                ) {

                    Icon(
                        imageVector =
                            Icons.Rounded.Lock,
                        contentDescription =
                            null,
                        tint =
                            MaterialTheme
                                .colorScheme
                                .onPrimary
                    )
                }
            }

            Column(
                modifier =
                    Modifier
                        .weight(
                            1f
                        )
                        .padding(
                            start = 14.dp
                        )
            ) {

                Text(
                    text =
                        "AES-256 Encrypted",
                    fontWeight =
                        FontWeight.Bold,
                    color =
                        MaterialTheme
                            .colorScheme
                            .onPrimaryContainer
                )

                Text(
                    modifier =
                        Modifier.padding(
                            top = 3.dp
                        ),
                    text =
                        "$itemCount items · ${formatStorageBytes(totalBytes)}",
                    style =
                        MaterialTheme
                            .typography
                            .bodySmall,
                    color =
                        MaterialTheme
                            .colorScheme
                            .onPrimaryContainer
                )

                Text(
                    modifier =
                        Modifier.padding(
                            top = 3.dp
                        ),
                    text =
                        "Protected by Android Keystore",
                    style =
                        MaterialTheme
                            .typography
                            .labelSmall,
                    color =
                        MaterialTheme
                            .colorScheme
                            .onPrimaryContainer
                )
            }
        }
    }
}

@OptIn(
    ExperimentalFoundationApi::class
)
@Composable
private fun VaultMediaRow(
    item: VaultItem,
    selectionMode: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {

    Card(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 5.dp
                )
                .combinedClickable(
                    onClick =
                        onClick,
                    onLongClick =
                        onLongClick
                ),
        border =
            if (
                isSelected
            ) {

                BorderStroke(
                    width =
                        2.dp,
                    color =
                        MaterialTheme
                            .colorScheme
                            .primary
                )

            } else {

                null
            }
    ) {

        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        14.dp
                    ),
            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Surface(
                modifier =
                    Modifier.size(
                        48.dp
                    ),
                shape =
                    RoundedCornerShape(
                        12.dp
                    ),
                color =
                    MaterialTheme
                        .colorScheme
                        .secondaryContainer
            ) {

                Box(
                    contentAlignment =
                        Alignment.Center
                ) {

                    Icon(
                        imageVector =
                            when (
                                item.mediaType
                            ) {

                                MediaType.IMAGE ->
                                    Icons.Rounded.Image

                                MediaType.VIDEO ->
                                    Icons.Rounded.Videocam
                            },
                        contentDescription =
                            null
                    )
                }
            }

            Column(
                modifier =
                    Modifier
                        .weight(
                            1f
                        )
                        .padding(
                            horizontal = 12.dp
                        )
            ) {

                Text(
                    text =
                        item.fileName,
                    maxLines =
                        1,
                    overflow =
                        TextOverflow.Ellipsis,
                    fontWeight =
                        FontWeight.SemiBold
                )

                Text(
                    modifier =
                        Modifier.padding(
                            top = 3.dp
                        ),
                    text =
                        "${if (item.mediaType == MediaType.IMAGE) "Image" else "Video"} · ${formatStorageBytes(item.sizeBytes)}",
                    style =
                        MaterialTheme
                            .typography
                            .bodySmall,
                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )

                Text(
                    modifier =
                        Modifier.padding(
                            top = 2.dp
                        ),
                    text =
                        "Encrypted · Tap to preview",
                    style =
                        MaterialTheme
                            .typography
                            .labelSmall,
                    color =
                        MaterialTheme
                            .colorScheme
                            .primary
                )
            }

            if (
                selectionMode
            ) {

                Icon(
                    imageVector =
                        Icons.Rounded.CheckCircle,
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
                                .outline
                        }
                )
            }
        }
    }
}

@Composable
private fun VaultEmptyState(
    hasSavedMedia: Boolean,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier
) {

    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .padding(
                    32.dp
                ),
        horizontalAlignment =
            Alignment.CenterHorizontally,
        verticalArrangement =
            Arrangement.Center
    ) {

        Icon(
            imageVector =
                Icons.Rounded.Lock,
            contentDescription =
                null,
            modifier =
                Modifier.size(
                    58.dp
                ),
            tint =
                MaterialTheme
                    .colorScheme
                    .primary
        )

        Text(
            modifier =
                Modifier.padding(
                    top = 16.dp
                ),
            text =
                "Your Vault is Empty",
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
                    top = 7.dp
                ),
            text =
                if (
                    hasSavedMedia
                ) {

                    "Add saved photos or videos to encrypted private storage."

                } else {

                    "Save a WhatsApp status first, then add it to your Private Vault."
                },
            style =
                MaterialTheme
                    .typography
                    .bodyMedium,
            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant
        )

        if (
            hasSavedMedia
        ) {

            FilledTonalButton(
                modifier =
                    Modifier.padding(
                        top = 20.dp
                    ),
                onClick =
                    onAdd
            ) {

                Icon(
                    imageVector =
                        Icons.Rounded.Add,
                    contentDescription =
                        null
                )

                Text(
                    modifier =
                        Modifier.padding(
                            start = 8.dp
                        ),
                    text =
                        "Add from Saved"
                )
            }
        }
    }
}

@Composable
private fun AddToVaultDialog(
    uiState: VaultUiState,
    onDismiss: () -> Unit,
    onToggleSelection: (Long) -> Unit,
    onSelectAll: () -> Unit,
    onAdd: () -> Unit
) {

    AlertDialog(
        onDismissRequest =
            onDismiss,
        title = {

            Text(
                "Add to Private Vault"
            )
        },
        text = {

            if (
                uiState.savedMedia
                    .isEmpty()
            ) {

                Text(
                    "There is no saved media available. Save a status first."
                )

            } else {

                Column {

                    Row(
                        modifier =
                            Modifier.fillMaxWidth(),
                        verticalAlignment =
                            Alignment.CenterVertically
                    ) {

                        Text(
                            modifier =
                                Modifier.weight(
                                    1f
                                ),
                            text =
                                "${uiState.selectedSavedIds.size} selected",
                            fontWeight =
                                FontWeight.SemiBold
                        )

                        TextButton(
                            onClick =
                                onSelectAll
                        ) {

                            Text(
                                "Select All"
                            )
                        }
                    }

                    HorizontalDivider()

                    LazyColumn(
                        modifier =
                            Modifier.height(
                                330.dp
                            )
                    ) {

                        items(
                            items =
                                uiState.savedMedia,
                            key = {
                                    media ->

                                media.id
                            }
                        ) {
                                media ->

                            Row(
                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            vertical = 7.dp
                                        ),
                                verticalAlignment =
                                    Alignment.CenterVertically
                            ) {

                                Checkbox(
                                    checked =
                                        media.id in
                                                uiState.selectedSavedIds,
                                    onCheckedChange = {

                                        onToggleSelection(
                                            media.id
                                        )
                                    }
                                )

                                Icon(
                                    imageVector =
                                        when (
                                            media.mediaType
                                        ) {

                                            MediaType.IMAGE ->
                                                Icons.Rounded.Image

                                            MediaType.VIDEO ->
                                                Icons.Rounded.Videocam
                                        },
                                    contentDescription =
                                        null,
                                    modifier =
                                        Modifier.padding(
                                            horizontal = 8.dp
                                        )
                                )

                                Column(
                                    modifier =
                                        Modifier.weight(
                                            1f
                                        )
                                ) {

                                    Text(
                                        text =
                                            media.fileName,
                                        maxLines =
                                            1,
                                        overflow =
                                            TextOverflow.Ellipsis
                                    )

                                    Text(
                                        text =
                                            formatStorageBytes(
                                                media.size
                                            ),
                                        style =
                                            MaterialTheme
                                                .typography
                                                .labelSmall,
                                        color =
                                            MaterialTheme
                                                .colorScheme
                                                .onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {

            Button(
                enabled =
                    uiState.selectedSavedIds
                        .isNotEmpty() &&
                            !uiState.isAdding,
                onClick =
                    onAdd
            ) {

                if (
                    uiState.isAdding
                ) {

                    CircularProgressIndicator(
                        modifier =
                            Modifier.size(
                                18.dp
                            ),
                        strokeWidth =
                            2.dp
                    )

                } else {

                    Text(
                        "Encrypt & Add"
                    )
                }
            }
        },
        dismissButton = {

            TextButton(
                enabled =
                    !uiState.isAdding,
                onClick =
                    onDismiss
            ) {

                Text(
                    "Cancel"
                )
            }
        }
    )
}

@Composable
private fun VaultRequiresLockScreen(
    onBack: () -> Unit
) {

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(
                    30.dp
                ),
        horizontalAlignment =
            Alignment.CenterHorizontally,
        verticalArrangement =
            Arrangement.Center
    ) {

        Icon(
            imageVector =
                Icons.Rounded.Security,
            contentDescription =
                null,
            modifier =
                Modifier.size(
                    60.dp
                ),
            tint =
                MaterialTheme
                    .colorScheme
                    .primary
        )

        Text(
            modifier =
                Modifier.padding(
                    top = 16.dp
                ),
            text =
                "App Lock Required",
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
                "Enable the 6-digit App Lock before using Private Vault.",
            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant
        )

        Button(
            modifier =
                Modifier.padding(
                    top = 20.dp
                ),
            onClick =
                onBack
        ) {

            Text(
                "Back to Security"
            )
        }
    }
}