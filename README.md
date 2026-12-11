# MiuiHomeStaticIcons（桌面图标轻量化）

一个极简、无联网、无额外权限的 LSPosed 模块，用于禁用 HyperOS 系统桌面（`com.miui.home`）的 `LayerAdaptiveIconDrawable` 动态分层缓存，并将自适应图标光栅化为单张静态 `BitmapDrawable`（同时限制超大图标尺寸），大幅降低系统桌面常驻内存占用。

## 实测对比（Xiaomi 17 Pro Max / HyperOS 3 / `com.miui.home 7.50.06.2581`）

| 指标 | 优化前 (`PID 6460`, 3m18s) | 优化后 (`PID 920`, 3m52s, `180px`) | 变化 |
| :--- | :--- | :--- | :--- |
| `Bitmap (malloced)` 数量 | `2,710` 张 | `682` 张 | **-2,028 张 (-74.8%)** |
| `Bitmap (malloced)` 占用 | `656,938 KiB`（641.54 MiB / 672.70 MB） | `105,120 KiB`（102.66 MiB / 107.64 MB） | **-538.88 MiB (-84.0%)** |
| Native Heap 已分配 | `865,627 KiB`（845.34 MiB / 886.40 MB） | `236,441 KiB`（230.90 MiB / 242.12 MB） | **-614.44 MiB (-72.7%)** |
| `SwapPSS` | `525,210 KiB`（512.90 MiB / 537.82 MB） | `104,113 KiB`（101.67 MiB / 106.61 MB） | **-411.23 MiB (-80.2%)** |
| `TOTAL PSS` | `799,639 KiB`（780.90 MiB / 818.83 MB） | `547,249 KiB`（534.42 MiB / 560.38 MB） | **-246.48 MiB (-30.8%)** |

> 桌面图标渲染类型已全部由 `LayerAdaptiveIconDrawable` 转为 `android.graphics.drawable.BitmapDrawable`（94/94 桌面可见图标）。

## 应用内开关

通过 LSPosed `New XSharedPreferences` 实时同步配置：

- **总开关：启用模块**（默认开）
- **禁用动态分层图标 (`LayerAdaptive`)**：拦截 `LayerAdaptiveIconDrawableUtils.isSupport()`（默认开）
- **压平自适应图标为单张静态图**：拦截 `IconProvider.getActivityIcon()` 并单层光栅化（默认开）
- **缩放超大静态图标**：限制超过目标尺寸的 `BitmapDrawable`（默认开）
- **保留动态时钟 / 日历 / 天气图标**：跳过 MAML 动态图标与系统时钟/日历/天气（默认开）
- **目标图标分辨率**：`180 px`（默认推荐）/ `192 px` / `216 px`
- 内置 **「立即重启系统桌面使配置生效」**（需授予 Root）与 **「恢复默认设置」** 按钮

## 使用方法

1. 安装 [Releases](../../releases) 中的 `MiuiHomeStaticIcons.apk`；
2. 在 **LSPosed 管理器** → 模块 → 启用 **「桌面图标轻量化」**，确认勾选作用域 **系统桌面 (`com.miui.home`)**；
3. 打开 **「桌面图标轻量化」** App，确认顶部显示「LSPosed New XSharedPreferences 已就绪」，按需调整开关后点击 **「立即重启系统桌面使配置生效」**（或手动强停系统桌面）。

## 本地编译

需要 JDK 11+ 与 Android SDK（Platform 34 + Build-Tools 35.0.0）：

```powershell
pwsh -File build.ps1
```

产物输出至 `build/MiuiHomeStaticIcons.apk`。
