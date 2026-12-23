package com.example.hecnsctttestpreperation

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    PrankScreen()
                }
            }
        }
    }
}

@Composable
fun PrankScreen() {
    val context = LocalContext.current
    var isPrankActive by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf("Click to Start") }

    // Block the Back Button while the prank is active
    BackHandler(enabled = isPrankActive) {
        // Intentionally empty to ignore back presses
    }

    // Handle the 10-second lockout, audio, and fullscreen mode
    LaunchedEffect(isPrankActive) {
        if (isPrankActive) {
            val window = (context as? Activity)?.window
            val insetsController = window?.let { WindowCompat.getInsetsController(it, it.decorView) }

            // 1. Hide Status and Navigation Bars
            insetsController?.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            insetsController?.hide(WindowInsetsCompat.Type.systemBars())

            // 2. Force Media Volume to Maximum
            val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
            val maxVolume = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
            audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, maxVolume, 0)

            // 3. Play Audio
            val mediaPlayer = MediaPlayer.create(context, R.raw.prank_sound)
            mediaPlayer?.isLooping = true
            mediaPlayer?.start()

            // 4. Wait 10 Seconds (10,000 milliseconds)
            delay(15000L)

            // 5. Stop Audio and Restore System Bars
            mediaPlayer?.stop()
            mediaPlayer?.release()
            insetsController?.show(WindowInsetsCompat.Type.systemBars())

            statusText = "Preperation Complete!"
            isPrankActive = false
        }
    }

    // UI Layout
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = statusText,
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        if (!isPrankActive) {
            Button(
                onClick = {
                    statusText = "Kasa laga mara mazaq! 😂"
                    isPrankActive = true
                },
                modifier = Modifier.padding(8.dp)
            ) {
                Text(
                    text = if (statusText == "Hahaha😂") "Dubara Try Karna Cahoo Gy?" else "START NOW ",
                    fontSize = 18.sp,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }
}
