# End-User License Agreement (EULA) / User Notice & Disclaimer

**Language / 语言**: [简体中文](../../EULA.md) | [繁體中文](./EULA.zh-TW.md) | English | [日本語](./EULA.ja.md) | [한국어](./EULA.ko.md)

**Software**: MiuiHomeStaticIcons  
**Open-Source License**: GNU General Public License v3.0 ([GPL-3.0](../../LICENSE))  
**Last Updated**: December 11, 2026

> **Relationship to the Open-Source License**: This software is released as open-source software under the **GNU General Public License v3.0 (GPL-3.0)**, whose full text is located in [LICENSE](../../LICENSE) at the repository root. Consistent with Section 7 of the GPL-3.0, this document (which serves as a user notice, privacy statement, and risk disclaimer) **does not restrict, diminish, or impose any further restriction incompatible with the freedoms granted by the GPL-3.0**. In the event of any conflict between this document and [LICENSE](../../LICENSE), **the GPL-3.0 terms shall prevail**.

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

## 2. Open-Source License (GPL-3.0) & Redistribution Obligations

1. **Freedoms Granted**: Under [LICENSE](../../LICENSE) (GPL-3.0), you are free to run the program for any purpose, study and modify its source code, and redistribute verbatim or modified copies or derivative works (for commercial or non-commercial purposes).
2. **Conditions on Redistribution & Derivative Works**: Whenever you convey, modify, or publish works based on this software, you must comply strictly with the GPL-3.0, including without limitation:
   - Keeping intact all copyright notices, the GPL-3.0 license text, and all warranty disclaimers;
   - Carrying prominent notices in modified source files stating that you changed them and giving a relevant date (GPL-3.0 Section 5(a));
   - Licensing the entire derivative work as a whole under **GPL-3.0** and providing the complete machine-readable Corresponding Source as required;
   - Pursuant to GPL-3.0 Sections 7(c) and 7(e), refraining from misrepresenting the origin of modified versions, claiming official endorsement by the original author or Xiaomi, or using unauthorized trademarks or trade names.

---

## 3. Privacy & Data Statement

1. **Zero Permissions & Offline Operation**: This software declares no network permission (`INTERNET`) and no sensitive system permissions. It operates completely offline, contains no advertisements or analytics/telemetry SDKs, and does not collect, store, upload, or share any personal information, device identifiers, or usage history with any third party.
2. **Local-Only Configuration & Diagnostic Logs**:
   - Toggle states and target icon resolution settings are stored solely on your device via `SharedPreferences` (exposed locally to the hooked launcher process via LSPosed `New XSharedPreferences`);
   - Minimal startup status messages and exception stack traces may be written locally to LSPosed / Xposed logs for troubleshooting only and are never transmitted externally.

---

## 4. Risk Notice, Disclaimer of Warranty & Limitation of Liability (GPL-3.0 Sections 15–17)

1. **Inherent Environment Risks**: Deploying and activating this module generally requires unlocking the bootloader, obtaining Root access, and running an LSPosed / Xposed framework. Such system modifications may void device warranty, trigger security or integrity checks in banking/payment apps, or affect OTA updates. You evaluate and assume all such risks.
2. **Compatibility & Launcher Stability Risks**: This module relies on internal classes and method signatures of `com.miui.home`. HyperOS firmware updates, launcher updates, or third-party icon packs/themes may break compatibility or cause blurry icons, misaligned graphics, broken dynamic icons, launcher crashes (FC), or crash loops. If issues occur, disable or uninstall the module in LSPosed Manager and force-stop the launcher or reboot the device (using safe mode to disable LSPosed modules if necessary).
3. **Disclaimer of Warranty ("AS IS")**: TO THE EXTENT PERMITTED BY APPLICABLE LAW, THIS SOFTWARE IS PROVIDED **"AS IS"** WITHOUT WARRANTY OF ANY KIND, EITHER EXPRESSED OR IMPLIED, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED WARRANTIES OF MERCHANTABILITY, FITNESS FOR A PARTICULAR PURPOSE, SPECIFIC MEMORY SAVINGS, CONTINUED COMPATIBILITY, OR ERROR-FREE OPERATION (see GPL-3.0 Section 15).
4. **Limitation of Liability**: IN NO EVENT UNLESS REQUIRED BY APPLICABLE LAW OR AGREED TO IN WRITING WILL ANY COPYRIGHT HOLDER OR CONTRIBUTOR BE LIABLE TO YOU FOR ANY DIRECT, INDIRECT, GENERAL, SPECIAL, INCIDENTAL, OR CONSEQUENTIAL DAMAGES (INCLUDING LOSS OF DATA, SYSTEM INSTABILITY, DEVICE DAMAGE, WARRANTY LOSS, OR RESTRICTIONS ON THIRD-PARTY SERVICES) ARISING OUT OF THE USE OR INABILITY TO USE THIS SOFTWARE (see GPL-3.0 Section 16).

---

## 5. Version Changes, Revisions & Termination

1. **Incompatible Updates & Package Name Migration**: The developer reserves the right to modify features or architecture in future releases. **Starting from `v1.0.2`, the application package name will change**, meaning direct in-place upgrades from older builds (`io.local.miuihomestaticicons`) will not be possible; users must uninstall the old package before installing the new version and re-enable it in LSPosed.
2. **Revisions to This Document**: This notice may be updated alongside new releases in the repository or within the app. Updates apply prospectively only and never revoke or restrict GPL-3.0 rights already granted for previously obtained versions.
3. **Termination**: Under GPL-3.0 Section 8, any propagation or modification in violation of the GPL-3.0 automatically terminates your rights under the GPL-3.0 and this notice (without terminating the licenses of compliant downstream recipients). As an end user, you may stop using the software at any time by disabling and uninstalling it.
