package bio.rai.evidencePlus.util

object TextUtil {
    fun trimToMax(value: String, max: Int): String {
        if (max <= 0) return ""
        if (value.length <= max) return value
        return value.substring(0, max)
    }
}
