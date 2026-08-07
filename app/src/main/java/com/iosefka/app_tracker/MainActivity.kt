package com.iosefka.app_tracker

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.iosefka.app_tracker.ui.AppRoot
import com.iosefka.app_tracker.ui.theme.AppTrackerTheme
import com.iosefka.app_tracker.util.LocaleManager

class MainActivity : ComponentActivity() {

    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LocaleManager.wrap(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTrackerTheme {
                AppRoot()
            }
        }
    }
}
