package com.example.cvstakehome

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.cvstakehome.data.repository.CharacterRepository
import com.example.cvstakehome.ui.navigation.RickAndMortyNavigation
import com.example.cvstakehome.ui.theme.CVSTakehomeTheme
import org.junit.Rule
import org.junit.Test

class NavigationUITest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun selectedCharacterSurvivesSavedStateRestoration() {
        val restoration = StateRestorationTester(compose)
        val repo = directoryRepository()
        restoration.setContent { CVSTakehomeTheme { RickAndMortyNavigation(repository = repo) } }
        compose.onNodeWithText("Rick Sanchez").performClick()
        compose.onNodeWithContentDescription("Share").assertIsDisplayed()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Rick Sanchez").assertIsDisplayed()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Character directory").assertIsDisplayed()
    }

    @Test
    fun directoryFiltersExpand() {
        val repo = directoryRepository()
        compose.setContent { CVSTakehomeTheme { RickAndMortyNavigation(repository = repo) } }
        compose.onNodeWithText("Filters").performClick()
        compose.onNodeWithText("Status").assertIsDisplayed()
    }

    private fun directoryRepository(): CharacterRepository {
        return testRepository { characterPage("Rick Sanchez") }
    }
}
