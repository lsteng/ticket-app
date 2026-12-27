package com.example

import com.example.ads.AdsConfig
import com.example.ui.screens.MVDIS_OFFICIAL_URL
import com.example.ui.screens.SLP_GUIDE_URL
import com.example.ui.screens.SLP_OFFICIAL_URL
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OfficialLinksAndVersionTest {

  @Test
  fun officialUrls_matchVerifiedGovernmentEndpoints() {
    assertEquals("https://www.mvdis.gov.tw/", MVDIS_OFFICIAL_URL)
    assertEquals("https://slp.mvdis.gov.tw/user/", SLP_OFFICIAL_URL)
    assertEquals("https://slp.mvdis.gov.tw/user/guide", SLP_GUIDE_URL)
    assertTrue(MVDIS_OFFICIAL_URL.startsWith("https://"))
    assertTrue(SLP_OFFICIAL_URL.startsWith("https://"))
    assertTrue(SLP_GUIDE_URL.startsWith("https://"))
  }

  @Test
  fun appBuildConfig_matchesExpectedIdentityAndVersion() {
    assertEquals("com.minwt.reson.ticket", BuildConfig.APPLICATION_ID)
    assertEquals(6, BuildConfig.VERSION_CODE)
    assertEquals("2.3", BuildConfig.VERSION_NAME)
  }

  @Test
  fun productionAdMobBannerUnitId_remainsUnchanged() {
    assertEquals("ca-app-pub-5353921907963752/9214323531", AdsConfig.BANNER_AD_UNIT_ID)
  }
}
