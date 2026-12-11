package io.local.miuihomestaticicons;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private SharedPreferences prefs;
    private boolean isActivated = false;

    private final List<View> subControls = new ArrayList<>();
    private final List<View> subControlRows = new ArrayList<>();
    private LinearLayout sizeCard;
    private Switch swEnabled;
    private Switch swDisableLayer;
    private Switch swFlattenAdaptive;
    private Switch swDownscale;
    private Switch swKeepMaml;
    private RadioGroup rgSize;
    private RadioButton rb180;
    private RadioButton rb192;
    private RadioButton rb216;
    private Button btnReset;
    private TextView tvStatusTitle;
    private TextView tvStatusDesc;
    private LinearLayout statusCard;

    @SuppressWarnings("deprecation")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            prefs = getSharedPreferences(Prefs.PREFS_NAME, Context.MODE_WORLD_READABLE);
            isActivated = true;
        } catch (SecurityException e) {
            prefs = null;
            isActivated = false;
        }

        boolean isDark = (getResources().getConfiguration().uiMode
                & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;

        int bgColor = isDark ? Color.parseColor("#111318") : Color.parseColor("#F4F6FA");
        int cardColor = isDark ? Color.parseColor("#1D212B") : Color.parseColor("#FFFFFF");
        int titleColor = isDark ? Color.parseColor("#F2F4F8") : Color.parseColor("#16181D");
        int subColor = isDark ? Color.parseColor("#A4ACB9") : Color.parseColor("#5C6470");
        int dividerColor = isDark ? Color.parseColor("#2B3140") : Color.parseColor("#E6EAF0");
        int accentColor = Color.parseColor("#2563EB");

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(bgColor);
        scroll.setClipToPadding(false);

        final int basePad = dp(16);
        scroll.setPadding(basePad, basePad, basePad, basePad);
        scroll.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            @Override
            public WindowInsets onApplyWindowInsets(View v, WindowInsets insets) {
                int top = insets.getSystemWindowInsetTop();
                int bottom = insets.getSystemWindowInsetBottom();
                v.setPadding(basePad, basePad + top, basePad, basePad + bottom);
                return insets;
            }
        });

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(root, new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // Header
        TextView tvAppTitle = new TextView(this);
        tvAppTitle.setText("桌面图标轻量化");
        tvAppTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 24);
        tvAppTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvAppTitle.setTextColor(titleColor);
        root.addView(tvAppTitle);

        TextView tvSub = new TextView(this);
        tvSub.setText("禁用系统桌面 LayerAdaptiveIconDrawable 分层缓存，压平自适应图标为单张静态图");
        tvSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tvSub.setTextColor(subColor);
        LinearLayout.LayoutParams lpSub = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpSub.topMargin = dp(4);
        lpSub.bottomMargin = dp(14);
        root.addView(tvSub, lpSub);

        // Status Card
        statusCard = createCard(
                isActivated
                        ? (isDark ? Color.parseColor("#132A1E") : Color.parseColor("#ECFDF3"))
                        : (isDark ? Color.parseColor("#332211") : Color.parseColor("#FFF7ED")));
        tvStatusTitle = new TextView(this);
        tvStatusTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        tvStatusTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvStatusTitle.setTextColor(isActivated
                ? (isDark ? Color.parseColor("#4ADE80") : Color.parseColor("#15803D"))
                : (isDark ? Color.parseColor("#FBBF24") : Color.parseColor("#B45309")));
        statusCard.addView(tvStatusTitle);

        tvStatusDesc = new TextView(this);
        tvStatusDesc.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13);
        tvStatusDesc.setTextColor(subColor);
        LinearLayout.LayoutParams lpDesc = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpDesc.topMargin = dp(4);
        statusCard.addView(tvStatusDesc, lpDesc);
        addCardWithMargin(root, statusCard, 12);

        if (isActivated) {
            tvStatusTitle.setText("LSPosed New XSharedPreferences 已就绪");
            tvStatusDesc.setText("修改下方开关后立即保存；点击「立即重启系统桌面」后对图标缓存生效。");
        } else {
            tvStatusTitle.setText("尚未在 LSPosed 中激活本模块");
            tvStatusDesc.setText("请先前往 LSPosed 管理器启用「桌面图标轻量化」、勾选「系统桌面 (com.miui.home)」，再重新打开本应用。");
        }

        // Toggles Card
        LinearLayout toggleCard = createCard(cardColor);
        swEnabled = addSwitchRow(toggleCard, "总开关：启用模块",
                "关闭后完全放行系统桌面原生图标逻辑", titleColor, subColor, dividerColor, true, false);
        swDisableLayer = addSwitchRow(toggleCard, "禁用动态分层图标 (LayerAdaptive)",
                "选择性拦截 IconProvider.getLayerAdaptiveDrawable()，阻止普通图标分配 4~6 层缓存",
                titleColor, subColor, dividerColor, true, true);
        swFlattenAdaptive = addSwitchRow(toggleCard, "压平自适应图标为单张静态图",
                "将 AdaptiveIconDrawable 光栅化为单张 ARGB_8888 静态图",
                titleColor, subColor, dividerColor, true, true);
        swDownscale = addSwitchRow(toggleCard, "缩放超大静态图标",
                "限制超过目标尺寸的 BitmapDrawable（拦截 1104×1104 等巨型图）",
                titleColor, subColor, dividerColor, true, true);
        swKeepMaml = addSwitchRow(toggleCard, "保留动态时钟 / 日历 / 天气图标",
                "跳过 MAML 动态图标与时钟、日历、天气包名",
                titleColor, subColor, dividerColor, false, true);
        addCardWithMargin(root, toggleCard, 12);

        // Size Card
        sizeCard = createCard(cardColor);
        TextView tvSizeTitle = new TextView(this);
        tvSizeTitle.setText("目标图标分辨率");
        tvSizeTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        tvSizeTitle.setTypeface(Typeface.DEFAULT_BOLD);
        tvSizeTitle.setTextColor(titleColor);
        sizeCard.addView(tvSizeTitle);

        rgSize = new RadioGroup(this);
        rgSize.setOrientation(RadioGroup.VERTICAL);
        LinearLayout.LayoutParams lpRg = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lpRg.topMargin = dp(8);
        rb180 = addRadio(rgSize, 180, "180 px（推荐，约 126 KiB / 张）", titleColor);
        rb192 = addRadio(rgSize, 192, "192 px（约 144 KiB / 张）", titleColor);
        rb216 = addRadio(rgSize, 216, "216 px（高清，约 182 KiB / 张）", titleColor);
        sizeCard.addView(rgSize, lpRg);
        subControls.add(rb180);
        subControls.add(rb192);
        subControls.add(rb216);
        addCardWithMargin(root, sizeCard, 14);

        // Action Buttons
        Button btnRestart = createButton("立即重启系统桌面使配置生效", accentColor, Color.WHITE);
        btnRestart.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                restartMiuiHome();
            }
        });
        addCardWithMargin(root, btnRestart, 10);

        btnReset = createButton("恢复默认设置",
                isDark ? Color.parseColor("#2A303D") : Color.parseColor("#E5E9F0"), titleColor);
        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetDefaults();
            }
        });
        addCardWithMargin(root, btnReset, 8);

        loadStateToUi();
        updateControlsEnabledState();
        bindListeners();

        setContentView(scroll);
    }

    private void loadStateToUi() {
        boolean en = prefs == null ? Prefs.DEF_ENABLED : prefs.getBoolean(Prefs.KEY_ENABLED, Prefs.DEF_ENABLED);
        boolean dl = prefs == null ? Prefs.DEF_DISABLE_LAYER_ADAPTIVE : prefs.getBoolean(Prefs.KEY_DISABLE_LAYER_ADAPTIVE, Prefs.DEF_DISABLE_LAYER_ADAPTIVE);
        boolean fl = prefs == null ? Prefs.DEF_FLATTEN_ADAPTIVE : prefs.getBoolean(Prefs.KEY_FLATTEN_ADAPTIVE, Prefs.DEF_FLATTEN_ADAPTIVE);
        boolean ds = prefs == null ? Prefs.DEF_DOWNSCALE_OVERSIZE : prefs.getBoolean(Prefs.KEY_DOWNSCALE_OVERSIZE, Prefs.DEF_DOWNSCALE_OVERSIZE);
        boolean km = prefs == null ? Prefs.DEF_KEEP_MAML_DYNAMIC : prefs.getBoolean(Prefs.KEY_KEEP_MAML_DYNAMIC, Prefs.DEF_KEEP_MAML_DYNAMIC);
        int sz = prefs == null ? Prefs.DEF_ICON_SIZE : prefs.getInt(Prefs.KEY_ICON_SIZE, Prefs.DEF_ICON_SIZE);

        swEnabled.setChecked(en);
        swDisableLayer.setChecked(dl);
        swFlattenAdaptive.setChecked(fl);
        swDownscale.setChecked(ds);
        swKeepMaml.setChecked(km);

        if (sz == 192) rb192.setChecked(true);
        else if (sz == 216) rb216.setChecked(true);
        else rb180.setChecked(true);
    }

    private void updateControlsEnabledState() {
        swEnabled.setEnabled(isActivated);
        btnReset.setEnabled(isActivated);
        btnReset.setAlpha(isActivated ? 1.0f : 0.45f);

        boolean subEnabled = isActivated && swEnabled.isChecked();
        for (View v : subControls) {
            v.setEnabled(subEnabled);
        }
        float alpha = subEnabled ? 1.0f : 0.45f;
        for (View row : subControlRows) {
            row.setAlpha(alpha);
        }
        if (sizeCard != null) {
            sizeCard.setAlpha(alpha);
        }
    }

    private void bindListeners() {
        swEnabled.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (prefs != null) {
                    prefs.edit().putBoolean(Prefs.KEY_ENABLED, isChecked).apply();
                }
                updateControlsEnabledState();
            }
        });

        bindSubSwitch(swDisableLayer, Prefs.KEY_DISABLE_LAYER_ADAPTIVE);
        bindSubSwitch(swFlattenAdaptive, Prefs.KEY_FLATTEN_ADAPTIVE);
        bindSubSwitch(swDownscale, Prefs.KEY_DOWNSCALE_OVERSIZE);
        bindSubSwitch(swKeepMaml, Prefs.KEY_KEEP_MAML_DYNAMIC);

        rgSize.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                if (prefs == null) return;
                int sz = 180;
                if (checkedId == rb192.getId()) sz = 192;
                else if (checkedId == rb216.getId()) sz = 216;
                prefs.edit().putInt(Prefs.KEY_ICON_SIZE, sz).apply();
            }
        });
    }

    private void bindSubSwitch(Switch sw, final String key) {
        sw.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (prefs != null) {
                    prefs.edit().putBoolean(key, isChecked).apply();
                }
            }
        });
    }

    private void resetDefaults() {
        if (prefs == null) return;
        prefs.edit()
                .putBoolean(Prefs.KEY_ENABLED, Prefs.DEF_ENABLED)
                .putBoolean(Prefs.KEY_DISABLE_LAYER_ADAPTIVE, Prefs.DEF_DISABLE_LAYER_ADAPTIVE)
                .putBoolean(Prefs.KEY_FLATTEN_ADAPTIVE, Prefs.DEF_FLATTEN_ADAPTIVE)
                .putBoolean(Prefs.KEY_DOWNSCALE_OVERSIZE, Prefs.DEF_DOWNSCALE_OVERSIZE)
                .putBoolean(Prefs.KEY_KEEP_MAML_DYNAMIC, Prefs.DEF_KEEP_MAML_DYNAMIC)
                .putInt(Prefs.KEY_ICON_SIZE, Prefs.DEF_ICON_SIZE)
                .apply();
        loadStateToUi();
        updateControlsEnabledState();
        Toast.makeText(this, "已恢复默认设置", Toast.LENGTH_SHORT).show();
    }

    private void restartMiuiHome() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                boolean ok = false;
                try {
                    Process proc = Runtime.getRuntime().exec(new String[]{"su", "-c", "am force-stop com.miui.home"});
                    int code = proc.waitFor();
                    ok = (code == 0);
                } catch (Throwable ignored) {
                }
                final boolean success = ok;
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        String msg = success
                                ? "已强停系统桌面，返回桌面即自动重建轻量化图标缓存"
                                : "未获取到 Root 权限，请在系统设置→应用管理中手动强停「系统桌面」";
                        Toast.makeText(MainActivity.this, msg, Toast.LENGTH_LONG).show();
                    }
                });
            }
        }).start();
    }

    private LinearLayout createCard(int bgColor) {
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(14), dp(16), dp(14));
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bgColor);
        gd.setCornerRadius(dp(14));
        card.setBackground(gd);
        return card;
    }

    private void addCardWithMargin(LinearLayout parent, View child, int bottomDp) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(bottomDp);
        parent.addView(child, lp);
    }

    private Switch addSwitchRow(LinearLayout card, String title, String subtitle,
                                int titleColor, int subColor, int dividerColor,
                                boolean addDivider, boolean isSubControl) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(8), 0, dp(8));

        LinearLayout texts = new LinearLayout(this);
        texts.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams lpTexts = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lpTexts.rightMargin = dp(12);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(title);
        tvTitle.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        tvTitle.setTextColor(titleColor);
        texts.addView(tvTitle);

        TextView tvSub = new TextView(this);
        tvSub.setText(subtitle);
        tvSub.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12);
        tvSub.setTextColor(subColor);
        texts.addView(tvSub);

        Switch sw = new Switch(this);
        row.addView(texts, lpTexts);
        row.addView(sw);
        card.addView(row);

        if (isSubControl) {
            subControls.add(sw);
            subControlRows.add(row);
        }

        if (addDivider) {
            View div = new View(this);
            div.setBackgroundColor(dividerColor);
            LinearLayout.LayoutParams lpDiv = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 1);
            lpDiv.topMargin = dp(2);
            lpDiv.bottomMargin = dp(2);
            card.addView(div, lpDiv);
        }
        return sw;
    }

    private RadioButton addRadio(RadioGroup group, int id, String text, int textColor) {
        RadioButton rb = new RadioButton(this);
        rb.setId(View.generateViewId());
        rb.setTag(id);
        rb.setText(text);
        rb.setTextColor(textColor);
        rb.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14);
        rb.setPadding(dp(4), dp(6), 0, dp(6));
        group.addView(rb);
        return rb;
    }

    private Button createButton(String text, int bgColor, int textColor) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextColor(textColor);
        btn.setTextSize(TypedValue.COMPLEX_UNIT_SP, 15);
        btn.setPadding(dp(16), dp(12), dp(16), dp(12));
        GradientDrawable gd = new GradientDrawable();
        gd.setColor(bgColor);
        gd.setCornerRadius(dp(12));
        btn.setBackground(gd);
        return btn;
    }

    private int dp(int v) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, v, getResources().getDisplayMetrics()));
    }
}
