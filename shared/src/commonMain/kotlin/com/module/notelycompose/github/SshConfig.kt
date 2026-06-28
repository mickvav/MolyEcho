package com.module.notelycompose.github

fun githubSshConfig(identityFilePath: String): String = """
Host github.com
    HostName github.com
    User git
    IdentityFile $identityFilePath
    IdentitiesOnly yes
    StrictHostKeyChecking accept-new
""".trimIndent()
