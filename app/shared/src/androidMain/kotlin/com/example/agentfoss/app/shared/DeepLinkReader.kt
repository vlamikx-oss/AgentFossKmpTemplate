package com.example.agentfoss.app.shared

import android.content.Intent
import androidx.navigation3.runtime.NavKey
import com.example.agentfoss.core.navigation.DeepLinkCodec

/**
 * Reads the screen an Android intent links to, such as `agentfoss://app/character/42` (ADR-0033). [scheme] and [host]
 * are the ones the manifest's intent filter declares.
 */
class DeepLinkReader(graph: AppGraphBase, private val scheme: String, private val host: String) {

    private val codec = DeepLinkCodec(graph.navKeySerializers)

    /**
     * The screen [intent] links to, or null when it isn't a link of ours. The activity is exported, so any app can send
     * it any intent: only a path the codec knows gets through.
     */
    fun read(intent: Intent): NavKey? {
        // Reopening the app from recents hands back the intent it was first started with, which mustn't open again.
        if (intent.action != Intent.ACTION_VIEW || intent.flags and Intent.FLAG_ACTIVITY_LAUNCHED_FROM_HISTORY != 0) {
            return null
        }
        val uri = intent.data ?: return null
        if (uri.scheme != scheme || uri.host != host) return null
        return uri.encodedPath?.let(codec::decode)
    }
}
