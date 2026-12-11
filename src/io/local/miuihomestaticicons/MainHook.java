package io.local.miuihomestaticicons;

import android.app.AndroidAppHelper;
import android.app.Application;
import android.content.ComponentName;
import android.content.pm.LauncherActivityInfo;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.drawable.AdaptiveIconDrawable;
import android.graphics.drawable.BitmapDrawable;
import android.graphics.drawable.Drawable;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;

import de.robv.android.xposed.IXposedHookLoadPackage;
import de.robv.android.xposed.XC_MethodHook;
import de.robv.android.xposed.XSharedPreferences;
import de.robv.android.xposed.XposedBridge;
import de.robv.android.xposed.XposedHelpers;
import de.robv.android.xposed.callbacks.XC_LoadPackage;

public class MainHook implements IXposedHookLoadPackage {
    private static final String TAG = "[MiuiHomeStaticIcons] ";
    private static final String TARGET_PKG = "com.miui.home";
    private static final Set<String> MAML_DYNAMIC_PKGS = new HashSet<>(Arrays.asList(
            "com.android.deskclock",
            "com.android.calendar",
            "com.xiaomi.calendar",
            "com.miui.weather2"
    ));

    private static final ThreadLocal<Boolean> SKIP_FLATTEN = new ThreadLocal<>();

    private volatile XSharedPreferences prefs;

    private XSharedPreferences getPrefs() {
        XSharedPreferences p = prefs;
        if (p == null) {
            p = new XSharedPreferences(Prefs.PKG_NAME, Prefs.PREFS_NAME);
            p.makeWorldReadable();
            prefs = p;
        } else if (p.hasFileChanged()) {
            p.reload();
        }
        return p;
    }

    private Resources getTargetResources() {
        try {
            Application app = AndroidAppHelper.currentApplication();
            if (app != null && app.getResources() != null) {
                return app.getResources();
            }
        } catch (Throwable ignored) {
        }
        return Resources.getSystem();
    }

    @Override
    public void handleLoadPackage(XC_LoadPackage.LoadPackageParam lpparam) {
        if (!TARGET_PKG.equals(lpparam.packageName)) {
            return;
        }

        XSharedPreferences p = getPrefs();
        XposedBridge.log(TAG + "Loaded in " + lpparam.processName
                + " | enabled=" + p.getBoolean(Prefs.KEY_ENABLED, Prefs.DEF_ENABLED)
                + ", disableLayer=" + p.getBoolean(Prefs.KEY_DISABLE_LAYER_ADAPTIVE, Prefs.DEF_DISABLE_LAYER_ADAPTIVE)
                + ", flattenAdaptive=" + p.getBoolean(Prefs.KEY_FLATTEN_ADAPTIVE, Prefs.DEF_FLATTEN_ADAPTIVE)
                + ", downscale=" + p.getBoolean(Prefs.KEY_DOWNSCALE_OVERSIZE, Prefs.DEF_DOWNSCALE_OVERSIZE)
                + ", keepMaml=" + p.getBoolean(Prefs.KEY_KEEP_MAML_DYNAMIC, Prefs.DEF_KEEP_MAML_DYNAMIC)
                + ", iconSize=" + p.getInt(Prefs.KEY_ICON_SIZE, Prefs.DEF_ICON_SIZE));

        hookGetLayerAdaptiveDrawable(lpparam.classLoader);
        hookIconProvider(lpparam.classLoader);
    }

    private void hookGetLayerAdaptiveDrawable(ClassLoader cl) {
        try {
            Class<?> cls = XposedHelpers.findClassIfExists("com.miui.home.icon.IconProvider", cl);
            if (cls == null) {
                XposedBridge.log(TAG + "IconProvider not found for getLayerAdaptiveDrawable");
                return;
            }
            XposedHelpers.findAndHookMethod(
                    cls,
                    "getLayerAdaptiveDrawable",
                    LauncherActivityInfo.class,
                    AdaptiveIconDrawable.class,
                    Drawable.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            try {
                                XSharedPreferences p = getPrefs();
                                if (!p.getBoolean(Prefs.KEY_ENABLED, Prefs.DEF_ENABLED)
                                        || !p.getBoolean(Prefs.KEY_DISABLE_LAYER_ADAPTIVE, Prefs.DEF_DISABLE_LAYER_ADAPTIVE)) {
                                    return;
                                }

                                LauncherActivityInfo info = (param.args != null && param.args.length > 0
                                        && param.args[0] instanceof LauncherActivityInfo)
                                        ? (LauncherActivityInfo) param.args[0]
                                        : null;
                                Drawable adaptiveIcon = (param.args != null && param.args.length > 1
                                        && param.args[1] instanceof Drawable)
                                        ? (Drawable) param.args[1]
                                        : null;

                                if (p.getBoolean(Prefs.KEY_KEEP_MAML_DYNAMIC, Prefs.DEF_KEEP_MAML_DYNAMIC)
                                        && isDynamicIcon(adaptiveIcon, info)) {
                                    SKIP_FLATTEN.set(Boolean.TRUE);
                                    return;
                                }

                                if (adaptiveIcon != null) {
                                    param.setResult(adaptiveIcon);
                                }
                            } catch (Throwable t) {
                                XposedBridge.log(t);
                            }
                        }
                    });
            XposedBridge.log(TAG + "Hooked IconProvider.getLayerAdaptiveDrawable(...)");
        } catch (Throwable t) {
            XposedBridge.log(t);
        }
    }

    private void hookIconProvider(ClassLoader cl) {
        try {
            Class<?> cls = XposedHelpers.findClassIfExists("com.miui.home.icon.IconProvider", cl);
            if (cls == null) {
                XposedBridge.log(TAG + "IconProvider not found");
                return;
            }
            XposedHelpers.findAndHookMethod(
                    cls,
                    "getActivityIcon",
                    LauncherActivityInfo.class,
                    new XC_MethodHook() {
                        @Override
                        protected void beforeHookedMethod(MethodHookParam param) {
                            SKIP_FLATTEN.set(Boolean.FALSE);
                        }

                        @Override
                        protected void afterHookedMethod(MethodHookParam param) {
                            try {
                                boolean skip = Boolean.TRUE.equals(SKIP_FLATTEN.get());
                                if (skip) {
                                    return;
                                }

                                Object resObj = param.getResult();
                                if (!(resObj instanceof Drawable)) {
                                    return;
                                }

                                XSharedPreferences p = getPrefs();
                                if (!p.getBoolean(Prefs.KEY_ENABLED, Prefs.DEF_ENABLED)) {
                                    return;
                                }

                                Drawable drawable = (Drawable) resObj;
                                LauncherActivityInfo info = (param.args != null && param.args.length > 0
                                        && param.args[0] instanceof LauncherActivityInfo)
                                        ? (LauncherActivityInfo) param.args[0]
                                        : null;

                                boolean keepMaml = p.getBoolean(Prefs.KEY_KEEP_MAML_DYNAMIC, Prefs.DEF_KEEP_MAML_DYNAMIC);
                                if (keepMaml && isDynamicIcon(drawable, info)) {
                                    return;
                                }

                                int size = p.getInt(Prefs.KEY_ICON_SIZE, Prefs.DEF_ICON_SIZE);
                                if (size < 96) size = 96;
                                if (size > 256) size = 256;

                                boolean flattenAdaptive = p.getBoolean(Prefs.KEY_FLATTEN_ADAPTIVE, Prefs.DEF_FLATTEN_ADAPTIVE);
                                boolean downscaleOversize = p.getBoolean(Prefs.KEY_DOWNSCALE_OVERSIZE, Prefs.DEF_DOWNSCALE_OVERSIZE);
                                String clsName = drawable.getClass().getName();

                                if (flattenAdaptive && (drawable instanceof AdaptiveIconDrawable
                                        || clsName.contains("LayerAdaptiveIconDrawable"))) {
                                    Bitmap bmp = renderToBitmap(drawable, size);
                                    param.setResult(new BitmapDrawable(getTargetResources(), bmp));
                                } else if (downscaleOversize && drawable instanceof BitmapDrawable) {
                                    Bitmap orig = ((BitmapDrawable) drawable).getBitmap();
                                    if (orig != null && !orig.isRecycled()
                                            && (orig.getWidth() > size || orig.getHeight() > size)) {
                                        Bitmap scaled = Bitmap.createScaledBitmap(orig, size, size, true);
                                        param.setResult(new BitmapDrawable(getTargetResources(), scaled));
                                    }
                                }
                            } catch (Throwable t) {
                                XposedBridge.log(t);
                            } finally {
                                SKIP_FLATTEN.remove();
                            }
                        }
                    });
            XposedBridge.log(TAG + "Hooked IconProvider.getActivityIcon(LauncherActivityInfo)");
        } catch (Throwable t) {
            XposedBridge.log(t);
        }
    }

    private static boolean isDynamicIcon(Drawable drawable, LauncherActivityInfo info) {
        if (drawable != null) {
            String clsName = drawable.getClass().getName();
            if (clsName.contains("Maml")
                    || clsName.contains("Fancy")
                    || clsName.contains("Animating")
                    || clsName.contains("Dynamic")) {
                return true;
            }
        }
        if (info != null) {
            ComponentName cn = info.getComponentName();
            if (cn != null && MAML_DYNAMIC_PKGS.contains(cn.getPackageName())) {
                return true;
            }
        }
        return false;
    }

    private static Bitmap renderToBitmap(Drawable drawable, int size) {
        Bitmap bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bmp);
        Rect oldBounds = drawable.copyBounds();
        drawable.setBounds(0, 0, size, size);
        drawable.draw(canvas);
        drawable.setBounds(oldBounds);
        return bmp;
    }
}
