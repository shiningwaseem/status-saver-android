package com.muneebdev.statussaver.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.LinkOff
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.muneebdev.statussaver.domain.model.FolderConnection
import com.muneebdev.statussaver.domain.model.SourceType

@Composable
fun FolderSourceCard(
    sourceType: SourceType,
    icon: ImageVector,
    connection: FolderConnection?,
    onConnectOrChange: () -> Unit,
    modifier: Modifier = Modifier,
    onBrowse: (() -> Unit)? = null,
    onDisconnect: (() -> Unit)? = null
) {

    val isConnected =
        connection != null

    Card(
        modifier =
            modifier.fillMaxWidth(),
        colors =
            CardDefaults.cardColors(
                containerColor =
                    MaterialTheme
                        .colorScheme
                        .surface
            ),
        elevation =
            CardDefaults.cardElevation(
                defaultElevation =
                    2.dp
            )
    ) {

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        18.dp
                    )
        ) {

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Icon(
                    imageVector =
                        icon,
                    contentDescription =
                        null,
                    modifier =
                        Modifier.size(
                            32.dp
                        ),
                    tint =
                        MaterialTheme
                            .colorScheme
                            .primary
                )

                Spacer(
                    modifier =
                        Modifier.width(
                            14.dp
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
                            sourceType
                                .displayName,
                        style =
                            MaterialTheme
                                .typography
                                .titleMedium,
                        fontWeight =
                            FontWeight.SemiBold
                    )

                    Text(
                        modifier =
                            Modifier.padding(
                                top = 3.dp
                            ),
                        text =
                            if (
                                isConnected
                            ) {

                                connection
                                    ?.displayName
                                    ?: "Connected"
                            } else {

                                "No folder connected"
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
                }

                Icon(
                    imageVector =
                        if (
                            isConnected
                        ) {

                            Icons.Rounded
                                .CheckCircle
                        } else {

                            Icons.Rounded
                                .LinkOff
                        },
                    contentDescription =
                        if (
                            isConnected
                        ) {

                            "Connected"
                        } else {

                            "Not connected"
                        },
                    tint =
                        if (
                            isConnected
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
            }

            if (
                isConnected &&
                onBrowse != null
            ) {

                Button(
                    onClick =
                        onBrowse,
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                top = 16.dp
                            )
                ) {

                    Icon(
                        imageVector =
                            Icons.Rounded
                                .PhotoLibrary,
                        contentDescription =
                            null
                    )

                    Spacer(
                        modifier =
                            Modifier.width(
                                8.dp
                            )
                    )

                    Text(
                        text =
                            "View Statuses"
                    )
                }
            }

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            top = 10.dp
                        ),
                horizontalArrangement =
                    Arrangement.spacedBy(
                        10.dp
                    )
            ) {

                if (
                    isConnected
                ) {

                    OutlinedButton(
                        onClick =
                            onConnectOrChange,
                        modifier =
                            Modifier.weight(
                                1f
                            )
                    ) {

                        Text(
                            text =
                                "Change Folder"
                        )
                    }
                } else {

                    Button(
                        onClick =
                            onConnectOrChange,
                        modifier =
                            Modifier.weight(
                                1f
                            )
                    ) {

                        Text(
                            text =
                                "Connect Folder"
                        )
                    }
                }

                if (
                    isConnected &&
                    onDisconnect != null
                ) {

                    OutlinedButton(
                        onClick =
                            onDisconnect,
                        modifier =
                            Modifier.weight(
                                1f
                            )
                    ) {

                        Text(
                            text =
                                "Disconnect"
                        )
                    }
                }
            }
        }
    }
}