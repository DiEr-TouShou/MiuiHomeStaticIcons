package io.github.diertoushou.miuihomestaticicons.ui

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import io.github.libxposed.service.XposedService

data class DeviceRuntimeInfo(
    val deviceModel: String,
    val androidVersion: String,
    val osVersion: String,
    val launcherVersion: String,
)

object SystemInfo {

    @SuppressLint("PrivateApi")
    private fun getSystemProperty(key: String): String? {
        return runCatching {
            val sp = Class.forName("android.os.SystemProperties")
            val get = sp.getMethod("get", String::class.java)
            (get.invoke(null, key) as? String)?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    fun readDeviceRuntimeInfo(context: Context, unknownLabel: String): DeviceRuntimeInfo {
        val marketName = getSystemProperty("ro.product.marketname")
            ?: getSystemProperty("ro.product.vendor.marketname")
            ?: Build.MODEL
            ?: unknownLabel

        val osVer = getSystemProperty("ro.mi.os.version.incremental")
            ?: getSystemProperty("ro.build.version.incremental")
            ?: Build.DISPLAY
            ?: unknownLabel

        val launcherVer = runCatching {
            val pi = context.packageManager.getPackageInfo("com.miui.home", 0)
            pi.versionName ?: unknownLabel
        }.getOrDefault(unknownLabel)

        return DeviceRuntimeInfo(
            deviceModel = marketName,
            androidVersion = Build.VERSION.RELEASE ?: unknownLabel,
            osVersion = osVer,
            launcherVersion = launcherVer,
        )
    }

    fun formatFrameworkLabel(service: XposedService?, unknownLabel: String): String {
        if (service == null) return unknownLabel
        return "${service.frameworkName} ${service.frameworkVersion} (API ${service.apiVersion})"
    }

    fun restartMiuiHome(onResult: (Boolean) -> Unit) {
        val mainHandler = Handler(Looper.getMainLooper())
        Thread {
            val ok = runCatching {
                val proc = Runtime.getRuntime().exec(arrayOf("su", "-c", "am force-stop com.miui.home"))
                proc.waitFor() == 0
            }.getOrDefault(false)
            mainHandler.post { onResult(ok) }
        }.start()
    }

    fun openUrl(context: Context, url: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (_: Throwable) {
        }
    }

    fun loadEulaAsset(context: Context, assetFileName: String): String {
        return runCatching {
            val notice = context.assets.open("eula/$assetFileName").bufferedReader().use { it.readText() }
            val license = context.assets.open("LICENSE").bufferedReader().use { it.readText() }
            "$notice\n## MITNC-1.1\n\n$license"
        }.getOrElse {
            "Failed to load EULA document ($assetFileName)."
        }
    }
}
