package com.axiora.app.features.setup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.axiora.app.core.download.ModelDownloader
import com.axiora.app.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SetupViewModel @Inject constructor(
    private val modelDownloader: ModelDownloader,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SetupUiState())
    val uiState: StateFlow<SetupUiState> = _uiState.asStateFlow()

    fun startDownload() {
        if (_uiState.value.isDownloading) return

        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isDownloading = true,
                downloadError = null,
                progress = 0f
            )

            try {
                modelDownloader.downloadAndExtractModels().collect { progress ->
                    _uiState.value = _uiState.value.copy(progress = progress)
                }
                
                // Done!
                _uiState.value = _uiState.value.copy(
                    isDownloading = false,
                    isDownloadComplete = true,
                    progress = 1.0f
                )
            } catch (e: Exception) {
                e.printStackTrace()
                _uiState.value = _uiState.value.copy(
                    isDownloading = false,
                    downloadError = e.localizedMessage ?: "Unknown error occurred"
                )
            }
        }
    }

    fun completeSetup() {
        viewModelScope.launch {
            settingsRepository.setSetupComplete(true)
        }
    }
}

data class SetupUiState(
    val isDownloading: Boolean = false,
    val progress: Float = 0f,
    val isDownloadComplete: Boolean = false,
    val downloadError: String? = null
)
