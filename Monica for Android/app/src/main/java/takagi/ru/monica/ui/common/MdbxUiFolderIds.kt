package takagi.ru.monica.ui.common

/** Normalize the UI parent reference only; native write and migration rules remain distinct. */
internal fun String?.normalizedMdbxParentId(): String? {
    val value = this?.trim()?.takeIf { it.isNotBlank() } ?: return null
    return if (value.equals("root", ignoreCase = true)) null else value
}
