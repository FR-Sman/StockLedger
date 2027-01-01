package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.KroyKhataRepository
import com.example.data.local.KroyKhataDatabase
import com.example.data.local.LocalBackupManager
import com.example.data.local.PreferencesManager
import com.example.data.remote.FirestoreBackupRepository
import com.example.ui.KroyKhataApp
import com.example.ui.KroyKhataViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.theme.KroyKhataTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setContent {
      AppContent()
    }
  }
}

@Composable
private fun AppContent() {
  val context = LocalContext.current
  val appContext = context.applicationContext
  val preferencesManager = remember(appContext) { PreferencesManager(appContext) }
  val prefs by preferencesManager.preferencesFlow.collectAsStateWithLifecycle(
    initialValue = com.example.data.local.AppPreferences(),
  )

  var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }

  DisposableEffect(Unit) {
    val listener = FirebaseAuth.AuthStateListener { auth ->
      currentUser = auth.currentUser
    }
    Firebase.auth.addAuthStateListener(listener)
    onDispose {
      Firebase.auth.removeAuthStateListener(listener)
    }
  }

  KroyKhataTheme(darkTheme = prefs.darkTheme) {
    val user = currentUser
    if (user == null) {
      AuthScreen(
        onAuthSuccess = {
          currentUser = Firebase.auth.currentUser
        },
      )
    } else {
      val uid = user.uid
      key(uid) {
        val localBackup = remember(appContext) { LocalBackupManager(appContext) }
        val viewModel: KroyKhataViewModel = viewModel(
          key = uid,
          factory = viewModelFactory {
            initializer {
              val db = KroyKhataDatabase.getInstance(appContext)
              val cloud = FirestoreBackupRepository(appContext)
              val repo = KroyKhataRepository(
                database = db,
                cloud = cloud,
                localBackup = localBackup,
                preferences = preferencesManager,
              )
              KroyKhataViewModel(
                repository = repo,
                currentUserId = uid,
                userDisplayName = user.displayName.orEmpty(),
                userEmail = user.email.orEmpty(),
              )
            }
          },
        )
        KroyKhataApp(
          viewModel = viewModel,
          localBackupManager = localBackup,
          onSignedOut = {
            currentUser = null
          },
        )
      }
    }
  }
}
