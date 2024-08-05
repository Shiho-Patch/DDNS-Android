package xyz.philei.ddnsupdater.data.repository

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.core.IOException
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.android.scopes.ViewModelScoped
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import xyz.philei.ddnsupdater.data.model.Theme
import xyz.philei.ddnsupdater.util.Constants.PREFERENCES_KEY_COLOR_SCHEME
import xyz.philei.ddnsupdater.util.Constants.PREFERENCES_KEY_THEME
import xyz.philei.ddnsupdater.util.Constants.PREFERENCES_NAME
import javax.inject.Inject

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = PREFERENCES_NAME)

@ViewModelScoped
class UserPreferencesRepository
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        private object Keys {
            val theme = stringPreferencesKey(PREFERENCES_KEY_THEME)
            val dynamicColor = booleanPreferencesKey(PREFERENCES_KEY_COLOR_SCHEME)
        }

        private val dataStore = context.dataStore

        val theme: Flow<Theme> =
            dataStore.data
                .catch { exception ->
                    if (exception is IOException) {
                        Log.e("UserPreferencesRepo", "Error reading preferences.", exception)
                        emit(emptyPreferences())
                    } else {
                        throw exception
                    }
                }.map { preferences ->
                    when (preferences[Keys.theme]) {
                        "DARK_YES" -> Theme.DARK_YES
                        "DARK_NO" -> Theme.DARK_NO
                        else -> Theme.FOLLOW_SYSTEM // Default to FOLLOW_SYSTEM
                    }
                }.distinctUntilChanged()

        suspend fun changeTheme(newTheme: Theme) {
            dataStore.edit { preferences ->
                preferences[Keys.theme] = newTheme.name // Store the enum name as a String
            }
            Log.d("UserPreferencesRepo", "changeTheme ${newTheme.name}")
        }

        val dynamicColor: Flow<Boolean?> =
            dataStore.data
                .catch { exception ->
                    if (exception is IOException) {
                        Log.e("UserPreferencesRepo", "Error reading preferences.", exception)
                        emit(emptyPreferences())
                    } else {
                        throw exception
                    }
                }.map { preferences ->
                    preferences[Keys.dynamicColor]
                }.distinctUntilChanged()

        suspend fun toggleDynamicColor(newValue: Boolean) {
            dataStore.edit { preferences ->
                preferences[Keys.dynamicColor] = newValue
            }
            Log.d("UserPreferencesRepo", "toggleDynamicColor $newValue")
        }
    }
