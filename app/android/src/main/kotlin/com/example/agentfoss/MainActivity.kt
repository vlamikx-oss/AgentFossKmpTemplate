package com.example.agentfoss

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation3.runtime.NavKey
import com.example.agentfoss.app.shared.App
import com.example.agentfoss.app.shared.DeepLinkReader
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.receiveAsFlow

class MainActivity : ComponentActivity() {

    private lateinit var deepLinks: DeepLinkReader

    /** Links that arrive while the activity is running. `singleTop` delivers them to [onNewIntent]. */
    private val newDeepLinks = Channel<NavKey>(Channel.CONFLATED)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)

        val graph = (application as AgentFossApplication).graph
        deepLinks = DeepLinkReader(graph, scheme = BuildConfig.DEEP_LINK_SCHEME, host = BuildConfig.DEEP_LINK_HOST)
        // A recreated activity has its back stack saved already, and the link it was opened with is in it.
        val openedLink = if (savedInstanceState == null) deepLinks.read(intent) else null
        setContent {
            App(graph, openedLink = openedLink, newLinks = newDeepLinks.receiveAsFlow())
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        deepLinks.read(intent)?.let(newDeepLinks::trySend)
    }
}
