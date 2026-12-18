package ua.syt0r.kanji.core.sync.google

import com.sun.jna.platform.win32.Crypt32Util
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import ua.syt0r.kanji.core.getUserDataDirectory
import ua.syt0r.kanji.core.logger.Logger
import java.io.File
import java.nio.file.Files
import java.nio.file.attribute.PosixFilePermission
import java.security.SecureRandom
import java.util.concurrent.TimeUnit
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

class JvmGoogleAuthTokenStorage(
    private val dataDirectoryProvider: () -> File = { getUserDataDirectory() },
    private val json: Json = Json { ignoreUnknownKeys = true }
) : GoogleAuthTokenStorage {

    private val mutex = Mutex()
    private val isWindows: Boolean = System.getProperty("os.name").orEmpty().lowercase().contains("win")
    private val isLinux: Boolean = System.getProperty("os.name").orEmpty().lowercase().contains("nux")

    private val dpapiFile: File
        get() = File(dataDirectoryProvider(), "google_sync_auth.dpapi")

    private val encryptedFile: File
        get() = File(dataDirectoryProvider(), "google_sync_auth.enc")

    private val keyFile: File
        get() = File(dataDirectoryProvider(), ".google_sync_key")

    override suspend fun load(): StoredGoogleAuthData? = mutex.withLock {
        withContext(Dispatchers.IO) {
            val plaintext = when {
                isWindows -> loadWindowsDpapi()
                isLinux -> loadLinuxSecretTool() ?: loadAesFallback()
                else -> loadAesFallback()
            } ?: return@withContext null

            runCatching {
                json.decodeFromString<StoredGoogleAuthData>(plaintext)
            }.onFailure {
                Logger.d("Failed to parse stored Google auth data: ${it.message}")
            }.getOrNull()
        }
    }

    override suspend fun save(data: StoredGoogleAuthData) {
        mutex.withLock {
            withContext(Dispatchers.IO) {
                dataDirectoryProvider().mkdirs()
                val plaintext = json.encodeToString(data)
                when {
                    isWindows -> saveWindowsDpapi(plaintext)
                    isLinux -> {
                        if (saveLinuxSecretTool(plaintext)) {
                            encryptedFile.delete()
                            keyFile.delete()
                        } else {
                            saveAesFallback(plaintext)
                        }
                    }

                    else -> saveAesFallback(plaintext)
                }
            }
        }
    }

    override suspend fun clear() {
        mutex.withLock {
            withContext(Dispatchers.IO) {
                if (isLinux) clearLinuxSecretTool()
                dpapiFile.delete()
                encryptedFile.delete()
                keyFile.delete()
            }
        }
    }

    private fun loadWindowsDpapi(): String? {
        val file = dpapiFile
        if (!file.exists()) return null
        return runCatching {
            Crypt32Util.cryptUnprotectData(file.readBytes()).decodeToString()
        }.onFailure {
            Logger.d("DPAPI decrypt failed, clearing token file: ${it.message}")
            file.delete()
        }.getOrNull()
    }

    private fun saveWindowsDpapi(plaintext: String) {
        val protectedBytes = Crypt32Util.cryptProtectData(plaintext.encodeToByteArray())
        writeFileAtomically(dpapiFile, protectedBytes)
    }

    private fun loadLinuxSecretTool(): String? = runCatching {
        val process = ProcessBuilder(
            "secret-tool", "lookup",
            "service", SECRET_SERVICE,
            "account", SECRET_ACCOUNT
        ).redirectErrorStream(false).start()

        val finished = process.waitFor(SECRET_TOOL_TIMEOUT_SEC, TimeUnit.SECONDS)
        if (!finished) {
            process.destroyForcibly()
            return@runCatching null
        }
        if (process.exitValue() != 0) return@runCatching null
        process.inputStream.bufferedReader().readText().takeIf { it.isNotBlank() }
    }.getOrNull()

    private fun saveLinuxSecretTool(plaintext: String): Boolean = runCatching {
        val process = ProcessBuilder(
            "secret-tool", "store",
            "--label=Eiji Google Sync",
            "service", SECRET_SERVICE,
            "account", SECRET_ACCOUNT
        ).redirectErrorStream(true).start()

        process.outputStream.use { os ->
            os.write(plaintext.encodeToByteArray())
            os.flush()
        }
        val finished = process.waitFor(SECRET_TOOL_TIMEOUT_SEC, TimeUnit.SECONDS)
        if (!finished) {
            process.destroyForcibly()
            return@runCatching false
        }
        process.exitValue() == 0
    }.getOrDefault(false)

    private fun clearLinuxSecretTool() {
        runCatching {
            val process = ProcessBuilder(
                "secret-tool", "clear",
                "service", SECRET_SERVICE,
                "account", SECRET_ACCOUNT
            ).redirectErrorStream(true).start()
            if (!process.waitFor(SECRET_TOOL_TIMEOUT_SEC, TimeUnit.SECONDS)) {
                process.destroyForcibly()
            }
        }
    }

    private fun loadAesFallback(): String? {
        val file = encryptedFile
        val keyF = keyFile
        if (!file.exists() || !keyF.exists()) return null
        return runCatching {
            val raw = file.readBytes()
            if (raw.size <= GCM_IV_LENGTH) return@runCatching null
            val keyBytes = keyF.readBytes()
            val secretKey: SecretKey = SecretKeySpec(keyBytes, "AES")
            val iv = raw.copyOfRange(0, GCM_IV_LENGTH)
            val ciphertext = raw.copyOfRange(GCM_IV_LENGTH, raw.size)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
            cipher.doFinal(ciphertext).decodeToString()
        }.onFailure {
            Logger.d("Failed to decrypt fallback Google auth storage: ${it.message}")
            file.delete()
        }.getOrNull()
    }

    private fun saveAesFallback(plaintext: String) {
        val secretKey = getOrCreateFallbackKey()
        val iv = ByteArray(GCM_IV_LENGTH).also { SecureRandom().nextBytes(it) }
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, secretKey, GCMParameterSpec(GCM_TAG_BITS, iv))
        val ciphertext = cipher.doFinal(plaintext.encodeToByteArray())

        val output = ByteArray(iv.size + ciphertext.size)
        System.arraycopy(iv, 0, output, 0, iv.size)
        System.arraycopy(ciphertext, 0, output, iv.size, ciphertext.size)

        writeFileAtomically(encryptedFile, output)
        restrictOwnerOnlyPermissions(encryptedFile)
    }

    private fun getOrCreateFallbackKey(): SecretKey {
        val file = keyFile
        if (file.exists()) {
            val existing = file.readBytes()
            if (existing.size == 32) return SecretKeySpec(existing, "AES")
        }
        val keyGen = KeyGenerator.getInstance("AES").apply { init(256, SecureRandom()) }
        val key = keyGen.generateKey()
        writeFileAtomically(file, key.encoded)
        restrictOwnerOnlyPermissions(file)
        return key
    }

    private fun writeFileAtomically(target: File, bytes: ByteArray) {
        target.parentFile?.mkdirs()
        val tmp = File(target.parentFile, "${target.name}.tmp")
        tmp.writeBytes(bytes)
        restrictOwnerOnlyPermissions(tmp)
        if (!tmp.renameTo(target)) {
            target.writeBytes(bytes)
            tmp.delete()
        }
    }

    private fun restrictOwnerOnlyPermissions(file: File) {
        runCatching {
            val perms = setOf(
                PosixFilePermission.OWNER_READ,
                PosixFilePermission.OWNER_WRITE
            )
            Files.setPosixFilePermissions(file.toPath(), perms)
        }
    }

    private companion object {
        const val SECRET_SERVICE = "eiji-google-sync"
        const val SECRET_ACCOUNT = "default"
        const val SECRET_TOOL_TIMEOUT_SEC = 5L
        const val TRANSFORMATION = "AES/GCM/NoPadding"
        const val GCM_IV_LENGTH = 12
        const val GCM_TAG_BITS = 128
    }

}
