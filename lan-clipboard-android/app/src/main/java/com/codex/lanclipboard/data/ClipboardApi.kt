package com.codex.lanclipboard.data

import com.codex.lanclipboard.data.model.ClipboardItemDto
import com.codex.lanclipboard.data.model.ClipboardHistoryItemDto
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ClipboardApi {
    @GET("api/history")
    suspend fun getHistory(): List<ClipboardHistoryItemDto>

    @GET("api/history/{id}")
    suspend fun getEntry(@Path("id") id: String): ClipboardItemDto

    @POST("api/history/{id}/restore")
    suspend fun restoreEntry(@Path("id") id: String): Response<Unit>

    @POST("api/restore/{id}")
    suspend fun restoreEntryFallback(@Path("id") id: String): Response<Unit>
}
