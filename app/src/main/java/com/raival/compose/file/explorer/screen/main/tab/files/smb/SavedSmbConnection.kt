package com.raival.compose.file.explorer.screen.main.tab.files.smb

enum class SmbVersion {
    AUTO,
    SMB1,
    SMB2
}

data class SavedSmbConnection(
    val host: String,
    val port: Int? = null,
    val username: String = "",
    val anonymous: Boolean = false,
    val domain: String = "",
    val version: SmbVersion = SmbVersion.AUTO,
    val id: String = ""
)
