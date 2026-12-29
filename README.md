# MiuiHomeStaticIcons（桌面图标轻量化）

**语言 / Language**: 简体中文 | [繁體中文](./docs/readme/README.zh-TW.md) | [English](./docs/readme/README.en.md) | [日本語](./docs/readme/README.ja.md) | [한국어](./docs/readme/README.ko.md)

一个极简、无联网、零权限的 **Modern `libxposed` (API 101/102)** 模块与 Miuix 应用，用于选择性禁用 HyperOS 系统桌面（`com.miui.home`）的 `LayerAdaptiveIconDrawable` 动态分层缓存，将普通自适应图标光栅化为单张静态 `BitmapDrawable` 并限制超大图标尺寸，大幅降低系统桌面常驻内存占用。

> 自 v1.0.3 起，本项目的原创部分采用 MITNC-1.1，源码可见，不属于 OSI 认可的开源软件。 此前依据 GPL-3.0 发布的版本继续适用 GPL-3.0，已授予的权利不受本次变更影响。

> ⚠️ **v1.0.2 重大变更提示**：
> 1. **包名已变更**：自 `v1.0.2` 起，包名由 `io.local.miuihomestaticicons` 变更为 **`io.github.diertoushou.miuihomestaticicons`**。从 `v1.0.1` 或更早版本升级时**无法覆盖安装**，请先卸载旧版并在 LSPosed 管理器中重新勾选启用新模块；
> 2. **运行环境要求**：本版已全面迁移至纯 **Modern `libxposed` API（`minApiVersion=101`, `targetApiVersion=102`）**，需配合现代 LSPosed v2.x+ 等支持 libxposed 101+ 的框架使用，彻底消除旧版 API 废弃警告。

## 实测对比（Xiaomi 17 Pro Max / HyperOS 3 / `com.miui.home 7.50.06.2581` / LSPosed 2.2.1 API 102）

关闭模块与开启模块（`180 px`）同机实测对比（`1 MiB = 1,024 KiB`，`1 MB = 1,000,000 B`）：

| 指标 | 关闭模块 (`PID 28969`, 5m12s) | 开启模块 (`PID 14842`, `180 px`) | 变化 |
| :--- | :--- | :--- | :--- |
| `Bitmap (malloced)` 数量 | `1,903` 张 | `576` 张 | **-1,327 张 (-69.7%)** |
| `Bitmap (malloced)` 占用 | `441,792 KiB`（431.44 MiB / 452.40 MB） | `77,831 KiB`（76.01 MiB / 79.70 MB） | **-355.43 MiB (-82.4%)** |
| Native Heap 已分配 | `612,189 KiB`（597.84 MiB / 626.88 MB） | `173,534 KiB`（169.47 MiB / 177.70 MB） | **-428.37 MiB (-71.7%)** |
| `Graphics`（含 `EGL mtrack`） | `63,822 KiB`（62.33 MiB / 65.35 MB） | `39,972 KiB`（39.04 MiB / 40.93 MB） | **-23.29 MiB (-37.4%)** |
| `TOTAL SWAP PSS` | `331,006 KiB`（323.25 MiB / 338.95 MB） | `121,966 KiB`（119.11 MiB / 124.89 MB） | **-204.14 MiB (-63.2%)** |
| `TOTAL PSS` | `636,336 KiB`（621.42 MiB / 651.61 MB） | `471,878 KiB`（460.82 MiB / 483.20 MB） | **-160.60 MiB (-25.8%)** |

> 普通桌面图标已转为静态 `android.graphics.drawable.BitmapDrawable`，同时完整保留系统时钟、日历、天气及 MAML 等动态图标。

## v1.0.3 主要特性与界面

- **Miuix 原生质感 3 Tab 界面**（基于 `compose-miuix-ui/miuix`）：
  - **主页**：Bento 双栏激活状态/分辨率/生效规则数总览、Modern LSPosed 连接与作用域申请横幅、系统/框架/桌面版本信息与快捷重启入口；
  - **设置**：通过 `libxposed` `RemotePreferences` 实时同步 5 项 Hook 开关（总开关关闭时自动禁用子选项）、目标分辨率（`180 px` / `192 px` / `216 px`）、重启桌面确认弹窗（防误触）与恢复默认；
  - **关于**：约 2/3 屏幕高度视差折叠 Hero 展示区、设备与框架信息、作者卡片、应用内完整 EULA / 隐私声明 / 开源致谢弹窗。
- **多语言与深色主题**：内置 **简体中文 / 繁體中文 / English / 日本語 / 한국어** 5 种界面与 EULA 语言即时切换，支持跟随系统 / 浅色 / OLED 纯黑深色主题。
- 请阅读并同意更新后的 MITNC-1.1 许可条款与风险提示。
- **全新图标**：居中 2×2 圆角桌面网格 + 右下角极简指针的 HyperOS 矢量 Adaptive Icon（含 Android 13+ 单色主题图标）。

## 使用方法

1. 从 [Releases](https://github.com/DiEr-TouShou/MiuiHomeStaticIcons/releases) 下载并安装 `MiuiHomeStaticIcons.apk`（若曾安装 `v1.0.1` 或 `v1.0.2-alpha.1`，请先卸载旧包 `io.local.miuihomestaticicons`）；
2. 打开本应用，阅读并同意首次启动协议；
3. 在 **LSPosed 管理器** → 模块 → 启用 **「桌面图标轻量化」**（确认作用域已勾选 **系统桌面 (`com.miui.home`)**）；
4. 返回应用主页确认显示「已激活」与框架版本，按需在「设置」中调整开关后，点击右上角或底部 **「立即重启系统桌面使配置生效」** 并确认即可生效。

## 本地编译

需要 **JDK 21 LTS**、**Android SDK（Platform 37.2 + Build-Tools 37.0.0）** 与网络拉取 Maven 依赖：

```powershell
.\gradlew.bat :app:assembleRelease
```

产物输出至 `app/build/outputs/apk/release/app-release.apk`。

## 许可与用户协议

- 源码可见许可 · [MIT + No Capture License (MITNC-1.1)](./LICENSE)
- 自 v1.0.3 起，本项目的原创部分采用 MITNC-1.1，源码可见，不属于 OSI 认可的开源软件。
- 此前依据 GPL-3.0 发布的版本继续适用 GPL-3.0，已授予的权利不受本次变更影响。
- 最终用户许可协议 / 使用须知与免责声明：
  - [简体中文 (EULA.md)](./EULA.md)
  - [繁體中文 (EULA.zh-TW.md)](./docs/eula/EULA.zh-TW.md)
  - [English (EULA.en.md)](./docs/eula/EULA.en.md)
  - [日本語 (EULA.ja.md)](./docs/eula/EULA.ja.md)
  - [한국어 (EULA.ko.md)](./docs/eula/EULA.ko.md)
