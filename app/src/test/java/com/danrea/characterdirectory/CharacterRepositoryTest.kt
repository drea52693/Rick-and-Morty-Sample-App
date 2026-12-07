package com.danrea.characterdirectory

import com.danrea.characterdirectory.data.model.CharacterResponse
import com.danrea.characterdirectory.data.model.Info
import com.danrea.characterdirectory.data.repository.CharacterRepository
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertSame
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException

class CharacterRepositoryTest {
    private val api = FakeCharacterApi()
    private val repository = CharacterRepository(api)
    private val response = CharacterResponse(Info(42, 3, "next", null), emptyList())

    @Test
    fun `search trims the name and preserves filters page and metadata`() = runTest {
        api.respond = { response }
        assertSame(response, repository.searchCharacters(" Rick ", "alive", "Human", null, 2))
        assertEquals(listOf(PageRequest("Rick", "alive", "Human", page = 2)), api.requests)
    }

    @Test
    fun `blank query browses the directory`() = runTest {
        api.respond = { response }
        assertSame(response, repository.searchCharacters("  ", null, null, null))
        assertEquals(listOf(PageRequest()), api.requests)
    }

    @Test
    fun `404 maps to an empty final page`() = runTest {
        api.respond = { throw HttpException(Response.error<Any>(404, "{}".toResponseBody())) }
        val page = repository.searchCharacters(null, null, null, null)
        assertEquals(CharacterResponse(Info(0, 0, null, null), emptyList()), page)
    }

    @Test(expected = IOException::class)
    fun `network errors reach the caller`() = runTest {
        api.respond = { throw IOException() }
        repository.searchCharacters(null, null, null, null)
        Unit
    }
}
