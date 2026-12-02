package com.example.artcollection.data.local.preferences

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.artcollection.domain.model.ArtworkFilter
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(
    name = "artwork_filters"
)

@Singleton
class FilterDataStore @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private object PreferencesKeys {
        val ARTIST = stringPreferencesKey("artist")
        val TITLE = stringPreferencesKey("title")
        val ARTWORK_TYPE = stringPreferencesKey("artwork_type")
    }

    val filters: Flow<ArtworkFilter> = context.dataStore.data.map { preferences ->
        ArtworkFilter(
            artist = preferences[PreferencesKeys.ARTIST] ?: "",
            title = preferences[PreferencesKeys.TITLE] ?: "",
            artworkType = preferences[PreferencesKeys.ARTWORK_TYPE]
        )
    }

    suspend fun saveFilters(filter: ArtworkFilter) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.ARTIST] = filter.artist
            preferences[PreferencesKeys.TITLE] = filter.title

            if (filter.artworkType.isNullOrBlank()) {
                preferences.remove(PreferencesKeys.ARTWORK_TYPE)
            } else {
                preferences[PreferencesKeys.ARTWORK_TYPE] = filter.artworkType
            }
        }
    }

    suspend fun clearFilters() {
        context.dataStore.edit { preferences ->
            preferences.clear()
        }
    }
}
