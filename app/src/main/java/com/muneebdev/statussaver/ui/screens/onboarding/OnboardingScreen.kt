package com.muneebdev.statussaver.ui.screens.onboarding

import androidx.compose.foundation.background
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Business
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val title: String,
    val description: String,
    val icon: ImageVector
)

@Composable
fun OnboardingScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {

    val pages =
        listOf(
            OnboardingPage(
                title = "Save Status Easily",
                description =
                    "Browse WhatsApp status photos and videos, preview them and save the ones you want directly to your device.",
                icon = Icons.Rounded.PhotoLibrary
            ),
            OnboardingPage(
                title = "WhatsApp & Business",
                description =
                    "Connect WhatsApp and WhatsApp Business separately and manage statuses from both apps in one place.",
                icon = Icons.Rounded.Business
            ),
            OnboardingPage(
                title = "Your Privacy Matters",
                description =
                    "Status Saver only accesses the status folder you choose through Android's secure system folder picker. It does not read your chats or WhatsApp database.",
                icon = Icons.Rounded.Security
            ),
            OnboardingPage(
                title = "You're Ready",
                description =
                    "Save, share and favorite statuses, use image and video filters, and manage your saved media with ease.",
                icon = Icons.Rounded.CheckCircle
            )
        )

    val pagerState =
        rememberPagerState(
            pageCount = {
                pages.size
            }
        )

    val coroutineScope =
        rememberCoroutineScope()

    val isLastPage =
        pagerState.currentPage ==
                pages.lastIndex

    Surface(
        modifier =
            modifier.fillMaxSize(),
        color =
            MaterialTheme
                .colorScheme
                .background
    ) {

        Column(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = 24.dp,
                        vertical = 20.dp
                    )
        ) {

            Row(
                modifier =
                    Modifier.fillMaxWidth(),
                horizontalArrangement =
                    Arrangement.End
            ) {

                if (
                    !isLastPage
                ) {

                    TextButton(
                        onClick =
                            onFinished
                    ) {

                        Text(
                            text = "Skip",
                            color =
                                MaterialTheme
                                    .colorScheme
                                    .primary
                        )
                    }
                }
            }

            HorizontalPager(
                state =
                    pagerState,
                modifier =
                    Modifier
                        .weight(
                            1f
                        )
                        .fillMaxWidth()
            ) { pageIndex ->

                val page =
                    pages[
                        pageIndex
                    ]

                OnboardingPageContent(
                    page =
                        page
                )
            }

            PageIndicators(
                pageCount =
                    pages.size,
                selectedPage =
                    pagerState.currentPage
            )

            Spacer(
                modifier =
                    Modifier.height(
                        28.dp
                    )
            )

            Button(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(
                            54.dp
                        ),
                shape =
                    RoundedCornerShape(
                        16.dp
                    ),
                onClick = {

                    if (
                        isLastPage
                    ) {

                        onFinished()

                    } else {

                        coroutineScope.launch {

                            pagerState
                                .animateScrollToPage(
                                    pagerState.currentPage + 1
                                )
                        }
                    }
                }
            ) {

                Text(
                    text =
                        if (
                            isLastPage
                        ) {
                            "Get Started"
                        } else {
                            "Next"
                        },
                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,
                    fontWeight =
                        FontWeight.SemiBold
                )
            }

            Spacer(
                modifier =
                    Modifier.height(
                        8.dp
                    )
            )
        }
    }
}

@Composable
private fun OnboardingPageContent(
    page: OnboardingPage
) {

    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .padding(
                    horizontal = 10.dp
                ),
        horizontalAlignment =
            Alignment.CenterHorizontally,
        verticalArrangement =
            Arrangement.Center
    ) {

        Surface(
            modifier =
                Modifier.size(
                    132.dp
                ),
            shape =
                CircleShape,
            color =
                MaterialTheme
                    .colorScheme
                    .primaryContainer
        ) {

            Box(
                modifier =
                    Modifier.fillMaxSize(),
                contentAlignment =
                    Alignment.Center
            ) {

                Icon(
                    imageVector =
                        page.icon,
                    contentDescription =
                        null,
                    modifier =
                        Modifier.size(
                            64.dp
                        ),
                    tint =
                        MaterialTheme
                            .colorScheme
                            .onPrimaryContainer
                )
            }
        }

        Spacer(
            modifier =
                Modifier.height(
                    38.dp
                )
        )

        Text(
            text =
                page.title,
            style =
                MaterialTheme
                    .typography
                    .headlineMedium,
            fontWeight =
                FontWeight.Bold,
            color =
                MaterialTheme
                    .colorScheme
                    .onBackground,
            textAlign =
                TextAlign.Center
        )

        Spacer(
            modifier =
                Modifier.height(
                    16.dp
                )
        )

        Text(
            text =
                page.description,
            style =
                MaterialTheme
                    .typography
                    .bodyLarge,
            color =
                MaterialTheme
                    .colorScheme
                    .onSurfaceVariant,
            textAlign =
                TextAlign.Center
        )
    }
}

@Composable
private fun PageIndicators(
    pageCount: Int,
    selectedPage: Int
) {

    Row(
        modifier =
            Modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.Center,
        verticalAlignment =
            Alignment.CenterVertically
    ) {

        repeat(
            pageCount
        ) { index ->

            val selected =
                index ==
                        selectedPage

            Box(
                modifier =
                    Modifier
                        .padding(
                            horizontal = 4.dp
                        )
                        .size(
                            width =
                                if (
                                    selected
                                ) {
                                    24.dp
                                } else {
                                    8.dp
                                },
                            height =
                                8.dp
                        )
                        .background(
                            color =
                                if (
                                    selected
                                ) {

                                    MaterialTheme
                                        .colorScheme
                                        .primary

                                } else {

                                    MaterialTheme
                                        .colorScheme
                                        .outlineVariant
                                },
                            shape =
                                CircleShape
                        )
            )
        }
    }
}