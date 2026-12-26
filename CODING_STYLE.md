# Coding Style & Engineering Conventions

本文件整理「機車!紅單」（`com.minwt.reson.ticket`）專案的 Kotlin、Jetpack Compose、架構分層、資料正確性、第三方整合與版本控制規範，所有改動均應以現行程式碼結構為基準。

## 1. 語言與 Jetpack Compose 慣例

- **純 Kotlin + Jetpack Compose + Material 3**：所有畫面以 Compose 實作，不使用 XML 佈局（僅啟動圖示、Adaptive Icon 與 SplashScreen Theme 使用 XML 資源）。
- **Edge-to-Edge 與 Insets**：`MainActivity` 呼叫 `enableEdgeToEdge()`，畫面以 `Scaffold(contentWindowInsets = WindowInsets.safeDrawing)` 正確處理系統列安全區。
- **主題與資源集中化**：
  - 色彩、字體與圓角統一定義於 `com.example.ui.theme`（`Color.kt`、`Theme.kt`、`Type.kt`），Composable 中不硬編碼色碼，一律使用 `MaterialTheme.colorScheme`。
  - 使用者介面固定文案放於 `app/src/main/res/values/strings.xml`，使用具語意的 `snake_case` key。
- **可測試性與無障礙**：
  - 主要互動元件與容器須附 `Modifier.testTag("snake_case_name")`。
  - 互動元件維持至少 `48.dp` 觸控目標；非裝飾性圖示與圖片須提供 `contentDescription`。
- **狀態管理與生命週期**：
  - 使用 `ViewModel` + `MutableStateFlow` / `StateFlow` + `collectAsStateWithLifecycle()` 驅動 UI。
  - 非同步載入透過 Kotlin Coroutines（`Dispatchers.IO`）執行；需要清理的原生 View 或監聽器一律搭配 `DisposableEffect` 處理 `onDispose`。
  - 子頁面若採狀態切換而非 Navigation Compose，須於詳情頁提供 `BackHandler` 支援返回鍵。
- **響應式設計**：以 `BoxWithConstraints` 依可用寬度切換版面（寬度 `< 840.dp` 為單欄＋底部導覽列；`>= 840.dp` 為側邊 `NavigationRail`＋雙欄主從檢視），不以 `LocalConfiguration` 寫死像素尺寸。

## 2. 命名與套件分層

- **Namespace 與 Application ID 分離**：
  - `namespace` 維持 `com.example`（保留既有套件目錄與 `R` 類別路徑，不隨意搬移目錄）。
  - `applicationId` 為 `com.minwt.reson.ticket`。
- **套件職責分層**：
  - `com.example`：`MainActivity`（啟動畫面、SDK 初始化、DI 組裝與 Compose 入口）。
  - `com.example.data`：資料模型（`ViolationModels.kt`）、CSV 解析器（`ViolationCsvParser.kt`）與資料倉儲（`ViolationRepository.kt`）。
  - `com.example.ui`：App 根架構（`ScooterTicketApp.kt`）與狀態管理（`ViolationViewModel.kt`）。
  - `com.example.ui.screens`：各分頁與詳情畫面（`ViolationsScreen.kt`、`ViolationDetailPane.kt`、`NoticesScreen.kt`、`OfficialQueryScreen.kt`）。
  - `com.example.ui.theme`：Material 3 配色、字體與懷舊紙面背景修飾。
  - `com.example.ads`：廣告設定（`AdsConfig.kt`）與橫幅元件（`AdMobBanner.kt`）。
- **檔案長度與模組化**：單一檔案盡量維持在 500 行以內；純邏輯與狀態計算（例如 CSV 解析、橫幅尺寸與狀態切換）應抽離為可於本地 JVM 進行單元測試的函式。

## 3. 罰則資料來源與正確性原則

- **零編造原則**：罰鍰金額、級距、記點與吊扣／吊銷處分只能記載官方條文可核實的內容；凡無法確認者一律明確標示「待確認」，禁止推測或填寫未核實數字。
- **雙資產檔案分工**：
  - `app/src/main/assets/violation-2026-draft.csv`：機車 98 筆原始資料，維持原檔內容不任意刪改。
  - `app/src/main/assets/violation-car-pedestrian-2026.csv`：汽車與行人擴充資料，每筆須具備法規名稱＋條號、官方來源連結（以全國法規資料庫 `https://law.moj.gov.tw/` 為主）與查核日期（`YYYY-MM-DD`）。
- **跨運具差異分開記載**：同一條文若機車與汽車罰鍰或級距不同，須依 `TransportMode` 分別正確記錄，不可混用或簡化為單一錯誤金額。
- **修改資料必跑測試**：任何資料檔或解析器調整後，皆須通過 `./gradlew :app:testDebugUnitTest`（`ViolationCsvParserTest` 會核對機車 98 筆原檔完整性、汽車／行人筆數、代碼唯一性與來源欄位非空）。

## 4. 廣告、分析與 `google-services.json` 現況

- **Google AdMob 標準橫幅**：
  - 採用固定 `320×50dp` 標準橫幅（`AdSize.BANNER`），不使用 Adaptive Banner。
  - 僅在 `AdListener.onAdLoaded()` 成功時才顯示版位、分隔線與背景；初始載入中與 `onAdFailedToLoad()` 失敗時版面佔位嚴格為 `0×0dp`，不預留空白、亦不做無限重試。
- **Google Analytics for Firebase 與 Firebase Crashlytics（已整合）**：
  - 本專案已於 `app/build.gradle.kts` 整合 `firebase-analytics` 與 `firebase-crashlytics`（透過 `firebase-bom`、`google-services` 與 `firebase-crashlytics` 外掛）。
  - 目前為 Stage 1 實作：`MainActivity.onCreate()` 讀取 `Settings.Secure.ANDROID_ID`（SSAID）原始值，於非空時呼叫 `FirebaseAnalytics.getInstance(this).setUserId(androidId)` 與 `FirebaseCrashlytics.getInstance().setUserId(androidId)`，尚未埋設自訂事件。
- **`app/google-services.json` 版控與 AI Studio 同步注意事項**：
  - 本專案目前將 `app/google-services.json` 納入版本控制以支援 Firebase Analytics 與 Crashlytics 建置。
  - **注意**：透過 AI Studio 同步 GitHub 時，平台可能會移除 `app/google-services.json`；每次同步推送後請務必檢查該檔案是否存在，若遺失須從既有版控歷史還原，切勿以空白或假檔替代。

## 5. 視覺資產、商店素材與敏感資訊界線

- **原版印章圖保護**：Launcher Icon（`ic_launcher`、`ic_launcher_round`）、啟動畫面圖示（`ic_splash_seal`）與首頁標頭圖示統一引用原始圖檔 `app/src/main/res/drawable-nodpi/ic_launcher_original.png`，禁止以向量重繪四字或系統字體取代。
- **商店素材不進 Repo**：Google Play 商店主題圖（Feature Graphic）與商店截圖不納入本專案 repo，統一由 Play Console 管理。
- **簽署金鑰與機密資訊隔離**：
  - Upload key、keystore 檔案（`*.jks`、`*.keystore`）與任何簽署密碼**絕不納入版本庫、絕不寫入文件、亦絕不交給 AI Studio**。
  - 正式簽署均於本機或受控外部環境完成，並採 Google Play App Signing 代管正式發布金鑰。

## 6. 文件撰寫原則

- **`README.md` 不綁版本與審查狀態**：`README.md` 聚焦專案定位、功能、資料來源、隱私與文件索引，不記載會隨每次發版變動的 `versionCode`、`versionName` 或商店送審／審查狀態。
- **知識文件採 OKF 格式**：深入的架構、資料來源、發布流程與隱私揭露文件統一維護於 `docs/` 目錄，採 Markdown + YAML frontmatter（含 `title`、`type`、`tags`、`updated`）格式管理，更新實作時應同步修訂對應文件。

## google-services.json（本機與 CI）

`app/google-services.json` 不進版控（已列入 `.gitignore`）。Clone 後本機建置需自備該檔，放在 `app/google-services.json`；GitHub Actions CI 則由 repository secret `GOOGLE_SERVICES_JSON_B64`（該檔內容的 Base64）在建置前解碼注入。請勿提交該檔。

## 文件同步更新

- 每次功能更新或修復，AI Studio 必須檢查 `README.md` 與 `docs/` 文件是否受影響，並同步更新受影響內容，確保文件與實際功能、行為及設定一致。
- `README.md` 與 `docs/` 文件不記載版本號或審查狀態。
