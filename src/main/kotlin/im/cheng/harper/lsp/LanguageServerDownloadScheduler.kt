package im.cheng.harper.lsp

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.project.Project
import im.cheng.harper.HarperBundle
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.runBlocking
import java.net.URI
import java.nio.file.Path
import java.util.concurrent.atomic.AtomicBoolean

open class DownloadStatus {
    class DOWNLOADED(val path: Path) : DownloadStatus()
    class SCHEDULED : DownloadStatus()
    class DOWNLOADING : DownloadStatus()
}

class LanguageServerDownloadScheduler(
    private val resolver: LanguageServerLocationResolver,
    private val downloader: LanguageServerDownloader,
    private val fileSystem: FileSystem,
    private val lspManager: LspManager
) {
    companion object {
        private val isDownloading = AtomicBoolean(false)

        fun resetDownloadingStatus() = isDownloading.set(false)
    }

    private suspend fun prepAndDownload(project: Project, url: URI, path: Path) {
        fileSystem.createDirectories(path.parent)

        downloader.download(project, url, path)

        fileSystem.setExecutable(path)
    }

    fun scheduleDownloadIfRequired(project: Project): DownloadStatus {
        val path = resolver.path()
        val url = resolver.url()
        val isLatest = resolver.isLanguageServerLatest()

        if (isDownloading.get()) {
            return DownloadStatus.DOWNLOADING()
        }

        if (fileSystem.exists(path) && isLatest) {
            return DownloadStatus.DOWNLOADED(path)
        }

        isDownloading.set(true)

        ApplicationManager.getApplication().executeOnPooledThread {
            runBlocking {
                try {
                    prepAndDownload(project, url, path)

                    lspManager.start(project, HarperLspServerSupportProvider::class.java)

                    resetDownloadingStatus()
                } catch (_: CancellationException) {
                    NotificationGroupManager.getInstance()
                        .getNotificationGroup("Harper")
                        .createNotification(
                            HarperBundle.message("harper.language.server.notification.title"),
                            HarperBundle.message("harper.language.server.notification.download.canceled"),
                            NotificationType.WARNING
                        )
                        .notify(project)
                } finally {
                    resetDownloadingStatus()
                }
            }
        }

        return DownloadStatus.SCHEDULED()
    }
}