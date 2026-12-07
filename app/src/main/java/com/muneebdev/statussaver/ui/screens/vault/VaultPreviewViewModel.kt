package com.muneebdev.statussaver.ui.screens.vault

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muneebdev.statussaver.security.VaultItem
import com.muneebdev.statussaver.security.VaultRepository
import com.muneebdev.statussaver.security.VaultShareManager
import com.muneebdev.statussaver.security.VaultShareResult
import com.muneebdev.statussaver.security.VaultShareTarget
import com.muneebdev.statussaver.security.VaultTempMediaManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VaultPreviewUiState(
    val isLoading: Boolean =
        true,
    val item: VaultItem? =
        null,
    val tempFilePath: String? =
        null,
    val errorMessage: String? =
        null,
    val isSharing: Boolean =
        false
)

@HiltViewModel
class VaultPreviewViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val vaultRepository:
    VaultRepository,
    private val tempMediaManager:
    VaultTempMediaManager,
    private val shareManager:
    VaultShareManager
) : ViewModel() {

    private val itemId =
        savedStateHandle
            .get<String>(
                VAULT_ITEM_ID_ARGUMENT
            )
            .orEmpty()

    private val _uiState =
        MutableStateFlow(
            VaultPreviewUiState()
        )

    val uiState =
        _uiState.asStateFlow()

    private val _messages =
        MutableSharedFlow<String>(
            extraBufferCapacity =
                2
        )

    val messages:
            Flow<String> =
        _messages.asSharedFlow()

    init {

        loadPreview()
    }

    private fun loadPreview() {

        viewModelScope.launch {

            if (
                itemId.isBlank()
            ) {

                _uiState.value =
                    VaultPreviewUiState(
                        isLoading =
                            false,
                        errorMessage =
                            "Invalid Vault item."
                    )

                return@launch
            }

            val item =
                vaultRepository
                    .items
                    .value
                    .firstOrNull {
                            vaultItem ->

                        vaultItem.id ==
                                itemId
                    }

            if (
                item == null
            ) {

                _uiState.value =
                    VaultPreviewUiState(
                        isLoading =
                            false,
                        errorMessage =
                            "Vault item was not found."
                    )

                return@launch
            }

            _uiState.update {
                    current ->

                current.copy(
                    item =
                        item,
                    isLoading =
                        true,
                    errorMessage =
                        null
                )
            }

            try {

                val file =
                    tempMediaManager
                        .preparePreviewFile(
                            item
                        )

                _uiState.update {
                        current ->

                    current.copy(
                        isLoading =
                            false,
                        tempFilePath =
                            file.absolutePath,
                        errorMessage =
                            null
                    )
                }

            } catch (
                throwable: Throwable
            ) {

                _uiState.update {
                        current ->

                    current.copy(
                        isLoading =
                            false,
                        tempFilePath =
                            null,
                        errorMessage =
                            throwable.message
                                ?: "Unable to decrypt Vault media."
                    )
                }
            }
        }
    }

    fun retry() {

        cleanupPreviewFile()
        loadPreview()
    }

    fun shareNormally() {

        share(
            VaultShareTarget.SYSTEM
        )
    }

    fun shareToWhatsApp() {

        share(
            VaultShareTarget.WHATSAPP
        )
    }

    fun shareToWhatsAppBusiness() {

        share(
            VaultShareTarget.WHATSAPP_BUSINESS
        )
    }

    private fun share(
        target: VaultShareTarget
    ) {

        val current =
            _uiState.value

        val item =
            current.item
                ?: return

        if (
            current.isSharing
        ) {

            return
        }

        viewModelScope.launch {

            _uiState.update {
                    state ->

                state.copy(
                    isSharing =
                        true
                )
            }

            try {

                when (
                    val result =
                        shareManager.share(
                            item =
                                item,
                            target =
                                target
                        )
                ) {

                    VaultShareResult.Success -> {

                        when (
                            target
                        ) {

                            VaultShareTarget.SYSTEM -> {

                                _messages.emit(
                                    "Share menu opened."
                                )
                            }

                            VaultShareTarget.WHATSAPP -> {

                                _messages.emit(
                                    "Opened WhatsApp."
                                )
                            }

                            VaultShareTarget.WHATSAPP_BUSINESS -> {

                                _messages.emit(
                                    "Opened WA Business."
                                )
                            }
                        }
                    }

                    is VaultShareResult.AppNotInstalled -> {

                        val message =
                            when (
                                result.target
                            ) {

                                VaultShareTarget.WHATSAPP ->
                                    "WhatsApp is not installed."

                                VaultShareTarget.WHATSAPP_BUSINESS ->
                                    "WhatsApp Business is not installed."

                                VaultShareTarget.SYSTEM ->
                                    "No compatible sharing app was found."
                            }

                        _messages.emit(
                            message
                        )
                    }

                    is VaultShareResult.Failure -> {

                        _messages.emit(
                            result.message
                        )
                    }
                }

            } finally {

                _uiState.update {
                        state ->

                    state.copy(
                        isSharing =
                            false
                    )
                }
            }
        }
    }

    fun cleanupPreviewFile() {

        if (
            itemId.isBlank()
        ) {

            return
        }

        tempMediaManager
            .deleteTempFilesForItem(
                itemId
            )

        _uiState.update {
                current ->

            current.copy(
                tempFilePath =
                    null
            )
        }
    }

    override fun onCleared() {

        tempMediaManager
            .deleteTempFilesForItem(
                itemId
            )

        super.onCleared()
    }

    companion object {

        const val VAULT_ITEM_ID_ARGUMENT =
            "vaultItemId"
    }
}