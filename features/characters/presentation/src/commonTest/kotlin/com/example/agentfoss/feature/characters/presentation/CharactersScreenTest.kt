package com.example.agentfoss.feature.characters.presentation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.v2.runComposeUiTest
import androidx.compose.ui.test.waitUntilExactlyOneExists
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingSource
import androidx.paging.PagingState
import androidx.paging.compose.collectAsLazyPagingItems
import com.example.agentfoss.core.common.AppError
import com.example.agentfoss.core.designsystem.theme.AgentFossTheme
import com.example.agentfoss.feature.characters.domain.Character
import kotlin.test.Test
import kotlin.test.assertEquals

/**
 * The characters list as the user sees it, fed by real Paging. On the JVM these run with the desktop renderer and no
 * display (ADR-0049, spike S13).
 */
@OptIn(ExperimentalTestApi::class)
class CharactersScreenTest {

    @Test
    fun clickingACharacterOpensThatCharacter() = runComposeUiTest {
        val opened = mutableListOf<String>()
        setContent { CharactersScreenOf(OnePageOfCharacters(), onCharacterClick = { opened += it }) }

        waitUntilExactlyOneExists(hasText("Morty Smith"))
        onNodeWithText("Morty Smith").performClick()

        assertEquals(listOf("2"), opened)
    }

    @Test
    fun retryingAFailedFirstPageShowsTheCharacters() = runComposeUiTest {
        setContent { CharactersScreenOf(OnePageOfCharacters(failuresFirst = 1), onCharacterClick = {}) }

        waitUntilExactlyOneExists(hasText("The characters could not be loaded."))
        onNodeWithText("Try again").performClick()

        waitUntilExactlyOneExists(hasText("Rick Sanchez"))
        onNodeWithText("Summer Smith").assertIsDisplayed()
    }
}

@Composable
private fun CharactersScreenOf(source: OnePageOfCharacters, onCharacterClick: (id: String) -> Unit) {
    AgentFossTheme(dynamicColor = false) {
        val characters = remember { Pager(PagingConfig(pageSize = 20)) { source }.flow }
        CharactersScreen(characters.collectAsLazyPagingItems(), onCharacterClick)
    }
}

/** Every character in one page. The first [failuresFirst] loads fail with no connection. */
private class OnePageOfCharacters(private var failuresFirst: Int = 0) : PagingSource<Int, Character>() {

    override suspend fun load(params: LoadParams<Int>): LoadResult<Int, Character> {
        if (failuresFirst > 0) {
            failuresFirst--
            return LoadResult.Error(AppError.Network())
        }
        return LoadResult.Page(Characters, prevKey = null, nextKey = null)
    }

    override fun getRefreshKey(state: PagingState<Int, Character>): Int? = null
}

// No pictures, so the test never waits for the network.
private val Characters = listOf("Rick Sanchez", "Morty Smith", "Summer Smith")
    .mapIndexed { index, name -> Character(id = "${index + 1}", name = name, imageUrl = null) }
