package bio.rai.evidencePlus.util

import org.bukkit.ChatColor

object MessageUtil {
    fun color(text: String): String = ChatColor.translateAlternateColorCodes('&', text)

    fun applyPlaceholders(text: String, placeholders: Map<String, String>): String {
        var result = text
        for ((key, value) in placeholders) {
            result = result.replace("{$key}", value)
        }
        return result
    }
}
