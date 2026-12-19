package com.example.ads

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView

/**
 * 底部固定自適應橫幅廣告位（Google Mobile Ads Anchored Adaptive Banner）。
 * 置於底部導覽列上方（或平板右側主內容區底部），不遮擋清單內容與導覽操作。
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
      if (isPreview) {
        Box(
          modifier = Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 16.dp),
          contentAlignment = Alignment.Center,
        ) {
          Text(
            text = "AdMob Adaptive Banner（測試廣告預覽）",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      } else {
        BoxWithConstraints(
          modifier = Modifier.fillMaxWidth(),
          contentAlignment = Alignment.Center,
        ) {
          val context = LocalContext.current
          val adWidthDp = maxWidth.value.toInt().coerceAtLeast(320)
          val adSize =
            remember(adWidthDp) {
              AdSize.getLargeAnchoredAdaptiveBannerAdSize(context, adWidthDp)
            }
          val adView =
            remember(adSize) {
              AdView(context).apply {
                adUnitId = AdsConfig.BANNER_AD_UNIT_ID
                setAdSize(adSize)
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
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    }
  }
}
