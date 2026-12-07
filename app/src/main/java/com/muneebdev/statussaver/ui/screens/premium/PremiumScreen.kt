package com.muneebdev.statussaver.ui.screens.premium

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muneebdev.statussaver.billing.BillingUiState
import kotlinx.coroutines.flow.collectLatest


@Composable
fun PremiumRoute(

    onBack: () -> Unit,

    viewModel:
    PremiumViewModel =
        hiltViewModel()

) {


    val state by
    viewModel
        .state
        .collectAsStateWithLifecycle()


    val context =
        LocalContext.current


    val activity =
        remember(
            context
        ) {

            context.findPremiumActivity()
        }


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


    PremiumScreen(

        state =
            state,

        snackbarHostState =
            snackbarHostState,

        onBack =
            onBack,

        onMonthlyPurchase = {

            activity
                ?.let {

                    viewModel
                        .purchaseMonthly(
                            it
                        )
                }
        },

        onYearlyPurchase = {

            activity
                ?.let {

                    viewModel
                        .purchaseYearly(
                            it
                        )
                }
        },

        onLifetimePurchase = {

            activity
                ?.let {

                    viewModel
                        .purchaseLifetime(
                            it
                        )
                }
        },

        onRestore =
            viewModel::restorePurchase
    )
}


@OptIn(
    ExperimentalMaterial3Api::class
)
@Composable
fun PremiumScreen(

    state:
    BillingUiState,

    snackbarHostState:
    SnackbarHostState,

    onBack:
        () -> Unit,

    onMonthlyPurchase:
        () -> Unit,

    onYearlyPurchase:
        () -> Unit,

    onLifetimePurchase:
        () -> Unit,

    onRestore:
        () -> Unit,

    modifier:
    Modifier =
        Modifier

) {


    Scaffold(

        modifier =
            modifier
                .fillMaxSize(),

        topBar = {

            TopAppBar(

                title = {

                    Text(
                        text =
                            "Premium"
                    )
                },

                navigationIcon = {

                    IconButton(
                        onClick =
                            onBack
                    ) {

                        Icon(

                            imageVector =
                                Icons
                                    .AutoMirrored
                                    .Rounded
                                    .ArrowBack,

                            contentDescription =
                                "Back"
                        )
                    }
                }
            )
        },

        snackbarHost = {

            SnackbarHost(
                hostState =
                    snackbarHostState
            )
        }

    ) {
            innerPadding ->


        LazyColumn(

            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(
                        innerPadding
                    ),

            contentPadding =
                PaddingValues(
                    start = 20.dp,
                    end = 20.dp,
                    top = 18.dp,
                    bottom = 40.dp
                ),

            verticalArrangement =
                Arrangement.spacedBy(
                    16.dp
                )

        ) {


            item {

                PremiumHeroCard(
                    isPremium =
                        state.isPremium
                )
            }


            /*
             * =================================================
             * BENEFITS
             * =================================================
             */

            item {

                Text(

                    text =
                        "Premium benefits",

                    style =
                        MaterialTheme
                            .typography
                            .titleLarge,

                    fontWeight =
                        FontWeight.Bold
                )
            }


            item {

                PremiumBenefitRow(

                    icon =
                        Icons.Rounded.Block,

                    title =
                        "Remove All Ads",

                    description =
                        "Banner and interstitial ads are completely removed while Premium is active."
                )
            }


            item {

                PremiumBenefitRow(

                    icon =
                        Icons.Rounded.Shield,

                    title =
                        "All Core Features Included",

                    description =
                        "Status saving, Favorites, App Lock and Private Vault remain available."
                )
            }


            item {

                PremiumBenefitRow(

                    icon =
                        Icons.Rounded.Restore,

                    title =
                        "Restore Purchases",

                    description =
                        "Restore eligible Premium purchases using the same Google Play account."
                )
            }


            /*
             * =================================================
             * ACTIVE PREMIUM
             * =================================================
             */

            if (
                state.isPremium
            ) {

                item {

                    ActivePremiumCard(
                        onRestore =
                            onRestore
                    )
                }

            } else {


                /*
                 * =============================================
                 * PLANS TITLE
                 * =============================================
                 */

                item {

                    Spacer(
                        modifier =
                            Modifier.height(
                                4.dp
                            )
                    )


                    Text(

                        text =
                            "Choose your plan",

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
                                top = 4.dp
                            ),

                        text =
                            "Choose Monthly, Yearly or Lifetime Premium.",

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


                /*
                 * =============================================
                 * LOADING
                 * =============================================
                 */

                if (
                    state.isLoading
                ) {

                    item {

                        Card(
                            modifier =
                                Modifier.fillMaxWidth()
                        ) {

                            Row(

                                modifier =
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            20.dp
                                        ),

                                verticalAlignment =
                                    Alignment.CenterVertically

                            ) {

                                CircularProgressIndicator(

                                    modifier =
                                        Modifier.size(
                                            22.dp
                                        ),

                                    strokeWidth =
                                        2.dp
                                )


                                Text(

                                    modifier =
                                        Modifier.padding(
                                            start = 12.dp
                                        ),

                                    text =
                                        "Loading Google Play prices…"
                                )
                            }
                        }
                    }
                }


                /*
                 * =============================================
                 * MONTHLY
                 * =============================================
                 */

                item {

                    PremiumPlanCard(

                        icon =
                            Icons.Rounded.CalendarMonth,

                        title =
                            "Monthly Premium",

                        subtitle =
                            "Flexible monthly subscription",

                        price =
                            state.monthlyPrice,

                        periodText =
                            "per month",

                        badge =
                            null,

                        recurringText =
                            "Auto-renews monthly until cancelled.",

                        enabled =
                            !state.isLoading &&
                                    state.monthlyProductDetails != null &&
                                    !state.monthlyOfferToken.isNullOrBlank(),

                        buttonText =
                            "Choose Monthly",

                        onPurchase =
                            onMonthlyPurchase
                    )
                }


                /*
                 * =============================================
                 * YEARLY
                 * =============================================
                 */

                item {

                    PremiumPlanCard(

                        icon =
                            Icons.Rounded.Star,

                        title =
                            "Yearly Premium",

                        subtitle =
                            "Best value for regular users",

                        price =
                            state.yearlyPrice,

                        periodText =
                            "per year",

                        badge =
                            "BEST VALUE",

                        recurringText =
                            "Auto-renews yearly until cancelled.",

                        enabled =
                            !state.isLoading &&
                                    state.yearlyProductDetails != null &&
                                    !state.yearlyOfferToken.isNullOrBlank(),

                        buttonText =
                            "Choose Yearly",

                        onPurchase =
                            onYearlyPurchase
                    )
                }


                /*
                 * =============================================
                 * LIFETIME
                 * =============================================
                 */

                item {

                    PremiumPlanCard(

                        icon =
                            Icons.Rounded.WorkspacePremium,

                        title =
                            "Lifetime Premium",

                        subtitle =
                            "Pay once and keep Premium",

                        price =
                            state.lifetimePrice,

                        periodText =
                            "one-time payment",

                        badge =
                            "LIFETIME",

                        recurringText =
                            "One-time purchase. No recurring subscription.",

                        enabled =
                            !state.isLoading &&
                                    state.lifetimeProductDetails != null,

                        buttonText =
                            "Choose Lifetime",

                        onPurchase =
                            onLifetimePurchase
                    )
                }


                /*
                 * =============================================
                 * RESTORE
                 * =============================================
                 */

                item {

                    FilledTonalButton(

                        modifier =
                            Modifier.fillMaxWidth(),

                        onClick =
                            onRestore

                    ) {

                        Icon(

                            imageVector =
                                Icons.Rounded.Restore,

                            contentDescription =
                                null
                        )


                        Text(

                            modifier =
                                Modifier.padding(
                                    start = 8.dp
                                ),

                            text =
                                "Restore Purchases"
                        )
                    }
                }
            }


            /*
             * =================================================
             * GOOGLE PLAY DISCLAIMER
             * =================================================
             */

            item {

                Text(

                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .padding(
                                top = 6.dp
                            ),

                    text =
                        "Payments are securely processed by Google Play. Monthly and Yearly plans automatically renew unless cancelled. Lifetime Premium is a one-time purchase. Google Play shows the final local price and payment details before purchase.",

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
    }
}


/*
 * =============================================================
 * HERO
 * =============================================================
 */

@Composable
private fun PremiumHeroCard(
    isPremium: Boolean
) {


    Card(

        modifier =
            Modifier.fillMaxWidth(),

        colors =
            CardDefaults.cardColors(

                containerColor =
                    MaterialTheme
                        .colorScheme
                        .primaryContainer
            )

    ) {


        Column(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        24.dp
                    ),

            horizontalAlignment =
                Alignment.CenterHorizontally

        ) {


            Icon(

                imageVector =
                    if (
                        isPremium
                    ) {

                        Icons.Rounded.CheckCircle

                    } else {

                        Icons.Rounded.WorkspacePremium
                    },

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


            Spacer(
                modifier =
                    Modifier.height(
                        14.dp
                    )
            )


            Text(

                text =
                    if (
                        isPremium
                    ) {

                        "Premium Active"

                    } else {

                        "Status Saver Premium"
                    },

                style =
                    MaterialTheme
                        .typography
                        .headlineSmall,

                fontWeight =
                    FontWeight.Bold
            )


            Spacer(
                modifier =
                    Modifier.height(
                        6.dp
                    )
            )


            Text(

                text =
                    if (
                        isPremium
                    ) {

                        "Thank you. Advertising is disabled."

                    } else {

                        "Enjoy an ad-free Status Saver experience."
                    },

                style =
                    MaterialTheme
                        .typography
                        .bodyMedium,

                textAlign =
                    TextAlign.Center,

                color =
                    MaterialTheme
                        .colorScheme
                        .onPrimaryContainer
            )
        }
    }
}


/*
 * =============================================================
 * BENEFIT ROW
 * =============================================================
 */

@Composable
private fun PremiumBenefitRow(

    icon:
    ImageVector,

    title:
    String,

    description:
    String

) {


    Row(

        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    vertical = 4.dp
                ),

        verticalAlignment =
            Alignment.Top

    ) {


        Icon(

            imageVector =
                icon,

            contentDescription =
                null,

            tint =
                MaterialTheme
                    .colorScheme
                    .primary,

            modifier =
                Modifier.size(
                    26.dp
                )
        )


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
                    title,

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
                    description,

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
    }
}


/*
 * =============================================================
 * PLAN CARD
 * =============================================================
 */

@Composable
private fun PremiumPlanCard(

    icon:
    ImageVector,

    title:
    String,

    subtitle:
    String,

    price:
    String?,

    periodText:
    String,

    badge:
    String?,

    recurringText:
    String,

    enabled:
    Boolean,

    buttonText:
    String,

    onPurchase:
        () -> Unit

) {


    Card(

        modifier =
            Modifier.fillMaxWidth(),

        colors =
            CardDefaults.cardColors(

                containerColor =
                    MaterialTheme
                        .colorScheme
                        .surface
            )

    ) {


        Column(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        20.dp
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

                    tint =
                        MaterialTheme
                            .colorScheme
                            .primary,

                    modifier =
                        Modifier.size(
                            30.dp
                        )
                )


                Column(

                    modifier =
                        Modifier
                            .weight(
                                1f
                            )
                            .padding(
                                start = 12.dp
                            )

                ) {


                    Text(

                        text =
                            title,

                        style =
                            MaterialTheme
                                .typography
                                .titleMedium,

                        fontWeight =
                            FontWeight.Bold
                    )


                    Text(

                        text =
                            subtitle,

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
                    badge != null
                ) {

                    Surface(

                        color =
                            MaterialTheme
                                .colorScheme
                                .primaryContainer,

                        shape =
                            MaterialTheme
                                .shapes
                                .small

                    ) {

                        Text(

                            modifier =
                                Modifier.padding(
                                    horizontal = 9.dp,
                                    vertical = 5.dp
                                ),

                            text =
                                badge,

                            style =
                                MaterialTheme
                                    .typography
                                    .labelSmall,

                            fontWeight =
                                FontWeight.Bold,

                            color =
                                MaterialTheme
                                    .colorScheme
                                    .primary
                        )
                    }
                }
            }


            Spacer(
                modifier =
                    Modifier.height(
                        18.dp
                    )
            )


            if (
                price != null
            ) {

                Text(

                    text =
                        price,

                    style =
                        MaterialTheme
                            .typography
                            .headlineMedium,

                    fontWeight =
                        FontWeight.Bold,

                    color =
                        MaterialTheme
                            .colorScheme
                            .primary
                )


                Text(

                    text =
                        periodText,

                    style =
                        MaterialTheme
                            .typography
                            .bodySmall,

                    color =
                        MaterialTheme
                            .colorScheme
                            .onSurfaceVariant
                )

            } else {


                Text(

                    text =
                        "Price unavailable",

                    style =
                        MaterialTheme
                            .typography
                            .titleLarge,

                    fontWeight =
                        FontWeight.Bold
                )
            }


            Spacer(
                modifier =
                    Modifier.height(
                        8.dp
                    )
            )


            Text(

                text =
                    recurringText,

                style =
                    MaterialTheme
                        .typography
                        .bodySmall,

                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
            )


            Spacer(
                modifier =
                    Modifier.height(
                        18.dp
                    )
            )


            Button(

                modifier =
                    Modifier.fillMaxWidth(),

                enabled =
                    enabled,

                onClick =
                    onPurchase

            ) {


                Icon(

                    imageVector =
                        Icons.Rounded.WorkspacePremium,

                    contentDescription =
                        null
                )


                Text(

                    modifier =
                        Modifier.padding(
                            start = 8.dp
                        ),

                    text =
                        if (
                            price != null
                        ) {

                            "$buttonText • $price"

                        } else {

                            buttonText
                        }
                )
            }
        }
    }
}


/*
 * =============================================================
 * ACTIVE PREMIUM CARD
 * =============================================================
 */

@Composable
private fun ActivePremiumCard(
    onRestore: () -> Unit
) {


    Card(
        modifier =
            Modifier.fillMaxWidth()
    ) {


        Column(

            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(
                        20.dp
                    )

        ) {


            Row(
                verticalAlignment =
                    Alignment.CenterVertically
            ) {


                Icon(

                    imageVector =
                        Icons.Rounded.CheckCircle,

                    contentDescription =
                        null,

                    tint =
                        MaterialTheme
                            .colorScheme
                            .primary
                )


                Text(

                    modifier =
                        Modifier.padding(
                            start = 10.dp
                        ),

                    text =
                        "Premium is active",

                    style =
                        MaterialTheme
                            .typography
                            .titleMedium,

                    fontWeight =
                        FontWeight.Bold
                )
            }


            Spacer(
                modifier =
                    Modifier.height(
                        8.dp
                    )
            )


            Text(

                text =
                    "Ads are currently disabled on this installation.",

                style =
                    MaterialTheme
                        .typography
                        .bodyMedium,

                color =
                    MaterialTheme
                        .colorScheme
                        .onSurfaceVariant
            )


            Spacer(
                modifier =
                    Modifier.height(
                        16.dp
                    )
            )


            FilledTonalButton(

                modifier =
                    Modifier.fillMaxWidth(),

                onClick =
                    onRestore

            ) {


                Icon(

                    imageVector =
                        Icons.Rounded.Restore,

                    contentDescription =
                        null
                )


                Text(

                    modifier =
                        Modifier.padding(
                            start = 8.dp
                        ),

                    text =
                        "Verify / Restore Purchase"
                )
            }
        }
    }
}


/*
 * =============================================================
 * FIND ACTIVITY
 * =============================================================
 */

private fun Context.findPremiumActivity():
        Activity? {


    var current =
        this


    while (
        current is ContextWrapper
    ) {


        if (
            current is Activity
        ) {

            return current
        }


        current =
            current.baseContext
    }


    return null
}