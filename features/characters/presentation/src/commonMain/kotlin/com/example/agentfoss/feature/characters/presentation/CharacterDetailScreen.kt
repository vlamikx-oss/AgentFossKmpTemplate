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
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.agentfoss.core.designsystem.component.LabeledValue
import com.example.agentfoss.core.designsystem.component.LabeledValues
import com.example.agentfoss.core.designsystem.component.ScreenScaffold
import com.example.agentfoss.core.designsystem.component.WrappingRow
import com.example.agentfoss.core.designsystem.preview.AgentFossPreview
import com.example.agentfoss.core.designsystem.preview.FormFactorPreviews
import com.example.agentfoss.core.designsystem.theme.AgentFossTheme
import com.example.agentfoss.core.ui.BackButton
import com.example.agentfoss.core.ui.LoadFailure
import com.example.agentfoss.core.ui.LoadFailureMessage
import com.example.agentfoss.feature.characters.domain.CharacterDetail
import com.example.agentfoss.feature.characters.domain.Episode
import com.example.agentfoss.feature.characters.presentation.generated.resources.Res
import com.example.agentfoss.feature.characters.presentation.generated.resources.character_detail_placeholder
import com.example.agentfoss.feature.characters.presentation.generated.resources.character_episodes
import com.example.agentfoss.feature.characters.presentation.generated.resources.character_episodes_load_failed
import com.example.agentfoss.feature.characters.presentation.generated.resources.character_gender
import com.example.agentfoss.feature.characters.presentation.generated.resources.character_load_failed
import com.example.agentfoss.feature.characters.presentation.generated.resources.character_location
import com.example.agentfoss.feature.characters.presentation.generated.resources.character_no_episodes
import com.example.agentfoss.feature.characters.presentation.generated.resources.character_origin
import com.example.agentfoss.feature.characters.presentation.generated.resources.character_species
import com.example.agentfoss.feature.characters.presentation.generated.resources.character_status
import com.example.agentfoss.feature.characters.presentation.generated.resources.episode_summary
import kotlinx.collections.immutable.persistentListOf
import kotlinx.collections.immutable.toImmutableList
import org.jetbrains.compose.resources.StringResource
import org.jetbrains.compose.resources.stringResource

/**
 * A character's detail: its picture and facts, and below them the episodes it is in. The character and its episodes
 * each show their own loading and failure, with their own retry.
 */
// `TopAppBar` is experimental in Material 3. Every opt-in is allowed where an API needs it (ADR-0014).
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun CharacterDetailScreen(
    state: CharacterDetailState,
    onEvent: (CharacterDetailEvent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val character = (state.character as? CharacterStatus.Loaded)?.character
    ScreenScaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = { Text(character?.name.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = { BackButton(onClick = { onEvent(CharacterDetailEvent.BackClicked) }) },
            )
        },
    ) { contentPadding ->
        when (val status = state.character) {
            CharacterStatus.Loading -> Centered(contentPadding) {
                CircularProgressIndicator()
            }

            is CharacterStatus.Failed -> Centered(contentPadding) {
                LoadFailureMessage(
                    title = stringResource(Res.string.character_load_failed),
                    failure = status.failure,
                    onRetry = { onEvent(CharacterDetailEvent.RetryCharacter) },
                )
            }

            is CharacterStatus.Loaded -> LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = contentPadding,
            ) {
                item(key = HEADER_KEY) { CharacterHeader(status.character) }
                episodes(state.episodes, onRetry = { onEvent(CharacterDetailEvent.RetryEpisodes) })
            }
        }
    }
}

@Composable
private fun Centered(contentPadding: PaddingValues, content: @Composable () -> Unit) {
    Box(Modifier.fillMaxSize().padding(contentPadding), contentAlignment = Alignment.Center) { content() }
}

/** What the detail pane shows next to the list before the user has picked a character. */
@Composable
internal fun CharacterDetailPlaceholder(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().padding(AgentFossTheme.spacing.large), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(Res.string.character_detail_placeholder),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CharacterHeader(character: CharacterDetail) {
    // The picture and the facts sit side by side where they fit, and the facts go below the picture where they don't.
    WrappingRow(modifier = Modifier.fillMaxWidth().padding(AgentFossTheme.spacing.medium)) {
        AsyncImage(
            model = character.imageUrl,
            // The name in the top bar already says who it is.
            contentDescription = null,
            modifier = Modifier
                .size(PictureSize)
                .clip(MaterialTheme.shapes.large)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentScale = ContentScale.Crop,
        )
        LabeledValues(
            listOfNotNull(
                fact(Res.string.character_status, character.status),
                fact(Res.string.character_species, character.species),
                fact(Res.string.character_gender, character.gender),
                fact(Res.string.character_origin, character.origin),
                fact(Res.string.character_location, character.location),
            ).toImmutableList(),
            modifier = Modifier.fillRemainingWidth(),
        )
    }
}

/** One fact about the character. A fact the API doesn't know, which it sends as an empty text, isn't shown. */
@Composable
private fun fact(label: StringResource, value: String): LabeledValue? =
    if (value.isEmpty()) null else LabeledValue(stringResource(label), value)

private fun LazyListScope.episodes(status: EpisodesStatus, onRetry: () -> Unit) {
    item(key = EPISODES_HEADING_KEY) {
        Text(
            text = stringResource(Res.string.character_episodes),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(
                horizontal = AgentFossTheme.spacing.medium,
                vertical = AgentFossTheme.spacing.small,
            ).semantics {
                heading()
            },
        )
    }
    when (status) {
        EpisodesStatus.Waiting, EpisodesStatus.Loading -> item(key = EPISODES_STATUS_KEY) {
            Box(Modifier.fillMaxWidth().padding(AgentFossTheme.spacing.medium), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }

        is EpisodesStatus.Failed -> item(key = EPISODES_STATUS_KEY) {
            LoadFailureMessage(
                title = stringResource(Res.string.character_episodes_load_failed),
                failure = status.failure,
                onRetry = onRetry,
                modifier = Modifier.fillMaxWidth(),
            )
        }

        is EpisodesStatus.Loaded -> if (status.episodes.isEmpty()) {
            item(key = EPISODES_STATUS_KEY) {
                Text(
                    text = stringResource(Res.string.character_no_episodes),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(AgentFossTheme.spacing.medium),
                )
            }
        } else {
            items(status.episodes, key = { "episode-${it.id}" }) { EpisodeRow(it) }
        }
    }
}

@Composable
private fun EpisodeRow(episode: Episode) {
    ListItem(
        headlineContent = { Text(episode.name) },
        supportingContent = { Text(stringResource(Res.string.episode_summary, episode.code, episode.airDate)) },
    )
}

// The keys of the rows that aren't episodes. An episode's key starts with "episode-", so none can clash.
private const val HEADER_KEY = "header"
private const val EPISODES_HEADING_KEY = "episodes-heading"
private const val EPISODES_STATUS_KEY = "episodes-status"

private val PictureSize = 160.dp

@FormFactorPreviews
@Composable
internal fun CharacterDetailScreenPreview() {
    CharacterDetailScreenPreviewOf(
        CharacterDetailState(
            character = CharacterStatus.Loaded(PreviewCharacter),
            episodes = EpisodesStatus.Loaded(PreviewEpisodes),
        ),
    )
}

/** The character loaded and its episodes didn't, so only the episodes offer a retry. */
@FormFactorPreviews
@Composable
internal fun CharacterDetailEpisodesFailedPreview() {
    CharacterDetailScreenPreviewOf(
        CharacterDetailState(
            character = CharacterStatus.Loaded(PreviewCharacter),
            episodes = EpisodesStatus.Failed(LoadFailure.Server),
        ),
    )
}

@Composable
private fun CharacterDetailScreenPreviewOf(state: CharacterDetailState) {
    AgentFossPreview {
        CharacterDetailScreen(state = state, onEvent = {})
    }
}

// No picture, so a preview and a screenshot never wait for the network.
private val PreviewCharacter = CharacterDetail(
    id = "2",
    name = "Morty Smith",
    imageUrl = null,
    status = "Alive",
    species = "Human",
    gender = "Male",
    origin = "unknown",
    location = "Citadel of Ricks",
    episodeIds = listOf("1", "2", "3"),
)

private val PreviewEpisodes = persistentListOf(
    Episode(id = "1", name = "Pilot", code = "S01E01", airDate = "December 2, 2013"),
    Episode(id = "2", name = "Lawnmower Dog", code = "S01E02", airDate = "December 9, 2013"),
    Episode(id = "3", name = "Anatomy Park", code = "S01E03", airDate = "December 16, 2013"),
)
