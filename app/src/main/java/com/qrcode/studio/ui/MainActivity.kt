package com.qrcode.studio.ui

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qrcode.studio.ui.screens.HomeScreen
import com.qrcode.studio.ui.screens.OutputScreen
import com.qrcode.studio.ui.theme.QRStudioTheme
import com.qrcode.studio.viewmodel.QrGeneratorViewModel
import com.qrcode.studio.viewmodel.UiState

class MainActivity : ComponentActivity() {

    private val viewModel: QrGeneratorViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(
                Color.TRANSPARENT,
                Color.TRANSPARENT
            )
        )

        setContent {
            QRStudioTheme {
                val uiState by viewModel.uiState.collectAsStateWithLifecycle()

                when (val state = uiState) {
                    is UiState.Success -> OutputScreen(
                        bitmap = state.bitmap,
                        content = state.content,
                        onBack = viewModel::reset
                    )

                    else -> HomeScreen(viewModel = viewModel)
                }
            }
        }
    }
}
