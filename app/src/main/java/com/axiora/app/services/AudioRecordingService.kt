package com.axiora.app.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.axiora.app.R
import com.axiora.app.core.audio.AudioChunkManager
import com.axiora.app.core.audio.AudioConfig
import com.axiora.app.core.audio.VadEngine
import com.axiora.app.workers.TranscriptionWorker
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import javax.inject.Inject

@AndroidEntryPoint
class AudioRecordingService : Service() {
    @Inject lateinit var vadEngine: VadEngine
    @Inject lateinit var audioChunkManager: AudioChunkManager
    @Inject lateinit var recordingController: RecordingController

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private var recordingJob: Job? = null
    private var audioRecord: AudioRecord? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(NOTIFICATION_ID, buildNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (recordingJob == null) startRecordingLoop()
        return START_STICKY
    }

    override fun onDestroy() {
        stopRecordingLoop()
        serviceScope.cancel()
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun startRecordingLoop() {
        recordingJob = serviceScope.launch {
            val minBuffer = AudioRecord.getMinBufferSize(
                AudioConfig.SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT
            )
            val recorder = try {
                AudioRecord(
                    MediaRecorder.AudioSource.MIC,
                    AudioConfig.SAMPLE_RATE,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT,
                    maxOf(minBuffer, AudioConfig.FRAME_SIZE * 4)
                )
            } catch (_: SecurityException) {
                recordingController.setRecording(false)
                return@launch
            }
            audioRecord = recorder
            recorder.startRecording()
            recordingController.setRecording(recording = true)

            val shortBuffer = ShortArray(AudioConfig.FRAME_SIZE)
            val byteCollector = ByteArrayOutputStream()
            var chunkStart = System.currentTimeMillis()
            var speechFrames = 0
            var totalFrames = 0

            try {
                while (recordingJob?.isActive == true) {
                    val read = recorder.read(shortBuffer, 0, shortBuffer.size)
                    if (read <= 0) continue

                    val frame = shortBuffer.copyOf(read)
                    val isSpeech = vadEngine.isSpeech(frame)
                    totalFrames++

                    if (isSpeech) {
                        speechFrames++
                        frame.forEach { sample ->
                            byteCollector.write(sample.toInt() and 0xFF)
                            byteCollector.write((sample.toInt() shr 8) and 0xFF)
                        }
                    }

                    val now = System.currentTimeMillis()
                    val elapsed = now - chunkStart
                    if (elapsed >= AudioConfig.MAX_CHUNK_MS) {
                        if (byteCollector.size() > 0) {
                            val chunk = audioChunkManager.saveChunk(
                                pcm = byteCollector.toByteArray(),
                                startTimestamp = chunkStart,
                                endTimestamp = now,
                                speechProbability = speechFrames.toFloat() / totalFrames.coerceAtLeast(1)
                            )
                            WorkManager.getInstance(applicationContext)
                                .enqueue(
                                    OneTimeWorkRequestBuilder<TranscriptionWorker>()
                                        .setInputData(
                                            Data.Builder()
                                                .putString(TranscriptionWorker.KEY_CHUNK_ID, chunk.id)
                                                .build()
                                        )
                                        .build()
                                )
                        }

                        byteCollector.reset()
                        chunkStart = now
                        speechFrames = 0
                        totalFrames = 0
                    }
                }
            } finally {
                if (byteCollector.size() > 0) {
                    val now = System.currentTimeMillis()
                    val chunk = audioChunkManager.saveChunk(
                        pcm = byteCollector.toByteArray(),
                        startTimestamp = chunkStart,
                        endTimestamp = now,
                        speechProbability = if (totalFrames > 0) speechFrames.toFloat() / totalFrames else 0f
                    )
                    WorkManager.getInstance(applicationContext)
                        .enqueue(
                            OneTimeWorkRequestBuilder<TranscriptionWorker>()
                                .setInputData(
                                    Data.Builder()
                                        .putString(TranscriptionWorker.KEY_CHUNK_ID, chunk.id)
                                        .build()
                                )
                                .build()
                        )
                }
            }
        }
    }

    private fun stopRecordingLoop() {
        recordingJob?.cancel()
        recordingJob = null
        audioRecord?.stop()
        audioRecord?.release()
        audioRecord = null
        recordingController.setRecording(false)
    }

    private fun buildNotification(): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle(getString(R.string.recording_notification_title))
            .setContentText(getString(R.string.recording_notification_text))
            .setSmallIcon(android.R.drawable.ic_btn_speak_now)
            .setOngoing(true)
            .build()
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Axiora OS Recording",
            NotificationManager.IMPORTANCE_LOW
        )
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    companion object {
        private const val CHANNEL_ID = "axiora_recording"
        private const val NOTIFICATION_ID = 101
    }
}
