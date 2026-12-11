package io.github.diertoushou.miuihomestaticicons.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.diertoushou.miuihomestaticicons.Prefs
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.preference.OverlayDropdownPreference
import top.yukonga.miuix.kmp.preference.SwitchPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun SettingsTab(
    canEditModule: Boolean,
    enabled: Boolean,
    disableLayer: Boolean,
    flattenAdaptive: Boolean,
    downscaleOversize: Boolean,
    keepMamlDynamic: Boolean,
    iconSize: Int,
    themeMode: Int,
    selectedLanguage: AppLanguage,
    bottomPadding: Dp,
    onToggle: (String, Boolean) -> Unit,
    onIconSizeChange: (Int) -> Unit,
    onThemeModeChange: (Int) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onRestartLauncher: () -> Unit,
    onResetDefaults: () -> Unit,
) {
    val strings = LocalStrings.current
    val scrollBehavior = MiuixScrollBehavior()
    val subEnabled = canEditModule && enabled

    val sizeOptions = listOf(180, 192, 216)
    val sizeLabels = listOf(strings.iconSize180, strings.iconSize192, strings.iconSize216)
    val selectedSizeIdx = sizeOptions.indexOf(iconSize).let { if (it >= 0) it else 0 }

    val themeLabels = listOf(strings.themeSystem, strings.themeLight, strings.themeDark)
    val selectedThemeIdx = themeMode.coerceIn(0, 2)

    val languageEntries = listOf(
        AppLanguage.SYSTEM to strings.langFollowSystem,
        AppLanguage.ZH_CN to AppLanguage.ZH_CN.displayName,
        AppLanguage.ZH_TW to AppLanguage.ZH_TW.displayName,
        AppLanguage.EN to AppLanguage.EN.displayName,
        AppLanguage.JA to AppLanguage.JA.displayName,
        AppLanguage.KO to AppLanguage.KO.displayName,
    )
    val selectedLangIdx = languageEntries.indexOfFirst { it.first == selectedLanguage }
        .let { if (it >= 0) it else 0 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MiuixTheme.colorScheme.surface),
    ) {
        TopAppBar(
            title = strings.tabSettings,
            scrollBehavior = scrollBehavior,
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 4.dp,
                bottom = bottomPadding + 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                SmallTitle(text = strings.settingsModuleSection)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.defaultColors(),
                ) {
                    SwitchPreference(
                        checked = enabled,
                        onCheckedChange = { onToggle(Prefs.KEY_ENABLED, it) },
                        title = strings.switchMasterTitle,
                        summary = strings.switchMasterSummary,
                        enabled = canEditModule,
                    )
                    HorizontalDivider()
                    SwitchPreference(
                        checked = disableLayer,
                        onCheckedChange = { onToggle(Prefs.KEY_DISABLE_LAYER_ADAPTIVE, it) },
                        title = strings.switchDisableLayerTitle,
                        summary = strings.switchDisableLayerSummary,
                        enabled = subEnabled,
                    )
                    HorizontalDivider()
                    SwitchPreference(
                        checked = flattenAdaptive,
                        onCheckedChange = { onToggle(Prefs.KEY_FLATTEN_ADAPTIVE, it) },
                        title = strings.switchFlattenTitle,
                        summary = strings.switchFlattenSummary,
                        enabled = subEnabled,
                    )
                    HorizontalDivider()
                    SwitchPreference(
                        checked = downscaleOversize,
                        onCheckedChange = { onToggle(Prefs.KEY_DOWNSCALE_OVERSIZE, it) },
                        title = strings.switchDownscaleTitle,
                        summary = strings.switchDownscaleSummary,
                        enabled = subEnabled,
                    )
                    HorizontalDivider()
                    SwitchPreference(
                        checked = keepMamlDynamic,
                        onCheckedChange = { onToggle(Prefs.KEY_KEEP_MAML_DYNAMIC, it) },
                        title = strings.switchKeepMamlTitle,
                        summary = strings.switchKeepMamlSummary,
                        enabled = subEnabled,
                    )
                }
            }

            item {
                SmallTitle(text = strings.settingsOptionsSection)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.defaultColors(),
                ) {
                    OverlayDropdownPreference(
                        items = sizeLabels,
                        selectedIndex = selectedSizeIdx,
                        title = strings.dropdownIconSizeTitle,
                        summary = strings.dropdownIconSizeSummary,
                        enabled = subEnabled,
                        onSelectedIndexChange = { idx ->
                            onIconSizeChange(sizeOptions.getOrElse(idx) { Prefs.DEF_ICON_SIZE })
                        },
                    )
                    HorizontalDivider()
                    ArrowPreference(
                        title = strings.actionRestartLauncher,
                        summary = strings.actionRestartLauncherDesc,
                        onClick = onRestartLauncher,
                    )
                    HorizontalDivider()
                    ArrowPreference(
                        title = strings.actionResetDefaults,
                        summary = strings.actionResetDefaultsDesc,
                        enabled = canEditModule,
                        onClick = onResetDefaults,
                    )
                }
            }

            item {
                SmallTitle(text = strings.settingsAppearanceSection)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.defaultColors(),
                ) {
                    OverlayDropdownPreference(
                        items = themeLabels,
                        selectedIndex = selectedThemeIdx,
                        title = strings.dropdownThemeTitle,
                        summary = strings.dropdownThemeSummary,
                        onSelectedIndexChange = onThemeModeChange,
                    )
                    HorizontalDivider()
                    OverlayDropdownPreference(
                        items = languageEntries.map { it.second },
                        selectedIndex = selectedLangIdx,
                        title = strings.dropdownLanguageTitle,
                        summary = strings.dropdownLanguageSummary,
                        onSelectedIndexChange = { idx ->
                            onLanguageChange(languageEntries.getOrElse(idx) { AppLanguage.SYSTEM to "" }.first)
                        },
                    )
                }
            }
        }
    }
}
