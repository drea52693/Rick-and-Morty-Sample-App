package com.example.cvstakehome.data.repository

import com.example.cvstakehome.data.api.RickAndMortyApi
import com.example.cvstakehome.data.model.CharacterResponse
import com.example.cvstakehome.data.model.Info
import retrofit2.HttpException

class CharacterRepository(private val api: RickAndMortyApi) {
    suspend fun searchCharacters(
        name: String?,
        status: String?,
        species: String?,
        type: String?,
        page: Int = 1
    ): CharacterResponse {
        return try {
            api.searchCharacters(name?.trim()?.takeIf { it.isNotEmpty() }, status, species, type, page)
        } catch (error: HttpException) {
            if (error.code() != 404) throw error
            CharacterResponse(Info(count = 0, pages = 0, next = null, prev = null), emptyList())
        }
    }
}
