---
title: 機車!紅單 專案總覽
type: overview
app: 機車!紅單
package: com.minwt.reson.ticket
tags:
  - overview
  - android
  - traffic-violations
  - taiwan
updated: 2026-12-26
---

# 機車!紅單 專案總覽

## 1. 產品定位與歷史沿革

「機車!紅單」是一款台灣交通違規罰則離線速查 Android App，原始版本於 2012 年由梅問題教學網與鄧教授合作推出，初衷是讓收到紅單的用路人能快速查對違規條文、應繳金額與記點規定。

2026 重做版以 Kotlin、Jetpack Compose 與 Material 3 重新打造，沿用原套件識別碼 `com.minwt.reson.ticket` 與 2012 年紅印章視覺識別，並從單純機車罰則擴充涵蓋**機車、汽車、行人**三大類別。

- **Google Play**：https://play.google.com/store/apps/details?id=com.minwt.reson.ticket
- **GitHub**：https://github.com/lsteng/ticket-app
- **開發者作品入口**：https://lsteng.github.io/
- **2012 原始介紹（梅問題教學網）**：https://www.minwt.com/mobile/android/5101.html

## 2. 核心功能

### 2.1 三大運具罰則查詢（共 123 筆全本地內建）

App 內建全部罰則資料，離線狀態即可瀏覽與搜尋：

| 運具／類別 | 筆數 | 子分類數 | 說明 |
| --- | ---: | ---: | --- |
| 機車（預設） | 98 | 8 | 完整保留原 `violation-2026-draft.csv` 全部 98 筆，含與 2012 舊版差異對照 |
| 汽車 | 16 | 6 | 收錄常見違規並標示與機車不同之法定級距，附全國法規資料庫單條連結 |
| 行人 | 9 | 3 | 依《道路交通管理處罰條例》第四章行人及第 84 條整理，附官方單條連結 |

- **運具切換**：查詢頁頂部以分段按鈕切換「機車／汽車／行人」，切換後清單、筆數、子分類篩選 chips 與關鍵字搜尋皆僅作用於當前運具。
- **多欄位即時搜尋**：同時比對違規名稱、法條、現行金額說明、備註、編號、與 2012 差異、來源條文與官方來源連結。
- **詳情檢視**：點選任一項目可檢視完整法定金額說明、附帶處分（吊扣／吊銷／講習／記點）、與 2012 差異（若有）、來源條文，以及汽車／行人項目可外開之全國法規資料庫條文連結與查核日期。
- **待確認標記**：條文或級距標記「待確認」之項目維持原文並顯示醒目提醒，避免誤導。

### 2.2 記點與注意事項分頁

整理現行違規記點制度重點、吊扣／吊銷門檻、道安講習折抵與四級逾期繳納概念，並註明一切以最新法規及監理機關裁決為準。

### 2.3 線上違規查詢分頁

提供一鍵開啟交通部公路局「監理服務網」（`https://www.mvdis.gov.tw/`）之外部瀏覽器連結（`Intent.ACTION_VIEW`），不內嵌 WebView，亦不接觸使用者個人查詢資料。

## 3. 視覺設計與品牌延續

- **原版印章 Icon**：方形 `ic_launcher`、圓形 `ic_launcher_round` 與首頁標頭圖示統一使用 2012 原始印章圖檔 `ic_launcher_original.png`（未重繪四字、未使用系統字體）。圓形版採原圖內底取樣淺粉色 `#F3D1D0` 為底，中央置入完整方形印章於 Adaptive Icon 安全區內，紅框不碰圓邊。
- **啟動畫面**：採用官方 AndroidX SplashScreen API（`androidx.core:core-splashscreen`），淺粉底 `#F3D1D0` 配中央原始印章圖，無人為延遲。
- **介面主題**：以米白紙面底色（配細緻淡藍灰直條紋）搭配印章磚紅主色打造 Material 3 介面，並支援深色模式與平板雙欄版面。

## 4. 商業模式與遙測概況

- **廣告**：畫面底部整合 Google AdMob 固定 `320×50dp` 標準橫幅（`AdSize.BANNER`），僅於廣告載入成功時顯示，載入中或失敗時收合為 `0dp` 不佔空白。
- **使用分析與當機回報**：整合 Google Analytics for Firebase 與 Firebase Crashlytics，用於了解啟動與穩定性狀況（詳見 `docs/privacy.md`）。

## 5. 相關文件

- 技術架構與模組分層：[docs/architecture.md](architecture.md)
- 資料來源與核實規範：[docs/data-sources.md](data-sources.md)
- 發布與簽署原則：[docs/release.md](release.md)
- 隱私、權限與第三方 SDK：[docs/privacy.md](privacy.md)
- 開發與程式碼規範：[CODING_STYLE.md](../CODING_STYLE.md)
