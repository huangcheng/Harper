package im.cheng.harper.lsp

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.lsp.api.LspServer
import com.intellij.platform.lsp.api.LspServerManager
import com.intellij.platform.lsp.api.LspServerSupportProvider
import com.intellij.platform.lsp.api.lsWidget.LspServerWidgetItem
import im.cheng.harper.HarperIcons
import im.cheng.harper.ui.HarperSettingsConfigurable

class HarperLspServerSupportProvider : LspServerSupportProvider {
    override fun fileOpened(
        project: Project,
        file: VirtualFile,
        serverStarter: LspServerSupportProvider.LspServerStarter
    ) {
        var harperManager = HarperManager(
            LanguageServerDownloadScheduler(
                LanguageServerLocationResolver(),
                LanguageServerDownloader(),
                FileSystem(),
                LspManager()
            ),
            project,
            serverStarter
        )

        harperManager.startIfRequired()
    }

    override fun createLspServerWidgetItem(lspServer: LspServer, currentFile: VirtualFile?): LspServerWidgetItem =
        LspServerWidgetItem(lspServer, currentFile, HarperIcons.Harper, HarperSettingsConfigurable::class.java)
}

fun restartHarperServerAsync(project: Project) {
    ApplicationManager.getApplication().invokeLater(Runnable {
        LspServerManager.getInstance(project).stopAndRestartIfNeeded(HarperLspServerSupportProvider::class.java)
    }, project.disposed)
}