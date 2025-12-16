package im.cheng.harper.lsp

import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.lsp.api.ProjectWideLspServerDescriptor
import im.cheng.harper.HarperBundle
import java.nio.file.Path

class LspDescriptor(val languageServerPath: Path, project: Project) :
    ProjectWideLspServerDescriptor(project, HarperBundle.message("harper.language.server.binary.name")) {

    override fun createCommandLine(): GeneralCommandLine = GeneralCommandLine(languageServerPath.toString(), "--stdio")

    override fun isSupportedFile(file: VirtualFile): Boolean {
        val extension = file.extension?.lowercase() ?: return false
        
        return extension in SUPPORTED_EXTENSIONS
    }

    companion object {
        /**
         * File extensions supported by Harper Language Server.
         * Mapped from Harper's supported language list.
         */
        private val SUPPORTED_EXTENSIONS = setOf(
            // C
            "c", "h",
            // Clojure
            "clj", "cljs", "cljc", "edn",
            // CMake
            "cmake",
            // C++
            "cpp", "cc", "cxx", "hpp", "hh", "hxx", "h++", "c++",
            // C#
            "cs", "csx",
            // Dart
            "dart",
            // Git Commit
            "git-commit", "gitcommit",
            // Go
            "go",
            // Haskell
            "hs",
            // HTML
            "html", "htm",
            // Ink
            "ink",
            // Java
            "java",
            // JavaScript
            "js", "mjs", "cjs",
            // JavaScript React
            "jsx",
            // Jujutsu Description
            "jjdescription",
            // Kotlin
            "kt", "kts",
            // Literate Haskell
            "lhs",
            // Lua
            "lua",
            // Email
            "eml", "msg",
            // Markdown
            "md", "markdown", "mdown", "mkd", "mkdn",
            // Nix
            "nix",
            // Org Mode
            "org",
            // PHP
            "php", "phtml", "php3", "php4", "php5", "phps",
            // Plain Text
            "txt", "text",
            // Python
            "py", "pyw", "pyi",
            // Ruby
            "rb", "rbw",
            // Rust
            "rs",
            // Scala
            "scala", "sc",
            // Shell/Bash Script
            "sh", "bash", "zsh", "fish",
            // Solidity
            "sol",
            // Swift
            "swift",
            // TOML
            "toml",
            // TypeScript
            "ts", "mts", "cts",
            // TypeScript React
            "tsx",
            // Typst
            "typ"
        )
    }
}