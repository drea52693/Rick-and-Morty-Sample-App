package com.danrea.characterdirectory

import androidx.lifecycle.SavedStateHandle
import com.danrea.characterdirectory.data.model.Character
import com.danrea.characterdirectory.data.model.CharacterResponse
import com.danrea.characterdirectory.data.model.Info
import com.danrea.characterdirectory.data.model.Location
import com.danrea.characterdirectory.data.model.Origin
import com.danrea.characterdirectory.data.repository.CharacterRepository
import com.danrea.characterdirectory.ui.search.AppendState
import com.danrea.characterdirectory.ui.search.SearchUiState
import com.danrea.characterdirectory.ui.search.SearchViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class SearchViewModelTest {
    private val api = FakeCharacterApi()
    private val repository = CharacterRepository(api)
    private val dispatcher = StandardTestDispatcher()

    @Before fun setup() = Dispatchers.setMain(dispatcher)
    @After fun tearDown() = Dispatchers.resetMain()

    @Test
    fun `failed append retains results and retries the same filtered page once`() = runTest {
        api.respond = { if (it.page == 1) page(1, 2, next = "page=2") else throw IOException() }
        val state = SavedStateHandle(mapOf("query" to "Rick", "status" to "ALIVE"))
        val model = SearchViewModel(repository, state)
        runCurrent()
        model.loadMore()
        model.loadMore()
        runCurrent()
        val failed = model.uiState.value as SearchUiState.Success
        assertEquals(listOf(1, 2), failed.characters.map { it.id })
        assertEquals(AppendState.Error, failed.append)
        val firstPage = PageRequest("Rick", "alive")
        val secondPage = firstPage.copy(page = 2)
        assertEquals(listOf(firstPage, secondPage), api.requests)

        api.respond = { page(2, 3) }
        model.loadMore()
        runCurrent()
        val complete = model.uiState.value as SearchUiState.Success
        assertEquals(listOf(1, 2, 3), complete.characters.map { it.id })
        assertNull(complete.nextPage)
        model.loadMore()
        runCurrent()
        assertEquals(listOf(firstPage, secondPage, secondPage), api.requests)
    }

    @Test
    fun `changing the query cancels an in-flight append before starting the latest search`() = runTest {
        var cancelled = false
        api.respond = { request ->
            when {
                request.page == 2 -> try { awaitCancellation() } finally { cancelled = true }
                request.name == "Morty" -> page(9)
                else -> page(1, next = "page=2")
            }
        }
        val model = SearchViewModel(repository)
        runCurrent()
        model.loadMore()
        runCurrent()
        model.onSearchQueryChanged("Mo")
        model.onSearchQueryChanged("Morty")
        runCurrent()
        assertTrue(cancelled)
        advanceUntilIdle()
        assertEquals(listOf(9), (model.uiState.value as SearchUiState.Success).characters.map { it.id })
        assertEquals(listOf(PageRequest(), PageRequest(page = 2), PageRequest("Morty")), api.requests)
    }

    @Test
    fun `retry after initial failure can show the empty state`() = runTest {
        api.respond = { throw IOException() }
        val model = SearchViewModel(repository)
        runCurrent()
        assertEquals(SearchUiState.Error, model.uiState.value)
        api.respond = { page() }
        model.retry()
        runCurrent()
        assertEquals(SearchUiState.Empty, model.uiState.value)
    }

    private fun page(vararg ids: Int, next: String? = null): CharacterResponse {
        val characters = ids.map { id ->
            Character(id, "Character $id", "Alive", "Human", "", "Unknown",
                Origin("Earth", ""), Location("Earth", ""), "", emptyList(), "", "")
        }
        return CharacterResponse(Info(3, 2, next, null), characters)
    }
}
