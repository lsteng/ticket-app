package com.example

import com.example.ads.BannerAdState
import com.example.ads.computeBannerLayoutMetrics
import com.example.ads.nextBannerStateOnFailed
import com.example.ads.nextBannerStateOnLoaded
import com.example.ads.shouldOccupySpace
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AdMobBannerStateTest {

  @Test
  fun bannerState_occupiesZeroSpaceWhenLoadingOrFailed_andExpandsOnlyWhenLoaded() {
    val initial = BannerAdState.LOADING
    assertFalse(initial.shouldOccupySpace())

    val failedFromInitial = nextBannerStateOnFailed()
    assertEquals(BannerAdState.FAILED, failedFromInitial)
    assertFalse(failedFromInitial.shouldOccupySpace())

    val loaded = nextBannerStateOnLoaded()
    assertEquals(BannerAdState.LOADED, loaded)
    assertTrue(loaded.shouldOccupySpace())

    // Subsequent refresh failure must collapse back to zero height
    val failedAfterLoad = nextBannerStateOnFailed()
    assertEquals(BannerAdState.FAILED, failedAfterLoad)
    assertFalse(failedAfterLoad.shouldOccupySpace())
  }

  @Test
  fun computeBannerLayoutMetrics_reportsZeroHostDimensionsWhenLoadingOrFailed() {
    for (state in listOf(BannerAdState.LOADING, BannerAdState.FAILED)) {
      val metrics =
        computeBannerLayoutMetrics(
          state = state,
          availableWidthPx = 412,
          hasBoundedWidth = true,
          bannerWidthPx = 320,
          bannerHeightPx = 50,
        )
      assertEquals(0, metrics.hostWidthPx)
      assertEquals(0, metrics.hostHeightPx)
      // Child AdView still measured with valid 320x50 dimensions so AdMob SDK can load
      assertEquals(320, metrics.childWidthPx)
      assertEquals(50, metrics.childHeightPx)
    }
  }

  @Test
  fun computeBannerLayoutMetrics_centersFixed320x50WhenLoadedOnPhoneAndTablet() {
    val phone =
      computeBannerLayoutMetrics(
        state = BannerAdState.LOADED,
        availableWidthPx = 412,
        hasBoundedWidth = true,
        bannerWidthPx = 320,
        bannerHeightPx = 50,
      )
    assertEquals(412, phone.hostWidthPx)
    assertEquals(50, phone.hostHeightPx)
    assertEquals(320, phone.childWidthPx)
    assertEquals(50, phone.childHeightPx)
    assertEquals(46, phone.childOffsetXPx)

    val tablet =
      computeBannerLayoutMetrics(
        state = BannerAdState.LOADED,
        availableWidthPx = 1024,
        hasBoundedWidth = true,
        bannerWidthPx = 320,
        bannerHeightPx = 50,
      )
    assertEquals(1024, tablet.hostWidthPx)
    assertEquals(50, tablet.hostHeightPx)
    assertEquals(320, tablet.childWidthPx)
    assertEquals(50, tablet.childHeightPx)
    assertEquals(352, tablet.childOffsetXPx)
  }

  @Test
  fun computeBannerLayoutMetrics_clampsWidthWithoutOverflowOnNarrowScreen() {
    val narrow =
      computeBannerLayoutMetrics(
        state = BannerAdState.LOADED,
        availableWidthPx = 280,
        hasBoundedWidth = true,
        bannerWidthPx = 320,
        bannerHeightPx = 50,
      )
    assertEquals(280, narrow.hostWidthPx)
    assertEquals(50, narrow.hostHeightPx)
    assertEquals(280, narrow.childWidthPx)
    assertEquals(50, narrow.childHeightPx)
    assertEquals(0, narrow.childOffsetXPx)
  }
}
