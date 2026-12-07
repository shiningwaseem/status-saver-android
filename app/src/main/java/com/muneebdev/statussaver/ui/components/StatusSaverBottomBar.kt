package com.muneebdev.statussaver.ui.components

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.muneebdev.statussaver.ui.navigation.AppDestination

@Composable
fun StatusSaverBottomBar(
    currentRoute: String?,
    onDestinationSelected:
        (AppDestination) -> Unit,
    modifier: Modifier = Modifier
) {

    NavigationBar(
        modifier =
            modifier
    ) {

        AppDestination
            .bottomNavigationItems
            .forEach {
                    destination ->

                NavigationBarItem(
                    selected =
                        currentRoute ==
                                destination.route,
                    onClick = {

                        onDestinationSelected(
                            destination
                        )
                    },
                    icon = {

                        Icon(
                            imageVector =
                                destination.icon,
                            contentDescription =
                                destination.label
                        )
                    },
                    label = {

                        Text(
                            text =
                                destination.label
                        )
                    }
                )
            }
    }
}