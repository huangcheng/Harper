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

    override fun isSupportedFile(file: VirtualFile): Boolean = true
}