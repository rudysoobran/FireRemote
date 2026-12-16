package com.example

import android.os.Bundle
import android.view.KeyEvent
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.example.ui.EmberRemoteApp
import com.example.ui.RemoteViewModel

class MainActivity : ComponentActivity() {

    private val remoteViewModel: RemoteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EmberRemoteApp(viewModel = remoteViewModel)
        }
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent?): Boolean {
        return when (keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> {
                if (remoteViewModel.handleHardwareVolumeKey(isUp = true)) true
                else super.onKeyDown(keyCode, event)
            }

            KeyEvent.KEYCODE_VOLUME_DOWN -> {
                if (remoteViewModel.handleHardwareVolumeKey(isUp = false)) true
                else super.onKeyDown(keyCode, event)
            }

            else -> super.onKeyDown(keyCode, event)
        }
    }
}
