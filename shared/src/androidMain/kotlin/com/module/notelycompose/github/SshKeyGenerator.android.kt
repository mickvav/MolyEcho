package com.module.notelycompose.github

import android.content.Context
import android.os.Build
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.security.KeyPairGenerator
import java.security.interfaces.RSAPublicKey
import java.util.concurrent.TimeUnit

actual class SshKeyGenerator(
    private val context: Context
) {

    actual suspend fun generateKeyPair(): Result<SshKeyPairResult> = withContext(Dispatchers.IO) {
        runCatching {
            val keyDir = File(context.filesDir, "github").apply { mkdirs() }
            val privateKeyFile = File(keyDir, "id_ed25519")
            val publicKeyFile = File(keyDir, "id_ed25519.pub")

            trySshKeygen(privateKeyFile, publicKeyFile)
                ?: generateProgrammaticKeyPair(privateKeyFile, publicKeyFile)

            val publicKey = publicKeyFile.readText().trim()
            SshKeyPairResult(
                publicKey = publicKey,
                privateKeyPath = privateKeyFile.absolutePath
            )
        }
    }

    private fun trySshKeygen(privateKeyFile: File, publicKeyFile: File): SshKeyPairResult? {
        if (privateKeyFile.exists()) privateKeyFile.delete()
        if (publicKeyFile.exists()) publicKeyFile.delete()

        val process = ProcessBuilder(
            "ssh-keygen",
            "-t", "ed25519",
            "-f", privateKeyFile.absolutePath,
            "-N", "",
            "-C", "notelycompose@github",
            "-q"
        )
            .redirectErrorStream(true)
            .start()

        val finished = process.waitFor(30, TimeUnit.SECONDS)
        if (!finished || process.exitValue() != 0 || !publicKeyFile.exists()) {
            privateKeyFile.delete()
            publicKeyFile.delete()
            return null
        }

        return SshKeyPairResult(
            publicKey = publicKeyFile.readText().trim(),
            privateKeyPath = privateKeyFile.absolutePath
        )
    }

    private fun generateProgrammaticKeyPair(
        privateKeyFile: File,
        publicKeyFile: File
    ): SshKeyPairResult {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val keyPair = KeyPairGenerator.getInstance("Ed25519").generateKeyPair()
            val publicKeyBytes = keyPair.public.encoded.copyOfRange(
                keyPair.public.encoded.size - 32,
                keyPair.public.encoded.size
            )
            val publicKeyLine = encodeOpenSshEd25519PublicKey(publicKeyBytes)
            publicKeyFile.writeText("$publicKeyLine\n")
            privateKeyFile.writeBytes(keyPair.private.encoded)
            return SshKeyPairResult(publicKeyLine, privateKeyFile.absolutePath)
        }

        val rsaPrivateKeyFile = File(privateKeyFile.parentFile, "id_rsa")
        val rsaPublicKeyFile = File(publicKeyFile.parentFile, "id_rsa.pub")
        val keyPair = KeyPairGenerator.getInstance("RSA").apply {
            initialize(4096)
        }.generateKeyPair()
        val rsaPublicKey = keyPair.public as RSAPublicKey
        val publicKeyLine = encodeOpenSshRsaPublicKey(rsaPublicKey)
        rsaPublicKeyFile.writeText("$publicKeyLine\n")
        rsaPrivateKeyFile.writeBytes(keyPair.private.encoded)
        return SshKeyPairResult(publicKeyLine, rsaPrivateKeyFile.absolutePath)
    }

    private fun encodeOpenSshEd25519PublicKey(rawPublicKey: ByteArray): String {
        val encoded = writeSshString("ssh-ed25519".toByteArray()) + writeSshString(rawPublicKey)
        return "ssh-ed25519 ${Base64.encodeToString(encoded, Base64.NO_WRAP)} notelycompose@github"
    }

    private fun encodeOpenSshRsaPublicKey(publicKey: RSAPublicKey): String {
        val encoded = writeSshString("ssh-rsa".toByteArray()) +
            writeSshMpInt(publicKey.publicExponent.toByteArray()) +
            writeSshMpInt(publicKey.modulus.toByteArray())
        return "ssh-rsa ${Base64.encodeToString(encoded, Base64.NO_WRAP)} notelycompose@github"
    }

    private fun writeSshString(bytes: ByteArray): ByteArray {
        val length = ByteArray(4)
        length[0] = ((bytes.size shr 24) and 0xFF).toByte()
        length[1] = ((bytes.size shr 16) and 0xFF).toByte()
        length[2] = ((bytes.size shr 8) and 0xFF).toByte()
        length[3] = (bytes.size and 0xFF).toByte()
        return length + bytes
    }

    private fun writeSshMpInt(bytes: ByteArray): ByteArray {
        val normalized = when {
            bytes.isEmpty() -> byteArrayOf(0)
            bytes[0].toInt() and 0x80 != 0 -> byteArrayOf(0) + bytes
            else -> bytes
        }
        return writeSshString(normalized)
    }
}
