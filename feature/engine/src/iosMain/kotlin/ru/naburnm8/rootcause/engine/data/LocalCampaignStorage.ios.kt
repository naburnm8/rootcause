package ru.naburnm8.rootcause.engine.data

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import platform.Foundation.NSFileManager
import platform.Foundation.NSLibraryDirectory
import platform.Foundation.NSSearchPathForDirectoriesInDomains
import platform.Foundation.NSString
import platform.Foundation.NSURL
import platform.Foundation.NSURLIsExcludedFromBackupKey
import platform.Foundation.NSUTF8StringEncoding
import platform.Foundation.NSUserDomainMask
import platform.Foundation.create
import platform.Foundation.stringWithContentsOfFile
import platform.Foundation.writeToFile

@Composable
actual fun rememberCampaignStorage(): CampaignStorage = remember {
    val library = NSSearchPathForDirectoriesInDomains(NSLibraryDirectory, NSUserDomainMask, true).first()
    FileCampaignStorage("$library/RootCause")
}

@OptIn(BetaInteropApi::class, ExperimentalForeignApi::class)
private class FileCampaignStorage(private val directory: String) : CampaignStorage {
    private val path = "$directory/$CAMPAIGN_SAVE_FILE"

    override fun read(): String? {
        if (!NSFileManager.defaultManager.fileExistsAtPath(path)) return null
        return checkNotNull(NSString.stringWithContentsOfFile(path, NSUTF8StringEncoding, null))
    }

    override fun delete(): Boolean {
        val manager = NSFileManager.defaultManager
        return !manager.fileExistsAtPath(path) || manager.removeItemAtPath(path, null)
    }

    override fun write(snapshot: String): Boolean {
        val manager = NSFileManager.defaultManager
        if (!manager.createDirectoryAtPath(directory, true, null, null)) return false
        val url = NSURL.fileURLWithPath(directory, isDirectory = true)
        if (!url.setResourceValue(true, NSURLIsExcludedFromBackupKey, null)) return false
        return NSString.create(string = snapshot).writeToFile(path, true, NSUTF8StringEncoding, null)
    }
}
