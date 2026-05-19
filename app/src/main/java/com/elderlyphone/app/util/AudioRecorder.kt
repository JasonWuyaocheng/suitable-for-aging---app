package com.elderlyphone.app.util

import android.content.Context
import android.media.MediaRecorder
import java.io.File
import java.io.IOException
import java.util.UUID

class AudioRecorder(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var outputFile: File? = null
    var isRecording = false
        private set

    private fun getAudioDir(): File {
        val dir = File(context.filesDir, AUDIO_DIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    /** Start recording. Returns the output file path. */
    @Throws(IOException::class)
    fun startRecording(): String {
        stopRecording()

        val file = File(getAudioDir(), "rec_${UUID.randomUUID()}.amr")
        outputFile = file

        recorder = MediaRecorder().apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.AMR_NB)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            setOutputFile(file.absolutePath)
            setMaxDuration(MAX_DURATION_MS)
            setOnInfoListener { _, what, _ ->
                if (what == MediaRecorder.MEDIA_RECORDER_INFO_MAX_DURATION_REACHED) {
                    stopRecording()
                }
            }
            prepare()
            start()
        }
        isRecording = true
        return file.absolutePath
    }

    /** Stop recording. Returns the file path, or null if nothing was recorded. */
    fun stopRecording(): String? {
        val file = outputFile
        try {
            recorder?.stop()
        } catch (e: Exception) {
        }
        try {
            recorder?.release()
        } catch (e: Exception) {
        }
        recorder = null
        isRecording = false
        outputFile = null

        // Delete empty files
        if (file != null && file.exists() && file.length() < 100) {
            file.delete()
            return null
        }
        return file?.absolutePath
    }

    /** Delete a recorded audio file */
    fun deleteRecording(filePath: String?) {
        filePath?.let {
            try { File(it).delete() } catch (_: Exception) {}
        }
    }

    /** Check if a recording file exists */
    fun exists(filePath: String?): Boolean =
        filePath?.let { File(it).exists() } ?: false

    companion object {
        private const val AUDIO_DIR = "contact_audio"
        private const val MAX_DURATION_MS = 5000 // 5 seconds max
    }
}
