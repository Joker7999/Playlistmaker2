package com.example.playlistmaker2.data.repository

import android.content.Context
import androidx.core.content.edit
import com.example.playlistmaker2.Constants
import com.example.playlistmaker2.data.dto.SearchHistoryDto
import com.example.playlistmaker2.data.dto.toDomain
import com.example.playlistmaker2.data.dto.toHistoryDto
import com.example.playlistmaker2.domain.api.SearchHistoryRepository
import com.example.playlistmaker2.domain.models.Track
import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.reflect.TypeToken

class SearchHistoryRepositoryImpl(context: Context) : SearchHistoryRepository {
    private val sharedPreferences = context.getSharedPreferences(
        Constants.SETTINGS_PREFERENCES,
        Context.MODE_PRIVATE
    )
    private val gson = Gson()

    override fun getHistory(): List<Track> {
        val json = sharedPreferences.getString(Constants.HISTORY_KEY, null)
            ?: return emptyList()

        return try {
            gson.fromJson<List<SearchHistoryDto>>(json, HISTORY_TYPE)
                .orEmpty()
                .map { it.toDomain() }
        } catch (_: JsonParseException) {
            clearHistory()
            emptyList()
        }
    }

    override fun saveHistory(history: List<Track>) {
        val historyDto = history.map { it.toHistoryDto() }
        sharedPreferences.edit {
            putString(Constants.HISTORY_KEY, gson.toJson(historyDto))
        }
    }

    override fun clearHistory() {
        sharedPreferences.edit {
            remove(Constants.HISTORY_KEY)
        }
    }

    private companion object {
        @Suppress("UNCHECKED_CAST")
        val HISTORY_TYPE: java.lang.reflect.Type =
            object : TypeToken<List<SearchHistoryDto>>() {}.type
    }
}