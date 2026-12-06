package com.raival.compose.file.explorer.screen.main.tab.files.holder

import android.content.Context
import com.raival.compose.file.explorer.App.Companion.globalClass
import com.raival.compose.file.explorer.R
import com.raival.compose.file.explorer.common.emptyString
import com.raival.compose.file.explorer.screen.main.tab.files.misc.ContentCount
import com.raival.compose.file.explorer.screen.main.tab.files.smb.SavedSmbConnection

class RemoteStorageHolder : ContentHolder() {
    private val content = arrayListOf<ContentHolder>()

    override val uniquePath = "remote_storage"
    override val displayName = globalClass.getString(R.string.remote_storage)
    override val isFolder = true
    override val lastModified = 0L
    override val size = 0L
    override val extension = emptyString
    override val canAddNewContent = false
    override val canRead = true
    override val canWrite = false

    override suspend fun listContent(): ArrayList<out ContentHolder> {
        content.clear()
        content.add(AddSmbStorageHolder())
        content.addAll(globalClass.preferencesManager.getSavedSmbConnections().map {
            SavedSmbConnectionHolder(it)
        })
        return content
    }

    override suspend fun getParent(): ContentHolder? = null
    override suspend fun getContentCount() = ContentCount(files = content.size)
    override suspend fun findFile(name: String) = content.find { it.displayName == name }
    override suspend fun isValid() = true
}

class AddSmbStorageHolder : ContentHolder() {
    override val uniquePath = "add_smb_storage"
    override val displayName = globalClass.getString(R.string.smb_storage)
    override val isFolder = false
    override val lastModified = 0L
    override val size = 0L
    override val extension = emptyString
    override val canAddNewContent = false
    override val canRead = true
    override val canWrite = false

    override suspend fun listContent(): ArrayList<out ContentHolder> = arrayListOf()
    override suspend fun getParent(): ContentHolder? = null
    override suspend fun getContentCount() = ContentCount()
    override suspend fun findFile(name: String): ContentHolder? = null
    override suspend fun isValid() = true

    override fun open(
        context: Context,
        anonymous: Boolean,
        skipSupportedExtensions: Boolean,
        customMimeType: String?
    ) {
        globalClass.mainActivityManager.toggleStorageMenuDialog(true)
    }
}

class SavedSmbConnectionHolder(
    val connection: SavedSmbConnection
) : ContentHolder() {
    override val uniquePath =
        "smb_saved_${connection.id.ifBlank { connection.hashCode().toString() }}"
    override val displayName = connection.host
    override val isFolder = false
    override val lastModified = 0L
    override val size = 0L
    override val extension = emptyString
    override val canAddNewContent = false
    override val canRead = true
    override val canWrite = false

    override suspend fun listContent(): ArrayList<out ContentHolder> = arrayListOf()
    override suspend fun getParent(): ContentHolder? = null
    override suspend fun getContentCount() = ContentCount()
    override suspend fun findFile(name: String): ContentHolder? = null
    override suspend fun isValid() = true

    override suspend fun getDetails(): String {
        return if (connection.anonymous) {
            globalClass.getString(R.string.anonymous)
        } else {
            connection.username
        }
    }

    override fun open(
        context: Context,
        anonymous: Boolean,
        skipSupportedExtensions: Boolean,
        customMimeType: String?
    ) {
        globalClass.mainActivityManager.openSavedSmbConnection(context, connection)
    }
}
