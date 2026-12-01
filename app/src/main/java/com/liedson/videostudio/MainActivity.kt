package com.liedson.videostudio

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.VideoView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    private lateinit var videoView: VideoView
    private lateinit var emptyHint: TextView
    private lateinit var statusText: TextView

    private val pickVideo = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri: Uri? ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: SecurityException) { }
            videoView.setVideoURI(uri)
            emptyHint.visibility = android.view.View.GONE
            statusText.text = "Vídeo carregado. Toca em reproduzir."
            videoView.setOnPreparedListener { player ->
                player.isLooping = false
                statusText.text = "Pronto • " + player.videoWidth + " × " + player.videoHeight
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        videoView = findViewById(R.id.videoView)
        emptyHint = findViewById(R.id.emptyHint)
        statusText = findViewById(R.id.statusText)
        findViewById<Button>(R.id.chooseButton).setOnClickListener { pickVideo.launch(arrayOf("video/*")) }
        findViewById<Button>(R.id.playButton).setOnClickListener {
            if (videoView.isPlaying) videoView.pause() else videoView.start()
        }
    }

    override fun onPause() {
        super.onPause()
        if (::videoView.isInitialized && videoView.isPlaying) videoView.pause()
    }
}
