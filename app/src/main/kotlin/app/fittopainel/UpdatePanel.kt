package app.fittopainel

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import java.io.File
import java.io.IOException

/**
 * Trecho da tela de configurações que procura e baixa a versão nova sozinho e oferece instalá-la.
 * Com nada baixado, o botão repete a procura.
 */
class UpdatePanel(private val activity: Activity) : LinearLayout(activity) {

    private val client = UpdateClient()
    private val currentVersion = AppVersion.of(activity)
    private val apk = File(activity.cacheDir, "update.apk")
    private val message = TextView(activity)
    private val action = Button(activity)
    private var downloaded: Release? = null
    private var busy = false

    private fun show(text: String, buttonText: String) {
        message.text = "Versão instalada: $currentVersion\n$text"
        action.text = buttonText
        action.isEnabled = !busy
    }

    private fun finishCheck(release: Release?, error: String?) {
        busy = false
        downloaded = release
        when {
            error != null -> show("Não foi possível atualizar: $error", CHECK)
            release == null -> show("O app está atualizado.", CHECK)
            else -> show("Versão ${release.version} pronta para instalar.", "Instalar ${release.version}")
        }
    }

    private fun findAndDownload() {
        try {
            val release = client.latestRelease()
            if (!Version.isNewer(release.version, currentVersion)) {
                activity.runOnUiThread { finishCheck(null, null) }
                return
            }
            client.download(release, apk)
            activity.runOnUiThread { finishCheck(release, null) }
        } catch (e: IOException) {
            activity.runOnUiThread { finishCheck(null, e.message ?: e.javaClass.simpleName) }
        }
    }

    private fun check() {
        if (busy) {
            return
        }
        busy = true
        show("Procurando atualização…", CHECK)
        Thread { findAndDownload() }.start()
    }

    /** Chamado sempre que a tela volta à frente, pois ela pode ficar aberta por muito tempo. */
    fun checkIfNothingDownloaded() {
        if (downloaded == null) {
            check()
        }
    }

    /** Sem a permissão de instalar apps, abre a tela do Android que a concede; o botão é tocado de novo depois. */
    private fun install(release: Release) {
        try {
            if (!activity.packageManager.canRequestPackageInstalls()) {
                val uri = Uri.parse("package:${activity.packageName}")
                activity.startActivity(Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, uri))
                return
            }
            ApkInstaller.install(activity, apk)
        } catch (e: ActivityNotFoundException) {
            show("Permita nas configurações do Android que este app instale apps.", "Instalar ${release.version}")
        } catch (e: IOException) {
            // O APK pode ter sumido do cache: o botão volta a procurar, o que o baixa de novo.
            downloaded = null
            show("Não foi possível instalar: ${e.message}", CHECK)
        }
    }

    private fun onActionClick() {
        val release = downloaded
        if (release == null) {
            check()
        } else {
            install(release)
        }
    }

    init {
        orientation = VERTICAL
        setPadding(0, 16, 0, 16)
        message.textSize = 16f
        addView(message)
        action.setOnClickListener { onActionClick() }
        addView(action)
    }

    private companion object {
        const val CHECK = "Procurar atualização"
    }
}
