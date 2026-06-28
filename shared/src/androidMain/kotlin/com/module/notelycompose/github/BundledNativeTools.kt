package com.module.notelycompose.github

import android.content.Context
import android.os.Build
import java.io.File

class BundledNativeTools(
    private val context: Context
) {
    private val installRoot = File(context.filesDir, "native-tools")
    private val versionFile = File(installRoot, "VERSION")

    val binDir: File get() = File(installRoot, "bin")
    val libDir: File get() = File(installRoot, "lib")
    val libExecDir: File get() = File(installRoot, "libexec")
    val etcDir: File get() = File(installRoot, "etc")
    val homeDir: File get() = File(installRoot, "home")

    val sshKeygen: File get() = File(binDir, "ssh-keygen")
    val git: File get() = File(binDir, "git")
    val ssh: File get() = File(binDir, "ssh")

    @Synchronized
    fun ensureInstalled() {
        val assetPrefix = assetPrefixForDevice() ?: throw IllegalStateException(
            "Bundled native tools are not available for this device ABI: ${
                Build.SUPPORTED_ABIS.joinToString()
            }"
        )

        val bundledVersion = readAssetText("$assetPrefix/VERSION").trim()
        if (
            versionFile.exists() &&
            versionFile.readText().trim() == bundledVersion &&
            sshKeygen.canExecute() &&
            git.canExecute()
        ) {
            return
        }

        installRoot.deleteRecursively()
        installRoot.mkdirs()
        extractAssetDirectory(assetPrefix, installRoot)
        makeExecutable(installRoot)
        versionFile.writeText(bundledVersion)
        homeDir.mkdirs()
        File(homeDir, ".ssh").mkdirs()
    }

    fun configureGitHubSsh(identityFile: File) {
        ensureInstalled()
        val sshDir = File(homeDir, ".ssh").apply { mkdirs() }
        identityFile.setReadable(true, true)
        identityFile.setWritable(true, true)
        identityFile.setExecutable(false, false)
        File(sshDir, "config").writeText(githubSshConfig(identityFile.absolutePath))
    }

    fun processEnvironment(): Map<String, String> {
        ensureInstalled()
        val env = System.getenv().toMutableMap()
        env["HOME"] = homeDir.absolutePath
        env["TMPDIR"] = context.cacheDir.absolutePath
        env["PATH"] = binDir.absolutePath
        env["LD_LIBRARY_PATH"] = buildLibraryPath()
        env["GIT_SSH"] = ssh.absolutePath
        env["GIT_TERMINAL_PROMPT"] = "0"
        env["GIT_PAGER"] = "cat"
        env["PAGER"] = "cat"
        env["SSH_AUTH_SOCK"] = ""
        return env
    }

    fun processBuilder(command: List<String>): ProcessBuilder {
        ensureInstalled()
        return ProcessBuilder(command).apply {
            directory(installRoot)
            environment().putAll(processEnvironment())
        }
    }

    private fun buildLibraryPath(): String {
        val paths = listOfNotNull(
            libDir.takeIf { it.isDirectory }?.absolutePath,
            libExecDir.takeIf { it.isDirectory }?.absolutePath,
            System.getenv("LD_LIBRARY_PATH")?.takeIf { it.isNotBlank() }
        )
        return paths.joinToString(":")
    }

    private fun assetPrefixForDevice(): String? {
        val assetAbis = context.assets.list("native-tools")?.toSet().orEmpty()
        for (deviceAbi in Build.SUPPORTED_ABIS) {
            if (deviceAbi in assetAbis) {
                return "native-tools/$deviceAbi"
            }
        }
        return null
    }

    private fun readAssetText(assetPath: String): String =
        context.assets.open(assetPath).bufferedReader().use { it.readText() }

    private fun extractAssetDirectory(assetPath: String, targetDir: File) {
        val children = context.assets.list(assetPath)
        if (children.isNullOrEmpty()) {
            targetDir.parentFile?.mkdirs()
            context.assets.open(assetPath).use { input ->
                targetDir.outputStream().use { output -> input.copyTo(output) }
            }
            return
        }

        targetDir.mkdirs()
        for (child in children) {
            extractAssetDirectory("$assetPath/$child", File(targetDir, child))
        }
    }

    private fun makeExecutable(root: File) {
        root.walkTopDown()
            .filter { it.isFile }
            .forEach { file ->
                if (isLikelyExecutable(file)) {
                    file.setReadable(true, false)
                    file.setWritable(true, true)
                    file.setExecutable(true, false)
                }
            }
    }

    private fun isLikelyExecutable(file: File): Boolean {
        val path = file.relativeTo(installRoot).path.replace('\\', '/')
        return path.startsWith("bin/") ||
            path.startsWith("libexec/") ||
            path.endsWith(".so")
    }
}
