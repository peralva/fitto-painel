package app.fittopainel

import java.io.IOException
import org.json.JSONException
import org.json.JSONObject

/** Interpreta a resposta de `GET /repos/{dono}/{repositório}/releases/latest`. */
object ReleaseParser {

    private const val SHA256_PREFIX = "sha256:"

    private fun toRelease(version: String, asset: JSONObject): Release {
        val url = asset.getString("browser_download_url")
        if (!url.startsWith("https://")) {
            throw IOException("Endereço do APK não usa HTTPS")
        }
        val digest = asset.optString("digest")
        val sha256 = if (digest.startsWith(SHA256_PREFIX)) digest.removePrefix(SHA256_PREFIX) else null
        return Release(version, url, asset.getLong("size"), sha256)
    }

    fun parse(json: String): Release {
        try {
            val root = JSONObject(json)
            val version = root.getString("tag_name").removePrefix("v")
            val assets = root.getJSONArray("assets")
            for (index in 0 until assets.length()) {
                val asset = assets.getJSONObject(index)
                if (asset.getString("name").endsWith(".apk")) {
                    return toRelease(version, asset)
                }
            }
            throw IOException("A release $version não tem APK")
        } catch (e: JSONException) {
            throw IOException("Resposta inesperada do GitHub: ${e.message}", e)
        }
    }
}
