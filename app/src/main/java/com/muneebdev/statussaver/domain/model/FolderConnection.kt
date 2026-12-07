package com.muneebdev.statussaver.domain.model

data class FolderConnection(
    val id: Long = 0L,
    val sourceType: SourceType,
    val treeUri: String,
    val displayName: String,
    val connectedAt: Long,
    val lastCheckedAt: Long? = null
)