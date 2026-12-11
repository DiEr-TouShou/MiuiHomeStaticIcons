package io.github.diertoushou.miuihomestaticicons

import android.content.Context
import android.content.SharedPreferences
import android.graphics.Color
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.diertoushou.miuihomestaticicons.ui.AboutTab
import io.github.diertoushou.miuihomestaticicons.ui.AppLanguage
import io.github.diertoushou.miuihomestaticicons.ui.EulaGateScreen
import io.github.diertoushou.miuihomestaticicons.ui.HomeTab
import io.github.diertoushou.miuihomestaticicons.ui.LocalStrings
import io.github.diertoushou.miuihomestaticicons.ui.SettingsTab
import io.github.diertoushou.miuihomestaticicons.ui.SystemInfo
import io.github.diertoushou.miuihomestaticicons.ui.stringsFor
import io.github.libxposed.service.XposedService
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.NavigationBar
import top.yukonga.miuix.kmp.basic.NavigationBarItem
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Home
import top.yukonga.miuix.kmp.icon.extended.Info
import top.yukonga.miuix.kmp.icon.extended.Settings
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.theme.MiuixTheme
import top.yukonga.miuix.kmp.theme.darkColorScheme
import top.yukonga.miuix.kmp.theme.lightColorScheme

class MainActivity : ComponentActivity() {

    private lateinit var uiPrefs: SharedPreferences

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        uiPrefs = getSharedPreferences(Prefs.UI_PREFS_NAME, Context.MODE_PRIVATE)

        setContent {
            val service by App.service.collectAsState()

            var eulaAccepted by remember {
                mutableStateOf(uiPrefs.getBoolean(Prefs.KEY_EULA_ACCEPTED, false))
            }
            var themeMode by remember {
                mutableIntStateOf(uiPrefs.getInt(Prefs.KEY_THEME_MODE, Prefs.THEME_SYSTEM))
            }
            var selectedLanguage by remember {
                mutableStateOf(
                    AppLanguage.fromCode(uiPrefs.getString(Prefs.KEY_APP_LANGUAGE, AppLanguage.SYSTEM.code)),
                )
            }

            val systemDark = isSystemInDarkTheme()
            val isDark = when (themeMode) {
                Prefs.THEME_LIGHT -> false
                Prefs.THEME_DARK -> true
                else -> systemDark
            }

            LaunchedEffect(isDark) {
                val barStyle = if (isDark) {
                    SystemBarStyle.dark(Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                }
                enableEdgeToEdge(statusBarStyle = barStyle, navigationBarStyle = barStyle)
            }

            val effectiveLanguage = AppLanguage.resolveEffective(selectedLanguage)
            val strings = remember(effectiveLanguage) { stringsFor(effectiveLanguage) }
            val runtimeInfo = remember(effectiveLanguage) {
                SystemInfo.readDeviceRuntimeInfo(this@MainActivity, strings.valueUnknown)
            }

            // Module hook preferences (synced via libxposed RemotePreferences)
            var enabled by remember { mutableStateOf(Prefs.DEF_ENABLED) }
            var disableLayer by remember { mutableStateOf(Prefs.DEF_DISABLE_LAYER_ADAPTIVE) }
            var flattenAdaptive by remember { mutableStateOf(Prefs.DEF_FLATTEN_ADAPTIVE) }
            var downscaleOversize by remember { mutableStateOf(Prefs.DEF_DOWNSCALE_OVERSIZE) }
            var keepMamlDynamic by remember { mutableStateOf(Prefs.DEF_KEEP_MAML_DYNAMIC) }
            var iconSize by remember { mutableIntStateOf(Prefs.DEF_ICON_SIZE) }
            var scopeList by remember { mutableStateOf<List<String>>(emptyList()) }

            LaunchedEffect(service) {
                val svc = service
                if (svc != null) {
                    scopeList = runCatching { svc.scope }.getOrDefault(emptyList())
                    val rp = runCatching { svc.getRemotePreferences(Prefs.PREFS_NAME) }.getOrNull()
                    if (rp != null) {
                        enabled = rp.getBoolean(Prefs.KEY_ENABLED, Prefs.DEF_ENABLED)
                        disableLayer = rp.getBoolean(Prefs.KEY_DISABLE_LAYER_ADAPTIVE, Prefs.DEF_DISABLE_LAYER_ADAPTIVE)
                        flattenAdaptive = rp.getBoolean(Prefs.KEY_FLATTEN_ADAPTIVE, Prefs.DEF_FLATTEN_ADAPTIVE)
                        downscaleOversize = rp.getBoolean(Prefs.KEY_DOWNSCALE_OVERSIZE, Prefs.DEF_DOWNSCALE_OVERSIZE)
                        keepMamlDynamic = rp.getBoolean(Prefs.KEY_KEEP_MAML_DYNAMIC, Prefs.DEF_KEEP_MAML_DYNAMIC)
                        iconSize = rp.getInt(Prefs.KEY_ICON_SIZE, Prefs.DEF_ICON_SIZE)
                    }
                } else {
                    scopeList = emptyList()
                }
            }

            val inScope = "com.miui.home" in scopeList
            val activeRuleCount = if (enabled) {
                listOf(disableLayer, flattenAdaptive, downscaleOversize, keepMamlDynamic).count { it }
            } else {
                0
            }

            val executeRestartLauncher = {
                SystemInfo.restartMiuiHome { ok ->
                    Toast.makeText(
                        this@MainActivity,
                        if (ok) strings.toastRestartSuccess else strings.toastRestartNoRoot,
                        Toast.LENGTH_LONG,
                    ).show()
                }
            }

            MiuixTheme(colors = if (isDark) darkColorScheme() else lightColorScheme()) {
                CompositionLocalProvider(LocalStrings provides strings) {
                    if (!eulaAccepted) {
                        EulaGateScreen(
                            selectedLanguage = selectedLanguage,
                            effectiveLanguage = effectiveLanguage,
                            onSelectLanguage = { lang ->
                                selectedLanguage = lang
                                uiPrefs.edit().putString(Prefs.KEY_APP_LANGUAGE, lang.code).apply()
                            },
                            onAgree = {
                                uiPrefs.edit().putBoolean(Prefs.KEY_EULA_ACCEPTED, true).apply()
                                eulaAccepted = true
                            },
                            onDisagreeExit = { finishAffinity() },
                        )
                    } else {
                        var currentTab by rememberSaveable { mutableIntStateOf(0) }
                        var showRestartDialog by remember { mutableStateOf(false) }

                        Scaffold(
                            containerColor = MiuixTheme.colorScheme.surface,
                            bottomBar = {
                                NavigationBar {
                                    NavigationBarItem(
                                        selected = currentTab == 0,
                                        onClick = { currentTab = 0 },
                                        icon = MiuixIcons.Home,
                                        label = strings.tabHome,
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == 1,
                                        onClick = { currentTab = 1 },
                                        icon = MiuixIcons.Settings,
                                        label = strings.tabSettings,
                                    )
                                    NavigationBarItem(
                                        selected = currentTab == 2,
                                        onClick = { currentTab = 2 },
                                        icon = MiuixIcons.Info,
                                        label = strings.tabAbout,
                                    )
                                }
                            },
                        ) { innerPadding ->
                            Box(modifier = Modifier.fillMaxSize()) {
                                val bottomPad = innerPadding.calculateBottomPadding()
                                when (currentTab) {
                                    0 -> HomeTab(
                                        isDark = isDark,
                                        service = service,
                                        inScope = inScope,
                                        iconSize = iconSize,
                                        activeRuleCount = activeRuleCount,
                                        runtimeInfo = runtimeInfo,
                                        bottomPadding = bottomPad,
                                        onRestartLauncher = { showRestartDialog = true },
                                        onRequestScope = {
                                            val svc = service ?: return@HomeTab
                                            try {
                                                svc.requestScope(
                                                    listOf("com.miui.home"),
                                                    object : XposedService.OnScopeEventListener {
                                                        override fun onScopeRequestApproved(approved: List<String>) {
                                                            runOnUiThread {
                                                                scopeList = runCatching { svc.scope }.getOrDefault(approved)
                                                                Toast.makeText(
                                                                    this@MainActivity,
                                                                    strings.toastScopeGranted,
                                                                    Toast.LENGTH_SHORT,
                                                                ).show()
                                                            }
                                                        }

                                                        override fun onScopeRequestFailed(message: String) {
                                                            runOnUiThread {
                                                                scopeList = runCatching { svc.scope }.getOrDefault(emptyList())
                                                                Toast.makeText(
                                                                    this@MainActivity,
                                                                    "${strings.toastScopeDenied}: $message",
                                                                    Toast.LENGTH_SHORT,
                                                                ).show()
                                                            }
                                                        }
                                                    },
                                                )
                                            } catch (_: Throwable) {
                                            }
                                        },
                                    )

                                    1 -> SettingsTab(
                                        canEditModule = service != null,
                                        enabled = enabled,
                                        disableLayer = disableLayer,
                                        flattenAdaptive = flattenAdaptive,
                                        downscaleOversize = downscaleOversize,
                                        keepMamlDynamic = keepMamlDynamic,
                                        iconSize = iconSize,
                                        themeMode = themeMode,
                                        selectedLanguage = selectedLanguage,
                                        bottomPadding = bottomPad,
                                        onToggle = { key, value ->
                                            when (key) {
                                                Prefs.KEY_ENABLED -> enabled = value
                                                Prefs.KEY_DISABLE_LAYER_ADAPTIVE -> disableLayer = value
                                                Prefs.KEY_FLATTEN_ADAPTIVE -> flattenAdaptive = value
                                                Prefs.KEY_DOWNSCALE_OVERSIZE -> downscaleOversize = value
                                                Prefs.KEY_KEEP_MAML_DYNAMIC -> keepMamlDynamic = value
                                            }
                                            service?.let { svc ->
                                                try {
                                                    svc.getRemotePreferences(Prefs.PREFS_NAME)
                                                        .edit()
                                                        ?.putBoolean(key, value)
                                                        ?.apply()
                                                } catch (_: Throwable) {
                                                }
                                            }
                                        },
                                        onIconSizeChange = { sz ->
                                            iconSize = sz
                                            service?.let { svc ->
                                                try {
                                                    svc.getRemotePreferences(Prefs.PREFS_NAME)
                                                        .edit()
                                                        ?.putInt(Prefs.KEY_ICON_SIZE, sz)
                                                        ?.apply()
                                                } catch (_: Throwable) {
                                                }
                                            }
                                        },
                                        onThemeModeChange = { mode ->
                                            themeMode = mode
                                            uiPrefs.edit().putInt(Prefs.KEY_THEME_MODE, mode).apply()
                                        },
                                        onLanguageChange = { lang ->
                                            selectedLanguage = lang
                                            uiPrefs.edit().putString(Prefs.KEY_APP_LANGUAGE, lang.code).apply()
                                        },
                                        onRestartLauncher = { showRestartDialog = true },
                                        onResetDefaults = {
                                            enabled = Prefs.DEF_ENABLED
                                            disableLayer = Prefs.DEF_DISABLE_LAYER_ADAPTIVE
                                            flattenAdaptive = Prefs.DEF_FLATTEN_ADAPTIVE
                                            downscaleOversize = Prefs.DEF_DOWNSCALE_OVERSIZE
                                            keepMamlDynamic = Prefs.DEF_KEEP_MAML_DYNAMIC
                                            iconSize = Prefs.DEF_ICON_SIZE
                                            service?.let { svc ->
                                                try {
                                                    svc.getRemotePreferences(Prefs.PREFS_NAME)
                                                        .edit()
                                                        ?.putBoolean(Prefs.KEY_ENABLED, Prefs.DEF_ENABLED)
                                                        ?.putBoolean(Prefs.KEY_DISABLE_LAYER_ADAPTIVE, Prefs.DEF_DISABLE_LAYER_ADAPTIVE)
                                                        ?.putBoolean(Prefs.KEY_FLATTEN_ADAPTIVE, Prefs.DEF_FLATTEN_ADAPTIVE)
                                                        ?.putBoolean(Prefs.KEY_DOWNSCALE_OVERSIZE, Prefs.DEF_DOWNSCALE_OVERSIZE)
                                                        ?.putBoolean(Prefs.KEY_KEEP_MAML_DYNAMIC, Prefs.DEF_KEEP_MAML_DYNAMIC)
                                                        ?.putInt(Prefs.KEY_ICON_SIZE, Prefs.DEF_ICON_SIZE)
                                                        ?.apply()
                                                } catch (_: Throwable) {
                                                }
                                            }
                                            Toast.makeText(
                                                this@MainActivity,
                                                strings.toastResetDone,
                                                Toast.LENGTH_SHORT,
                                            ).show()
                                        },
                                    )

                                    else -> AboutTab(
                                        isDark = isDark,
                                        service = service,
                                        runtimeInfo = runtimeInfo,
                                        effectiveLanguage = effectiveLanguage,
                                        bottomPadding = bottomPad,
                                    )
                                }
                            }

                            OverlayDialog(
                                show = showRestartDialog,
                                title = strings.restartDialogTitle,
                                summary = strings.restartDialogMessage,
                                onDismissRequest = { showRestartDialog = false },
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    TextButton(
                                        text = strings.dialogCancel,
                                        onClick = { showRestartDialog = false },
                                        modifier = Modifier.weight(1f),
                                    )
                                    TextButton(
                                        text = strings.dialogConfirmRestart,
                                        onClick = {
                                            showRestartDialog = false
                                            executeRestartLauncher()
                                        },
                                        modifier = Modifier.weight(1f),
                                        colors = ButtonDefaults.textButtonColorsPrimary(),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
