package com.defaultuesr.defaulttool

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.defaultuesr.defaulttool.data.ToolStore
import com.defaultuesr.defaulttool.ui.DefaultToolApp

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val store = ToolStore(applicationContext)
        handleIntent(intent, store)
        setContent {
            DefaultToolApp(store = store, onFinish = { finish() })
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent, ToolStore(applicationContext))
    }

    private fun handleIntent(intent: Intent, store: ToolStore) {
        if (intent.action == Intent.ACTION_SEND && intent.type == "text/plain") {
            intent.getStringExtra(Intent.EXTRA_TEXT)?.let { store.addClipboard(it) }
        }
    }
}
