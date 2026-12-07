package com.muneebdev.statussaver.ui.ads

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.muneebdev.statussaver.ads.AdMobManager

@Composable
fun PremiumAwareBannerAd(
    modifier: Modifier = Modifier,
    viewModel: AdsViewModel
) {

    val isPremium by
    viewModel
        .isPremium
        .collectAsStateWithLifecycle()

    val canRequestAds by
    viewModel
        .canRequestAds
        .collectAsStateWithLifecycle()

    /*
     * IMPORTANT:
     *
     * No Premium ads.
     * No ad request before UMP allows ads.
     */
    if (
        isPremium ||
        !canRequestAds
    ) {

        return
    }

    TestBannerAd(
        modifier =
            modifier
    )
}

@Composable
private fun TestBannerAd(
    modifier: Modifier = Modifier
) {

    val context =
        LocalContext.current

    val lifecycleOwner =
        LocalLifecycleOwner.current

    val adView =
        remember(
            context
        ) {

            AdView(
                context
            ).apply {

                adUnitId =
                    AdMobManager
                        .TEST_BANNER_AD_UNIT_ID

                setAdSize(
                    AdSize.BANNER
                )

                /*
                 * This line is now reached only
                 * after UMP canRequestAds() is true.
                 */
                loadAd(
                    AdRequest
                        .Builder()
                        .build()
                )
            }
        }

    DisposableEffect(
        lifecycleOwner,
        adView
    ) {

        val observer =
            LifecycleEventObserver {
                    _,
                    event ->

                when (
                    event
                ) {

                    Lifecycle.Event.ON_RESUME -> {

                        adView.resume()
                    }

                    Lifecycle.Event.ON_PAUSE -> {

                        adView.pause()
                    }

                    Lifecycle.Event.ON_DESTROY -> {

                        adView.destroy()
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

            adView.destroy()
        }
    }

    Box(
        modifier =
            modifier
                .fillMaxWidth()
                .height(
                    50.dp
                ),
        contentAlignment =
            Alignment.Center
    ) {

        AndroidView(
            factory = {

                adView
            },
            modifier =
                Modifier.fillMaxWidth()
        )
    }
}