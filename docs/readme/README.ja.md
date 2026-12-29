# MiuiHomeStaticIcons（ホームアイコン軽量化）

**言語 / Language**: [简体中文](../../README.md) | [繁體中文](./README.zh-TW.md) | [English](./README.en.md) | 日本語 | [한국어](./README.ko.md)

HyperOS システムランチャー（`com.miui.home`）の `LayerAdaptiveIconDrawable` 動的レイヤーキャッシュを選択的に無効化し、通常のアダプティブアイコンを単一の静的 `BitmapDrawable` へラスタライズして過大なアイコン解像度を制限することで、ランチャーの常駐メモリ消費を大幅に削減する、極小・オフライン・権限ゼロの **Modern `libxposed` (API 101/102)** モジュール兼 Miuix アプリです。

> v1.0.3 以降、本プロジェクトの独自部分は MITNC-1.1 に基づきソースを公開します。OSI 認定のオープンソースライセンスではありません。 GPL-3.0 で公開した旧版には引き続き GPL-3.0 が適用され、付与済みの権利は変わりません。

> ⚠️ **v1.0.2 の重要な変更点**：
> 1. **パッケージ名の変更**：`v1.0.2` よりパッケージ名が `io.local.miuihomestaticicons` から **`io.github.diertoushou.miuihomestaticicons`** に変更されました。`v1.0.1` 以前からの**上書きアップデートはできません**。旧バージョンを先にアンインストールしてから新バージョンをインストールし、LSPosed マネージャーで再度有効化してください；
> 2. **動作環境の要件**：本バージョンより純粋な **Modern `libxposed` API（`minApiVersion=101`, `targetApiVersion=102`）** へ完全移行しました。libxposed 101+ に対応した LSPosed v2.x+ などのフレームワークが必要となり、旧 API の非推奨警告は完全に解消されます。

## 実測ベンチマーク（Xiaomi 17 Pro Max / HyperOS 3 / `com.miui.home 7.50.06.2581` / LSPosed 2.2.1 API 102）

同一端末におけるモジュール無効時と有効時（`180 px`）の実測比較（2 進単位 `1 MiB = 1,024 KiB`、10 進単位 `1 MB = 1,000,000 B`）：

| 指標 | モジュール無効 (`PID 28969`, 5m12s) | モジュール有効 (`PID 14842`, `180 px`) | 変化 |
| :--- | :--- | :--- | :--- |
| `Bitmap (malloced)` 数 | `1,903` 枚 | `576` 枚 | **-1,327 枚 (-69.7%)** |
| `Bitmap (malloced)` 使用量 | `441,792 KiB`（431.44 MiB / 452.40 MB） | `77,831 KiB`（76.01 MiB / 79.70 MB） | **-355.43 MiB (-82.4%)** |
| Native Heap 割り当て済み | `612,189 KiB`（597.84 MiB / 626.88 MB） | `173,534 KiB`（169.47 MiB / 177.70 MB） | **-428.37 MiB (-71.7%)** |
| `Graphics`（`EGL mtrack` 含む） | `63,822 KiB`（62.33 MiB / 65.35 MB） | `39,972 KiB`（39.04 MiB / 40.93 MB） | **-23.29 MiB (-37.4%)** |
| `TOTAL SWAP PSS` | `331,006 KiB`（323.25 MiB / 338.95 MB） | `121,966 KiB`（119.11 MiB / 124.89 MB） | **-204.14 MiB (-63.2%)** |
| `TOTAL PSS` | `636,336 KiB`（621.42 MiB / 651.61 MB） | `471,878 KiB`（460.82 MiB / 483.20 MB） | **-160.60 MiB (-25.8%)** |

> 通常のホームアイコンは静的な `android.graphics.drawable.BitmapDrawable` に変換されつつ、時計・カレンダー・天気・MAML などの動的システムアイコンはそのまま維持されます。

## v1.0.3 の主な特徴と UI

- **Miuix ネイティブ質感の 3 タブ UI**（`compose-miuix-ui/miuix` ベース）：
  - **ホーム**：有効状態／目標解像度／有効ルール数を一覧表示する Bento 2 カラムカード、Modern LSPosed 接続およびスコープ申請バナー、システム／フレームワーク／ランチャーバージョン情報、クイック再起動ボタン；
  - **設定**：`libxposed` `RemotePreferences` による 5 つの Hook トグルの即時同期（マスタースイッチオフ時は子項目を自動無効化）、目標解像度（`180 px` / `192 px` / `216 px`）、誤操作防止のランチャー再起動確認ダイアログ、デフォルト設定へのリセット；
  - **情報**：画面高さの約 2/3 を占めるパララックス折りたたみ Hero ヘッダー、端末・フレームワーク情報、開発者カード、アプリ内 EULA／プライバシー声明／オープンソース謝辞ダイアログ。
- **多言語・ダークテーマ対応**：**简体中文 / 繁體中文 / English / 日本語 / 한국어** の 5 言語で UI と EULA を即時切り替え可能。システム連動・ライト・OLED ピュアブラックのダークテーマに対応しています。
- 更新された MITNC-1.1 の条件とリスク説明を読み、同意してください。
- **刷新されたアプリアイコン**：中央配置の 2×2 角丸グリッドと右下のミニマルなポインターを組み合わせた HyperOS ベクター Adaptive Icon（Android 13+ モノクロテーマアイコン対応）。

## 使い方

1. [Releases](https://github.com/DiEr-TouShou/MiuiHomeStaticIcons/releases) から `MiuiHomeStaticIcons.apk` をダウンロードしてインストールします（`v1.0.1` または `v1.0.2-alpha.1` を導入済みの場合は、先に旧パッケージ `io.local.miuihomestaticicons` をアンインストールしてください）；
2. 本アプリを開き、初回起動時の EULA を読んで同意します；
3. **LSPosed マネージャー** → モジュール → **「ホームアイコン軽量化」** を有効化し、スコープに **システムランチャー (`com.miui.home`)** が選択されていることを確認します；
4. アプリのホームタブへ戻って「有効」とフレームワークバージョンが表示されていることを確認し、必要に応じて「設定」で各項目を調整したうえで、右上または下部の **「システムランチャーを今すぐ再起動して反映」** をタップして確認すると設定が反映されます。

## ローカルビルド

**JDK 21 LTS**、**Android SDK（Platform 37.2 + Build-Tools 37.0.0）**、および Maven 依存関係取得用のネットワーク環境が必要です：

```powershell
.\gradlew.bat :app:assembleRelease
```

ビルド成果物は `app/build/outputs/apk/release/app-release.apk` に出力されます。

## ライセンスと利用規約

- ソース公開ライセンス · [MIT + No Capture License (MITNC-1.1)](../../LICENSE)
- v1.0.3 以降、本プロジェクトの独自部分は MITNC-1.1 に基づきソースを公開します。OSI 認定のオープンソースライセンスではありません。
- GPL-3.0 で公開した旧版には引き続き GPL-3.0 が適用され、付与済みの権利は変わりません。
- エンドユーザー使用許諾契約（EULA）・利用規約および免責事項：
  - [简体中文 (EULA.md)](../../EULA.md)
  - [繁體中文 (EULA.zh-TW.md)](../eula/EULA.zh-TW.md)
  - [English (EULA.en.md)](../eula/EULA.en.md)
  - [日本語 (EULA.ja.md)](../eula/EULA.ja.md)
  - [한국어 (EULA.ko.md)](../eula/EULA.ko.md)
