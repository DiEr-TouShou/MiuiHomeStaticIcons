package io.local.miuihomestaticicons;

public final class Prefs {
    public static final String PKG_NAME = "io.local.miuihomestaticicons";
    public static final String PREFS_NAME = "settings";

    public static final String KEY_ENABLED = "enabled";
    public static final String KEY_DISABLE_LAYER_ADAPTIVE = "disable_layer_adaptive";
    public static final String KEY_FLATTEN_ADAPTIVE = "flatten_adaptive";
    public static final String KEY_DOWNSCALE_OVERSIZE = "downscale_oversize";
    public static final String KEY_KEEP_MAML_DYNAMIC = "keep_maml_dynamic";
    public static final String KEY_ICON_SIZE = "icon_size";

    public static final boolean DEF_ENABLED = true;
    public static final boolean DEF_DISABLE_LAYER_ADAPTIVE = true;
    public static final boolean DEF_FLATTEN_ADAPTIVE = true;
    public static final boolean DEF_DOWNSCALE_OVERSIZE = true;
    public static final boolean DEF_KEEP_MAML_DYNAMIC = true;
    public static final int DEF_ICON_SIZE = 180;

    private Prefs() {}
}
