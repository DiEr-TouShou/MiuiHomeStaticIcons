# MiuiHomeStaticIcons（桌面圖示輕量化）

**語言 / Language**: [简体中文](../../README.md) | 繁體中文 | [English](./README.en.md) | [日本語](./README.ja.md) | [한국어](./README.ko.md)

一個極簡、無連網、零權限的 **Modern `libxposed` (API 101/102)** 模組與 Miuix 應用程式，用於選擇性停用 HyperOS 系統桌面（`com.miui.home`）的 `LayerAdaptiveIconDrawable` 動態分層快取，將一般自適應圖示點陣化為單張靜態 `BitmapDrawable` 並限制超大圖示尺寸，大幅降低系統桌面常駐記憶體佔用。

> 自 v1.0.3 起，本專案的原創部分採用 MITNC-1.1，原始碼可見，不屬於 OSI 認可的開放原始碼軟體。 先前依 GPL-3.0 發布的版本繼續適用 GPL-3.0，已授予的權利不受此次變更影響。

> ⚠️ **v1.0.2 重大變更提示**：
> 1. **套件名稱已變更**：自 `v1.0.2` 起，套件名稱由 `io.local.miuihomestaticicons` 變更為 **`io.github.diertoushou.miuihomestaticicons`**。從 `v1.0.1` 或更早版本升級時**無法覆蓋安裝**，請先解除安裝舊版並在 LSPosed 管理器中重新勾選啟用新模組；
> 2. **執行環境需求**：本版已全面遷移至純 **Modern `libxposed` API（`minApiVersion=101`, `targetApiVersion=102`）**，需搭配現代 LSPosed v2.x+ 等支援 libxposed 101+ 的框架使用，徹底消除舊版 API 棄用警告。

## 實測對比（Xiaomi 17 Pro Max / HyperOS 3 / `com.miui.home 7.50.06.2581` / LSPosed 2.2.1 API 102）

停用模組與啟用模組（`180 px`）同機實測對比（`1 MiB = 1,024 KiB`，`1 MB = 1,000,000 B`）：

| 指標 | 停用模組 (`PID 28969`, 5m12s) | 啟用模組 (`PID 14842`, `180 px`) | 變化 |
| :--- | :--- | :--- | :--- |
| `Bitmap (malloced)` 數量 | `1,903` 張 | `576` 張 | **-1,327 張 (-69.7%)** |
| `Bitmap (malloced)` 佔用 | `441,792 KiB`（431.44 MiB / 452.40 MB） | `77,831 KiB`（76.01 MiB / 79.70 MB） | **-355.43 MiB (-82.4%)** |
| Native Heap 已分配 | `612,189 KiB`（597.84 MiB / 626.88 MB） | `173,534 KiB`（169.47 MiB / 177.70 MB） | **-428.37 MiB (-71.7%)** |
| `Graphics`（含 `EGL mtrack`） | `63,822 KiB`（62.33 MiB / 65.35 MB） | `39,972 KiB`（39.04 MiB / 40.93 MB） | **-23.29 MiB (-37.4%)** |
| `TOTAL SWAP PSS` | `331,006 KiB`（323.25 MiB / 338.95 MB） | `121,966 KiB`（119.11 MiB / 124.89 MB） | **-204.14 MiB (-63.2%)** |
| `TOTAL PSS` | `636,336 KiB`（621.42 MiB / 651.61 MB） | `471,878 KiB`（460.82 MiB / 483.20 MB） | **-160.60 MiB (-25.8%)** |

> 一般桌面圖示已轉為靜態 `android.graphics.drawable.BitmapDrawable`，同時完整保留系統時鐘、日曆、天氣及 MAML 等動態圖示。

## v1.0.3 主要特性與介面

- **Miuix 原生質感 3 分頁介面**（基於 `compose-miuix-ui/miuix`）：
  - **主頁**：Bento 雙欄啟用狀態／解析度／生效規則數總覽、Modern LSPosed 連線與作用域申請橫幅、系統／框架／桌面版本資訊與快速重啟入口；
  - **設定**：透過 `libxposed` `RemotePreferences` 即時同步 5 項 Hook 開關（總開關關閉時自動停用子選項）、目標解析度（`180 px` / `192 px` / `216 px`）、重啟桌面確認對話方塊（防誤觸）與還原預設值；
  - **關於**：約 2/3 螢幕高度視差折疊 Hero 展示區、裝置與框架資訊、作者卡片、應用程式內完整 EULA／隱私權聲明／開源致謝彈窗。
- **多語言與深色主題**：內建 **简体中文 / 繁體中文 / English / 日本語 / 한국어** 5 種介面與 EULA 語言即時切換，支援跟隨系統／淺色／OLED 純黑深色主題。
- 請閱讀並同意更新後的 MITNC-1.1 授權條款與風險提示。
- **全新圖示**：置中 2×2 圓角桌面網格＋右下角極簡指標的 HyperOS 向量 Adaptive Icon（含 Android 13+ 單色主題圖示）。

## 使用方式

1. 從 [Releases](https://github.com/DiEr-TouShou/MiuiHomeStaticIcons/releases) 下載並安裝 `MiuiHomeStaticIcons.apk`（若曾安裝 `v1.0.1` 或 `v1.0.2-alpha.1`，請先解除安裝舊套件 `io.local.miuihomestaticicons`）；
2. 開啟本應用程式，閱讀並同意首次啟動協議；
3. 在 **LSPosed 管理器** → 模組 → 啟用 **「桌面圖示輕量化」**（確認作用域已勾選 **系統桌面 (`com.miui.home`)**）；
4. 返回應用程式主頁確認顯示「已啟用」與框架版本，依需求在「設定」中調整開關後，點擊右上角或底部 **「立即重新啟動系統桌面使設定生效」** 並確認即可生效。

## 本地編譯

需要 **JDK 21 LTS**、**Android SDK（Platform 37.2 + Build-Tools 37.0.0）** 與網路連線以擷取 Maven 相依套件：

```powershell
.\gradlew.bat :app:assembleRelease
```

編譯產物輸出至 `app/build/outputs/apk/release/app-release.apk`。

## 授權與使用者協議

- 原始碼可見授權 · [MIT + No Capture License (MITNC-1.1)](../../LICENSE)
- 自 v1.0.3 起，本專案的原創部分採用 MITNC-1.1，原始碼可見，不屬於 OSI 認可的開放原始碼軟體。
- 先前依 GPL-3.0 發布的版本繼續適用 GPL-3.0，已授予的權利不受此次變更影響。
- 最終使用者授權合約（EULA）／使用須知與免責聲明：
  - [简体中文 (EULA.md)](../../EULA.md)
  - [繁體中文 (EULA.zh-TW.md)](../eula/EULA.zh-TW.md)
  - [English (EULA.en.md)](../eula/EULA.en.md)
  - [日本語 (EULA.ja.md)](../eula/EULA.ja.md)
  - [한국어 (EULA.ko.md)](../eula/EULA.ko.md)
