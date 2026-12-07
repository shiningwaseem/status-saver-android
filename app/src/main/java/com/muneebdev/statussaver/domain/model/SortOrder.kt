package com.muneebdev.statussaver.domain.model

enum class SortOrder(
    val displayName: String
) {
    NEWEST_FIRST(
        displayName = "Newest first"
    ),

    OLDEST_FIRST(
        displayName = "Oldest first"
    )
}