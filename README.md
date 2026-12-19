# 機車!紅單（2026 重做版）

台灣機車交通違規罰則查詢 Android App，為 2012 年舊版「機車!紅單」（`com.minwt.reson.ticket`）以 Kotlin、Jetpack Compose 與 Material 3 重新打造之現代版本。

> **上架與 Package 說明**：目前開發階段暫使用獨立 `applicationId`（`com.aistudio.scooterticket.kxmpvr`），後續正式上架 Google Play 時將改回既有 package **`com.minwt.reson.ticket`**，並沿用既有 Play App Signing 金鑰簽署更新。

## 視覺與素材沿革

- **沿用 2012 舊版印章概念重製**：
  - **Launcher Adaptive Icon**：沿用 2012 舊版紅色印章風格，以高解析度向量圖重製為紅色方形印章邊框、米白紙色底（配淡藍灰細直條紋）與 2×2 排列之紅色篆刻感「機車紅單」四字。
  - **主題配色**：以米白紙面底色（搭配細緻淡藍灰直條紋紙感）與紅色印章主色建立 Material 3 Light Theme（亦提供對應 Dark Theme），卡片維持高對比與清晰可讀性。
  - **功能圖示**：搜尋、清單、法條與資訊等圖示全面以 Material Symbols 向量圖示重製，取代舊版低解析度點陣小圖示。

## 功能特色

- **罰則查詢（98 筆全本地內建）**：
  - 首屏顯示違規清單（名稱、法條、分類、編號與金額摘要），點選進入詳情檢視完整「現行金額說明」、「備註與附帶處分」、「與 2012 舊版差異」及「來源條文」。
  - 標示「待確認」之條目完整保留原文並加上提醒標記。
  - 支援多欄位即時關鍵字搜尋（比對違規名稱、法條、現行金額說明、備註、編號、與 2012 差異與來源條文）。
  - 支援 8 大機車常見分類快速篩選：`牌照行照`、`駕照無照`、`酒駕毒駕`、`行駛號誌`、`裝備與快道`、`超速危駕稽查`、`停車臨停`、`改裝噪音保險`。
- **注意事項**：整理現行違規記點制度（1 年內記點達 12 點吊扣駕照 2 個月、2 年內吊扣 2 次再犯吊銷駕照、道安講習折抵記點與四級逾期基準），並註明以最新法規為準。
- **違規查詢連結**：提供一鍵按鈕以外部瀏覽器（`Intent.ACTION_VIEW`）開啟交通部公路局監理服務網（`https://www.mvdis.gov.tw/`），不使用內嵌 WebView。
- **自適應版面與底部橫幅廣告**：採用 Material 3，手機為單欄＋底部導覽列；折疊機與平板（寬度 $\ge$ 840dp）切換為側邊導覽列＋左清單右詳情雙欄模式。底部整合 Google Mobile Ads（AdMob）Anchored Adaptive Banner，固定於底部導覽列上方（平板置於右側主內容區底部），不遮擋清單內容與導覽列。

## AdMob 廣告設定（上架前必讀）

目前專案內建為 **Google 官方測試廣告 ID**，僅供開發與測試使用；**正式上架 Google Play 前，必須替換為正式 AdMob App ID 與廣告單元 ID**（共需修改以下兩處）：

1. **`app/src/main/AndroidManifest.xml`**：將 `com.google.android.gms.ads.APPLICATION_ID` 由測試 ID（`ca-app-pub-3940256099942544~3347511713`）換成正式 AdMob App ID。
2. **`app/src/main/java/com/example/ads/AdsConfig.kt`**：將 `BANNER_AD_UNIT_ID` 由測試 ID（`ca-app-pub-3940256099942544/6300978111`）換成正式 AdMob 橫幅廣告單元 ID。

## 資料來源與更新日期

- **內建原始資料檔**：`app/src/main/assets/violation-2026-draft.csv`（原封不動收錄附檔 `violation-2026-draft.csv` 全部 98 筆資料，未自行編造、刪減或修改金額數字）。
- **法規依據**：《道路交通管理處罰條例》與《違反道路交通管理事件統一裁罰基準表》（及相關之強制汽車責任保險法、空氣污染防制法條文）。
- **資料更新日期**：`2026-12`。
- **免責聲明**：本 App 資料僅供參考，實際罰鍰金額、記點與附帶處分悉以監理機關最新公告與裁決為準。

## 隱私與權限說明

- **App 本身不收集任何個人資料**，罰則資料全數內建於本地，離線即可查詢。
- **無登入、無定位、無自建行為分析 SDK、無第三方 API key**。
- **含 Google AdMob 橫幅廣告**：為顯示廣告，已宣告 Google Mobile Ads SDK 所需之 `INTERNET`、`ACCESS_NETWORK_STATE` 與 `com.google.android.gms.permission.AD_ID` 權限；AdMob 可能依 Google 隱私權政策收集廣告 ID、裝置資訊與廣告互動資料。
- 聯絡信箱：`reson.teng@gmail.com`，詳見 [PRIVACY.md](PRIVACY.md)。

## 授權

本專案採用 MIT License，詳見 [LICENSE](LICENSE)。
