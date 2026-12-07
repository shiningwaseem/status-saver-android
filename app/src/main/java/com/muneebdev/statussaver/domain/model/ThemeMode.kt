package com.muneebdev.statussaver.domain.model

enum class ThemeMode(
    val displayName: String
) {

    SYSTEM(
        displayName = "System default"
    ),

    LIGHT(
        displayName = "Light"
    ),

    DARK(
        displayName = "Dark"
    )
}