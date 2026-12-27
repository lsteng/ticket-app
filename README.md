# 機車!紅單（2026 重做版）

[Google Play](https://play.google.com/store/apps/details?id=com.minwt.reson.ticket) · [GitHub](https://github.com/lsteng/ticket-app) · [作品入口](https://lsteng.github.io/) · [MIT License](LICENSE)

台灣交通違規罰則查詢 Android App，涵蓋**機車、汽車、行人**三大運具／用路人類別（共 123 筆本地罰則資料），為 2012 年舊版「機車!紅單」（`com.minwt.reson.ticket`）以 Kotlin、Jetpack Compose 與 Material 3 重新打造之現代版本。

## App 的由來（梅問題教學網原始介紹）

「機車!紅單」最初於 2012 年由梅問題教學網與鄧教授合作推出。起因是一次機車違規被開紅單後，單上未直接顯示應繳金額，網路上查到的說法也不一致，因此將公開罰則資訊整理成手機速查工具，讓收到紅單的人能更快確認金額、違規事項與記點。

原始介紹中的使用方式延續至今：先依機車、汽車或行人類別瀏覽清單，也可依紅單載明的法條搜尋（例如輸入「53」），再點選對應項目查看金額說明、備註、附帶處分與記點注意事項；個人違規與未繳紀錄則可前往交通部公路局監理服務網查詢。

- **原始介紹（2012，梅問題教學網）**：[【梅APP】罰單速查「機車!紅單」(Android)](https://www.minwt.com/mobile/android/5101.html)
- **Google Play**：[商店連結](https://play.google.com/store/apps/details?id=com.minwt.reson.ticket)

## 文件索引

本專案開發規範與 OKF（Open Knowledge Format）知識文件整理如下：

- [CODING_STYLE.md](CODING_STYLE.md)：Kotlin／Jetpack Compose 慣例、架構分層、資料原則、GA／Crashlytics 現況與同步規範
- [docs/overview.md](docs/overview.md)：專案總覽、產品由來與三大運具核心功能
- [docs/architecture.md](docs/architecture.md)：MVVM 模組分層、響應式版面、橫幅收合機制與單元測試結構
- [docs/data-sources.md](docs/data-sources.md)：機車／汽車／行人本地資料檔、官方來源與核實原則
- [docs/release.md](docs/release.md)：Play App Signing、本機／外部簽署原則、商店素材與發版前檢查清單
- [docs/privacy.md](docs/privacy.md)：權限清單、AdMob 與 Google Analytics／Crashlytics 揭露摘要
- [PRIVACY.md](PRIVACY.md)：對外隱私權政策全文（中／英文摘要）

## 功能特色

- **三大運具罰則查詢（共 123 筆全本地內建：機車 98 筆、汽車 16 筆、行人 9 筆）**：
  - 罰則查詢頁頂部提供「**機車／汽車／行人**」運具切換（預設機車），切換後清單、筆數、子分類 chips 與關鍵字搜尋皆僅作用於當前運具。
  - 首屏顯示違規清單（名稱、法條、分類、編號、金額摘要，汽車與行人項目並於列表顯示官方來源與查核日期），點選進入詳情頁檢視完整「現行金額說明」、「備註與附帶處分」、「與 2012 舊版差異」（若有）及「來源條文與官方依據」（汽車與行人並提供可外開之全國法規資料庫單條連結與查核日期）。
  - 標示「待確認」之條目完整保留原文並加上提醒標記。
  - 支援多欄位即時關鍵字搜尋（比對違規名稱、法條、現行金額說明、備註、編號、與 2012 差異、來源條文與官方來源網址）。
  - 支援依運具動態顯示對應子分類 chips：
    - **機車（8 類，98 筆）**：`牌照行照`、`駕照無照`、`酒駕毒駕`、`行駛號誌`、`裝備與快道`、`超速危駕稽查`、`停車臨停`、`改裝噪音保險`。
    - **汽車（6 類，16 筆）**：`駕照無照`、`酒駕毒駕`、`行駛號誌`、`裝備與快道`、`超速危駕稽查`、`停車臨停`。
    - **行人（3 類，9 筆）**：`通行與穿越`、`平交道與安全`、`道路秩序`。
- **注意事項**：整理現行違規記點制度（1 年內記點達 12 點吊扣駕照 2 個月、2 年內吊扣 2 次再犯吊銷駕照、道安講習折抵記點與四級逾期基準），並註明以最新法規為準。
- **違規查詢、道安講習與精簡「關於」**：
  - 提供一鍵按鈕以外部瀏覽器（`Intent.ACTION_VIEW`）開啟交通部公路局監理服務網（`https://www.mvdis.gov.tw/`），不使用內嵌 WebView。
  - 新增「道安講習」說明卡片，整理官方預約／扣點講習重點與費用基準（使用者付費每小時 NT$200，實際時數與金額以通知單及官方公告為準），並提供外開交通部公路局「道路交通安全講習系統」（`https://slp.mvdis.gov.tw/user/`）與功能教學（`https://slp.mvdis.gov.tw/user/guide`）按鈕；本 App 不代查、不代預約、不儲存身分證號或單號。
  - 「關於」卡片精簡呈現用途、資料來源、非官方聲明、隱私／廣告提示與目前版本號。
- **自適應版面與底部固定標準橫幅廣告**：採用 Material 3，手機為單欄＋底部導覽列；折疊機與平板（寬度 ≥ 840dp）切換為側邊導覽列＋左清單右詳情雙欄模式。底部整合 Google Mobile Ads（AdMob）**固定 320×50dp 標準橫幅廣告（`AdSize.BANNER`）**置中呈現，固定於底部導覽列上方（平板置於右側主內容區底部），僅於廣告載入成功時才顯示版位，載入中或失敗時不佔空白，且不遮擋清單內容與導覽列。
[![Android CI](https://github.com/lsteng/ticket-app/actions/workflows/android.yml/badge.svg)](https://github.com/lsteng/ticket-app/actions/workflows/android.yml)



## Firebase 設定檔（google-services.json）

- `app/google-services.json` 含 Firebase 專案識別資訊，不納入 repo；本機建置前請自 Firebase Console 下載並放入 `app/`。
- CI／CD 建置時，workflow 會將 GitHub Actions Secret `GOOGLE_SERVICES_JSON_B64`（google-services.json 的 base64 內容）還原為 `app/google-services.json`。

## CI/CD（GitHub Actions）

- **CI**（`.github/workflows/android.yml`，push／PR 至 `main` 時觸發）：使用 Java 21，將 Secret `GOOGLE_SERVICES_JSON_B64` 還原為 `app/google-services.json` 後，執行 `./gradlew testDebugUnitTest assembleDebug`；建置成功時上傳 `app-debug` artifact（`app/build/outputs/apk/debug/app-debug.apk`，保留 14 天）。
- **Release AAB**（`.github/workflows/release-aab.yml`，手動 `workflow_dispatch` 觸發）：使用 Java 17，將 Secret `GOOGLE_SERVICES_JSON_B64` 還原為 `app/google-services.json`，並以 Secret `UPLOAD_KEYSTORE_B64`（upload keystore 的 base64 內容）搭配 `STORE_PASSWORD`、`KEY_PASSWORD` 簽署，執行 `./gradlew bundleRelease` 建置簽署版 AAB 並上傳 `app-release-aab` artifact（保留 30 天）。
- 手動觸發 Release AAB 時，輸入 `upload_internal` 預設為 `true`：workflow 會將 Secret `PLAY_SERVICE_ACCOUNT_JSON_B64` 還原為 service account JSON，透過 Google Play Developer API 上傳 AAB 至內部測試（internal）軌道並完成 edit commit；設為 `false` 則只建置與上傳 artifact，不上傳至 Play。
- 上述 Secret 僅存放於 GitHub Actions Secrets，請勿將 google-services.json、upload keystore、簽署密碼或 Play service account JSON 納入 repo。

## 資料來源與更新日期

- **機車罰則資料檔（98 筆）**：`app/src/main/assets/violation-2026-draft.csv`（原封不動收錄附檔 `violation-2026-draft.csv` 全部 98 筆資料，未自行編造、刪減或修改金額數字；資料更新日期：`2026-12`）。
- **汽車與行人罰則資料檔（汽車 16 筆＋行人 9 筆，共 25 筆）**：`app/src/main/assets/violation-car-pedestrian-2026.csv`，逐筆核實自全國法規資料庫（`https://law.moj.gov.tw/`）現行《道路交通管理處罰條例》各條文並附官方單條連結，**查核日期：`2026-12-19`**。
- **法規依據**：《道路交通管理處罰條例》與《違反道路交通管理事件統一裁罰基準表》（及機車資料中相關之強制汽車責任保險法、空氣污染防制法條文）。
- **免責聲明**：本 App 資料僅供參考，實際罰鍰金額、記點與附帶處分悉以監理機關最新公告與裁決為準。

## 隱私與權限說明

- **App 本身不收集任何個人資料**，三大運具共 123 筆罰則資料全數內建於本地，離線即可查詢。
- **無登入、無定位、無第三方自訂 API key**；已整合 Google Analytics for Firebase 與 Firebase Crashlytics（目前僅以 Android ID 作為基本啟動與當機診斷識別，尚無自訂事件），詳見 [PRIVACY.md](PRIVACY.md) 與 [docs/privacy.md](docs/privacy.md)。
- **含 Google AdMob 標準橫幅廣告**：為顯示廣告，已宣告 Google Mobile Ads SDK 所需之 `INTERNET`、`ACCESS_NETWORK_STATE` 與 `com.google.android.gms.permission.AD_ID` 權限；AdMob 可能依 Google 隱私權政策收集廣告 ID、裝置資訊與廣告互動資料。
- 聯絡信箱：`reson.teng@gmail.com`，詳見 [PRIVACY.md](PRIVACY.md)。

## 應用程式識別與簽署原則

- **Application ID / Package**：`com.minwt.reson.ticket`
- **簽署原則**：正式簽署金鑰由 Google Play App Signing 代管；所有正式建置與簽署均於本機／外部受控環境完成，upload key、keystore 與簽署密碼絕不納入 repo 亦絕不交給 AI Studio，詳見 [docs/release.md](docs/release.md)。

## 視覺、原版 Icon 與啟動畫面（SplashScreen）

- **Launcher Icon（直接沿用 2012 原始印章圖）**：
  - 方形 `ic_launcher`、圓形 `ic_launcher_round` 及首頁標頭識別印章，皆直接使用 2012 原始印章圖檔 `app/src/main/res/drawable-nodpi/ic_launcher_original.png` 作為唯一來源，**未重繪四字、未使用系統字體**。
  - **圓形圖示 (`ic_launcher_round`)**：背景採用原圖印章內底取樣之淺粉色 `#F3D1D0`（`@color/seal_pink_background`），於 `108dp × 108dp` Adaptive Icon 畫布中央置入 `46dp × 46dp` 完整方形原印章（四邊各縮排 `31dp`，方形對角線 `65.05dp ≤ 66dp` 官方安全區），外圈維持均勻淺粉留白、紅框不觸及圓邊；`mdpi`～`xxxhdpi` 5 種密度之舊版 `ic_launcher_round.png` 亦依相同比例產出。
- **啟動畫面（AndroidX SplashScreen API）**：
  - 採用官方 `androidx.core:core-splashscreen`（1.2.0），啟動主題為 `Theme.ScooterTicket.Starting`（繼承 `Theme.SplashScreen`），並於 `MainActivity.onCreate()` 呼叫 `installSplashScreen()`（無自訂 Splash Activity、無人為延遲）。
  - 啟動背景為淺粉色 `#F3D1D0`，中央啟動圖示 `ic_splash_seal.xml` 於 `288dp × 288dp` 畫布中央置入 `104dp × 104dp` 原始印章圖（四邊各縮排 `92dp`，對角線 `147.08dp < 160dp` Android 12+ 圓形遮罩安全區）。
- **App 主題與功能圖示**：
  - 介面配色以米白紙面底色（搭配細緻淡藍灰直條紋紙感）與紅色印章主色建立 Material 3 Light Theme（亦提供對應 Dark Theme），卡片維持高對比與清晰可讀性。
  - 搜尋、清單、法條與資訊等功能圖示全面採用 Material Symbols 向量圖示，取代舊版低解析度點陣小圖示。

## AdMob 廣告設定（已切換為正式 ID）

專案已設定正式 Google AdMob ID，橫幅規格固定為 **320×50dp 標準橫幅（`AdSize.BANNER`）** 置中顯示（已移除所有 Adaptive Banner 寫法，窄螢幕下以 `widthIn(max = 320.dp)` 防止溢出，手機與平板高度固定 50dp；僅於載入成功後才顯示版位，未載入或失敗時不佔空白）：
- **AdMob App ID**（`app/src/main/AndroidManifest.xml`）：`ca-app-pub-5353921907963752~7031210789`
- **Banner 廣告單元 ID**（`app/src/main/java/com/example/ads/AdsConfig.kt`）：`ca-app-pub-5353921907963752/9214323531`
- **app-ads.txt**：已部署於根網域 https://lsteng.github.io/app-ads.txt

## 授權

本專案採用 MIT License，詳見 [LICENSE](LICENSE)。

> 本 App 資料僅供參考，實際罰鍰金額、記點與附帶處分，悉以監理機關最新公告、裁決書與主管機關認定為準。

## 維護與商店管理說明

- 2012 年舊版於 2018 年因 target API 政策自 Google Play 下架；2026 年重新打造並改採 Google Play App Signing（正式金鑰由 Google 代管，簽署作業於本機／外部完成）重新上架 Google Play。
- 商店網站指向作品入口 https://lsteng.github.io/ ，`app-ads.txt` 放在該根網域供 AdMob 驗證；本 repo 不需啟用 GitHub Pages。
- 商店素材（主題圖、截圖）不上傳 repo，統一在 Play Console 管理；主題圖版式與其他 App 一致（icon 左、標題右），商店 icon 維持 2012 原圖。
- 其他作品與入口：https://lsteng.github.io/

## 資料來源與免責聲明

罰則與道安講習資訊整理自官方公開來源：[全國法規資料庫（道路交通管理處罰條例）](https://law.moj.gov.tw/)、[交通部](https://www.motc.gov.tw/)、[監理服務網](https://www.mvdis.gov.tw/)、[道路交通安全講習系統](https://slp.mvdis.gov.tw/user/)（[功能教學](https://slp.mvdis.gov.tw/user/guide)）。本 App 為非官方工具，與交通部公路局、監理機關無隸屬或合作關係；實際罰鍰與查詢、預約、繳費、銷案結果均以官方系統、通知單及主管機關公告裁決為準。
