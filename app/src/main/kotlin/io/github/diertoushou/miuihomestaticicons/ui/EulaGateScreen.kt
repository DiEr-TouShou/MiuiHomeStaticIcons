package io.github.diertoushou.miuihomestaticicons.ui

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTopAppBar
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun EulaGateScreen(
    selectedLanguage: AppLanguage,
    effectiveLanguage: AppLanguage,
    onSelectLanguage: (AppLanguage) -> Unit,
    onAgree: () -> Unit,
    onDisagreeExit: () -> Unit,
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val headingColor = MiuixTheme.colorScheme.onSurface
    val accentColor = MiuixTheme.colorScheme.primary
    val eulaAnnotated = remember(effectiveLanguage, headingColor, accentColor) {
        val raw = SystemInfo.loadEulaAsset(context, effectiveLanguage.eulaAsset)
        formatEulaAnnotatedString(raw, headingColor, accentColor)
    }

    val quickLangs = remember {
        listOf(
            AppLanguage.ZH_CN to "简中",
            AppLanguage.ZH_TW to "繁中",
            AppLanguage.EN to "EN",
            AppLanguage.JA to "日本語",
            AppLanguage.KO to "한국어",
        )
    }

    Scaffold(
        containerColor = MiuixTheme.colorScheme.surface,
        topBar = {
            SmallTopAppBar(
                title = strings.eulaGateTitle,
            )
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TextButton(
                    text = strings.eulaDisagreeExit,
                    onClick = onDisagreeExit,
                    modifier = Modifier.weight(1f),
                )
                TextButton(
                    text = strings.eulaAgree,
                    onClick = onAgree,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.textButtonColorsPrimary(),
                )
            }
        },
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp),
        ) {
            Text(
                text = strings.eulaGateSubtitle,
                fontSize = 13.sp,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                modifier = Modifier.padding(top = 6.dp, bottom = 10.dp),
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                quickLangs.forEach { (lang, label) ->
                    val active = effectiveLanguage == lang &&
                        (selectedLanguage == lang || selectedLanguage == AppLanguage.SYSTEM)
                    val isExplicitOrResolved = if (selectedLanguage == AppLanguage.SYSTEM) {
                        effectiveLanguage == lang
                    } else {
                        selectedLanguage == lang
                    }
                    TextButton(
                        text = label,
                        onClick = { onSelectLanguage(lang) },
                        minWidth = 52.dp,
                        minHeight = 34.dp,
                        colors = if (isExplicitOrResolved) {
                            ButtonDefaults.textButtonColorsPrimary()
                        } else {
                            ButtonDefaults.textButtonColors()
                        },
                    )
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                insideMargin = PaddingValues(16.dp),
                colors = CardDefaults.defaultColors(),
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                ) {
                    Text(
                        text = eulaAnnotated,
                        fontSize = 13.sp,
                        lineHeight = 20.sp,
                        fontWeight = FontWeight.Normal,
                        color = MiuixTheme.colorScheme.onSurface,
                    )
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}
