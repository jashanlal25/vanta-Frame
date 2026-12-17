package com.vantaframe.app

import android.app.Activity
import android.content.ContentValues
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.provider.MediaStore
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.VideoView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.setPadding
import androidx.media3.common.MediaItem
import androidx.media3.transformer.Composition
import androidx.media3.transformer.EditedMediaItem
import androidx.media3.transformer.ExportException
import androidx.media3.transformer.ExportResult
import androidx.media3.transformer.Transformer
import java.io.File

class MainActivity : AppCompatActivity() {
    private lateinit var preview: VideoView
    private lateinit var status: TextView
    private var selectedVideo: Uri? = null
    private var transformer: Transformer? = null

    private val pickVideo = registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            selectedVideo = uri
            try {
                contentResolver.takePersistableUriPermission(uri, android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) { }
            preview.setVideoURI(uri)
            preview.setOnPreparedListener { it.isLooping = true; preview.start() }
            status.text = "Video ready • Select Export MP4"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = android.graphics.Color.rgb(7, 27, 23)
        window.navigationBarColor = android.graphics.Color.rgb(7, 27, 23)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(22)
            setBackgroundColor(android.graphics.Color.rgb(7, 27, 23))
        }
        val brand = TextView(this).apply {
            text = "VANTAFRAME"
            textSize = 25f
            setTextColor(android.graphics.Color.rgb(34, 197, 139))
            letterSpacing = 0.12f
        }
        val tagline = TextView(this).apply {
            text = "Your videos. Your creative control."
            textSize = 14f
            setTextColor(0xFFB6C8C1.toInt())
            setPadding(0, 8, 0, 18)
        }
        preview = VideoView(this).apply {
            setBackgroundColor(0xFF102A23.toInt())
        }
        status = TextView(this).apply {
            text = "Choose a video from your device to get started."
            textSize = 14f
            setTextColor(0xFFE0EBE6.toInt())
            setPadding(0, 16, 0, 16)
        }
        val choose = makeButton("Choose video") { pickVideo.launch(arrayOf("video/*")) }
        val export = makeButton("Export MP4") { exportVideo() }
        val cancel = makeButton("Cancel export") {
            transformer?.cancel()
            transformer = null
            status.text = "Export cancelled."
        }
        val note = TextView(this).apply {
            text = "Free • Local video selection • MP4 export\nEditing controls and online imports are planned for later updates."
            textSize = 12f
            setTextColor(0xFF8FA79D.toInt())
            setPadding(0, 18, 0, 0)
        }

        root.addView(brand)
        root.addView(tagline)
        root.addView(preview, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 230))
        root.addView(status)
        root.addView(choose, buttonParams())
        root.addView(export, buttonParams())
        root.addView(cancel, buttonParams())
        root.addView(note)
        setContentView(root)
    }

    private fun buttonParams() = LinearLayout.LayoutParams(
        ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
    ).apply { bottomMargin = 10 }

    private fun makeButton(label: String, action: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setTextColor(0xFF071B17.toInt())
        setBackgroundColor(0xFF22C58B.toInt())
        setOnClickListener { action() }
    }

    private fun exportVideo() {
        val input = selectedVideo
        if (input == null) {
            Toast.makeText(this, "Choose a video first.", Toast.LENGTH_SHORT).show()
            return
        }
        val outputDir = getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: filesDir
        val output = File(outputDir, "VantaFrame_${System.currentTimeMillis()}.mp4")
        status.text = "Preparing MP4 export…"
        val listener = object : Transformer.Listener {
            override fun onCompleted(composition: Composition, exportResult: ExportResult) {
                transformer = null
                status.text = "Export complete: ${output.name}\nSaved in VantaFrame app Movies folder."
                Toast.makeText(this@MainActivity, "Video exported successfully.", Toast.LENGTH_LONG).show()
            }
            override fun onError(composition: Composition, exportResult: ExportResult, exportException: ExportException) {
                transformer = null
                status.text = "Export failed: ${exportException.message ?: "Unknown error"}"
            }
        }
        try {
            transformer = Transformer.Builder(this).addListener(listener).build()
            val item = EditedMediaItem.Builder(MediaItem.fromUri(input)).build()
            transformer?.start(item, output.absolutePath)
            status.text = "Exporting… Keep the app open until it finishes."
        } catch (e: Exception) {
            transformer = null
            status.text = "Could not start export: ${e.message}"
        }
    }

    override fun onDestroy() {
        transformer?.cancel()
        super.onDestroy()
    }
}
