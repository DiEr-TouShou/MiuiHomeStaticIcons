# MiuiHomeStaticIcons（桌面图标轻量化）

一个极简、无联网、无额外权限的 LSPosed 模块，用于禁用 HyperOS 系统桌面（`com.miui.home`）的 `LayerAdaptiveIconDrawable` 动态分层缓存，并将自适应图标光栅化为单张静态 `BitmapDrawable`（同时限制超大图标尺寸），大幅降低系统桌面常驻内存占用。

> ⚠️ **重要提示：自 `v1.0.2` 起，应用包名将更改。** 升级至 `v1.0.2` 及后续版本时无法直接覆盖安装，请先卸载旧版（`io.local.miuihomestaticicons`）后再安装新版并在 LSPosed 中重新勾选激活。

## 实测对比（Xiaomi 17 Pro Max / HyperOS 3 / `com.miui.home 7.50.06.2581`）

| 指标 | 优化前 (`PID 6460`, 3m18s) | 优化后 v1.0.1 (`PID 31378`, 稳态, `180px`) | 变化 |
| :--- | :--- | :--- | :--- |
| `Bitmap (malloced)` 数量 | `2,710` 张 | `580` 张 | **-2,130 张 (-78.6%)** |
| `Bitmap (malloced)` 占用 | `656,938 KiB`（641.54 MiB / 672.70 MB） | `78,224 KiB`（76.39 MiB / 80.10 MB） | **-565.15 MiB (-88.1%)** |
| Native Heap 已分配 | `865,627 KiB`（845.34 MiB / 886.40 MB） | `159,890 KiB`（156.14 MiB / 163.73 MB） | **-689.20 MiB (-81.5%)** |
| `SwapPSS` | `525,210 KiB`（512.90 MiB / 537.82 MB） | `72 KiB`（0.07 MiB / 0.07 MB） | **-512.83 MiB (-99.99%)** |
| `TOTAL PSS` | `799,639 KiB`（780.90 MiB / 818.83 MB） | `411,235 KiB`（401.60 MiB / 421.10 MB） | **-379.30 MiB (-48.6%)** |

> 普通桌面图标已转为静态 `android.graphics.drawable.BitmapDrawable`，同时完整保留系统时钟、日历与天气等动态图标。

## 应用内开关

通过 LSPosed `New XSharedPreferences` 实时同步配置：

- **总开关：启用模块**（默认开；关闭后下方子开关与分辨率选项会自动禁用）
- **禁用动态分层图标 (`LayerAdaptive`)**：选择性拦截 `IconProvider.getLayerAdaptiveDrawable()`，放行动态图标（默认开）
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

## 开源协议与用户协议

- 开源许可证：[GNU General Public License v3.0 (GPL-3.0)](./LICENSE)
- 最终用户许可协议 / 使用须知与免责声明：[EULA.md](./EULA.md)

