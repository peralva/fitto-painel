package app.fittopainel

import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Test

class ReleaseParserTest {

    private fun asset(name: String, url: String = "https://example.com/$name", extra: String = ""): String =
        """{"name":"$name","browser_download_url":"$url","size":10$extra}"""

    private fun release(vararg assets: String): String =
        """{"tag_name":"v2.1.0","assets":[${assets.joinToString(",")}]}"""

    @Test
    fun readsVersionAndApk() {
        val json = release(asset("notas.txt"), asset("app.apk", extra = ""","digest":"sha256:abc""""))

        assertEquals(Release("2.1.0", "https://example.com/app.apk", 10, "abc"), ReleaseParser.parse(json))
    }

    @Test
    fun digestIsOptional() {
        assertNull(ReleaseParser.parse(release(asset("app.apk"))).sha256)
        assertNull(ReleaseParser.parse(release(asset("app.apk", extra = ""","digest":null"""))).sha256)
    }

    @Test
    fun releaseWithoutApkFails() {
        assertThrows(IOException::class.java) { ReleaseParser.parse(release(asset("notas.txt"))) }
    }

    @Test
    fun insecureUrlFails() {
        val json = release(asset("app.apk", url = "http://example.com/app.apk"))

        assertThrows(IOException::class.java) { ReleaseParser.parse(json) }
    }

    @Test
    fun unexpectedResponseFails() {
        assertThrows(IOException::class.java) { ReleaseParser.parse("""{"message":"rate limit"}""") }
        assertThrows(IOException::class.java) { ReleaseParser.parse("<html>") }
    }
}
