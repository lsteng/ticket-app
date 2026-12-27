---
title: 發布、簽署與維護原則
type: release
app: 機車!紅單
package: com.minwt.reson.ticket
tags:
  - release
  - google-play
  - play-app-signing
  - maintenance
updated: 2026-12-27
---

# 發布、簽署與維護原則

> 本文件記載長期適用的發布與維護作業原則，不綁定特定版本號或審查狀態；實際發版紀錄以 Git 標籤與 Google Play Console 為準。

## 1. 應用程式識別與重上架背景

- **Application ID / Package**：`com.minwt.reson.ticket`（沿用 2012 年原套件名稱）
- **商店頁面**：https://play.google.com/store/apps/details?id=com.minwt.reson.ticket
- **開發者網站／作品入口**：https://lsteng.github.io/

2012 年原版曾因舊時代 target API 政策自 Google Play 下架；2026 年重做版以相同 `applicationId` 與 Google Play App Signing 機制重新上架延續原 App 識別。

## 2. 簽署與金鑰安全原則

- **Play App Signing 代管正式金鑰**：正式對外發布的 App Signing Key 已匯入 Google Play App Signing，由 Google 代管。
- **本機／外部環境完成簽署**：所有正式版 AAB／APK 之建置與簽署作業均於開發者本機或受控外部環境執行，**不透過 AI Studio 進行簽署或送審**。
- **機密嚴格隔離**：Upload key、keystore 檔案與任何簽署密碼**絕不納入版本庫、絕不寫入任何專案文件，亦絕不提供給 AI Studio**。若 upload key 遺失，依 Google Play Console 官方流程申請重設。

## 3. AI Studio 與 GitHub 同步注意事項

- **`app/google-services.json` 檢查與還原**：
  - 本專案已整合 Google Analytics for Firebase 與 Firebase Crashlytics，目前將 `app/google-services.json` 不進版控，CI 由 Secret 注入。
  - 從 AI Studio 同步程式碼至 GitHub 時，平台可能會將 `app/google-services.json` 移除；**每次同步推送後務必檢查該檔是否存在**，若原本存在但被刪除，須立即從版控歷史還原後再進行正式建置。
- **不於程式碼中提交本機設定檔**：`local.properties`、`.env`、`*.jks`、`*.keystore` 等均已列於 `.gitignore`，不應誤提交。

## 4. 商店資產與網站設定

- **商店素材不進 Repo**：Google Play 商店主題圖（Feature Graphic）與各裝置截圖不納入本專案 repo，統一於 Google Play Console 上傳與管理。
- **商店圖示與版式原則**：商店圖示維持 2012 原版印章圖，主題圖版式與開發者其他作品維持一致風格（圖示置左、標題置右）。
- **`app-ads.txt` 驗證**：已部署於開發者網站根網域 `https://lsteng.github.io/app-ads.txt` 供 AdMob 抓取驗證，本 App repo 不另行啟用 GitHub Pages，亦不於 App repo 放置 `app-ads.txt`。

## 5. 發版前檢查清單

GitHub Actions CI 使用 Java 21 執行 `./gradlew testDebugUnitTest assembleDebug`。

於本機準備正式版 AAB 前，建議依序確認以下項目：

1. **測試通過**：於本地執行 `./gradlew :app:testDebugUnitTest`，確認罰則資料完整性、橫幅狀態與官方連結／版本測試全數通過。
2. **設定檔齊全**：確認 `app/google-services.json` 存在且為對應正式專案設定；確認 `AndroidManifest.xml` 與 `AdsConfig.kt` 均為正式 AdMob ID（無殘留測試 ID）。
3. **廣告行為正常**：確認底部 AdMob 橫幅為固定 `320×50dp` 標準橫幅，載入前與失敗時不留空白，且不遮擋清單或導覽列。
4. **隱私與 Data Safety 一致**：若新增或變更 SDK、權限或遙測項目，須同步更新 `PRIVACY.md`、`docs/privacy.md` 及 Google Play Console 的 Data Safety 表單。
5. **版本遞增與本機簽署**：於本機依需求調整 `versionCode` 與 `versionName` 後進行 release bundle 建置與簽署，再上傳至 Google Play Console 測試軌道或正式軌道。
