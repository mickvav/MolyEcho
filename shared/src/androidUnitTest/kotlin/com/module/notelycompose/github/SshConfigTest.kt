package com.module.notelycompose.github

import org.junit.Assert.assertTrue
import org.junit.Test

class SshConfigTest {

    @Test
    fun githubSshConfig_pointsAtIdentityFile() {
        val config = githubSshConfig("/data/data/app/files/native-tools/home/.ssh/notelycompose/id_ed25519")
        assertTrue(config.contains("Host github.com"))
        assertTrue(config.contains("IdentityFile /data/data/app/files/native-tools/home/.ssh/notelycompose/id_ed25519"))
        assertTrue(config.contains("IdentitiesOnly yes"))
        assertTrue(config.contains("StrictHostKeyChecking accept-new"))
    }
}
