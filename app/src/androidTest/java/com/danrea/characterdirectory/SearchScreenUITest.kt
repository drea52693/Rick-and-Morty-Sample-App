package com.danrea.characterdirectory

import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.danrea.characterdirectory.data.api.RickAndMortyApi
import com.danrea.characterdirectory.data.model.Character
import com.danrea.characterdirectory.data.model.CharacterResponse
import com.danrea.characterdirectory.data.model.Info
import com.danrea.characterdirectory.data.model.Location
import com.danrea.characterdirectory.data.model.Origin
import com.danrea.characterdirectory.data.repository.CharacterRepository
import com.danrea.characterdirectory.ui.search.SearchScreen
import com.danrea.characterdirectory.ui.search.SearchViewModel
import com.danrea.characterdirectory.ui.theme.CharacterDirectoryTheme
import org.junit.Rule
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalSharedTransitionApi::class)
class SearchScreenUITest {
    @get:Rule val compose = createComposeRule()
    private val browse = characterPage("Rick Sanchez", "Morty Smith")

    @Test
    fun firstLaunchShowsCharactersAndFilters() {
        showSearch()
        waitForText("Rick Sanchez")
        compose.onNodeWithText("2 of 2 shown").assertIsDisplayed()
        compose.onNodeWithText("Filters").assertIsDisplayed()
    }

    @Test
    fun searchingThenClearingRestoresDirectory() {
        showSearch { name -> if (name == "Bird") characterPage("Birdperson") else browse }
        compose.onNode(hasSetTextAction()).performTextInput("Bird")
        waitForText("Birdperson")
        compose.onNodeWithContentDescription("Clear search").performClick()
        waitForText("Morty Smith")
    }

    @Test
    fun searchWithNoMatchesShowsEmptyState() {
        showSearch { name -> if (name == "Zaphod") characterPage() else browse }
        compose.onNode(hasSetTextAction()).performTextInput("Zaphod")
        waitForText("No characters found")
    }

    @Test
    fun retryRecoversFromNetworkFailure() {
        var attempts = 0
        showSearch { name ->
            when {
                name == null -> browse
                attempts++ == 0 -> throw IOException()
                else -> characterPage("Birdperson")
            }
        }
        compose.onNode(hasSetTextAction()).performTextInput("Bird")
        waitForText("Retry")
        compose.onNodeWithText("Retry").performClick()
        waitForText("Birdperson")
    }

    private fun showSearch(load: (String?) -> CharacterResponse = { browse }) {
        val model = SearchViewModel(testRepository(load))
        compose.setContent { CharacterDirectoryTheme { SearchScreen(model, onCharacterClick = {}) } }
    }

    private fun waitForText(text: String) {
        compose.waitUntil(5_000) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithText(text).assertIsDisplayed()
    }
}

internal fun testRepository(load: (String?) -> CharacterResponse): CharacterRepository {
    return CharacterRepository(object : RickAndMortyApi {
        override suspend fun searchCharacters(
            name: String?, status: String?, species: String?, type: String?, page: Int
        ) = load(name)
    })
}

internal fun characterPage(vararg names: String): CharacterResponse {
    val characters = names.mapIndexed { index, name ->
        Character(index + 1, name, "Alive", "Human", "", "Unknown", Origin("Earth", ""),
            Location("Earth", ""), "", emptyList(), "", "2017-11-04T18:48:46.250Z")
    }
    return CharacterResponse(Info(names.size, 1, null, null), characters)
}
