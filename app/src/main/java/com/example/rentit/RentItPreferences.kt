package com.example.rentit

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(
    name = "rentit_preferences"
)

class RentItPreferences(
    private val context: Context
) {

    private val favoritesKey =
        stringPreferencesKey("favorite_ids")

    private val bookingsKey =
        stringPreferencesKey("booking_ids")

    val favoriteIds: Flow<Set<Int>> =
        context.dataStore.data.map { preferences ->

            preferences[favoritesKey]
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.mapNotNull { it.toIntOrNull() }
                ?.toSet()
                ?: emptySet()
        }

    val bookingIds: Flow<Set<Int>> =
        context.dataStore.data.map { preferences ->

            preferences[bookingsKey]
                ?.split(",")
                ?.filter { it.isNotBlank() }
                ?.mapNotNull { it.toIntOrNull() }
                ?.toSet()
                ?: emptySet()
        }

    suspend fun toggleFavorite(
        rentalId: Int
    ) {

        context.dataStore.edit { preferences ->

            val current =
                preferences[favoritesKey]
                    ?.split(",")
                    ?.filter { it.isNotBlank() }
                    ?.mapNotNull { it.toIntOrNull() }
                    ?.toMutableSet()
                    ?: mutableSetOf()

            if (current.contains(rentalId)) {

                current.remove(rentalId)

            } else {

                current.add(rentalId)
            }

            preferences[favoritesKey] =
                current.joinToString(",")
        }
    }

    suspend fun addBooking(
        rentalId: Int
    ) {

        context.dataStore.edit { preferences ->

            val current =
                preferences[bookingsKey]
                    ?.split(",")
                    ?.filter { it.isNotBlank() }
                    ?.mapNotNull { it.toIntOrNull() }
                    ?.toMutableSet()
                    ?: mutableSetOf()

            current.add(rentalId)

            preferences[bookingsKey] =
                current.joinToString(",")
        }
    }
}