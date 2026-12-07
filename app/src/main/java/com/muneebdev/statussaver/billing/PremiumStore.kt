package com.muneebdev.statussaver.billing

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class PremiumStore @Inject constructor(

    @ApplicationContext
    context: Context

) {


    private val preferences =
        context.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )


    private val _isPremium =
        MutableStateFlow(

            preferences.getBoolean(
                KEY_PREMIUM,
                false
            )
        )


    val isPremium =
        _isPremium.asStateFlow()


    fun setPremium(
        premium: Boolean
    ) {

        preferences
            .edit()
            .putBoolean(
                KEY_PREMIUM,
                premium
            )
            .apply()


        _isPremium.value =
            premium
    }


    companion object {


        private const val PREFS_NAME =
            "premium_preferences"


        /*
         * Purana key intentionally same rakha hai
         * taake existing lifetime purchasers /
         * installations ka premium state lose
         * na ho.
         */

        private const val KEY_PREMIUM =
            "remove_ads_purchased"
    }
}