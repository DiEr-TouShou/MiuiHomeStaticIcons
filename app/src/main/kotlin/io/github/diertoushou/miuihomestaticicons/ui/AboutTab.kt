package io.github.diertoushou.miuihomestaticicons.ui

import android.graphics.Bitmap
import android.graphics.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.diertoushou.miuihomestaticicons.BuildConfig
import io.github.diertoushou.miuihomestaticicons.Prefs
import io.github.diertoushou.miuihomestaticicons.R
import io.github.libxposed.service.XposedService
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.CardDefaults
import top.yukonga.miuix.kmp.basic.HorizontalDivider
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.ChevronForward
import top.yukonga.miuix.kmp.overlay.OverlayDialog
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun AboutTab(
    isDark: Boolean,
    service: XposedService?,
    runtimeInfo: DeviceRuntimeInfo,
    effectiveLanguage: AppLanguage,
    bottomPadding: Dp,
) {
    val strings = LocalStrings.current
    val context = LocalContext.current
    val listState = rememberLazyListState()

    val configuration = LocalConfiguration.current
    val heroHeight = (configuration.screenHeightDp * 0.58f).coerceIn(420f, 540f).dp
    val collapseRangePx = with(LocalDensity.current) { (heroHeight * 0.62f).toPx() }

    var licenseOnly by remember { mutableStateOf(false) }
    var showEulaDialog by remember { mutableStateOf(false) }
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showCreditsDialog by remember { mutableStateOf(false) }

    val appIconBitmap = remember(context.packageName) {
        runCatching {
            val drawable = context.packageManager.getApplicationIcon(context.packageName)
            val bmp = Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_8888)
            val canvas = Canvas(bmp)
            drawable.setBounds(0, 0, 256, 256)
            drawable.draw(canvas)
            bmp.asImageBitmap()
        }.getOrNull()
    }

    val headingColor = MiuixTheme.colorScheme.onSurface
    val accentColor = MiuixTheme.colorScheme.primary
    val eulaAnnotated = remember(effectiveLanguage, headingColor, accentColor) {
        val raw = SystemInfo.loadEulaAsset(context, effectiveLanguage.eulaAsset)
        formatEulaAnnotatedString(raw, headingColor, accentColor)
    }

    val heroVerticalBrush = if (isDark) {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFF102070),
                0.35f to Color(0xFF142782),
                0.65f to Color(0xFF0A1442),
                0.88f to Color(0xFF030616),
                1.00f to Color.Transparent,
            ),
        )
    } else {
        Brush.verticalGradient(
            colorStops = arrayOf(
                0.00f to Color(0xFFCFE1FF),
                0.42f to Color(0xFFE2ECFF),
                0.78f to Color(0xFFF0F4FA),
                1.00f to Color.Transparent,
            ),
        )
    }

    val heroRadialBrush = if (isDark) {
        Brush.radialGradient(
            colors = listOf(Color(0x552E58E8), Color.Transparent),
            radius = 620f,
        )
    } else {
        Brush.radialGradient(
            colors = listOf(Color(0x66FFFFFF), Color.Transparent),
            radius = 620f,
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MiuixTheme.colorScheme.surface),
    ) {
        // Layer 1: Pinned atmospheric gradient backdrop behind LazyColumn
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(heroHeight + 110.dp)
                .graphicsLayer {
                    val scrollPx = if (listState.firstVisibleItemIndex == 0) {
                        listState.firstVisibleItemScrollOffset.toFloat().coerceAtLeast(0f)
                    } else {
                        collapseRangePx * 2f
                    }
                    val progress = (scrollPx / collapseRangePx).coerceIn(0f, 1f)
                    alpha = (1f - progress * 0.92f).coerceIn(0f, 1f)
                }
                .background(heroVerticalBrush)
                .background(heroRadialBrush),
        )

        // Layer 2: Parallax shrinking & fading Hero branding (~2/3 viewport height at rest)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(heroHeight)
                .statusBarsPadding()
                .graphicsLayer {
                    val scrollPx = if (listState.firstVisibleItemIndex == 0) {
                        listState.firstVisibleItemScrollOffset.toFloat().coerceAtLeast(0f)
                    } else {
                        collapseRangePx * 2f
                    }
                    val progress = (scrollPx / collapseRangePx).coerceIn(0f, 1f)
                    val scale = 1f - 0.34f * progress
                    scaleX = scale
                    scaleY = scale
                    alpha = (1f - progress * 1.25f).coerceIn(0f, 1f)
                    translationY = -scrollPx * 0.16f
                },
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (appIconBitmap != null) {
                    Image(
                        bitmap = appIconBitmap,
                        contentDescription = strings.appName,
                        modifier = Modifier
                            .size(104.dp)
                            .clip(RoundedCornerShape(26.dp)),
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }
                Text(
                    text = "MiuiHomeStaticIcons",
                    fontSize = 32.sp,
                    fontFamily = AppTypography.MiSansSemiBold,
                    fontWeight = FontWeight.Normal,
                    color = if (isDark) Color(0xFF9CB8FF) else Color(0xFF1A46B8),
                )
                Spacer(modifier = Modifier.height(8.dp))
                val channelLabel = if (BuildConfig.VERSION_NAME.contains("-")) "pre-release" else "release"
                Text(
                    text = "${BuildConfig.VERSION_NAME} (${BuildConfig.VERSION_CODE}) | $channelLabel",
                    fontSize = 14.sp,
                    fontFamily = AppTypography.MiSansRegular,
                    fontWeight = FontWeight.Normal,
                    color = if (isDark) Color(0xFF8C9EC4) else MiuixTheme.colorScheme.onSurfaceVariantSummary,
                )
            }
        }

        // Layer 3: Scrollable Cards gliding smoothly over the collapsing Hero
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = bottomPadding + 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                Spacer(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((heroHeight - 12.dp).coerceAtLeast(360.dp)),
                )
            }

            // Device & OS Card
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    insideMargin = PaddingValues(18.dp),
                    colors = CardDefaults.defaultColors(),
                ) {
                    Text(
                        text = runtimeInfo.deviceModel,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Normal,
                        color = MiuixTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    InfoRow(title = runtimeInfo.deviceModel, subtitle = strings.aboutDeviceLabel)
                    Spacer(modifier = Modifier.height(10.dp))
                    InfoRow(title = runtimeInfo.androidVersion, subtitle = strings.aboutAndroidLabel)
                    Spacer(modifier = Modifier.height(10.dp))
                    InfoRow(title = runtimeInfo.osVersion, subtitle = strings.aboutOsLabel)
                    Spacer(modifier = Modifier.height(10.dp))
                    InfoRow(
                        title = if (service == null) {
                            strings.valueNotConnected
                        } else {
                            SystemInfo.formatFrameworkLabel(service, strings.valueUnknown)
                        },
                        subtitle = strings.aboutFrameworkLabel,
                    )
                }
            }

            // Author Card with bundled real GitHub avatar
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    onClick = { SystemInfo.openUrl(context, Prefs.GITHUB_AUTHOR_URL) },
                    insideMargin = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    colors = CardDefaults.defaultColors(),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.avatar_author),
                            contentDescription = "William Goh",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .border(
                                    width = 1.dp,
                                    color = if (isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f),
                                    shape = CircleShape,
                                ),
                        )
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(horizontal = 14.dp),
                        ) {
                            Text(
                                text = "William Goh",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Normal,
                                color = MiuixTheme.colorScheme.onSurface,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "@DiEr-TouShou",
                                fontSize = 13.sp,
                                color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                            )
                        }
                        Icon(
                            imageVector = MiuixIcons.ChevronForward,
                            contentDescription = null,
                            tint = MiuixTheme.colorScheme.onSurfaceVariantActions,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }

            // Legal & Agreements Card
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SmallTitle(text = strings.aboutLegalSection)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.defaultColors(),
                    ) {
                        ArrowPreference(
                            title = strings.aboutEulaTitle,
                            summary = strings.aboutEulaSummary,
                            onClick = { licenseOnly = false; showEulaDialog = true },
                        )
                        HorizontalDivider()
                        ArrowPreference(
                            title = strings.aboutPrivacyTitle,
                            summary = strings.aboutPrivacySummary,
                            onClick = { showPrivacyDialog = true },
                        )
                        HorizontalDivider()
                        ArrowPreference(
                            title = strings.aboutLicenseTitle,
                            summary = strings.aboutLicenseSummary,
                            onClick = { licenseOnly = true; showEulaDialog = true },
                        )
                    }
                }
            }

            // Repository & Credits Card
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    SmallTitle(text = strings.aboutOtherSection)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.defaultColors(),
                    ) {
                        ArrowPreference(
                            title = strings.aboutRepoTitle,
                            summary = strings.aboutRepoSummary,
                            onClick = { SystemInfo.openUrl(context, Prefs.GITHUB_REPO_URL) },
                        )
                        HorizontalDivider()
                        ArrowPreference(
                            title = strings.aboutCreditsTitle,
                            summary = strings.aboutCreditsSummary,
                            onClick = { showCreditsDialog = true },
                        )
                    }
                }
            }

            // Footer
            item {
                Text(
                    text = strings.aboutFooter,
                    fontSize = 12.sp,
                    color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 6.dp, bottom = 8.dp, start = 16.dp, end = 16.dp),
                )
            }
        }

        // Layer 4: Subtle status bar scrim fading in when scrolled past Hero
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsTopHeight(WindowInsets.statusBars)
                .graphicsLayer {
                    val scrollPx = if (listState.firstVisibleItemIndex == 0) {
                        listState.firstVisibleItemScrollOffset.toFloat().coerceAtLeast(0f)
                    } else {
                        collapseRangePx * 2f
                    }
                    val progress = (scrollPx / collapseRangePx).coerceIn(0f, 1f)
                    alpha = ((progress - 0.55f) / 0.45f).coerceIn(0f, 1f)
                }
                .background(MiuixTheme.colorScheme.surface),
        )
    }

    // EULA Dialog
    OverlayDialog(
        show = showEulaDialog,
        title = if (licenseOnly) strings.aboutLicenseTitle else strings.aboutEulaTitle,
        onDismissRequest = { showEulaDialog = false },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 380.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Text(
                    text = if (licenseOnly) {
                        remember { androidx.compose.ui.text.AnnotatedString(
                            context.assets.open("LICENSE").bufferedReader().use { it.readText() }
                        ) }
                    } else eulaAnnotated,
                    fontSize = 12.sp,
                    lineHeight = 18.sp,
                    color = MiuixTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            TextButton(
                text = strings.dialogClose,
                onClick = { showEulaDialog = false },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColorsPrimary(),
            )
        }
    }

    // Privacy Dialog
    OverlayDialog(
        show = showPrivacyDialog,
        title = strings.aboutPrivacyTitle,
        onDismissRequest = { showPrivacyDialog = false },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = strings.aboutPrivacyDialogBody,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = MiuixTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(14.dp))
            TextButton(
                text = strings.dialogClose,
                onClick = { showPrivacyDialog = false },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColorsPrimary(),
            )
        }
    }

    // Credits Dialog
    OverlayDialog(
        show = showCreditsDialog,
        title = strings.aboutCreditsTitle,
        onDismissRequest = { showCreditsDialog = false },
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = strings.aboutCreditsDialogBody,
                fontSize = 13.sp,
                lineHeight = 20.sp,
                color = MiuixTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(14.dp))
            TextButton(
                text = strings.dialogClose,
                onClick = { showCreditsDialog = false },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.textButtonColorsPrimary(),
            )
        }
    }
}

@Composable
private fun InfoRow(title: String, subtitle: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Normal,
            color = MiuixTheme.colorScheme.onSurface,
        )
        Text(
            text = subtitle,
            fontSize = 12.sp,
            color = MiuixTheme.colorScheme.onSurfaceVariantSummary,
        )
    }
}
