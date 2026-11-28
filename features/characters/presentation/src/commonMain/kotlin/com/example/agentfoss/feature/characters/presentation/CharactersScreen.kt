// SPDX-FileCopyrightText: The AgentFoss contributors
// SPDX-License-Identifier: MIT

package com.example.agentfoss.feature.characters.presentation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import coil3.compose.AsyncImage
import com.example.agentfoss.core.common.AppError
import com.example.agentfoss.core.designsystem.adaptive.PointerPrecision
import com.example.agentfoss.core.designsystem.adaptive.rememberDeviceTraits
import com.example.agentfoss.core.designsystem.component.ClickableSurface
import com.example.agentfoss.core.designsystem.component.ContextMenuItem
import com.example.agentfoss.core.designsystem.preview.AgentFossPreview
import com.example.agentfoss.core.designsystem.preview.FormFactorPreviews
import com.example.agentfoss.core.designsystem.theme.AgentFossTheme
import com.example.agentfoss.core.ui.AppShortcuts
import com.example.agentfoss.core.ui.KeyboardShortcutAction
import com.example.agentfoss.core.ui.LoadFailureMessage
import com.example.agentfoss.core.ui.plainTextClipEntry
import com.example.agentfoss.feature.characters.domain.Character
import com.example.agentfoss.feature.characters.presentation.generated.resources.Res
import com.example.agentfoss.feature.characters.presentation.generated.resources.character_copy_name
import com.example.agentfoss.feature.characters.presentation.generated.resources.character_open
import com.example.agentfoss.feature.characters.presentation.generated.resources.characters_empty
import com.example.agentfoss.feature.characters.presentation.generated.resources.characters_load_failed
import com.example.agentfoss.feature.characters.presentation.generated.resources.characters_load_more_failed
import kotlinx.collections.immutable.persistentListOf
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

/**
 * The characters list. It loads the next page by itself as the user scrolls near the end, and a retry repeats the
 * load that failed. [onCharacterClick] gets the id of the character the user picked.
 *
 * [AppShortcuts.Refresh] loads the list again. Each character has a menu, to open it or copy its name.
 */
@Composable
internal fun CharactersScreen(
    characters: LazyPagingItems<Character>,
    onCharacterClick: (id: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    KeyboardShortcutAction(AppShortcuts.Refresh, characters::refresh)
    Scaffold(modifier = modifier) { contentPadding ->
        when (val status = CharacterListStatus.of(characters.loadState, characters.itemCount)) {
            CharacterListStatus.Loading -> Centered(contentPadding) {
                CircularProgressIndicator()
            }

            is CharacterListStatus.Failed -> Centered(contentPadding) {
                LoadFailureMessage(
                    title = stringResource(Res.string.characters_load_failed),
                    failure = status.failure,
                    onRetry = characters::retry,
                )
            }

            CharacterListStatus.Empty -> Centered(contentPadding) {
                Text(stringResource(Res.string.characters_empty), style = MaterialTheme.typography.bodyLarge)
            }

            is CharacterListStatus.Content ->
                CharacterList(characters, status.nextPage, contentPadding, onCharacterClick)
        }
    }
}

@Composable
private fun Centered(contentPadding: PaddingValues, content: @Composable () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().padding(contentPadding),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}

@Composable
private fun CharacterList(
    characters: LazyPagingItems<Character>,
    nextPage: NextPageStatus,
    contentPadding: PaddingValues,
    onCharacterClick: (id: String) -> Unit,
) {
    // A mouse or trackpad hits small targets, so the rows can be denser than a finger needs.
    val avatarSize = if (rememberDeviceTraits().pointer == PointerPrecision.Fine) DenseAvatarSize else AvatarSize
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = contentPadding,
    ) {
        items(count = characters.itemCount, key = characters.itemKey { it.id }) { index ->
            // Reading an item tells Paging how far the user has scrolled. Placeholders are off, so it's never null.
            characters[index]?.let { character ->
                CharacterRow(character, avatarSize, onClick = { onCharacterClick(character.id) })
            }
        }
        when (nextPage) {
            NextPageStatus.Loading -> item(key = NEXT_PAGE_KEY) {
                Box(
                    Modifier.fillMaxWidth().padding(AgentFossTheme.spacing.medium),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator()
                }
            }

            is NextPageStatus.Failed -> item(key = NEXT_PAGE_KEY) {
                LoadFailureMessage(
                    title = stringResource(Res.string.characters_load_more_failed),
                    failure = nextPage.failure,
                    onRetry = characters::retry,
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            NextPageStatus.NotLoaded, NextPageStatus.EndOfList -> Unit
        }
    }
}

/** The key of the row after the last character, which shows the next page loading or failing. */
private const val NEXT_PAGE_KEY = "next-page"

@Composable
private fun CharacterRow(character: Character, avatarSize: Dp, onClick: () -> Unit) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    val open = stringResource(Res.string.character_open)
    val copyName = stringResource(Res.string.character_copy_name)
    val menu = remember(character.name, onClick, open, copyName) {
        persistentListOf(
            ContextMenuItem(open, onClick),
            ContextMenuItem(copyName) { scope.launch { clipboard.setClipEntry(plainTextClipEntry(character.name)) } },
        )
    }
    ClickableSurface(onClick = onClick, contextMenu = menu) {
        ListItem(
            // Transparent, so the row's hover, focus and press tint shows through.
            colors = ListItemDefaults.colors(containerColor = Color.Transparent),
            headlineContent = { Text(character.name) },
            leadingContent = {
                AsyncImage(
                    model = character.imageUrl,
                    // The name next to the picture already says who it is.
                    contentDescription = null,
                    modifier = Modifier
                        .size(avatarSize)
                        .clip(CircleShape)
                        // Shows where the picture goes while it loads, and when there is none.
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentScale = ContentScale.Crop,
                )
            },
        )
    }
}

private val AvatarSize = 56.dp
private val DenseAvatarSize = 40.dp

@FormFactorPreviews
@Composable
internal fun CharactersScreenPreview() {
    CharactersScreenPreviewOf(PagingData.from(PreviewCharacters, AllLoaded))
}

/** The first page failed with nothing cached, so the whole screen offers a retry. */
@FormFactorPreviews
@Composable
internal fun CharactersScreenFailedPreview() {
    val failed = AllLoaded.copy(refresh = LoadState.Error(AppError.Network()))
    CharactersScreenPreviewOf(PagingData.from(emptyList(), failed))
}

@Composable
private fun CharactersScreenPreviewOf(characters: PagingData<Character>) {
    AgentFossPreview {
        CharactersScreen(
            characters = remember(characters) { flowOf(characters) }.collectAsLazyPagingItems(),
            onCharacterClick = {},
        )
    }
}

private val AllLoaded = LoadStates(
    refresh = LoadState.NotLoading(endOfPaginationReached = false),
    prepend = LoadState.NotLoading(endOfPaginationReached = true),
    append = LoadState.NotLoading(endOfPaginationReached = true),
)

// No pictures, so a preview and a screenshot never wait for the network.
private val PreviewCharacters = listOf("Rick Sanchez", "Morty Smith", "Summer Smith", "Beth Smith", "Jerry Smith")
    .mapIndexed { index, name -> Character(id = "${index + 1}", name = name, imageUrl = null) }
