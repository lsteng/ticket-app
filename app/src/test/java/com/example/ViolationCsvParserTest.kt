package com.example

import com.example.data.ViolationCategory
import com.example.data.ViolationCsvParser
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ViolationCsvParserTest {

  private fun readBundledCsv(): String {
    val candidates =
      listOf(
        File("src/main/assets/violation-2026-draft.csv"),
        File("app/src/main/assets/violation-2026-draft.csv"),
      )
    val file = candidates.firstOrNull { it.exists() }
      ?: error("Could not locate bundled violation-2026-draft.csv")
    return file.readText(Charsets.UTF_8)
  }

  @Test
  fun bundledCsv_matchesOriginalAttachmentVerbatim() {
    val bundled = readBundledCsv().removePrefix("\uFEFF").replace("\r\n", "\n").trimEnd()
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
    val items = ViolationCsvParser.parse(readBundledCsv())
    assertEquals(98, items.size)
    assertEquals(98, items.map { it.code }.toSet().size)

    // All 8 categories populated
    val counts = items.groupingBy { it.category }.eachCount()
    assertEquals(ViolationCategory.entries.size, counts.size)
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
}
