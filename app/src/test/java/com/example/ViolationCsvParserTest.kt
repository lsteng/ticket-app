package com.example

import com.example.data.TransportMode
import com.example.data.ViolationCategory
import com.example.data.ViolationCsvParser
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ViolationCsvParserTest {

  private fun readAsset(fileName: String): String {
    val candidates =
      listOf(
        File("src/main/assets/$fileName"),
        File("app/src/main/assets/$fileName"),
      )
    val file = candidates.firstOrNull { it.exists() }
      ?: error("Could not locate bundled asset $fileName")
    return file.readText(Charsets.UTF_8)
  }

  @Test
  fun bundledCsv_matchesOriginalAttachmentVerbatim() {
    val bundled = readAsset("violation-2026-draft.csv").removePrefix("\uFEFF").replace("\r\n", "\n").trimEnd()
    val originalCandidates =
      listOf(
        File("../public/assets/aistudio/violation-2026-draft_de4d126c.csv"),
        File("public/assets/aistudio/violation-2026-draft_de4d126c.csv"),
      )
    val originalFile = originalCandidates.firstOrNull { it.exists() }
    if (originalFile != null) {
      val original = originalFile.readText(Charsets.UTF_8).removePrefix("\uFEFF").replace("\r\n", "\n").trimEnd()
      assertEquals("Bundled CSV must match attached source CSV verbatim", original, bundled)
    }
  }

  @Test
  fun parse_loadsAll98RecordsWithValidCategoriesAndKeySpots() {
    val items = ViolationCsvParser.parse(readAsset("violation-2026-draft.csv"))
    assertEquals(98, items.size)
    assertEquals(98, items.map { it.code }.toSet().size)
    assertTrue(items.all { it.transportMode == TransportMode.MOTORCYCLE })

    // All 8 motorcycle categories populated
    val expectedMotorcycleCategories =
      setOf(
        ViolationCategory.LICENSE_PLATE,
        ViolationCategory.DRIVER_LICENSE,
        ViolationCategory.DUI_DRUGS,
        ViolationCategory.DRIVING_SIGNALS,
        ViolationCategory.SAFETY_EXPRESSWAY,
        ViolationCategory.SPEED_DANGER_POLICE,
        ViolationCategory.PARKING,
        ViolationCategory.EQUIPMENT_INSURANCE,
      )
    val counts = items.groupingBy { it.category }.eachCount()
    assertEquals(expectedMotorcycleCategories, counts.keys)
    assertEquals(98, counts.values.sum())

    // Spot-check 酒駕, 安全帽, 無照 exact verbatim fine descriptions
    val dui1 = items.find { it.code == "35112a" }
    assertNotNull(dui1)
    assertEquals(
      "法定 NT\$機車18,000–120,000；裁罰基準（機車）期限內 27,000／逾期30日內 29,700／逾期30–60日 35,100／逾期60日以上 40,500",
      dui1!!.fineDescription,
    )

    val helmet = items.find { it.code == "316" }
    assertNotNull(helmet)
    assertEquals("法定 NT\$500定額；裁罰基準（機車）四級皆 500", helmet!!.fineDescription)

    val noLicense = items.find { it.code == "2111" }
    assertNotNull(noLicense)
    assertEquals(
      "法定 NT\$機車18,000–36,000；裁罰基準（機車）期限內 18,000／逾期30日內 19,800／逾期30–60日 23,400／逾期60日以上 27,000",
      noLicense!!.fineDescription,
    )

    // Spot-check 待確認 flagging
    val pending = items.find { it.code == "333b" }
    assertNotNull(pending)
    assertEquals("待確認", pending!!.fineDescription)
    assertTrue(pending.isPendingConfirmation)

    // Spot-check multi-field search
    assertTrue(items.any { it.matchesQuery("酒駕") })
    assertTrue(items.any { it.matchesQuery("安全帽") })
    assertTrue(items.any { it.matchesQuery("無照") })
    assertTrue(items.any { it.matchesQuery("第31條第6項") })
  }

  @Test
  fun parseExtended_loadsVerifiedCarAndPedestrianRecordsWithOfficialSources() {
    val motorcycleItems = ViolationCsvParser.parse(readAsset("violation-2026-draft.csv"))
    val extendedItems = ViolationCsvParser.parseExtended(readAsset("violation-car-pedestrian-2026.csv"))

    val carItems = extendedItems.filter { it.transportMode == TransportMode.CAR }
    val pedestrianItems = extendedItems.filter { it.transportMode == TransportMode.PEDESTRIAN }

    assertEquals(16, carItems.size)
    assertEquals(9, pedestrianItems.size)
    assertEquals(25, extendedItems.size)

    // Unique codes across all 3 transport modes (98 + 16 + 9 = 123)
    val allItems = motorcycleItems + extendedItems
    assertEquals(123, allItems.size)
    assertEquals(123, allItems.map { it.code }.toSet().size)

    // Every new car & pedestrian item must have non-empty official law, source, URL, and verified date
    extendedItems.forEach { item ->
      assertTrue("Law missing for ${item.code}", item.law.contains("道路交通管理處罰條例"))
      assertTrue("Source law blank for ${item.code}", item.sourceLaw.isNotBlank())
      assertTrue(
        "Official source URL must point to law.moj.gov.tw for ${item.code}",
        item.officialSourceUrl.startsWith("https://law.moj.gov.tw/"),
      )
      assertTrue("Verified date blank for ${item.code}", item.verifiedDate.matches(Regex("""\d{4}-\d{2}-\d{2}""")))
      assertTrue("Fine description blank for ${item.code}", item.fineDescription.isNotBlank())
      if (item.isPendingConfirmation) {
        assertTrue(
          "Pending item ${item.code} must explicitly mark 待確認 without fabricated amount",
          item.fineDescription.contains("待確認") || item.remark.contains("待確認"),
        )
      }
    }

    // All 25 extended items are verified from official law.moj.gov.tw statutory clauses (0 unverified)
    assertFalse(extendedItems.any { it.isPendingConfirmation })

    // Spot-check Car fines that differ from Motorcycle under the same article
    val carNoLicense = carItems.find { it.code == "CAR-21-1" }
    assertNotNull(carNoLicense)
    assertTrue(carNoLicense!!.fineDescription.contains("36,000–60,000"))

    val carDui = carItems.find { it.code == "CAR-35-1" }
    assertNotNull(carDui)
    assertTrue(carDui!!.fineDescription.contains("36,000–150,000"))

    val carPhone = carItems.find { it.code == "CAR-31-1-1" }
    assertNotNull(carPhone)
    assertTrue(carPhone!!.fineDescription.contains("3,000"))

    val carSeatbelt = carItems.find { it.code == "CAR-31-1" }
    assertNotNull(carSeatbelt)
    assertTrue(carSeatbelt!!.fineDescription.contains("1,500"))
    assertTrue(carSeatbelt.fineDescription.contains("3,000–6,000"))

    // Spot-check Pedestrian rules
    val pedCross = pedestrianItems.find { it.code == "PED-78-1-3" }
    assertNotNull(pedCross)
    assertTrue(pedCross!!.fineDescription.contains("500"))

    val pedRailway = pedestrianItems.find { it.code == "PED-80" }
    assertNotNull(pedRailway)
    assertTrue(pedRailway!!.fineDescription.contains("4,800"))

    // Verify mode-scoped search isolation
    assertTrue(carItems.any { it.matchesQuery("安全帶") })
    assertFalse(pedestrianItems.any { it.matchesQuery("安全帶") })
    assertTrue(pedestrianItems.any { it.matchesQuery("穿越車道") })
    assertFalse(carItems.any { it.matchesQuery("穿越車道") })
  }
}
