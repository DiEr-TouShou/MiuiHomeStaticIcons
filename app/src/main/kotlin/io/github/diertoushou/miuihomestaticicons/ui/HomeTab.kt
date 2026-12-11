package io.github.diertoushou.miuihomestaticicons.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.diertoushou.miuihomestaticicons.BuildConfig
import io.github.libxposed.service.XposedService
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import top.yukonga.miuix.kmp.basic.MiuixScrollBehavior
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TopAppBar
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Close
import top.yukonga.miuix.kmp.icon.extended.Ok
import top.yukonga.miuix.kmp.icon.extended.Refresh
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun HomeTab(
    isDark: Boolean,
    service: XposedService?,
    inScope: Boolean,
    iconSize: Int,
    activeRuleCount: Int,
    runtimeInfo: DeviceRuntimeInfo,
    bottomPadding: Dp,
    onRestartLauncher: () -> Unit,
    onRequestScope: () -> Unit,
) {
    val strings = LocalStrings.current
    val scrollBehavior = MiuixScrollBehavior()
    val isReady = service != null && inScope

    val statusCardBg = when {
        isReady && isDark -> Color(0xFF12233E)
        isReady && !isDark -> Color(0xFFEAF2FF)
        isDark -> Color(0xFF2B1719)
        else -> Color(0xFFFDECEC)
    }
    val statusAccent = when {
        isReady && isDark -> Color(0xFF6BA6FF)
        isReady && !isDark -> Color(0xFF1E5CF5)
        isDark -> Color(0xFFEB7272)
        else -> Color(0xFFDC2626)
    }
    val statusTitle = when {
        service == null -> strings.statusInactive
        !inScope -> strings.statusNoScope
        else -> strings.statusActive
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MiuixTheme.colorScheme.surface),
    ) {
        TopAppBar(
            title = strings.appName,
            scrollBehavior = scrollBehavior,
            actions = {
                IconButton(
                    onClick = onRestartLauncher,
                    modifier = Modifier.padding(end = 12.dp),
                ) {
                    Icon(
                        imageVector = MiuixIcons.Refresh,
                        contentDescription = strings.actionRestartLauncher,
                        tint = MiuixTheme.colorScheme.onSurface,
                    )
                }
            },
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .nestedScroll(scrollBehavior.nestedScrollConnection),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = bottomPadding + 16.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Bento 2-column summary grid
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Min),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // Left Status Card
                    Card(
                        modifier = Modifier
                            .weight(1.06f)
                            .fillMaxHeight(),
                        colors = CardDefaults.defaultColors(
                            color = statusCardBg,
                            contentColor = MiuixTheme.colorScheme.onSurface,
                        ),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                        ) {
                            Column {
                                Text(
                                    text = statusTitle,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.Normal,
                                    color = if (isDark) Color(0xFFF3F6FC) else Color(0xFF14181F),
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${strings.appVersionShort}${BuildConfig.VERSION_NAME}",
                                    fontSize = 13.sp,
                                    fontFamily = AppTypography.MiSansRegular,
                                    fontWeight = FontWeight.Normal,
                                    color = statusAccent,
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = 18.dp, y = 18.dp)
                                    .size(72.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = 5.dp,
                                        color = statusAccent.copy(alpha = 0.48f),
                                        shape = CircleShape,
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = if (isReady) MiuixIcons.Ok else MiuixIcons.Close,
                                    contentDescription = null,
                                    tint = statusAccent.copy(alpha = 0.62f),
                                    modifier = Modifier.size(34.dp),
                                )
                            }
                        }
                    }

                    // Right stacked metric cards
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight(),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            insideMargin = PaddingValues(16.dp),
                            colors = CardDefaults.defaultColors(),
                        ) {
                            Text(
                                text = strings.metricIconSize,
                                fontSize = 13.sp,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "$iconSize px",
                                fontSize = 26.sp,
                                fontFamily = AppTypography.MiSansSemiBold,
                                fontWeight = FontWeight.Normal,
                                color = MiuixTheme.colorScheme.onSurface,
                            )
                        }

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                            insideMargin = PaddingValues(16.dp),
                            colors = CardDefaults.defaultColors(),
                        ) {
                            Text(
                                text = strings.metricActiveRules,
                                fontSize = 13.sp,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "$activeRuleCount / 4",
                                fontSize = 26.sp,
                                fontFamily = AppTypography.MiSansSemiBold,
                                fontWeight = FontWeight.Normal,
                                color = MiuixTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }

            // Connection / Scope Banner Card
            item {
                val bannerBg = when {
                    isReady && isDark -> Color(0xFF12241D)
                    isReady && !isDark -> Color(0xFFECFDF3)
                    isDark -> Color(0xFF2D1210)
                    else -> Color(0xFFFFF1ED)
                }
                val bannerTitleColor = when {
                    isReady && isDark -> Color(0xFF56D68B)
                    isReady && !isDark -> Color(0xFF15803D)
                    isDark -> Color(0xFFF58A82)
                    else -> Color(0xFFB91C1C)
                }
                val bannerTitle = when {
                    service == null -> strings.bannerInactiveTitle
                    !inScope -> strings.bannerNoScopeTitle
                    else -> strings.bannerActiveTitle
                }
                val bannerDesc = when {
                    service == null -> strings.bannerInactiveDesc
                    !inScope -> strings.bannerNoScopeDesc
                    else -> strings.bannerActiveDesc
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    insideMargin = PaddingValues(16.dp),
                    colors = CardDefaults.defaultColors(
                        color = bannerBg,
                        contentColor = MiuixTheme.colorScheme.onSurface,
                    ),
                ) {
                    Text(
                        text = bannerTitle,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Normal,
                        color = bannerTitleColor,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = bannerDesc,
                        fontSize = 13.sp,
                        lineHeight = 19.sp,
                        color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    )
                    if (service != null && !inScope) {
                        Spacer(modifier = Modifier.height(10.dp))
                        TextButton(
                            text = strings.bannerRequestScope,
                            onClick = onRequestScope,
                            colors = ButtonDefaults.textButtonColorsPrimary(),
                        )
                    }
                }
            }

            // Environment & System Info Card
            item {
                SmallTitle(text = strings.sectionSystemInfo)
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    insideMargin = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    colors = CardDefaults.defaultColors(),
                ) {
                    val frameworkStr = if (service == null) {
                        strings.valueNotConnected
                    } else {
                        SystemInfo.formatFrameworkLabel(service, strings.valueUnknown)
                    }
                    val entries = listOf(
                        strings.labelOsVersion to runtimeInfo.osVersion,
                        strings.labelAppVersion to "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE})",
                        strings.labelXposedFramework to frameworkStr,
                        strings.labelDeviceModel to runtimeInfo.deviceModel,
                        strings.labelLauncherVersion to "com.miui.home ${runtimeInfo.launcherVersion}",
                    )
                    entries.forEachIndexed { idx, (label, value) ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = if (idx == 0) 0.dp else 6.dp),
                        ) {
                            Text(
                                text = label,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Normal,
                                color = MiuixTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = value,
                                fontSize = 13.sp,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                    }
                }
            }

            // Quick Restart Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.defaultColors(),
                ) {
                    ArrowPreference(
                        title = strings.actionRestartLauncher,
                        summary = strings.actionRestartLauncherDesc,
                        startAction = {
                            Box(
                                modifier = Modifier
                                    .padding(end = 4.dp)
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MiuixTheme.colorScheme.primary.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = MiuixIcons.Refresh,
                                    contentDescription = null,
                                    tint = MiuixTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp),
                                )
                            }
                        },
                        onClick = onRestartLauncher,
                    )
                }
            }
        }
    }
}
