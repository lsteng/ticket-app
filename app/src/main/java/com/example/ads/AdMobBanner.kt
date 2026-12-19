package com.example.ads

import android.view.View
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.gms.ads.AdListener
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.android.gms.ads.LoadAdError

private val STANDARD_BANNER_WIDTH = 320.dp
private val STANDARD_BANNER_HEIGHT = 50.dp

enum class BannerAdState {
  LOADING,
  LOADED,
  FAILED,
}

internal data class BannerLayoutMetrics(
  val hostWidthPx: Int,
  val hostHeightPx: Int,
  val childWidthPx: Int,
  val childHeightPx: Int,
  val childOffsetXPx: Int,
)

internal fun BannerAdState.shouldOccupySpace(): Boolean = this == BannerAdState.LOADED

internal fun nextBannerStateOnLoaded(): BannerAdState = BannerAdState.LOADED

internal fun nextBannerStateOnFailed(): BannerAdState = BannerAdState.FAILED

/**
 * 計算標準橫幅（320×50dp）之測量與佔位尺寸：
 * - [BannerAdState.LOADING] / [BannerAdState.FAILED]：外層佔位嚴格為 0×0px，不留空白；
 *   但仍以實際廣告尺寸測量子 View，確保 [AdView] 在背景可正常完成載入流程。
 * - [BannerAdState.LOADED]：固定 50dp 高、最大 320dp 寬置中，窄螢幕自動夾緊避免溢出。
 */
internal fun computeBannerLayoutMetrics(
  state: BannerAdState,
  availableWidthPx: Int,
  hasBoundedWidth: Boolean,
  bannerWidthPx: Int,
  bannerHeightPx: Int,
): BannerLayoutMetrics {
  val childWidthPx =
    if (hasBoundedWidth && availableWidthPx > 0) {
      minOf(availableWidthPx, bannerWidthPx)
    } else {
      bannerWidthPx
    }

  if (!state.shouldOccupySpace()) {
    return BannerLayoutMetrics(
      hostWidthPx = 0,
      hostHeightPx = 0,
      childWidthPx = childWidthPx,
      childHeightPx = bannerHeightPx,
      childOffsetXPx = 0,
    )
  }

  val hostWidthPx = if (hasBoundedWidth) availableWidthPx else childWidthPx
  val childOffsetXPx = ((hostWidthPx - childWidthPx) / 2).coerceAtLeast(0)
  return BannerLayoutMetrics(
    hostWidthPx = hostWidthPx,
    hostHeightPx = bannerHeightPx,
    childWidthPx = childWidthPx,
    childHeightPx = bannerHeightPx,
    childOffsetXPx = childOffsetXPx,
  )
}

/**
 * 底部標準橫幅廣告位（Google Mobile Ads Standard Banner，固定 320×50dp，`AdSize.BANNER`）。
 * 僅在 `AdListener.onAdLoaded()` 確認載入成功後才顯示版位、分隔線與背景；
 * 初始載入中或 `onAdFailedToLoad()` 失敗時嚴格為 0dp，不預留任何空白空間，亦不無限重試。
 */
@Composable
fun AdMobBanner(modifier: Modifier = Modifier) {
  if (LocalInspectionMode.current) {
    // 預覽模式比照初始未載入狀態，不預留 320×50 空白區塊
    return
  }

  val context = LocalContext.current
  var adState by remember { mutableStateOf(BannerAdState.LOADING) }
  val isLoaded = adState.shouldOccupySpace()

  val adView =
    remember(context) {
      AdView(context).apply {
        adUnitId = AdsConfig.BANNER_AD_UNIT_ID
        setAdSize(AdSize.BANNER)
        visibility = View.INVISIBLE
      }
    }

  DisposableEffect(adView) {
    var disposed = false
    adView.adListener =
      object : AdListener() {
        override fun onAdLoaded() {
          if (!disposed) {
            adView.visibility = View.VISIBLE
            adState = nextBannerStateOnLoaded()
          }
        }

        override fun onAdFailedToLoad(adError: LoadAdError) {
          if (!disposed) {
            adView.visibility = View.INVISIBLE
            adState = nextBannerStateOnFailed()
          }
        }
      }
    adView.loadAd(AdRequest.Builder().build())

    onDispose {
      disposed = true
      adView.adListener = object : AdListener() {}
      adView.destroy()
    }
  }

  // 保持單一穩定的 AndroidView composition 節點，避免狀態切換時重新建立或重複 loadAd。
  // 未載入／失敗時不套用呼叫端 modifier（含 navigationBarsPadding）、不繪製背景與分隔線，總高度為 0dp。
  Surface(
    modifier =
      if (isLoaded) {
        modifier.fillMaxWidth().testTag("admob_banner_container")
      } else {
        Modifier.testTag("admob_banner_hidden_host")
      },
    color = if (isLoaded) MaterialTheme.colorScheme.surface else Color.Transparent,
  ) {
    Column(modifier = if (isLoaded) Modifier.fillMaxWidth() else Modifier) {
      if (isLoaded) {
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      }
      BannerAdSlotHost(
        adState = adState,
        adView = adView,
      )
    }
  }
}

@Composable
private fun BannerAdSlotHost(
  adState: BannerAdState,
  adView: AdView,
) {
  val isLoaded = adState.shouldOccupySpace()
  Layout(
    modifier =
      if (isLoaded) {
        Modifier.fillMaxWidth().height(STANDARD_BANNER_HEIGHT)
      } else {
        Modifier.clipToBounds()
      },
    content = {
      AndroidView(
        factory = { adView },
        modifier =
          Modifier.widthIn(max = STANDARD_BANNER_WIDTH)
            .fillMaxWidth()
            .height(STANDARD_BANNER_HEIGHT)
            .clipToBounds()
            .testTag("admob_standard_banner_view"),
      )
    },
  ) { measurables, constraints ->
    val metrics =
      computeBannerLayoutMetrics(
        state = adState,
        availableWidthPx = constraints.maxWidth,
        hasBoundedWidth = constraints.hasBoundedWidth,
        bannerWidthPx = STANDARD_BANNER_WIDTH.roundToPx(),
        bannerHeightPx = STANDARD_BANNER_HEIGHT.roundToPx(),
      )
    val childConstraints = Constraints.fixed(metrics.childWidthPx, metrics.childHeightPx)
    val placeable = measurables.first().measure(childConstraints)
    layout(metrics.hostWidthPx, metrics.hostHeightPx) {
      placeable.placeRelative(metrics.childOffsetXPx, 0)
    }
  }
}
