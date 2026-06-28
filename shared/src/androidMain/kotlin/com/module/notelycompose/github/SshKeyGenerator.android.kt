package com.module.notelycompose.github

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.concurrent.TimeUnit

actual class SshKeyGenerator(
    private val bundledNativeTools: BundledNativeTools
) {

    actual suspend fun generateKeyPair(): Result<SshKeyPairResult> = withContext(Dispatchers.IO) {
        runCatching {
            bundledNativeTools.ensureInstalled()

            val keyDir = File(bundledNativeTools.homeDir, ".ssh/notelycompose").apply { mkdirs() }
            val privateKeyFile = File(keyDir, "id_ed25519")
            val publicKeyFile = File(keyDir, "id_ed25519.pub")

            privateKeyFile.takeIf { it.exists() }?.delete()
            publicKeyFile.takeIf { it.exists() }?.delete()

            val process = bundledNativeTools.processBuilder(
                listOf(
                    bundledNativeTools.sshKeygen.absolutePath,
                    "-t", "ed25519",
                    "-f", privateKeyFile.absolutePath,
                    "-N", "",
                    "-C", "notelycompose@github",
                    "-q"
                )
            ).redirectErrorStream(true).start()

            val finished = process.waitFor(30, TimeUnit.SECONDS)
            val output = process.inputStream.bufferedReader().readText()
            if (!finished || process.exitValue() != 0 || !publicKeyFile.exists()) {
                throw IllegalStateException(
                    output.ifBlank { "ssh-keygen failed with exit code ${process.exitValue()}" }
                )
            }

            bundledNativeTools.configureGitHubSsh(privateKeyFile)

            SshKeyPairResult(
                publicKey = publicKeyFile.readText().trim(),
                privateKeyPath = privateKeyFile.absolutePath
            )
        }
    }

    actual suspend fun ensureConfigured(privateKeyPath: String) = withContext(Dispatchers.IO) {
        if (privateKeyPath.isBlank()) return@withContext
        val keyFile = File(privateKeyPath)
        if (!keyFile.isFile) return@withContext
        bundledNativeTools.configureGitHubSsh(keyFile)
    }
}
