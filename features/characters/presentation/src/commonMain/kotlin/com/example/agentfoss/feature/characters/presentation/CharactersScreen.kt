package com.example.agentfoss.feature.characters.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.agentfoss.core.ui.LoadFailureMessage
import com.example.agentfoss.feature.characters.domain.Character
import com.example.agentfoss.feature.characters.presentation.generated.resources.Res
import com.example.agentfoss.feature.characters.presentation.generated.resources.characters_load_failed
import kotlinx.collections.immutable.ImmutableList
import org.jetbrains.compose.resources.stringResource

@Composable
internal fun CharactersScreen(
    state: CharactersState,
    onEvent: (CharactersEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(modifier = modifier) { contentPadding ->
        when (val list = state.list) {
            CharacterListState.Loading -> Centered(contentPadding) {
                CircularProgressIndicator()
            }

            is CharacterListState.Failed -> Centered(contentPadding) {
                LoadFailureMessage(
                    title = stringResource(Res.string.characters_load_failed),
                    failure = list.failure,
                    onRetry = { onEvent(CharactersEvent.Retry) },
                )
            }

            is CharacterListState.Content -> CharacterList(list.characters, contentPadding)
        }
    }
}

@Composable
private fun Centered(
    contentPadding: PaddingValues,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize().padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun CharacterList(
    characters: ImmutableList<Character>,
    contentPadding: PaddingValues,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
    ) {
        items(characters, key = { it.id }) { character ->
            CharacterRow(character)
        }
    }
}

@Composable
private fun CharacterRow(character: Character) {
    ListItem(
        headlineContent = { Text(character.name) },
        leadingContent = {
            AsyncImage(
                model = character.imageUrl,
                // The name next to the picture already says who it is.
                contentDescription = null,
                modifier = Modifier
                    .size(AvatarSize)
                    .clip(CircleShape)
                    // Shows where the picture goes while it loads, and when there is none.
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentScale = ContentScale.Crop,
            )
        },
    )
}

private val AvatarSize = 56.dp
