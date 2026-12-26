package net.gensokyoradio.player

import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.media3.common.MediaItem
import androidx.media3.common.MediaMetadata
import androidx.media3.common.Player
import androidx.media3.common.Metadata
import androidx.media3.extractor.metadata.icy.IcyInfo
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import androidx.core.content.ContextCompat
import java.util.concurrent.Executor
import android.content.ComponentName

class MainActivity : AppCompatActivity() {
    private var controller: MediaController? = null
    private lateinit var songTitle: TextView
    private lateinit var artist: TextView
    private lateinit var playButton: Button
    private lateinit var quality: Spinner
    private var selectedUrl = STREAMS[1].second

    companion object {
        private val STREAMS = listOf(
            "64 kbps · Opus" to "https://stream.gensokyoradio.net/2",
            "128 kbps · MP3" to "https://stream.gensokyoradio.net/1",
            "256 kbps · MP3" to "https://stream.gensokyoradio.net/3"
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.statusBarColor = Color.rgb(23, 19, 33)
        window.navigationBarColor = Color.rgb(23, 19, 33)
        buildScreen()
        connectController()
    }

    private fun buildScreen() {
        val bg = Color.rgb(23, 19, 33)
        val panel = Color.rgb(39, 32, 54)
        val white = Color.WHITE
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(28, 34, 28, 24)
            setBackgroundColor(bg)
        }

        val brand = TextView(this).apply {
            text = "GENSOKYO RADIO"
            textSize = 13f
            letterSpacing = .22f
            setTextColor(Color.rgb(207, 179, 255))
            gravity = Gravity.CENTER
        }
        root.addView(brand, matchWrap())

        val artwork = TextView(this).apply {
            text = "幻想郷\n♪"
            textSize = 42f
            gravity = Gravity.CENTER
            setTextColor(Color.rgb(230, 215, 255))
            setBackgroundColor(panel)
        }
        val artParams = LinearLayout.LayoutParams(220, 220).apply { topMargin = 38; bottomMargin = 30 }
        root.addView(artwork, artParams)

        songTitle = TextView(this).apply {
            text = "Gensokyo Radio"
            textSize = 23f
            gravity = Gravity.CENTER
            setTextColor(white)
            maxLines = 2
        }
        root.addView(songTitle, matchWrap())

        artist = TextView(this).apply {
            text = "Touhou music radio"
            textSize = 15f
            gravity = Gravity.CENTER
            setTextColor(Color.LTGRAY)
            setPadding(0, 8, 0, 28)
        }
        root.addView(artist, matchWrap())

        playButton = Button(this).apply {
            text = "▶  PLAY"
            isAllCaps = false
            textSize = 17f
            setOnClickListener { togglePlayback() }
        }
        root.addView(playButton, LinearLayout.LayoutParams(-1, 58).apply { bottomMargin = 24 })

        val qLabel = TextView(this).apply {
            text = "STREAM QUALITY"
            textSize = 12f
            setTextColor(Color.rgb(207, 179, 255))
        }
        root.addView(qLabel, matchWrap())
        quality = Spinner(this).apply {
            adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item,
                STREAMS.map { it.first })
            setSelection(1)
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onNothingSelected(parent: AdapterView<*>?) {}
                override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                    val next = STREAMS[position].second
                    if (next != selectedUrl) {
                        selectedUrl = next
                        controller?.let { c ->
                            val wasPlaying = c.isPlaying
                            c.setMediaItem(MediaItem.fromUri(selectedUrl))
                            c.prepare()
                            c.playWhenReady = wasPlaying
                        }
                    }
                }
            }
        }
        root.addView(quality, LinearLayout.LayoutParams(-1, 56))
        val footer = TextView(this).apply {
            text = "Independent listener app · Not affiliated with Samsung or Gensokyo Radio"
            textSize = 10f
            gravity = Gravity.CENTER
            setTextColor(Color.GRAY)
            setPadding(0, 30, 0, 0)
        }
        root.addView(footer, matchWrap())
        setContentView(root)
    }

    private fun matchWrap() = LinearLayout.LayoutParams(-1, -2)

    private fun connectController() {
        val token = SessionToken(this, ComponentName(this, RadioPlaybackService::class.java))
        val future = MediaController.Builder(this, token).buildAsync()
        future.addListener({
            controller = future.get()
            controller?.addListener(object : Player.Listener {
                override fun onIsPlayingChanged(isPlaying: Boolean) {
                    playButton.text = if (isPlaying) "Ⅱ  PAUSE" else "▶  PLAY"
                }
                override fun onMediaMetadataChanged(metadata: MediaMetadata) {
                    songTitle.text = metadata.title ?: "Gensokyo Radio"
                    artist.text = metadata.artist ?: metadata.albumTitle ?: "Touhou music radio"
                }
                override fun onMetadata(metadata: Metadata) {
                    for (index in 0 until metadata.length()) {
                        val entry = metadata[index]
                        if (entry is IcyInfo) {
                            val nowPlaying = entry.title
                            if (!nowPlaying.isNullOrBlank()) {
                                songTitle.text = nowPlaying
                                artist.text = "Gensokyo Radio · Live"
                            }
                        }
                    }
                }
            })
            refreshMetadata()
        }, Executor { it.run() })
    }

    private fun togglePlayback() {
        val c = controller ?: return
        if (c.isPlaying) {
            c.pause()
        } else {
            if (c.mediaItemCount == 0) {
                c.setMediaItem(MediaItem.Builder().setUri(selectedUrl).build())
                c.prepare()
            }
            c.play()
        }
    }

    private fun refreshMetadata() {
        val metadata = controller?.mediaMetadata ?: return
        songTitle.text = metadata.title ?: "Gensokyo Radio"
        artist.text = metadata.artist ?: metadata.albumTitle ?: "Touhou music radio"
    }

    override fun onDestroy() {
        controller?.release()
        controller = null
        super.onDestroy()
    }
}
