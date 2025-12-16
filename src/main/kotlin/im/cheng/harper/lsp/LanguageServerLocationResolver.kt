package im.cheng.harper.lsp

import com.intellij.ide.plugins.PluginManagerCore
import com.intellij.openapi.extensions.PluginId
import net.harawata.appdirs.AppDirsFactory
import java.net.URI
import java.nio.file.Path

class LanguageServerLocationResolver {
    companion object {
        private const val LANGUAGE_SERVER_TEMPLATE =
            "https://github.com/Automattic/harper/releases/download/v%s/harper-ls-%s-%s.%s"

        private const val LANGUAGE_SERVER_VERSION = "1.2.0"

        private const val PLUGIN_ID = "im.cheng.harper"
    }

    private fun getOsCode(): String = System.getProperty("os.name").lowercase().let {
        when {
            it.contains("linux") -> "unknown-linux-musl"
            it.contains("windows") -> "pc-windows-msvc"
            it.contains("mac") || it.contains("darwin") -> "apple-darwin"
            else -> "unknown"
        }
    }

    private fun getArchCode(): String = System.getProperty("os.arch").lowercase().let {
        when {
            it.contains("aarch64") || it.contains("arm64") -> "aarch64"
            it.contains("x86_64") || it.contains("amd64") -> "x86_64"
            else -> "unknown"
        }
    }

    private fun getLanguageServerFileName(): String = "harper-ls" + getOsCode().run {
        when {
            "windows" in this -> ".exe"
            else -> ""
        }
    }

    fun url(): URI {
        if (getOsCode() === "unknown" || getArchCode() == "unknown") {
            throw IllegalStateException("Unsupported OS or architecture")
        }

        val os = getOsCode()
        val arch = getArchCode()
        val extension = if (os == "windows") "zip" else "tar.gz"
        val url = LANGUAGE_SERVER_TEMPLATE.format(
            LANGUAGE_SERVER_VERSION, arch, os, extension
        )

        return URI.create(url)
    }

    private val jnaNoClassPathKey = "jna.noclasspath"
    private var jnaNoClassPath: String? = null

    private fun pushJnaNoClassPathFalse() {
        jnaNoClassPath = System.getProperty(jnaNoClassPathKey, null)
        System.setProperty(jnaNoClassPathKey, "false")
    }

    private fun popJnaNoClassPath() {
        jnaNoClassPath?.let {
            System.setProperty(jnaNoClassPathKey, it)
        } ?: run {
            System.clearProperty(jnaNoClassPathKey)
        }
    }

    fun path(): Path {
        val plugin = PluginManagerCore.getPlugin(PluginId.getId(PLUGIN_ID))!!

        pushJnaNoClassPathFalse()
        try {
            val appDirs = AppDirsFactory.getInstance()
            return Path.of(appDirs.getUserDataDir("Harper", null, "im.cheng"))
                .resolve("language-server").resolve(plugin.version)
                .resolve(getLanguageServerFileName())
        } finally {
            popJnaNoClassPath()
        }
    }

    private fun version(): String? {
        val ls = path().toFile()

        return if (ls.exists()) {
            val commandline = listOf(ls.absolutePath, "--version")

            val process = ProcessBuilder(commandline)
                .redirectErrorStream(true)
                .start()

            val output = process.inputStream.bufferedReader().readText().trim()

            val versionPrefix = "harper-ls "

            if (output.startsWith(versionPrefix)) {
                return output.removePrefix(versionPrefix)
            }

            null

        } else {
            null
        }
    }

    fun isLanguageServerLatest(): Boolean {
        val currentVersion = version() ?: return false

        return currentVersion == LANGUAGE_SERVER_VERSION
    }
}