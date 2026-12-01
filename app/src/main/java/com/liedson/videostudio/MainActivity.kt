package com.liedson.videostudio

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.VideoView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import java.io.File

class MainActivity : AppCompatActivity() {
    private lateinit var videoView: VideoView
    private lateinit var emptyHint: TextView
    private lateinit var statusText: TextView
    private lateinit var startSeconds: EditText
    private lateinit var endSeconds: EditText
    private lateinit var exportButton: Button
    private var selectedVideo: Uri? = null
    private var durationMs: Long = 0L
    private var exporting = false

    private val pickVideo = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) { }
            selectedVideo = uri
            videoView.setVideoURI(uri)
            emptyHint.visibility = View.GONE
            statusText.text = "Vídeo carregado. Aguarda a leitura da duração."
            videoView.setOnPreparedListener { player ->
                player.isLooping = false
                durationMs = player.duration.toLong().coerceAtLeast(0L)
                endSeconds.setText(if (durationMs > 0) (durationMs / 1000.0).toString() else "")
                statusText.text = "Pronto • ${player.videoWidth} × ${player.videoHeight} • ${durationMs / 1000}s"
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        videoView = findViewById(R.id.videoView)
        emptyHint = findViewById(R.id.emptyHint)
        statusText = findViewById(R.id.statusText)
        startSeconds = findViewById(R.id.startSeconds)
        endSeconds = findViewById(R.id.endSeconds)
        exportButton = findViewById(R.id.exportButton)

        findViewById<Button>(R.id.chooseButton).setOnClickListener {
            pickVideo.launch(arrayOf("video/*"))
        }
        findViewById<Button>(R.id.playButton).setOnClickListener {
            if (videoView.isPlaying) videoView.pause() else videoView.start()
        }
        exportButton.setOnClickListener { exportTrimmedVideo() }
    }

    private fun exportTrimmedVideo() {
        val uri = selectedVideo
        if (uri == null) {
            toast("Escolhe primeiro um vídeo.")
            return
        }
        if (exporting) return

        val startMs = (startSeconds.text.toString().toDoubleOrNull() ?: 0.0)
            .coerceAtLeast(0.0).times(1000).toLong()
        val endMs = (endSeconds.text.toString().toDoubleOrNull() ?: 0.0)
            .coerceAtLeast(0.0).times(1000).toLong()

        if (endMs <= startMs || (durationMs > 0 && endMs > durationMs)) {
            toast("Confirma os segundos de início e fim.")
            return
        }

        val outputDir = getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: cacheDir
        if (!outputDir.exists()) outputDir.mkdirs()
        val outputFile = File(outputDir, "VideoStudio_${System.currentTimeMillis()}.mp4")
        val clippedItem = MediaItem.Builder()
            .setUri(uri)
            .setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(startMs)
                    .setEndPositionMs(endMs)
                    .build()
            )
            .build()
        val editedItem = EditedMediaItem.Builder(clippedItem).build()

        exporting = true
        exportButton.isEnabled = false
        statusText.text = "A exportar vídeo… mantém a aplicação aberta."

        val transformer = Transformer.Builder(this)
            .addListener(object : Transformer.Listener {
                override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                    runOnUiThread {
                        exporting = false
                        exportButton.isEnabled = true
                        statusText.text = "Exportação concluída: ${outputFile.name}\nGuardado em Android/data/com.liedson.videostudio/files/Movies"
                        toast("Vídeo exportado com sucesso.")
                    }
                }

                override fun onError(
                    composition: Composition,
                    exportResult: ExportResult,
                    exportException: ExportException
                ) {
                    runOnUiThread {
                        exporting = false
                        exportButton.isEnabled = true
                        statusText.text = "Falha na exportação: ${exportException.message ?: "erro desconhecido"}"
                        toast("Não foi possível exportar este vídeo.")
                    }
                }
            })
            .build()
        transformer.start(editedItem, outputFile.absolutePath)
    }

    private fun toast(message: String) =
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()

    override fun onPause() {
        super.onPause()
        if (::videoView.isInitialized && videoView.isPlaying) videoView.pause()
    }
}
