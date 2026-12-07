package com.example.cvstakehome

import com.example.cvstakehome.data.api.RickAndMortyApi
import com.example.cvstakehome.data.model.CharacterResponse

internal data class PageRequest(
    val name: String? = null,
    val status: String? = null,
    val species: String? = null,
    val type: String? = null,
    val page: Int = 1
)

internal class FakeCharacterApi : RickAndMortyApi {
    val requests = mutableListOf<PageRequest>()
    var respond: suspend (PageRequest) -> CharacterResponse = { error("Unexpected request: $it") }

    override suspend fun searchCharacters(
        name: String?, status: String?, species: String?, type: String?, page: Int
    ): CharacterResponse {
        val request = PageRequest(name, status, species, type, page)
        requests += request
        return respond(request)
    }
}
