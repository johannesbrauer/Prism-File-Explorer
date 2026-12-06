package com.raival.compose.file.explorer.screen.main.tab.files.smb

import androidx.fragment.app.FragmentActivity
import com.raival.compose.file.explorer.App.Companion.globalClass
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

sealed interface SmbPasswordResult {
    data class Success(val password: String) : SmbPasswordResult
    data object Missing : SmbPasswordResult
    data object Cancelled : SmbPasswordResult
    data object Invalid : SmbPasswordResult
}

object SmbSavedConnectionManager {
    suspend fun save(
        activity: FragmentActivity,
        connection: SavedSmbConnection,
        password: String,
        original: SavedSmbConnection?
    ): SavedSmbConnection {
        val saved = globalClass.preferencesManager.saveSmbConnection(connection, original)
        try {
            savePassword(activity, saved, password)
        } catch (_: Exception) {
            // Metadata is already saved; the password can be entered again later.
        }
        return saved
    }

    suspend fun savePassword(
        activity: FragmentActivity,
        connection: SavedSmbConnection,
        password: String
    ): Boolean {
        if (connection.anonymous) {
            SmbSecretStore.remove(connection.id)
            return true
        }

        // Blank password while editing keeps the existing secret.
        if (password.isBlank()) return true

        if (!SmbAuthCapability.canUseSecureStorage(activity)) return false

        val cipher = try {
            withContext(Dispatchers.IO) { SmbPasswordCrypto.cipherForEncrypt() }
        } catch (_: Exception) {
            return false
        }

        val unlocked = try {
            SmbAuthPrompt.authenticate(
                activity = activity,
                cipher = cipher,
                title = "Save SMB password",
                subtitle = connection.host
            )
        } catch (_: Exception) {
            false
        }

        if (!unlocked) return false

        return try {
            withContext(Dispatchers.IO) {
                SmbSecretStore.put(
                    connection.id,
                    SmbPasswordCrypto.encrypt(cipher, connection.id, password)
                )
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    suspend fun openPassword(
        activity: FragmentActivity,
        connection: SavedSmbConnection
    ): SmbPasswordResult {
        if (connection.anonymous) {
            return SmbPasswordResult.Success("")
        }

        if (!SmbAuthCapability.canUseSecureStorage(activity)) {
            return SmbPasswordResult.Missing
        }

        val stored = try {
            SmbSecretStore.get(connection.id)
        } catch (_: Exception) {
            null
        }

        if (stored.isNullOrBlank()) {
            return SmbPasswordResult.Missing
        }

        val cipher = try {
            SmbPasswordCrypto.cipherForDecrypt(stored)
        } catch (_: Exception) {
            SmbSecretStore.remove(connection.id)
            return SmbPasswordResult.Invalid
        }

        val unlocked = try {
            SmbAuthPrompt.authenticate(
                activity = activity,
                cipher = cipher,
                title = "Unlock saved SMB connection",
                subtitle = connection.host
            )
        } catch (_: Exception) {
            false
        }

        if (!unlocked) {
            return SmbPasswordResult.Cancelled
        }

        return try {
            SmbPasswordResult.Success(
                SmbPasswordCrypto.decrypt(cipher, connection.id, stored)
            )
        } catch (_: Exception) {
            SmbSecretStore.remove(connection.id)
            SmbPasswordResult.Invalid
        }
    }

    suspend fun delete(connections: Collection<SavedSmbConnection>) {
        try {
            SmbSecretStore.removeAll(
                connections.map { it.id }.filter { it.isNotBlank() }
            )
        } catch (_: Exception) {
            // Metadata is already deleted; an orphaned encrypted secret is harmless.
        }
    }
}
