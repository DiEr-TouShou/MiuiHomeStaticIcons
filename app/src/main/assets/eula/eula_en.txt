# End-User License Agreement (EULA) / User Notice & Disclaimer

**Language / 语言**: [简体中文](../../EULA.md) | [繁體中文](./EULA.zh-TW.md) | English | [日本語](./EULA.ja.md) | [한국어](./EULA.ko.md)

**Software**: MiuiHomeStaticIcons  
Source-available license · [MIT + No Capture License (MITNC-1.1)](../../LICENSE)

**v1.0.3 · 2026-12-29**

> **MITNC-1.1** — Starting with v1.0.3, the project's original work is source-available under MITNC-1.1. This license is not OSI-approved. Versions released under GPL-3.0 remain under GPL-3.0. This change preserves all rights already granted.

Please read this document carefully before installing, enabling in the LSPosed / Xposed framework, or otherwise using, modifying, or distributing this software. By continuing to use or activate this software, you acknowledge that you understand its runtime behavior and associated risks.

---

## 1. Nature of the Software & Actual Behavior

1. **Independent Third-Party Utility**: This software is an independent third-party LSPosed / Xposed module maintained by an individual developer. It is not affiliated with, endorsed by, sponsored by, or officially authorized by Xiaomi Corporation, MIUI, HyperOS, or the LSPosed team. All third-party trademarks, system names, and application icon assets belong to their respective owners.
2. **In-Memory Runtime Hooking**: Only while the target process (Xiaomi HyperOS Launcher, `com.miui.home`) is running, this module uses Xposed APIs to selectively hook `getLayerAdaptiveDrawable` and `getActivityIcon` in `com.miui.home.icon.IconProvider` to perform local rendering optimizations:
   - Selectively disabling `LayerAdaptiveIconDrawable` layered dynamic caches for standard icons;
   - Rasterizing standard `AdaptiveIconDrawable` icons into single-layer static `BitmapDrawable` images in memory;
   - Downscaling oversized static `BitmapDrawable` icons to the user-selected target resolution;
   - Preserving dynamic icons (such as system Clock, Calendar, Weather, and MAML/Fancy drawables) when the corresponding option is enabled.
3. **Non-Persistent Modifications**: This software does not modify system partitions (e.g., `/system`, `/product`) or any third-party APK files on disk. Disabling or uninstalling the module in LSPosed Manager and restarting the launcher completely restores native behavior.
4. **Optional Root Action**: The configuration UI operates without Root access. Only when you explicitly tap the button to restart the launcher (`am force-stop com.miui.home`) does the app request Root (`su`) privileges to force-stop `com.miui.home` and rebuild the icon cache. Without Root, you can still force-stop the system launcher manually in Android Settings.

---

## 2. License and redistribution

1. Unless excluded under Section 2, you may use, modify, distribute and sell the software subject to the license conditions.
2. Keep the copyright notice, full license, SPDX identifier and designated attribution and rights information with every copy or substantial portion. Redistributed Covered Artifacts remain subject to this license.
3. Third-party components retain their own licenses. The license text controls in case of conflict with this summary.

---

## 3. Privacy & Data Statement

1. **Zero Permissions & Offline Operation**: This software declares no network permission (`INTERNET`) and no sensitive system permissions. It operates completely offline, contains no advertisements or analytics/telemetry SDKs, and does not collect, store, upload, or share any personal information, device identifiers, or usage history with any third party.
2. **Local-Only Configuration & Diagnostic Logs**:
   - Toggle states and target icon resolution settings are stored solely on your device via `SharedPreferences` (exposed locally to the hooked launcher process via LSPosed `New XSharedPreferences`);
   - Minimal startup status messages and exception stack traces may be written locally to LSPosed / Xposed logs for troubleshooting only and are never transmitted externally.

---

## 4. Risks, warranty and liability

1. **Inherent Environment Risks**: Deploying and activating this module generally requires unlocking the bootloader, obtaining Root access, and running an LSPosed / Xposed framework. Such system modifications may void device warranty, trigger security or integrity checks in banking/payment apps, or affect OTA updates. You evaluate and assume all such risks.
2. **Compatibility & Launcher Stability Risks**: This module relies on internal classes and method signatures of `com.miui.home`. HyperOS firmware updates, launcher updates, or third-party icon packs/themes may break compatibility or cause blurry icons, misaligned graphics, broken dynamic icons, launcher crashes (FC), or crash loops. If issues occur, disable or uninstall the module in LSPosed Manager and force-stop the launcher or reboot the device (using safe mode to disable LSPosed modules if necessary).
3. To the extent permitted by law, the software is provided as is without warranty. The authors and copyright holders disclaim liability arising from its use under Section 3.

---

## 5. Version Changes, Revisions & Termination

1. You can install v1.0.3 over v1.0.2 with the same signing key. Only users of the legacy package io.local.miuihomestaticicons need to uninstall it and enable the new module in LSPosed.
2. Versions released under GPL-3.0 remain under GPL-3.0. This change preserves all rights already granted.
3. Section 2(e) governs termination and reinstatement. You may disable and uninstall the module at any time.
