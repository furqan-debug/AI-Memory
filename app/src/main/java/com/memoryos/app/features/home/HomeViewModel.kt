package com.memoryos.app.features.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memoryos.app.domain.usecase.GetHomeSnapshotUseCase
import com.memoryos.app.services.RecordingController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    getHomeSnapshotUseCase: GetHomeSnapshotUseCase,
    recordingController: RecordingController
) : ViewModel() {
    val uiState = getHomeSnapshotUseCase(recordingController.isRecording)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)
}
