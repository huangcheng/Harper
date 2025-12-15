package im.cheng.harper

import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.lsp.api.LspServerSupportProvider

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
}