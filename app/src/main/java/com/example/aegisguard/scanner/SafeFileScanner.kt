package com.example.aegisguard.scanner

import android.content.Context
import android.net.Uri
import java.security.MessageDigest

data class ScanResult(
    val uri: Uri,
    val sha256: String,
    val bytesRead: Long,
    val status: String
)

class SafeFileScanner(private val context: Context) {

    private val knownMaliciousHashes = setOf(
        // Add known threat SHA-256 hashes here (lowercase hex)
    )

    fun scanUri(uri: Uri): ScanResult {
        val digest = MessageDigest.getInstance("SHA-256")
        val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
        var totalBytes = 0L

        context.contentResolver.openInputStream(uri)?.use { input ->
            while (true) {
                val read = input.read(buffer)
                if (read <= 0) break
                digest.update(buffer, 0, read)
                totalBytes += read
            }
        } ?: return ScanResult(
            uri = uri,
            sha256 = "",
            bytesRead = 0L,
            status = "Unreadable"
        )

        val sha256 = digest.digest().joinToString("") { "%02x".format(it) }
        val status = if (sha256 in knownMaliciousHashes) "Flagged" else "Clean"

        return ScanResult(
            uri = uri,
            sha256 = sha256,
            bytesRead = totalBytes,
            status = status
        )
    }
}
