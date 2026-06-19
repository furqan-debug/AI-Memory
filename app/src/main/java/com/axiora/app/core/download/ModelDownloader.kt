package com.axiora.app.core.download

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import java.io.BufferedInputStream
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.zip.ZipInputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ModelDownloader @Inject constructor(
    @ApplicationContext private val context: Context
) {

    // Download Vosk model (English small 0.15)
    // Using Hugging Face mirror to avoid alphacephei DNS issues
    private val voskUrl = "https://huggingface.co/localstack/vosk-models/resolve/main/vosk-model-small-en-us-0.15.zip"

    // Download BGE small model
    // Using HuggingFace URL
    private val onnxUrl = "https://huggingface.co/onnx-community/bge-small-en-v1.5-ONNX/resolve/main/onnx/model.onnx"

    /**
     * Emits progress from 0.0 to 1.0
     */
    fun downloadAndExtractModels(): Flow<Float> = flow {
        emit(0.0f)
        
        // 1. Download and extract Vosk (0% -> 60%)
        val voskTargetDir = File(context.filesDir, "model")
        if (!voskTargetDir.exists() || voskTargetDir.list()?.isEmpty() == true) {
            downloadAndUnzip(voskUrl, voskTargetDir) { progress ->
                emit(progress * 0.6f)
            }
        } else {
            emit(0.6f)
        }

        // 2. Download ONNX model (60% -> 100%)
        val onnxTargetDir = File(context.filesDir, "bge_small")
        if (!onnxTargetDir.exists()) onnxTargetDir.mkdirs()
        val onnxFile = File(onnxTargetDir, "model.onnx")
        
        if (!onnxFile.exists() || onnxFile.length() < 1000) {
            downloadFile(onnxUrl, onnxFile) { progress ->
                emit(0.6f + (progress * 0.4f))
            }
        }

        emit(1.0f)
    }.flowOn(Dispatchers.IO)

    private fun getConnection(urlString: String): HttpURLConnection {
        var url = URL(urlString)
        var connection = url.openConnection() as HttpURLConnection
        var redirectCount = 0
        var redirect = false

        do {
            connection.instanceFollowRedirects = false
            connection.connect()
            val status = connection.responseCode
            if (status != HttpURLConnection.HTTP_OK && (status == HttpURLConnection.HTTP_MOVED_TEMP
                    || status == HttpURLConnection.HTTP_MOVED_PERM
                    || status == HttpURLConnection.HTTP_SEE_OTHER
                    || status == 307 || status == 308)) {
                redirect = true
                val newUrl = connection.getHeaderField("Location")
                connection.disconnect()
                url = URL(newUrl)
                connection = url.openConnection() as HttpURLConnection
                redirectCount++
            } else {
                redirect = false
            }
        } while (redirect && redirectCount < 10)

        if (connection.responseCode != HttpURLConnection.HTTP_OK) {
            throw Exception("Server returned HTTP ${connection.responseCode} for $url")
        }

        return connection
    }

    private suspend fun downloadAndUnzip(urlStr: String, targetDir: File, onProgress: suspend (Float) -> Unit) {
        val connection = getConnection(urlStr)
        val fileLength = connection.contentLength
        
        if (!targetDir.exists()) {
            targetDir.mkdirs()
        }

        val input = BufferedInputStream(connection.inputStream)
        val zis = ZipInputStream(input)
        var totalRead = 0L

        try {
            var entry = zis.nextEntry
            while (entry != null) {
                // Vosk zip creates a folder like "vosk-model-small-en-us-0.15/". We want the contents inside "model/" directly.
                // Or we can just extract everything, but vosk-android expects the directory containing 'am', 'conf', 'graph'.
                val name = entry.name
                val cleanName = name.substringAfter("/") // strip the top-level folder name

                if (cleanName.isNotEmpty()) {
                    val file = File(targetDir, cleanName)
                    if (entry.isDirectory) {
                        file.mkdirs()
                    } else {
                        file.parentFile?.mkdirs()
                        val fos = FileOutputStream(file)
                        val buffer = ByteArray(8192)
                        var count: Int
                        while (zis.read(buffer).also { count = it } != -1) {
                            fos.write(buffer, 0, count)
                            totalRead += count
                            if (fileLength > 0 && totalRead % (1024 * 1024) == 0L) { // update every MB
                                onProgress(totalRead.toFloat() / fileLength)
                            }
                        }
                        fos.close()
                    }
                }
                zis.closeEntry()
                entry = zis.nextEntry
            }
        } finally {
            zis.close()
            input.close()
            connection.disconnect()
        }
        onProgress(1.0f)
    }

    private suspend fun downloadFile(urlStr: String, destFile: File, onProgress: suspend (Float) -> Unit) {
        val connection = getConnection(urlStr)

        val fileLength = connection.contentLength
        val input = BufferedInputStream(connection.inputStream)
        val output = FileOutputStream(destFile)

        val data = ByteArray(8192)
        var total = 0L
        var count: Int

        try {
            while (input.read(data).also { count = it } != -1) {
                total += count
                output.write(data, 0, count)
                if (fileLength > 0 && total % (1024 * 1024) == 0L) {
                    onProgress(total.toFloat() / fileLength)
                }
            }
            output.flush()
        } finally {
            output.close()
            input.close()
            connection.disconnect()
        }
        onProgress(1.0f)
    }
}
