package bio.rai.evidencePlus.util

object TextUtil {
    fun trimToMax(value: String, max: Int): String {
        if (max <= 0) return ""
        if (value.length <= max) return value
        return value.substring(0, max)
    }

    fun sanitizeMentions(value: String): String {
        var result = value
        result = result.replace(Regex("@everyone", RegexOption.IGNORE_CASE), "@ everyone")
        result = result.replace(Regex("@here", RegexOption.IGNORE_CASE), "@ here")
        result = result.replace("<@", "<@ ")
        return result
    }
}
