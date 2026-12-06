package com.raival.compose.file.explorer.screen.main.tab.files.smb

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.raival.compose.file.explorer.App.Companion.globalClass
import kotlinx.coroutines.flow.first

private val Context.smbSecretDataStore by preferencesDataStore(name = "smb_secrets")

object SmbSecretStore {
    private fun key(id: String) = stringPreferencesKey("smb_secret_$id")

    suspend fun put(id: String, ciphertext: String) {
        globalClass.smbSecretDataStore.edit { it[key(id)] = ciphertext }
    }

    suspend fun get(id: String): String? =
        globalClass.smbSecretDataStore.data.first()[key(id)]

    suspend fun remove(id: String) {
        globalClass.smbSecretDataStore.edit { it.remove(key(id)) }
    }

    suspend fun removeAll(ids: Collection<String>) {
        if (ids.isEmpty()) return
        globalClass.smbSecretDataStore.edit { preferences ->
            ids.forEach { preferences.remove(key(it)) }
        }
    }
}
