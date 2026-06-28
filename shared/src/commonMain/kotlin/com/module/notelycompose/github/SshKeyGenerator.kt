package com.module.notelycompose.github

data class SshKeyPairResult(
    val publicKey: String,
    val privateKeyPath: String
)

expect class SshKeyGenerator {
    suspend fun generateKeyPair(): Result<SshKeyPairResult>
    suspend fun ensureConfigured(privateKeyPath: String)
}
