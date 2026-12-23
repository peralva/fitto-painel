package app.fittopainel

import java.io.File
import java.io.IOException
import java.net.URL
import java.net.URLConnection
import java.security.MessageDigest

/** Consulta a release mais recente e baixa o APK dela. As chamadas bloqueiam: use fora da thread principal. */
class UpdateClient(private val latestReleaseUrl: String = LATEST_RELEASE_URL) {

    private fun connect(url: String): URLConnection {
        val connection = URL(url).openConnection()
        connection.connectTimeout = TIMEOUT_MS
        connection.readTimeout = TIMEOUT_MS
        connection.setRequestProperty("User-Agent", "fitto-painel")
        return connection
    }

    private fun sha256(file: File): String {
        val digest = MessageDigest.getInstance("SHA-256")
        file.inputStream().use { input ->
            val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) {
                    break
                }
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    private fun matches(file: File, release: Release): Boolean {
        if (!file.isFile || file.length() != release.size) {
            return false
        }
        return release.sha256 == null || sha256(file).equals(release.sha256, ignoreCase = true)
    }

    fun latestRelease(): Release {
        val json = connect(latestReleaseUrl).getInputStream().bufferedReader().use { it.readText() }
        return ReleaseParser.parse(json)
    }

    /** Baixa o APK para [target], reaproveitando um download anterior íntegro. */
    fun download(release: Release, target: File): Unit = synchronized(DOWNLOAD_LOCK) {
        if (matches(target, release)) {
            return@synchronized
        }
        connect(release.apkUrl).getInputStream().use { input ->
            target.outputStream().use { output -> input.copyTo(output) }
        }
        if (!matches(target, release)) {
            target.delete()
            throw IOException("O APK baixado está incompleto ou corrompido")
        }
    }

    private companion object {
        const val LATEST_RELEASE_URL = "https://api.github.com/repos/peralva/fitto-painel/releases/latest"
        const val TIMEOUT_MS = 15_000

        /** Mais de uma tela pode baixar para o mesmo arquivo ao mesmo tempo. */
        val DOWNLOAD_LOCK = Any()
    }
}
