package com.example.agentfoss

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.agentfoss.app.shared.AndroidDeepLinks
import com.example.agentfoss.app.shared.App

class MainActivity : ComponentActivity() {

    private lateinit var deepLinks: AndroidDeepLinks

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val graph = (application as AgentFossApplication).graph
        deepLinks = AndroidDeepLinks(graph, scheme = BuildConfig.DEEP_LINK_SCHEME, host = BuildConfig.DEEP_LINK_HOST)
        if (savedInstanceState == null) deepLinks.opened(intent)
        setContent {
            App(graph, deepLinks)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        deepLinks.arrived(intent)
    }
}
