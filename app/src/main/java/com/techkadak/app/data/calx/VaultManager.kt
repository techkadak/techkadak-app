package com.techkadak.app.data.calx

import android.content.Context
import android.net.Uri
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * CALCX Private Vault — files are encrypted at rest with AES-256-GCM using a
 * key stored in the Android Keystore. Decrypted copies exist only briefly in
 * cache and are wiped when released.
 */
object VaultManager {

    private const val ALIAS = "calx_vault_key"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val IV_LEN = 12
    private const val TAG_BITS = 128

    private fun key(): SecretKey {
        val ks = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (ks.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val gen = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        gen.init(
            KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
        )
        return gen.generateKey()
    }

    private fun vaultDir(context: Context): File =
        File(context.filesDir, "calx_vault").apply { if (!exists()) mkdirs() }

    /** Encrypt a source file into the vault; returns stored metadata id. */
    fun importFile(context: Context, src: File, name: String, type: String): VaultMeta? {
        return try {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key())
            val plain = src.readBytes()
            val enc = cipher.doFinal(plain)
            val id = "v_${System.currentTimeMillis()}"
            val out = File(vaultDir(context), "$id.enc")
            out.writeBytes(cipher.iv + enc)
            VaultMeta(id = id, name = name, type = type, sizeBytes = src.length().coerceAtLeast(enc.size.toLong()))
        } catch (_: Exception) {
            null
        }
    }

    /** Temporarily decrypt to cache; caller must delete after use. */
    fun decryptToCache(context: Context, meta: VaultMeta): File? {
        return try {
            val encFile = File(vaultDir(context), "${meta.id}.enc")
            if (!encFile.exists()) return null
            val bytes = encFile.readBytes()
            val iv = bytes.copyOfRange(0, IV_LEN)
            val ct = bytes.copyOfRange(IV_LEN, bytes.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(TAG_BITS, iv))
            val plain = cipher.doFinal(ct)
            val tmp = File.createTempFile("calx_dec", ".tmp", context.cacheDir)
            tmp.writeBytes(plain)
            tmp
        } catch (_: Exception) {
            null
        }
    }

    fun deleteFile(context: Context, id: String) {
        runCatching { File(vaultDir(context), "$id.enc").delete() }
    }

    fun storageBytes(context: Context): Long =
        runCatching { vaultDir(context).walkTopDown().filter { it.isFile }.sumOf { it.length() } }.getOrDefault(0L)

    /** Export decrypted file back to public download/media on user request. */
    fun exportToDownloads(context: Context, meta: VaultMeta): Uri? {
        val tmp = decryptToCache(context, meta) ?: return null
        return try {
            var uri: Uri? = null
            if (meta.type == "image") {
                val values = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.Images.Media.DISPLAY_NAME, meta.name)
                    put(android.provider.MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                }
                uri = context.contentResolver.insert(android.provider.MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
            } else {
                val values = android.content.ContentValues().apply {
                    put(android.provider.MediaStore.Files.FileColumns.DISPLAY_NAME, meta.name)
                    put(android.provider.MediaStore.Files.FileColumns.MIME_TYPE, "application/octet-stream")
                }
                uri = context.contentResolver.insert(android.provider.MediaStore.Files.getContentUri("external"), values)
            }
            uri?.let {
                context.contentResolver.openOutputStream(it)?.use { os -> tmp.inputStream().copyTo(os) }
            }
            uri
        } finally {
            tmp.delete()
        }
    }
}
