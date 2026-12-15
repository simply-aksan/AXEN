package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.authStateFlow
import com.example.core.configureAppCheck
import com.example.ui.AuthenticatedAxenApp
import com.example.ui.auth.AuthScreen
import com.example.ui.theme.AxenTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check before any Firebase SDK or UI work.
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            AxenRoot()
        }
    }
}

@Composable
private fun AxenRoot() {
    val authFlow = remember { Firebase.auth.authStateFlow() }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)
    var darkThemeEnabled by remember { mutableStateOf(true) }

    AxenTheme(darkTheme = darkThemeEnabled) {
        val user = currentUser
        if (user == null) {
            AuthScreen(onAuthSuccess = {})
        } else {
            key(user.uid) {
                AuthenticatedAxenApp(
                    currentUserId = user.uid,
                    initialDisplayName = user.displayName.orEmpty(),
                    userEmail = user.email,
                    onDarkThemeChanged = { darkThemeEnabled = it }
                )
            }
        }
    }
}
