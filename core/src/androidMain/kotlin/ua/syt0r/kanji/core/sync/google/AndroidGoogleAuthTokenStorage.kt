package ua.syt0r.kanji.core.sync.google

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import ua.syt0r.kanji.core.logger.Logger
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class AndroidGoogleAuthTokenStorage(
    private val context: Context,
    private val json: Json = Json { ignoreUnknownKeys = true }
) : GoogleAuthTokenStorage {

    private val mutex = Mutex()
    private val storageFile: File
        get() = File(context.noBackupFilesDir, STORAGE_FILE_NAME)

    override suspend fun load(): StoredGoogleAuthData? = mutex.withLock {
        withContext(Dispatchers.IO) {
            val file = storageFile
            if (!file.exists()) return@withContext null

            runCatching {
                val raw = file.readBytes()
                if (raw.size <= GCM_IV_LENGTH) {
                    file.delete()
                    return@runCatching null
                }
                val iv = raw.copyOfRange(0, GCM_IV_LENGTH)
                val ciphertext = raw.copyOfRange(GCM_IV_LENGTH, raw.size)
                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
                val plaintext = cipher.doFinal(ciphertext).decodeToString()
                json.decodeFromString<StoredGoogleAuthData>(plaintext)
            }.onFailure {
                Logger.d("Failed to decrypt Android Google auth storage, clearing: ${it.message}")
                file.delete()
            }.getOrNull()
        }
    }

    override suspend fun save(data: StoredGoogleAuthData) = mutex.withLock {
        withContext(Dispatchers.IO) {
            val plaintext = json.encodeToString(data).encodeToByteArray()
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
            val iv = cipher.iv
            val ciphertext = cipher.doFinal(plaintext)

            val output = ByteArray(iv.size + ciphertext.size)
            System.arraycopy(iv, 0, output, 0, iv.size)
            System.arraycopy(ciphertext, 0, output, iv.size, ciphertext.size)

            val file = storageFile
            val tmpFile = File(file.parentFile, "$STORAGE_FILE_NAME.tmp")
            tmpFile.writeBytes(output)
            if (!tmpFile.renameTo(file)) {
                file.writeBytes(output)
                tmpFile.delete()
            }
        }
    }

    override suspend fun clear() {
        mutex.withLock {
            withContext(Dispatchers.IO) {
                storageFile.delete()
            }
        }
    }

    private fun getOrCreateSecretKey(): SecretKey {
        val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
        val existingKey = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
        if (existingKey != null) return existingKey

        val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()
        keyGenerator.init(spec)
        return keyGenerator.generateKey()
    }

    private companion object {
        const val ANDROID_KEYSTORE = "AndroidKeyStore"
        const val KEY_ALIAS = "eiji_google_sync_auth_key_v1"
        const val STORAGE_FILE_NAME = "google_sync_auth.enc"
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_IV_LENGTH = 12
        const val GCM_TAG_BITS = 128
    }

}
