package com.elderlyphone.app.util

import android.content.Context
import android.content.res.AssetFileDescriptor
import android.media.MediaPlayer
import java.io.File
import java.io.FileInputStream

class AudioPlayer(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var pendingCompletion: (() -> Unit)? = null

    /** Play an audio file from assets (pre-recorded system phrases) */
    fun playAsset(assetName: String, onComplete: (() -> Unit)? = null) {
        stop()
        try {
            val afd: AssetFileDescriptor = context.assets.openFd("audio/$assetName.mp3")
            mediaPlayer = MediaPlayer().apply {
                setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                afd.close()
                prepare()
                setOnCompletionListener {
                    onComplete?.invoke()
                    cleanup()
                }
                start()
            }
        } catch (e: Exception) {
            // Audio file missing or corrupted, silent fail
            onComplete?.invoke()
        }
    }

    /** Play a recorded contact name audio file */
    fun playFile(filePath: String, onComplete: (() -> Unit)? = null) {
        stop()
        try {
            val file = File(filePath)
            if (!file.exists()) {
                onComplete?.invoke()
                return
            }
            val fis = FileInputStream(file)
            mediaPlayer = MediaPlayer().apply {
                setDataSource(fis.fd)
                fis.close()
                prepare()
                setOnCompletionListener {
                    onComplete?.invoke()
                    cleanup()
                }
                start()
            }
        } catch (e: Exception) {
            onComplete?.invoke()
        }
    }

    /** Play asset followed by file (e.g., "calling" + contact name) */
    fun playSequence(assetName: String, filePath: String?, onAllComplete: (() -> Unit)? = null) {
        playAsset(assetName) {
            if (filePath != null) {
                playFile(filePath, onAllComplete)
            } else {
                onAllComplete?.invoke()
            }
        }
    }

    fun stop() {
        try {
            mediaPlayer?.stop()
        } catch (e: Exception) {
        }
        cleanup()
    }

    fun isPlaying(): Boolean = try {
        mediaPlayer?.isPlaying ?: false
    } catch (e: Exception) {
        false
    }

    private fun cleanup() {
        try {
            mediaPlayer?.release()
        } catch (e: Exception) {
        }
        mediaPlayer = null
    }
}
