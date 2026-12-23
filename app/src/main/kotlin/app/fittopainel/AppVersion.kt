package app.fittopainel

import android.content.Context

/** Versão instalada do app (o `versionName` do build). */
object AppVersion {
    fun of(context: Context): String =
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
}
