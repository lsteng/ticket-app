---
title: 系統架構與技術設計
type: architecture
app: 機車!紅單
package: com.minwt.reson.ticket
tags:
  - architecture
  - kotlin
  - jetpack-compose
  - mvvm
  - admob
  - firebase
updated: 2026-12-27
---

# 系統架構與技術設計

## 1. 技術堆疊

- **語言與 UI**：Kotlin、Jetpack Compose、Material Design 3
- **架構模式**：單 Activity（`MainActivity`）＋ MVVM（`ViewModel` + `StateFlow`）＋手動建構子注入
- **啟動畫面**：`androidx.core:core-splashscreen`（`Theme.ScooterTicket.Starting`）
- **本地資料**：內建 CSV 資產檔 + RFC-4180 解析器（`Dispatchers.IO` 非同步載入，無 SQLite／Room、無後端伺服器）
- **廣告 SDK**：Google Mobile Ads SDK（`play-services-ads`）
- **分析與當機回報**：Google Analytics for Firebase、Firebase Crashlytics（透過 `firebase-bom` 與 `app/google-services.json`）
- **測試框架**：JUnit 4 本地 JVM 單元測試

## 2. 專案目錄與模組分層

`namespace` 維持 `com.example`，`applicationId` 設定為 `com.minwt.reson.ticket`：

```text
app/src/main/
├── assets/
│   ├── violation-2026-draft.csv            # 機車 98 筆原始罰則資料
│   └── violation-car-pedestrian-2026.csv   # 汽車 16 筆 + 行人 9 筆官方核實資料
├── java/com/example/
│   ├── MainActivity.kt                     # SplashScreen、Edge-to-Edge、AdMob 與 GA/Crashlytics 初始化
│   ├── ads/
│   │   ├── AdsConfig.kt                    # 正式 AdMob Banner 單元 ID 設定
│   │   └── AdMobBanner.kt                  # 固定 320×50dp 標準橫幅（載入成功才顯示、未載入 0dp）
│   ├── data/
│   │   ├── ViolationModels.kt              # TransportMode、ViolationCategory、ViolationItem
│   │   ├── ViolationCsvParser.kt           # parse()（機車）與 parseExtended()（汽車/行人）
│   │   └── ViolationRepository.kt          # 於 Dispatchers.IO 讀取並合併兩份 CSV 資產
│   └── ui/
│       ├── ScooterTicketApp.kt             # 響應式外框（手機底導覽 / 平板側導覽雙欄）與廣告掛載
│       ├── ViolationViewModel.kt           # 單一 UiState、運具隔離、搜尋與分類篩選邏輯
│       ├── screens/
│       │   ├── ViolationsScreen.kt         # 運具切換、搜尋列、分類 chips、違規清單與空狀態
│       │   ├── ViolationDetailPane.kt      # 罰則詳情、官方來源連結與 BackHandler
│       │   ├── NoticesScreen.kt            # 記點與注意事項說明頁
│       │   └── OfficialQueryScreen.kt      # 監理服務網、道安講習官方外開連結與精簡關於頁
│       └── theme/
│           ├── Color.kt                    # 印章磚紅、米白紙面與深淺色系統色票
│           ├── Theme.kt                    # Material 3 主題與紙面直條紋背景 Modifier
│           └── Type.kt                     # 字體層級定義
└── res/
    ├── drawable-nodpi/ic_launcher_original.png  # 2012 原始印章圖唯一來源
    ├── drawable/ic_launcher_round_*.xml         # 圓形 Adaptive Icon 前景/背景
    ├── drawable/ic_splash_seal.xml              # SplashScreen 中央印章圖層
    ├── values/themes.xml & values-v31/themes.xml # AndroidX SplashScreen 主題設定
    └── mipmap-*/ic_launcher*.png                # 方形與圓形多密度圖示
```

## 3. 資料流與狀態管理

1. **初始化載入**：`MainActivity` 建立 `ViolationRepository` 並注入 `ViolationViewModel.Factory`；`ViolationViewModel` 於 `viewModelScope` 呼叫 `repository.loadViolations()`，在 `Dispatchers.IO` 解析兩份 CSV 並組裝為 `List<ViolationItem>`。
2. **單一狀態來源（`ViolationUiState`）**：
   - `loadState`：`Loading` / `Ready` / `Error` 密封介面。
   - `selectedTransportMode`：預設 `TransportMode.MOTORCYCLE`，可切換為 `CAR` 或 `PEDESTRIAN`。
   - `currentModeViolations`、`availableCategories`、`categoryCounts`、`filteredViolations`：全部嚴格限定於當前選定的運具範圍內；切換運具時自動重設子分類並保留關鍵字重新篩選，方便跨運具比對（例如搜尋「酒駕」切換機車與汽車）。
3. **響應式版面（`ScooterTicketApp`）**：
   - 以 `BoxWithConstraints` 偵測可用寬度：`< 840.dp` 採單欄清單／詳情切換與底部 `NavigationBar`；`>= 840.dp` 切換為側邊 `NavigationRail` 與左清單（45%）＋右詳情（55%）雙欄佈局。

## 4. 廣告元件設計（`AdMobBanner`）

- **固定標準尺寸**：固定採用 `AdSize.BANNER`（`320×50dp`），手機與平板尺寸一致，窄螢幕透過可用寬度夾緊避免溢出。
- **零空白收合機制**：
  - 狀態定義為 `BannerAdState`（`LOADING` / `LOADED` / `FAILED`）。
  - `AdView` 透過 `remember(context)` 建立並保持在單一穩定的 `AndroidView` composition 節點中，在 `DisposableEffect(adView)` 僅觸發一次 `loadAd()`，離開畫面時於 `onDispose` 解除監聽並呼叫 `adView.destroy()`。
  - 在 `LOADING` 與 `FAILED` 狀態下，自訂 `BannerAdSlotHost` 以實際廣告尺寸測量子 `AdView`（確保 SDK 正常載入），但對外回報 `0×0px` 並裁切隱藏（`View.INVISIBLE`），不渲染分隔線、背景與邊距；僅於 `AdListener.onAdLoaded()` 成功後展開為 `320×50dp` 置中顯示，且失敗時不做無限重試。

## 5. 分析與當機回報設計

- **初始化位置**：`MainActivity.onCreate()` 內以 `runCatching` 防護呼叫，避免裝置環境異常影響 App 啟動。
- **Stage 1 實作**：讀取 `Settings.Secure.ANDROID_ID`（SSAID）原始值，若非空白則同時設定為 `FirebaseAnalytics.setUserId()` 與 `FirebaseCrashlytics.setUserId()`；目前尚未加入自訂事件追蹤。

## 6. 單元測試架構

位於 `app/src/test/java/com/example/`，可直接透過 `./gradlew :app:testDebugUnitTest` 於本地 JVM 執行：

- `ViolationCsvParserTest.kt`：驗證機車 98 筆原檔與原始資料一致、分類齊全、關鍵金額無誤；驗證汽車 16 筆與行人 9 筆筆數正確、跨運具代碼唯一、每筆皆具 `law.moj.gov.tw` 官方來源與查核日期、分運具搜尋隔離正常。
- `AdMobBannerStateTest.kt`：驗證 `LOADING`／`FAILED` 佔位為 `0×0px`、`LOADED` 於手機與平板置中呈現 `320×50dp`、窄螢幕不溢出，以及載入失敗回落為零高度。
- `OfficialLinksAndVersionTest.kt`：驗證監理服務網與道安講習系統／功能教學官方網址常數、`applicationId` 及 `BuildConfig` 版本設定一致性。
