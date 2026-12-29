# MiuiHomeStaticIcons (홈 아이콘 경량화)

**언어 / Language**: [简体中文](../../README.md) | [繁體中文](./README.zh-TW.md) | [English](./README.en.md) | [日本語](./README.ja.md) | 한국어

HyperOS 시스템 런처(`com.miui.home`)의 `LayerAdaptiveIconDrawable` 동적 계층 캐시를 선택적으로 비활성화하고, 일반 어댑티브 아이콘을 단일 정적 `BitmapDrawable`로 래스터화하며 과도한 아이콘 크기를 제한하여 런처의 상주 메모리 점유율을 크게 줄여 주는 초경량 · 오프라인 · 무권한 **Modern `libxposed` (API 101/102)** 모듈 및 Miuix 앱입니다.

> v1.0.3부터 프로젝트의 자체 제작 부분은 MITNC-1.1에 따라 소스를 공개합니다. OSI가 승인한 오픈 소스 라이선스는 아닙니다. GPL-3.0으로 배포한 이전 버전에는 계속 GPL-3.0이 적용되며 이미 부여된 권리는 유지됩니다.

> ⚠️ **v1.0.2 주요 변경 사항 안내**:
> 1. **패키지명 변경**: `v1.0.2`부터 패키지명이 `io.local.miuihomestaticicons`에서 **`io.github.diertoushou.miuihomestaticicons`**로 변경되었습니다. `v1.0.1` 이하 버전에서 **덮어쓰기 업데이트가 불가**하므로 기존 버전을 먼저 삭제한 뒤 새 버전을 설치하고 LSPosed 관리자에서 다시 활성화해 주세요.
> 2. **실행 환경 요구 사항**: 이번 버전부터 순수 **Modern `libxposed` API(`minApiVersion=101`, `targetApiVersion=102`)**로 전면 전환되었으며, libxposed 101+를 지원하는 최신 LSPosed v2.x+ 등의 프레임워크가 필요합니다(구형 API 지원 중단 경고 완전 해소).

## 실측 비교 (Xiaomi 17 Pro Max / HyperOS 3 / `com.miui.home 7.50.06.2581` / LSPosed 2.2.1 API 102)

동일 기기에서 모듈 비활성화 vs 활성화(`180 px`) 실측 비교(이진 단위 `1 MiB = 1,024 KiB`, 십진 단위 `1 MB = 1,000,000 B`):

| 항목 | 모듈 OFF (`PID 28969`, 5m12s) | 모듈 ON (`PID 14842`, `180 px`) | 변화 |
| :--- | :--- | :--- | :--- |
| `Bitmap (malloced)` 개수 | `1,903`개 | `576`개 | **-1,327개 (-69.7%)** |
| `Bitmap (malloced)` 점유량 | `441,792 KiB` (431.44 MiB / 452.40 MB) | `77,831 KiB` (76.01 MiB / 79.70 MB) | **-355.43 MiB (-82.4%)** |
| Native Heap 할당량 | `612,189 KiB` (597.84 MiB / 626.88 MB) | `173,534 KiB` (169.47 MiB / 177.70 MB) | **-428.37 MiB (-71.7%)** |
| `Graphics` (`EGL mtrack` 포함) | `63,822 KiB` (62.33 MiB / 65.35 MB) | `39,972 KiB` (39.04 MiB / 40.93 MB) | **-23.29 MiB (-37.4%)** |
| `TOTAL SWAP PSS` | `331,006 KiB` (323.25 MiB / 338.95 MB) | `121,966 KiB` (119.11 MiB / 124.89 MB) | **-204.14 MiB (-63.2%)** |
| `TOTAL PSS` | `636,336 KiB` (621.42 MiB / 651.61 MB) | `471,878 KiB` (460.82 MiB / 483.20 MB) | **-160.60 MiB (-25.8%)** |

> 일반 홈 화면 아이콘은 정적 `android.graphics.drawable.BitmapDrawable`로 변환되며, 시계 · 캘린더 · 날씨 · MAML 등 시스템 동적 아이콘은 그대로 유지됩니다.

## v1.0.3 주요 기능 및 UI

- **Miuix 네이티브 감성의 3탭 인터페이스**(`compose-miuix-ui/miuix` 기반):
  - **홈**: 활성화 상태 / 목표 해상도 / 적용 규칙 수를 한눈에 보는 Bento 2열 요약 카드, Modern LSPosed 연결 및 적용 대상 요청 배너, OS / 프레임워크 / 런처 버전 정보, 빠른 런처 재시작 버튼;
  - **설정**: `libxposed` `RemotePreferences`를 통한 5가지 Hook 토글 실시간 동기화(마스터 스위치 비활성화 시 하위 옵션 자동 비활성화), 목표 해상도(`180 px` / `192 px` / `216 px`), 오작동 방지용 런처 재시작 확인 대화상자, 기본값 복원;
  - **정보**: 화면 높이의 약 2/3를 차지하는 패럴랙스 축소형 Hero 헤더, 기기 및 프레임워크 정보, 개발자 카드, 앱 내 전체 EULA / 개인정보 안내 / 오픈소스 고지 대화상자.
- **다국어 및 다크 테마**: **简体中文 / 繁體中文 / English / 日本語 / 한국어** 5개 언어로 UI와 EULA를 즉시 전환할 수 있으며, 시스템 설정 따르기 / 라이트 / OLED 리얼 블랙 다크 테마를 지원합니다.
- 변경된 MITNC-1.1 조건과 위험 안내를 읽고 동의해 주세요.
- **신규 앱 아이콘**: 중앙에 배치된 2×2 둥근 사각형 런처 그리드와 우측 하단의 미니멀한 포인터를 결합한 HyperOS 벡터 Adaptive Icon(Android 13+ 단색 테마 아이콘 포함).

## 사용 방법

1. [Releases](https://github.com/DiEr-TouShou/MiuiHomeStaticIcons/releases)에서 `MiuiHomeStaticIcons.apk`를 다운로드해 설치합니다(`v1.0.1` 또는 `v1.0.2-alpha.1`을 설치한 적이 있다면 기존 패키지 `io.local.miuihomestaticicons`를 먼저 삭제하세요).
2. 앱을 실행한 뒤 최초 실행 약관(EULA)을 읽고 동의합니다.
3. **LSPosed 관리자** → 모듈 → **「홈 아이콘 경량화」**를 활성화하고 적용 대상에 **시스템 런처(`com.miui.home`)**가 체크되어 있는지 확인합니다.
4. 앱 홈 화면으로 돌아와 「활성화됨」과 프레임워크 버전이 표시되는지 확인한 뒤, 필요에 따라 「설정」에서 옵션을 조정하고 우측 상단 또는 하단의 **「지금 시스템 런처 재시작하여 적용」**을 눌러 확인하면 즉시 반영됩니다.

## 로컬 빌드

**JDK 21 LTS**, **Android SDK(Platform 37.2 + Build-Tools 37.0.0)** 및 Maven 종속성을 내려받을 수 있는 네트워크 환경이 필요합니다:

```powershell
.\gradlew.bat :app:assembleRelease
```

빌드 결과물은 `app/build/outputs/apk/release/app-release.apk`에 생성됩니다.

## 라이선스 및 사용자 약관

- 소스 공개 라이선스 · [MIT + No Capture License (MITNC-1.1)](../../LICENSE)
- v1.0.3부터 프로젝트의 자체 제작 부분은 MITNC-1.1에 따라 소스를 공개합니다. OSI가 승인한 오픈 소스 라이선스는 아닙니다.
- GPL-3.0으로 배포한 이전 버전에는 계속 GPL-3.0이 적용되며 이미 부여된 권리는 유지됩니다.
- 최종 사용자 사용권 계약(EULA) / 이용 안내 및 면책 조항:
  - [简体中文 (EULA.md)](../../EULA.md)
  - [繁體中文 (EULA.zh-TW.md)](../eula/EULA.zh-TW.md)
  - [English (EULA.en.md)](../eula/EULA.en.md)
  - [日本語 (EULA.ja.md)](../eula/EULA.ja.md)
  - [한국어 (EULA.ko.md)](../eula/EULA.ko.md)
