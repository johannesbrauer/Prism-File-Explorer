package com.raival.compose.file.explorer.screen.main.tab.files.smb

import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec

object SmbPasswordCrypto {
    private const val IV_SIZE = 12
    private const val TAG_BITS = 128

    fun cipherForEncrypt(): Cipher =
        SmbKeyStore.newCipher().apply {
            init(Cipher.ENCRYPT_MODE, SmbKeyStore.getOrCreateKey())
        }

    fun cipherForDecrypt(stored: String): Cipher {
        val bytes = Base64.decode(stored, Base64.NO_WRAP)
        require(bytes.size > IV_SIZE) { "Invalid stored secret" }

        val iv = bytes.copyOfRange(0, IV_SIZE)
        val key = SmbKeyStore.getKeyOrNull()
            ?: error("SMB password key is missing")

        return SmbKeyStore.newCipher().apply {
            init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        }
    }

    fun encrypt(cipher: Cipher, id: String, password: String): String {
        cipher.updateAAD(id.toByteArray(Charsets.UTF_8))
        val encrypted = cipher.doFinal(password.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(cipher.iv + encrypted, Base64.NO_WRAP)
    }

    fun decrypt(cipher: Cipher, id: String, stored: String): String {
        cipher.updateAAD(id.toByteArray(Charsets.UTF_8))
        val bytes = Base64.decode(stored, Base64.NO_WRAP)
        val encrypted = bytes.copyOfRange(IV_SIZE, bytes.size)
        return String(cipher.doFinal(encrypted), Charsets.UTF_8)
    }
}
