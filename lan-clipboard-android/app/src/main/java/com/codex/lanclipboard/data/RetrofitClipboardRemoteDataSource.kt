package com.codex.lanclipboard.data

import com.codex.lanclipboard.data.model.ClipboardItemDto
import com.codex.lanclipboard.data.model.ClipboardHistoryItemDto
import retrofit2.Retrofit
import retrofit2.Response
import retrofit2.converter.gson.GsonConverterFactory

class RetrofitClipboardRemoteDataSource : ClipboardRemoteDataSource {
    private val apiCache = mutableMapOf<String, ClipboardApi>()

    override suspend fun getHistory(baseUrl: String): List<ClipboardHistoryItemDto> {
        return apiFor(baseUrl).getHistory()
    }

    override suspend fun getEntry(baseUrl: String, id: String): ClipboardItemDto {
        return apiFor(baseUrl).getEntry(id)
    }

    override suspend fun restoreEntry(baseUrl: String, id: String) {
        val api = apiFor(baseUrl)
        val response = api.restoreEntry(id)
        if (response.isSuccessful) {
            return
        }

        if (response.code() == 404 || response.code() == 405) {
            val fallbackResponse = api.restoreEntryFallback(id)
            if (fallbackResponse.isSuccessful) {
                return
            }
            throw restoreException(fallbackResponse)
        }

        throw restoreException(response)
    }

    private fun normalizeBaseUrl(baseUrl: String): String {
        val trimmed = baseUrl.trim()
        return if (trimmed.endsWith("/")) trimmed else "$trimmed/"
    }

    private fun apiFor(baseUrl: String): ClipboardApi {
        val normalizedBaseUrl = normalizeBaseUrl(baseUrl)
        return synchronized(apiCache) {
            apiCache.getOrPut(normalizedBaseUrl) {
                Retrofit.Builder()
                    .baseUrl(normalizedBaseUrl)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                    .create(ClipboardApi::class.java)
            }
        }
    }

    private fun restoreException(response: Response<Unit>): IllegalStateException {
        return IllegalStateException("Restore failed with status ${response.code()}.")
    }
}
