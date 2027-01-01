package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.StockLedgerApp
import com.example.ui.StockLedgerViewModel
import com.example.ui.theme.AccentPreset
import com.example.ui.theme.StockLedgerTheme

class MainActivity : ComponentActivity() {
  private val viewModel: StockLedgerViewModel by viewModels()

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      val state by viewModel.uiState.collectAsStateWithLifecycle()
      val accent = AccentPreset.fromKey(state.preferences.accentKey)
      StockLedgerTheme(
        darkTheme = state.preferences.darkTheme,
        accent = accent,
      ) {
        StockLedgerApp(viewModel = viewModel)
      }
    }
  }
}
