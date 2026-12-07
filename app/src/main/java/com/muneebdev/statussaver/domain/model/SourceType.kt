package com.muneebdev.statussaver.domain.model

enum class SourceType(
    val displayName: String,
    val databaseId: Int
) {

    WHATSAPP(
        displayName = "WhatsApp",
        databaseId = 1
    ),

    WHATSAPP_BUSINESS(
        displayName = "WhatsApp Business",
        databaseId = 2
    )
}