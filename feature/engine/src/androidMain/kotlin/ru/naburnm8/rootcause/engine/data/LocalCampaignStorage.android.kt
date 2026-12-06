package ru.naburnm8.rootcause.engine.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

@Composable
actual fun rememberCampaignStorage(): CampaignStorage {
    val directory = LocalContext.current.applicationContext.noBackupFilesDir
    return remember(directory) { FileCampaignStorage(File(directory, CAMPAIGN_SAVE_FILE)) }
}

private class FileCampaignStorage(private val file: File) : CampaignStorage {
    override fun read(): String? = if (file.exists()) file.readText() else null

    override fun delete(): Boolean {
        Files.deleteIfExists(file.toPath())
        return true
    }

    override fun write(snapshot: String): Boolean {
        val temporary = File.createTempFile("campaign-", ".tmp", file.parentFile)
        try {
            temporary.outputStream().use { stream ->
                stream.write(snapshot.encodeToByteArray())
                stream.fd.sync()
            }
            Files.move(
                temporary.toPath(),
                file.toPath(),
                StandardCopyOption.ATOMIC_MOVE,
                StandardCopyOption.REPLACE_EXISTING
            )
            return true
        } finally {
            temporary.delete()
        }
    }
}
