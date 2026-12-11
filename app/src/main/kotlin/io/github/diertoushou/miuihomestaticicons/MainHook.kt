package io.github.diertoushou.miuihomestaticicons

import android.annotation.SuppressLint
import android.app.Application
import android.content.SharedPreferences
import android.content.pm.LauncherActivityInfo
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.AdaptiveIconDrawable
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import android.util.Log
import io.github.libxposed.api.XposedModule
import io.github.libxposed.api.XposedModuleInterface.PackageReadyParam

class MainHook : XposedModule() {

    companion object {
        private const val TAG = "MiuiHomeStaticIcons"
        private const val TARGET_PKG = "com.miui.home"
        private val MAML_DYNAMIC_PKGS = setOf(
            "com.android.deskclock",
            "com.android.calendar",
            "com.xiaomi.calendar",
            "com.miui.weather2"
        )
        private val SKIP_FLATTEN = ThreadLocal<Boolean>()
    }

    @Volatile
    private var remotePrefs: SharedPreferences? = null

    private fun prefs(): SharedPreferences? {
        remotePrefs?.let { return it }
        return runCatching { getRemotePreferences(Prefs.PREFS_NAME) }
            .onSuccess { remotePrefs = it }
            .onFailure { log(Log.WARN, TAG, "Failed to get remote prefs", it) }
            .getOrNull()
    }

    @SuppressLint("PrivateApi")
    private fun getTargetResources(): Resources {
        return runCatching {
            val activityThread = Class.forName("android.app.ActivityThread")
            val currentApp = activityThread.getMethod("currentApplication").invoke(null) as? Application
            currentApp?.resources
        }.getOrNull() ?: Resources.getSystem()
    }

    override fun onPackageReady(param: PackageReadyParam) {
        if (param.packageName != TARGET_PKG || !param.isFirstPackage) {
            return
        }

        val p = prefs()
        val enabled = p?.getBoolean(Prefs.KEY_ENABLED, Prefs.DEF_ENABLED) ?: Prefs.DEF_ENABLED
        val disableLayer = p?.getBoolean(Prefs.KEY_DISABLE_LAYER_ADAPTIVE, Prefs.DEF_DISABLE_LAYER_ADAPTIVE) ?: Prefs.DEF_DISABLE_LAYER_ADAPTIVE
        val flattenAdaptive = p?.getBoolean(Prefs.KEY_FLATTEN_ADAPTIVE, Prefs.DEF_FLATTEN_ADAPTIVE) ?: Prefs.DEF_FLATTEN_ADAPTIVE
        val downscale = p?.getBoolean(Prefs.KEY_DOWNSCALE_OVERSIZE, Prefs.DEF_DOWNSCALE_OVERSIZE) ?: Prefs.DEF_DOWNSCALE_OVERSIZE
        val keepMaml = p?.getBoolean(Prefs.KEY_KEEP_MAML_DYNAMIC, Prefs.DEF_KEEP_MAML_DYNAMIC) ?: Prefs.DEF_KEEP_MAML_DYNAMIC
        val iconSize = p?.getInt(Prefs.KEY_ICON_SIZE, Prefs.DEF_ICON_SIZE) ?: Prefs.DEF_ICON_SIZE

        log(
            Log.INFO,
            TAG,
            "Loaded in $TARGET_PKG (API $apiVersion) | enabled=$enabled, disableLayer=$disableLayer, flattenAdaptive=$flattenAdaptive, downscale=$downscale, keepMaml=$keepMaml, iconSize=$iconSize"
        )

        val iconProviderClass = runCatching {
            Class.forName("com.miui.home.icon.IconProvider", false, param.classLoader)
        }.onFailure {
            log(Log.WARN, TAG, "IconProvider class not found in ${param.packageName}", it)
        }.getOrNull() ?: return

        hookGetLayerAdaptiveDrawable(iconProviderClass)
        hookGetActivityIcon(iconProviderClass)
    }

    private fun hookGetLayerAdaptiveDrawable(iconProviderClass: Class<*>) {
        runCatching {
            val method = iconProviderClass.getDeclaredMethod(
                "getLayerAdaptiveDrawable",
                LauncherActivityInfo::class.java,
                AdaptiveIconDrawable::class.java,
                Drawable::class.java
            )
            hook(method).intercept { chain ->
                val p = prefs()
                val enabled = p?.getBoolean(Prefs.KEY_ENABLED, Prefs.DEF_ENABLED) ?: Prefs.DEF_ENABLED
                val disableLayer = p?.getBoolean(
                    Prefs.KEY_DISABLE_LAYER_ADAPTIVE,
                    Prefs.DEF_DISABLE_LAYER_ADAPTIVE
                ) ?: Prefs.DEF_DISABLE_LAYER_ADAPTIVE

                if (!enabled || !disableLayer) {
                    return@intercept chain.proceed()
                }

                val args = chain.args
                val info = args.getOrNull(0) as? LauncherActivityInfo
                val adaptiveIcon = args.getOrNull(1) as? Drawable
                val keepMaml = p?.getBoolean(
                    Prefs.KEY_KEEP_MAML_DYNAMIC,
                    Prefs.DEF_KEEP_MAML_DYNAMIC
                ) ?: Prefs.DEF_KEEP_MAML_DYNAMIC

                if (keepMaml && isDynamicIcon(adaptiveIcon, info)) {
                    SKIP_FLATTEN.set(true)
                    return@intercept chain.proceed()
                }

                adaptiveIcon ?: chain.proceed()
            }
            log(Log.INFO, TAG, "Hooked IconProvider.getLayerAdaptiveDrawable(...)")
        }.onFailure {
            log(Log.WARN, TAG, "Failed to hook getLayerAdaptiveDrawable", it)
        }
    }

    private fun hookGetActivityIcon(iconProviderClass: Class<*>) {
        runCatching {
            val method = iconProviderClass.getDeclaredMethod(
                "getActivityIcon",
                LauncherActivityInfo::class.java
            )
            hook(method).intercept { chain ->
                SKIP_FLATTEN.set(false)
                try {
                    val resObj = chain.proceed() ?: return@intercept null
                    if (SKIP_FLATTEN.get() == true) {
                        return@intercept resObj
                    }
                    val drawable = resObj as? Drawable ?: return@intercept resObj

                    val p = prefs()
                    val enabled = p?.getBoolean(Prefs.KEY_ENABLED, Prefs.DEF_ENABLED) ?: Prefs.DEF_ENABLED
                    if (!enabled) {
                        return@intercept resObj
                    }

                    val info = chain.args.getOrNull(0) as? LauncherActivityInfo
                    val keepMaml = p?.getBoolean(
                        Prefs.KEY_KEEP_MAML_DYNAMIC,
                        Prefs.DEF_KEEP_MAML_DYNAMIC
                    ) ?: Prefs.DEF_KEEP_MAML_DYNAMIC
                    if (keepMaml && isDynamicIcon(drawable, info)) {
                        return@intercept resObj
                    }

                    val size = (p?.getInt(Prefs.KEY_ICON_SIZE, Prefs.DEF_ICON_SIZE) ?: Prefs.DEF_ICON_SIZE)
                        .coerceIn(96, 256)
                    val flattenAdaptive = p?.getBoolean(
                        Prefs.KEY_FLATTEN_ADAPTIVE,
                        Prefs.DEF_FLATTEN_ADAPTIVE
                    ) ?: Prefs.DEF_FLATTEN_ADAPTIVE
                    val downscaleOversize = p?.getBoolean(
                        Prefs.KEY_DOWNSCALE_OVERSIZE,
                        Prefs.DEF_DOWNSCALE_OVERSIZE
                    ) ?: Prefs.DEF_DOWNSCALE_OVERSIZE

                    val clsName = drawable.javaClass.name
                    if (flattenAdaptive && (drawable is AdaptiveIconDrawable || clsName.contains("LayerAdaptiveIconDrawable"))) {
                        val bmp = renderToBitmap(drawable, size)
                        return@intercept BitmapDrawable(getTargetResources(), bmp)
                    }
                    if (downscaleOversize && drawable is BitmapDrawable) {
                        val orig = drawable.bitmap
                        if (orig != null && !orig.isRecycled && (orig.width > size || orig.height > size)) {
                            val scaled = Bitmap.createScaledBitmap(orig, size, size, true)
                            return@intercept BitmapDrawable(getTargetResources(), scaled)
                        }
                    }
                    resObj
                } catch (t: Throwable) {
                    log(Log.ERROR, TAG, "Error in getActivityIcon hook", t)
                    null
                } finally {
                    SKIP_FLATTEN.remove()
                }
            }
            log(Log.INFO, TAG, "Hooked IconProvider.getActivityIcon(LauncherActivityInfo)")
        }.onFailure {
            log(Log.WARN, TAG, "Failed to hook getActivityIcon", it)
        }
    }

    private fun isDynamicIcon(drawable: Drawable?, info: LauncherActivityInfo?): Boolean {
        if (drawable != null) {
            val clsName = drawable.javaClass.name
            if (clsName.contains("Maml")
                || clsName.contains("Fancy")
                || clsName.contains("Animating")
                || clsName.contains("Dynamic")
            ) {
                return true
            }
        }
        val pkg = info?.componentName?.packageName
        return pkg != null && pkg in MAML_DYNAMIC_PKGS
    }

    private fun renderToBitmap(drawable: Drawable, size: Int): Bitmap {
        val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        val oldBounds = drawable.copyBounds()
        drawable.setBounds(0, 0, size, size)
        drawable.draw(canvas)
        drawable.bounds = oldBounds
        return bmp
    }
}
