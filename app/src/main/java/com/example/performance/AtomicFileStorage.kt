package com.example.performance

import java.io.File
import java.io.FileOutputStream

/**
 * Crash-safe atomic persistence utility shared across GAME ZONE modules.
 *
 * Writes new payloads to a temporary file, flushes to disk (FD sync), preserves the previous
 * known-good payload as `.bak`, and atomically swaps the temporary file into place.
 * On read, automatically falls back to `.bak` if the primary file was truncated or corrupted.
 */
object AtomicFileStorage {

    fun writeTextAtomically(target: File, content: String): Boolean {
        return runCatching {
            val parent = target.parentFile
            if (parent != null && !parent.exists()) {
                parent.mkdirs()
            }
            val tmp = File(parent, "${target.name}.tmp")
            val bak = File(parent, "${target.name}.bak")

            FileOutputStream(tmp).use { fos ->
                fos.write(content.toByteArray(Charsets.UTF_8))
                fos.flush()
                runCatching { fos.fd.sync() }
            }

            // Preserve last valid copy as backup before replacing target
            if (target.exists() && target.length() > 0L) {
                runCatching {
                    if (bak.exists()) bak.delete()
                    target.copyTo(bak, overwrite = true)
                }
            }

            if (!tmp.renameTo(target)) {
                tmp.copyTo(target, overwrite = true)
                tmp.delete()
            }
            true
        }.getOrDefault(false)
    }

    /**
     * Reads [target] with automatic `.bak` fallback if [target] is missing, empty, or fails [validator].
     */
    fun readTextSafely(
        target: File,
        validator: (String) -> Boolean = { it.isNotBlank() },
    ): String? {
        val primary = runCatching {
            if (target.exists() && target.length() > 0L) {
                target.readText(Charsets.UTF_8)
            } else {
                null
            }
        }.getOrNull()

        if (primary != null && validator(primary)) {
            return primary
        }

        val bak = File(target.parentFile, "${target.name}.bak")
        val backup = runCatching {
            if (bak.exists() && bak.length() > 0L) {
                bak.readText(Charsets.UTF_8)
            } else {
                null
            }
        }.getOrNull()

        if (backup != null && validator(backup)) {
            // Self-heal corrupted primary file from valid backup
            runCatching { writeTextAtomically(target, backup) }
            return backup
        }
        return null
    }
}
