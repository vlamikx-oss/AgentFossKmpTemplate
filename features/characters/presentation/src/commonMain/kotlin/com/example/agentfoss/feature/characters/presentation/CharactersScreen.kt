package com.example.agentfoss.feature.characters.presentation

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ListItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
internal fun CharactersScreen(
    names: List<String>,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { contentPadding ->
        LazyColumn(contentPadding = contentPadding) {
            items(names) { name ->
                ListItem(headlineContent = { Text(name) })
            }
        }
    }
}
