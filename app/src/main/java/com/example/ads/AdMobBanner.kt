package com.example.ads

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

private val STANDARD_BANNER_WIDTH = 320.dp
private val STANDARD_BANNER_HEIGHT = 50.dp

/**
 * 底部固定標準橫幅廣告位（Google Mobile Ads Standard Banner，固定 320×50dp）。
 * 置於底部導覽列上方（或平板右側主內容區底部），載入前即固定佔位 50dp 高、最大 320dp 寬置中，
 * 避免載入前後版面跳動，且在窄螢幕上不溢出。
 */
@Composable
fun AdMobBanner(modifier: Modifier = Modifier) {
  val isPreview = LocalInspectionMode.current

  Surface(
    modifier = modifier.fillMaxWidth().testTag("admob_banner_container"),
    color = MaterialTheme.colorScheme.surface,
  ) {
    Column(modifier = Modifier.fillMaxWidth()) {
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Box(
        modifier = Modifier.fillMaxWidth().height(STANDARD_BANNER_HEIGHT),
        contentAlignment = Alignment.Center,
      ) {
        if (isPreview) {
          Box(
            modifier =
              Modifier.widthIn(max = STANDARD_BANNER_WIDTH)
                .fillMaxWidth()
                .height(STANDARD_BANNER_HEIGHT)
                .clipToBounds(),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = "AdMob Standard Banner 320×50（預覽）",
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        } else {
          val context = LocalContext.current
          val adView =
            remember(context) {
              AdView(context).apply {
                adUnitId = AdsConfig.BANNER_AD_UNIT_ID
                setAdSize(AdSize.BANNER)
                loadAd(AdRequest.Builder().build())
              }
            }

          DisposableEffect(adView) {
            onDispose {
              adView.destroy()
            }
          }

          AndroidView(
            factory = { adView },
            modifier =
              Modifier.widthIn(max = STANDARD_BANNER_WIDTH)
                .fillMaxWidth()
                .height(STANDARD_BANNER_HEIGHT)
                .clipToBounds()
                .testTag("admob_standard_banner_view"),
          )
        }
      }
    }
  }
}
