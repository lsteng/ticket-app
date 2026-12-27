---
title: 隱私權、權限與第三方 SDK 揭露
type: privacy
app: 機車!紅單
package: com.minwt.reson.ticket
tags:
  - privacy
  - permissions
  - admob
  - firebase-analytics
  - crashlytics
updated: 2026-12-27
---

# 隱私權、權限與第三方 SDK 揭露

本文件整理「機車!紅單」的權限宣告、資料處理邊界與第三方 SDK 整合現況，作為對外隱私權政策（[PRIVACY.md](../PRIVACY.md)）與 Google Play Data Safety 填報之內部參考依據。

## 1. 核心隱私原則

- **App 本身不收集個人資料**：無帳號註冊／登入、無自建後端伺服器、不存取定位、相機、通訊錄或儲存空間，亦不保存或上傳使用者的搜尋關鍵字與瀏覽紀錄。
- **罰則資料全本地離線運作**：123 筆交通違規罰則資料（機車 98 筆、汽車 16 筆、行人 9 筆）均內建於本機資產中，無網路時仍可正常查詢。
- **外部網站採系統瀏覽器開啟**：「違規查詢」分頁前往交通部公路局監理服務網（`https://www.mvdis.gov.tw/`）、道路交通安全講習系統（`https://slp.mvdis.gov.tw/user/`）與功能教學（`https://slp.mvdis.gov.tw/user/guide`），以及詳情頁前往全國法規資料庫（`https://law.moj.gov.tw/`），均透過 `Intent.ACTION_VIEW` 由外部瀏覽器開啟，不使用內嵌 WebView；App 不代查、不代預約，亦不攔截或儲存身分證號、居留證號、公司統編、講習單號或任何查詢內容。

## 2. Android 權限宣告（`AndroidManifest.xml`）

僅宣告廣告、分析與當機回報運作所必需之最小權限，無需請求任何執行期危險權限（Runtime Permissions）：

| 權限名稱 | 類型 | 用途 |
| --- | --- | --- |
| `android.permission.INTERNET` | 一般權限 | 載入 Google AdMob 廣告、傳送 Firebase Analytics 與 Crashlytics 診斷資訊 |
| `android.permission.ACCESS_NETWORK_STATE` | 一般權限 | 檢查網路連線狀態以配合廣告與診斷 SDK 運作 |
| `com.google.android.gms.permission.AD_ID` | 一般權限 | Google Mobile Ads SDK 讀取 Android 廣告識別碼（AD_ID） |

## 3. 第三方 SDK 與資料揭露現況

### 3.1 Google AdMob（Google Mobile Ads SDK）

- **用途**：於畫面底部顯示固定 `320×50dp` 標準橫幅廣告（`AdSize.BANNER`）。
- **可能處理之資料**：Android 廣告識別碼（AD_ID）、裝置資訊（型號、系統版本、IP 位址與網路狀態）、廣告曝光／點擊等互動與診斷資料。
- **使用者控制**：使用者可透過 Android 系統「設定 ＞ 隱私權／Google ＞ 廣告」重設或刪除廣告 ID 並管理個人化廣告偏好。

### 3.2 Google Analytics for Firebase 與 Firebase Crashlytics（Stage 1 已整合）

- **用途**：了解應用程式啟動與基本工作階段狀況，並收集當機紀錄與診斷資訊以改善穩定性。
- **實作細節**：於 `MainActivity.onCreate()` 讀取裝置之 `Settings.Secure.ANDROID_ID`（SSAID）原始值，分別傳入 `FirebaseAnalytics.setUserId()` 與 `FirebaseCrashlytics.setUserId()`；目前為 Stage 1，尚未加入自訂分析事件。
- **可能處理之資料**：裝置識別碼（Android ID）、裝置與作業系統資訊、IP 推估之概略位置、基本啟動／工作階段互動資料與當機堆疊診斷資料。
- **用途限制**：不收集姓名、電子郵件、聯絡資訊或使用者查詢內容，亦不將分析識別資料用於廣告個人化以外之個人身分識別。

## 4. 對外隱私政策與聯絡管道

- **正式隱私權政策文件**：[PRIVACY.md](../PRIVACY.md)（含繁體中文全文與英文摘要）
- **Google 隱私權政策**：https://policies.google.com/privacy
- **開發者聯絡信箱**：`reson.teng@gmail.com`

## 5. 異動檢查

未來若新增自訂分析事件、調整 SDK 或新增任何權限，應同步更新：
1. 本文件（`docs/privacy.md`）
2. 對外隱私政策（`PRIVACY.md`）
3. Google Play Console 的 Data Safety 聲明
