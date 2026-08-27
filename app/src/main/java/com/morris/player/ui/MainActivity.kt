package com.morris.player.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.morris.player.service.PlaybackController
import com.morris.player.ui.theme.MorrisTheme
import androidx.lifecycle.lifecycleScope
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var playbackController: PlaybackController

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        lifecycleScope.launch { playbackController.connect() }
        setContent {
            MorrisTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    MorrisNavHost()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // ponytail: no liberamos el controller aquí porque es singleton de app;
        // se liberaría solo si la app se destruye. Upgrade: scope por session de UI.
    }
}