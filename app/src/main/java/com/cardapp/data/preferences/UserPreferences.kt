package com.cardapp.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

data class UserPreferencesData(
    val isSignedIn: Boolean = false,
    val userEmail: String? = null,
    val userName: String? = null,
    val userPhotoUrl: String? = null,
    val lastSyncTime: Long? = null,
    val autoSyncEnabled: Boolean = true,
    val driveFileId: String? = null
)

@Singleton
class UserPreferencesRepository @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private object PreferencesKeys {
        val IS_SIGNED_IN = booleanPreferencesKey("is_signed_in")
        val USER_EMAIL = stringPreferencesKey("user_email")
        val USER_NAME = stringPreferencesKey("user_name")
        val USER_PHOTO_URL = stringPreferencesKey("user_photo_url")
        val LAST_SYNC_TIME = longPreferencesKey("last_sync_time")
        val AUTO_SYNC_ENABLED = booleanPreferencesKey("auto_sync_enabled")
        val DRIVE_FILE_ID = stringPreferencesKey("drive_file_id")
    }

    val userPreferences: Flow<UserPreferencesData> = context.dataStore.data.map { preferences ->
        UserPreferencesData(
            isSignedIn = preferences[PreferencesKeys.IS_SIGNED_IN] ?: false,
            userEmail = preferences[PreferencesKeys.USER_EMAIL],
            userName = preferences[PreferencesKeys.USER_NAME],
            userPhotoUrl = preferences[PreferencesKeys.USER_PHOTO_URL],
            lastSyncTime = preferences[PreferencesKeys.LAST_SYNC_TIME],
            autoSyncEnabled = preferences[PreferencesKeys.AUTO_SYNC_ENABLED] ?: true,
            driveFileId = preferences[PreferencesKeys.DRIVE_FILE_ID]
        )
    }

    suspend fun setSignedIn(
        email: String,
        name: String?,
        photoUrl: String?
    ) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_SIGNED_IN] = true
            preferences[PreferencesKeys.USER_EMAIL] = email
            name?.let { preferences[PreferencesKeys.USER_NAME] = it }
            photoUrl?.let { preferences[PreferencesKeys.USER_PHOTO_URL] = it }
        }
    }

    suspend fun setSignedOut() {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.IS_SIGNED_IN] = false
            preferences.remove(PreferencesKeys.USER_EMAIL)
            preferences.remove(PreferencesKeys.USER_NAME)
            preferences.remove(PreferencesKeys.USER_PHOTO_URL)
            preferences.remove(PreferencesKeys.DRIVE_FILE_ID)
        }
    }

    suspend fun updateLastSyncTime(time: Long) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.LAST_SYNC_TIME] = time
        }
    }

    suspend fun setAutoSyncEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[PreferencesKeys.AUTO_SYNC_ENABLED] = enabled
        }
    }

    suspend fun setDriveFileId(fileId: String?) {
        context.dataStore.edit { preferences ->
            if (fileId != null) {
                preferences[PreferencesKeys.DRIVE_FILE_ID] = fileId
            } else {
                preferences.remove(PreferencesKeys.DRIVE_FILE_ID)
            }
        }
    }
}
