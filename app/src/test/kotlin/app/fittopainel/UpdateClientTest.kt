package app.fittopainel

import java.io.File
import java.io.IOException
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder

class UpdateClientTest {

    @get:Rule
    val folder = TemporaryFolder()

    private fun fileUrl(file: File): String = file.toURI().toString()

    private fun served(content: String): File {
        val file = folder.newFile()
        file.writeText(content)
        return file
    }

    private fun release(source: File, size: Long = 3, sha256: String? = SHA256_ABC): Release =
        Release("2.1.0", fileUrl(source), size, sha256)

    @Test
    fun latestReleaseIsReadFromTheConfiguredUrl() {
        val json = served(
            """{"tag_name":"v2.1.0","assets":[{"name":"a.apk","browser_download_url":"https://x/a.apk","size":3}]}""",
        )

        assertEquals("2.1.0", UpdateClient(fileUrl(json)).latestRelease().version)
    }

    @Test
    fun downloadWritesTheApk() {
        val target = File(folder.root, "update.apk")

        UpdateClient().download(release(served("abc")), target)

        assertEquals("abc", target.readText())
    }

    @Test
    fun intactPreviousDownloadIsReused() {
        val target = served("abc")
        val missing = File(folder.root, "nao-existe")

        UpdateClient().download(release(missing), target)

        assertEquals("abc", target.readText())
    }

    @Test
    fun staleDownloadIsReplaced() {
        val target = served("xyz")

        UpdateClient().download(release(served("abc")), target)

        assertEquals("abc", target.readText())
    }

    @Test
    fun wrongSizeIsRejectedAndDeleted() {
        val target = File(folder.root, "update.apk")
        val source = served("abc")

        assertThrows(IOException::class.java) {
            UpdateClient().download(release(source, size = 4, sha256 = null), target)
        }
        assertFalse(target.exists())
    }

    @Test
    fun wrongDigestIsRejectedAndDeleted() {
        val target = File(folder.root, "update.apk")
        val source = served("abd")

        assertThrows(IOException::class.java) { UpdateClient().download(release(source), target) }
        assertFalse(target.exists())
    }

    private companion object {
        const val SHA256_ABC = "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad"
    }
}
