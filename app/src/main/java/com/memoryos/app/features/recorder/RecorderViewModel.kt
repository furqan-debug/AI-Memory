package com.memoryos.app.features.recorder

import androidx.lifecycle.ViewModel
import com.memoryos.app.services.RecordingController
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class RecorderViewModel @Inject constructor(
    recordingController: RecordingController
) : ViewModel() {
    val isRecording: StateFlow<Boolean> = recordingController.isRecording
}
