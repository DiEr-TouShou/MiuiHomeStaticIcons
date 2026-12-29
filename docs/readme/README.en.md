# MiuiHomeStaticIcons

**Language / 语言**: [简体中文](../../README.md) | [繁體中文](./README.zh-TW.md) | English | [日本語](./README.ja.md) | [한국어](./README.ko.md)

A minimalist, offline, zero-permission **Modern `libxposed` (API 101/102)** module and Miuix app that selectively disables `LayerAdaptiveIconDrawable` dynamic layer caching in HyperOS System Launcher (`com.miui.home`), rasterizes regular adaptive icons into single static `BitmapDrawable` instances, and caps oversized icon dimensions to significantly reduce launcher resident memory footprint.

> Starting with v1.0.3, the project's original work is source-available under MITNC-1.1. This license is not OSI-approved. Versions released under GPL-3.0 remain under GPL-3.0. This change preserves all rights already granted.

> ⚠️ **v1.0.2 Breaking Changes**:
> 1. **Package Name Changed**: Starting with `v1.0.2`, the package name has changed from `io.local.miuihomestaticicons` to **`io.github.diertoushou.miuihomestaticicons`**. Direct in-place upgrades from `v1.0.1` or earlier are **not possible**; uninstall the old version first, then re-enable the new module in LSPosed Manager.
> 2. **Runtime Requirement**: This release has fully migrated to the pure **Modern `libxposed` API (`minApiVersion=101`, `targetApiVersion=102`)** and requires a modern framework supporting libxposed 101+ (such as LSPosed v2.x+), eliminating deprecated legacy API warnings.

## Benchmark Results (Xiaomi 17 Pro Max / HyperOS 3 / `com.miui.home 7.50.06.2581` / LSPosed 2.2.1 API 102)

On-device comparison with the module disabled vs. enabled (`180 px`), distinguishing binary (`1 MiB = 1,024 KiB`) and decimal (`1 MB = 1,000,000 B`) units:

| Metric | Module OFF (`PID 28969`, 5m12s) | Module ON (`PID 14842`, `180 px`) | Delta |
| :--- | :--- | :--- | :--- |
| `Bitmap (malloced)` Count | `1,903` | `576` | **-1,327 (-69.7%)** |
| `Bitmap (malloced)` Memory | `441,792 KiB` (431.44 MiB / 452.40 MB) | `77,831 KiB` (76.01 MiB / 79.70 MB) | **-355.43 MiB (-82.4%)** |
| Native Heap Allocated | `612,189 KiB` (597.84 MiB / 626.88 MB) | `173,534 KiB` (169.47 MiB / 177.70 MB) | **-428.37 MiB (-71.7%)** |
| `Graphics` (incl. `EGL mtrack`) | `63,822 KiB` (62.33 MiB / 65.35 MB) | `39,972 KiB` (39.04 MiB / 40.93 MB) | **-23.29 MiB (-37.4%)** |
| `TOTAL SWAP PSS` | `331,006 KiB` (323.25 MiB / 338.95 MB) | `121,966 KiB` (119.11 MiB / 124.89 MB) | **-204.14 MiB (-63.2%)** |
| `TOTAL PSS` | `636,336 KiB` (621.42 MiB / 651.61 MB) | `471,878 KiB` (460.82 MiB / 483.20 MB) | **-160.60 MiB (-25.8%)** |

> Regular launcher icons are converted to static `android.graphics.drawable.BitmapDrawable` instances, while dynamic system icons such as Clock, Calendar, Weather, and MAML icons remain fully intact.

## v1.0.3 Highlights & UI

- **Native Miuix 3-Tab Interface** (built with `compose-miuix-ui/miuix`):
  - **Home**: Two-column Bento overview (activation status, target resolution, active hook count), Modern LSPosed connection & scope request banner, OS/framework/launcher metadata, and quick launcher restart action;
  - **Settings**: Real-time `libxposed` `RemotePreferences` sync for 5 hook toggles (sub-toggles auto-disable when the master switch is off), target icon resolution (`180 px` / `192 px` / `216 px`), confirmation dialog before restarting the launcher, and reset-to-defaults;
  - **About**: ~2/3-screen-height parallax collapsing Hero header, device & framework details, author card, and in-app dialogs for the full EULA, Privacy Notice, and Open-Source Acknowledgments.
- **Multilingual & Dark Theme**: Instant switching across **简体中文 / 繁體中文 / English / 日本語 / 한국어** for both UI and EULA, with Follow System, Light, and OLED Pure Black Dark theme options.
- Read and accept the updated MITNC-1.1 terms and risk notice to continue.
- **Redesigned App Icon**: HyperOS vector Adaptive Icon featuring a centered 2×2 rounded launcher grid and a minimalist pointer at the bottom-right corner (including Android 13+ monochrome themed icon support).

## Usage

1. Download and install `MiuiHomeStaticIcons.apk` from [Releases](https://github.com/DiEr-TouShou/MiuiHomeStaticIcons/releases) (if you previously installed `v1.0.1` or `v1.0.2-alpha.1`, uninstall the legacy package `io.local.miuihomestaticicons` first);
2. Open the app, read, and accept the first-launch EULA;
3. In **LSPosed Manager** → Modules → enable **MiuiHomeStaticIcons** and ensure **System Launcher (`com.miui.home`)** is checked in its scope;
4. Return to the Home tab to verify that the module shows as active along with the framework version, configure options under Settings as needed, and tap **"Restart System Launcher Now"** (top-right or bottom button) and confirm to apply changes.

## Local Build

Requires **JDK 21 LTS**, **Android SDK (Platform 37.2 + Build-Tools 37.0.0)**, and internet access to fetch Maven dependencies:

```powershell
.\gradlew.bat :app:assembleRelease
```

The signed/unsigned release output is generated at `app/build/outputs/apk/release/app-release.apk`.

## License and user agreement

- Source-available license · [MIT + No Capture License (MITNC-1.1)](../../LICENSE)
- Starting with v1.0.3, the project's original work is source-available under MITNC-1.1. This license is not OSI-approved.
- Versions released under GPL-3.0 remain under GPL-3.0. This change preserves all rights already granted.
- End-User License Agreement / User Notice & Disclaimer:
  - [简体中文 (EULA.md)](../../EULA.md)
  - [繁體中文 (EULA.zh-TW.md)](../eula/EULA.zh-TW.md)
  - [English (EULA.en.md)](../eula/EULA.en.md)
  - [日本語 (EULA.ja.md)](../eula/EULA.ja.md)
  - [한국어 (EULA.ko.md)](../eula/EULA.ko.md)
