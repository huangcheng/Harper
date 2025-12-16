package im.cheng.harper.lsp

import com.intellij.openapi.project.Project
import com.intellij.platform.lsp.api.LspServerSupportProvider

class HarperManager(
    private val scheduler: LanguageServerDownloadScheduler,
    val project: Project,
    private val serverStarter: LspServerSupportProvider.LspServerStarter
) {
    fun startIfRequired() {
        val status = scheduler.scheduleDownloadIfRequired(project)

        if (status is DownloadStatus.DOWNLOADED) {
            serverStarter.ensureServerStarted(
                LspDescriptor(
                    status.path,
                    project
                )
            )
        }
    }
}
