package com.blackops.recomp.data

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "blackops_prefs")

data class AppState(
    val sensitivity: Float = 0.5f,
    val resolution: Int = 720,
    val fps: Int = 30,
    val touchControls: Boolean = true,
    val recompStatus: String = "NOT_STARTED", // NOT_STARTED | DONE
    val folderUri: String? = null,
    val verifiedSha1: String? = null
)

class Prefs(private val context: Context) {
    private object K {
        val SENS = floatPreferencesKey("sensitivity")
        val RES = intPreferencesKey("resolution")
        val FPS = intPreferencesKey("fps")
        val TOUCH = booleanPreferencesKey("touch_controls")
        val RECOMP = stringPreferencesKey("recomp_status")
        val FOLDER = stringPreferencesKey("folder_uri")
        val SHA = stringPreferencesKey("verified_sha1")
    }

    val state: Flow<AppState> = context.dataStore.data.map { p ->
        AppState(
            sensitivity = p[K.SENS] ?: 0.5f,
            resolution = p[K.RES] ?: 720,
            fps = p[K.FPS] ?: 30,
            touchControls = p[K.TOUCH] ?: true,
            recompStatus = p[K.RECOMP] ?: "NOT_STARTED",
            folderUri = p[K.FOLDER],
            verifiedSha1 = p[K.SHA]
        )
    }

    suspend fun setSensitivity(v: Float) = context.dataStore.edit { it[K.SENS] = v }
    suspend fun setResolution(v: Int) = context.dataStore.edit { it[K.RES] = v }
    suspend fun setFps(v: Int) = context.dataStore.edit { it[K.FPS] = v }
    suspend fun setTouch(v: Boolean) = context.dataStore.edit { it[K.TOUCH] = v }
    suspend fun setRecompStatus(v: String) = context.dataStore.edit { it[K.RECOMP] = v }
    suspend fun setFolder(v: String) = context.dataStore.edit {
        it[K.FOLDER] = v
        it.remove(K.SHA)
        it[K.RECOMP] = "NOT_STARTED"
    }
    suspend fun setVerified(sha1: String?) = context.dataStore.edit {
        if (sha1 == null) it.remove(K.SHA) else it[K.SHA] = sha1
    }
}
