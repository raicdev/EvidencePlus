package bio.rai.evidencePlus.storage

import bio.rai.evidencePlus.config.PluginSettings
import bio.rai.evidencePlus.log.LogEntry
import org.bukkit.Bukkit
import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.time.LocalDate

class JsonlStorage(
    private val plugin: JavaPlugin,
    private var settings: PluginSettings
) {
    private val lock = Any()

    fun updateSettings(newSettings: PluginSettings) {
        settings = newSettings
    }

    fun writeAsync(entry: LogEntry) {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, Runnable {
            write(entry)
        })
    }

    fun cleanupAsync() {
        Bukkit.getScheduler().runTaskAsynchronously(plugin, Runnable {
            cleanup()
        })
    }

    private fun write(entry: LogEntry) {
        val dir = getDir()
        if (!dir.exists() && !dir.mkdirs()) return
        val file = File(dir, "logs-${LocalDate.now()}.jsonl")
        synchronized(lock) {
            file.appendText(entry.toJsonLine() + "\n")
        }
    }

    private fun cleanup() {
        val dir = getDir()
        if (!dir.exists()) return
        val files = dir.listFiles { f -> f.isFile && f.name.endsWith(".jsonl") }?.toList() ?: return

        val retentionMillis = if (settings.retentionDays > 0) settings.retentionDays * 24L * 60L * 60L * 1000L else 0L
        if (retentionMillis > 0) {
            val cutoff = System.currentTimeMillis() - retentionMillis
            files.filter { it.lastModified() < cutoff }.forEach { it.delete() }
        }

        val maxFiles = settings.maxFiles
        if (maxFiles > 0) {
            val remaining = dir.listFiles { f -> f.isFile && f.name.endsWith(".jsonl") }?.sortedBy { it.lastModified() } ?: return
            if (remaining.size > maxFiles) {
                remaining.take(remaining.size - maxFiles).forEach { it.delete() }
            }
        }
    }

    private fun getDir(): File {
        return File(plugin.dataFolder, settings.jsonlDir)
    }
}
