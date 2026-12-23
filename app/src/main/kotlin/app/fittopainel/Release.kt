package app.fittopainel

/** APK publicado em uma release do GitHub. [sha256] é nulo quando o GitHub não informa o digest. */
data class Release(
    val version: String,
    val apkUrl: String,
    val size: Long,
    val sha256: String?,
)
