package im.cheng.harper

import com.intellij.openapi.diagnostic.logger
import com.intellij.openapi.project.Project
import com.intellij.platform.ide.progress.withBackgroundProgress
import com.intellij.platform.util.progress.reportSequentialProgress
import org.apache.commons.compress.archivers.tar.TarArchiveInputStream
import org.apache.commons.compress.archivers.zip.ZipArchiveInputStream
import org.apache.commons.compress.compressors.gzip.GzipCompressorInputStream
import java.io.BufferedInputStream
import java.net.URI
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import kotlin.io.path.createDirectories
import kotlin.io.path.deleteIfExists

private val LOG = logger<LanguageServerDownloader>()

class LanguageServerDownloader {
    suspend fun download(project: Project, uri: URI, path: Path) =
        withBackgroundProgress(project, title = "Harper", cancellable = true) {
            reportSequentialProgress { reporter ->
                LOG.info("Downloading from $uri to $path")

                // Create parent directories if they don't exist
                path.parent?.createDirectories()

                // Download the file to a temporary location
                val tempFile = Files.createTempFile("harper-download-", ".tmp")
                val tempExtractDir = Files.createTempDirectory("harper-extract-")
                try {
                    reporter.nextStep(endFraction = 70, text = "Downloading language server...")
                    uri.toURL().openStream().use { input ->
                        Files.copy(input, tempFile, StandardCopyOption.REPLACE_EXISTING)
                    }
                    LOG.info("Downloaded file to temporary location: $tempFile")

                    // Determine the archive type and decompress accordingly
                    val uriString = uri.toString().lowercase()
                    when {
                        uriString.endsWith(".zip") -> {
                            reporter.nextStep(endFraction = 100, text = "Extracting ZIP archive...")
                            LOG.info("Decompressing ZIP archive")
                            decompressZip(tempFile, tempExtractDir)
                        }

                        uriString.endsWith(".tar.gz") || uriString.endsWith(".tgz") -> {
                            reporter.nextStep(endFraction = 100, text = "Extracting TAR.GZ archive...")
                            LOG.info("Decompressing TAR.GZ archive")
                            decompressTarGz(tempFile, tempExtractDir)
                        }

                        else -> {
                            reporter.nextStep(endFraction = 100, text = "Copying file...")
                            LOG.info("Not an archive, copying file directly")
                            Files.move(tempFile, path, StandardCopyOption.REPLACE_EXISTING)
                        }
                    }

                    // If we extracted to a temp dir, find the binary and move it to the target path
                    if (Files.exists(tempExtractDir) && Files.isDirectory(tempExtractDir)) {
                        val allFiles = Files.walk(tempExtractDir)
                            .filter { Files.isRegularFile(it) }
                            .toList()
                        LOG.info("Files found in extracted archive: ${allFiles.map { it.toString() }}")
                        val binary = allFiles.firstOrNull { it.fileName.toString() == path.fileName.toString() }
                        if (binary != null) {
                            Files.move(binary, path, StandardCopyOption.REPLACE_EXISTING)
                            LOG.info("Moved extracted binary $binary to $path")
                        } else {
                            LOG.warn("Could not find binary ${path.fileName} in extracted archive. Files found: ${allFiles.map { it.toString() }}")
                        }
                    }

                    // Always set the executable bit on the main binary after extraction/copy
                    try {
                        if (path.toFile().exists()) {
                            path.toFile().setExecutable(true)
                            LOG.info("Set executable permission on $path")
                        }
                    } catch (e: Exception) {
                        LOG.warn("Failed to set executable permission on $path", e)
                    }

//                    // Try to run the binary with --version or --help to verify it works
//                    try {
//                        if (path.toFile().exists() && path.toFile().canExecute()) {
//                            val process = ProcessBuilder(path.toString(), "--version")
//                                .redirectErrorStream(true)
//                                .start()
//                            val output = process.inputStream.bufferedReader().readText().trim()
//                            LOG.info("Ran $path --version, output: $output")
//                        } else {
//                            LOG.warn("Binary $path does not exist or is not executable after extraction.")
//                        }
//                    } catch (e: Exception) {
//                        LOG.warn("Failed to run $path --version after extraction", e)
//                    }

                    LOG.info("Download and decompression completed successfully")
                } finally {
                    // Clean up temporary files and directories
                    tempFile.deleteIfExists()
                    try {
                        tempExtractDir.toFile().deleteRecursively()
                    } catch (_: Exception) {
                    }
                }
            }
        }

    private fun decompressZip(archiveFile: Path, targetPath: Path) {
        BufferedInputStream(Files.newInputStream(archiveFile)).use { fis ->
            ZipArchiveInputStream(fis).use { zis ->
                processArchiveEntries(
                    inputStream = zis,
                    targetPath = targetPath,
                    getNextEntry = { zis.nextEntry },
                    getEntryName = { it.name },
                    isDirectory = { it.isDirectory },
                    getMode = { it.unixMode }
                )
            }
        }
    }

    private fun decompressTarGz(archiveFile: Path, targetPath: Path) {
        BufferedInputStream(Files.newInputStream(archiveFile)).use { fis ->
            GzipCompressorInputStream(fis).use { gzis ->
                TarArchiveInputStream(gzis).use { tis ->
                    processArchiveEntries(
                        inputStream = tis,
                        targetPath = targetPath,
                        getNextEntry = { tis.nextEntry },
                        getEntryName = { it.name },
                        isDirectory = { it.isDirectory },
                        getMode = { it.mode }
                    )
                }
            }
        }
    }

    private fun <T> processArchiveEntries(
        inputStream: java.io.InputStream,
        targetPath: Path,
        getNextEntry: () -> T?,
        getEntryName: (T) -> String,
        isDirectory: (T) -> Boolean,
        getMode: (T) -> Int
    ) {
        var entry = getNextEntry()
        while (entry != null) {
            val entryPath = targetPath.resolve(getEntryName(entry))

            if (isDirectory(entry)) {
                entryPath.createDirectories()
            } else {
                entryPath.parent?.createDirectories()
                Files.newOutputStream(entryPath).use { output ->
                    inputStream.copyTo(output)
                }
                // Preserve executable permissions if present
                if (getMode(entry) and 0x49 != 0) { // 0x49 = 0111 (executable bits)
                    entryPath.toFile().setExecutable(true)
                }
            }
            entry = getNextEntry()
        }
    }
}