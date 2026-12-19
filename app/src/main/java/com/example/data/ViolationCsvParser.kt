package com.example.data

object ViolationCsvParser {
  private val licensePlateCodes =
    setOf("1211", "1213", "1214", "1215", "1216", "1217", "NEW-20", "131", "142", "143", "1515", "171")

  private val driverLicenseCodes =
    setOf(
      "2111", "2113", "2114", "2115", "NEW-06",
      "2214", "2215", "2216", "221", "NEW-07", "NEW-08",
      "231", "NEW-09", "252", "253",
    )

  private val duiDrugsCodes =
    setOf("35112a", "35112b", "35112c", "NEW-01", "NEW-02", "NEW-03", "NEW-04", "NEW-05")

  private val safetyExpresswayCodes =
    setOf("315", "316", "3112", "NEW-21", "3316", "3317", "333a", "333b", "334")

  private val speedDangerPoliceCodes =
    setOf("NEW-12", "NEW-13", "NEW-14", "NEW-15", "6021", "NEW-23", "61122", "61132")

  private val parkingCodes =
    setOf(
      "551", "552", "553", "554",
      "5611", "5612", "5613", "5614", "5615", "5616a", "5619", "5616b", "56110", "562",
    )

  private val equipmentInsuranceCodes =
    setOf("1612", "1616", "NEW-10", "NEW-24", "NEW-11", "0x1", "0x2", "62")

  private val fourTierSameRegex = Regex("""四級皆\s*([\d,]+)""")
  private val deadlineAndMaxRegex =
    Regex("""期限內\s*([\d,]+)／逾期30日內\s*[\d,]+／逾期30–60日\s*[\d,]+／逾期60日以上\s*([\d,]+)""")
  private val singleBaseRegex = Regex("""機車裁罰基準\s*([\d,]+)""")
  private val insuranceBaseRegex = Regex("""期限內繳納（或已投保）基準\s*([\d,]+)""")
  private val startingBaseRegex = Regex("""NT\$([\d,]+)起""")

  fun parse(csvContent: String): List<ViolationItem> {
    val cleanContent = csvContent.removePrefix("\uFEFF")
    val rows = parseRfc4180Rows(cleanContent)
    if (rows.isEmpty()) return emptyList()

    // Skip header row: 編號,違規名稱,法條,現行金額說明,備註,與2012差異,來源條文
    return rows.drop(1).mapNotNull { fields ->
      if (fields.size < 7) return@mapNotNull null
      val code = fields[0].trim()
      if (code.isEmpty()) return@mapNotNull null
      val name = fields[1].trim()
      val law = fields[2].trim()
      val fineDescription = fields[3].trim()
      val remark = fields[4].trim()
      val diffFrom2012 = fields[5].trim()
      val sourceLaw = fields[6].trim()

      val isPending =
        fineDescription.contains("待確認") ||
          law.contains("待確認") ||
          remark.contains("待確認")

      val hasPoints =
        remark.contains("記違規點數") ||
          remark.contains("記1點") ||
          remark.contains("記2點") ||
          remark.contains("記3點") ||
          remark.contains("記點")

      ViolationItem(
        code = code,
        name = name,
        law = law,
        fineDescription = fineDescription,
        remark = remark,
        diffFrom2012 = diffFrom2012,
        sourceLaw = sourceLaw,
        category = resolveCategory(code, law),
        fineSummary = extractFineSummary(fineDescription),
        isPendingConfirmation = isPending,
        hasPointsPenalty = hasPoints,
        transportMode = TransportMode.MOTORCYCLE,
      )
    }
  }

  /**
   * 解析汽車與行人擴充罰則 CSV：
   * 欄位為 運具,編號,分類,違規名稱,法條,現行金額說明,金額摘要,備註,來源條文,官方來源連結,查核日期
   */
  fun parseExtended(csvContent: String): List<ViolationItem> {
    val cleanContent = csvContent.removePrefix("\uFEFF")
    val rows = parseRfc4180Rows(cleanContent)
    if (rows.isEmpty()) return emptyList()

    return rows.drop(1).mapNotNull { fields ->
      if (fields.size < 11) return@mapNotNull null
      val modeKey = fields[0].trim()
      val code = fields[1].trim()
      if (modeKey.isEmpty() || code.isEmpty()) return@mapNotNull null

      val mode = TransportMode.valueOf(modeKey)
      val category = ViolationCategory.valueOf(fields[2].trim())
      val name = fields[3].trim()
      val law = fields[4].trim()
      val fineDescription = fields[5].trim()
      val fineSummary = fields[6].trim().ifEmpty { extractFineSummary(fineDescription) }
      val remark = fields[7].trim()
      val sourceLaw = fields[8].trim()
      val officialSourceUrl = fields[9].trim()
      val verifiedDate = fields[10].trim()

      val isPending =
        fineDescription.contains("待確認") ||
          law.contains("待確認") ||
          remark.contains("待確認")

      val hasPoints =
        remark.contains("記違規點數") ||
          remark.contains("記1點") ||
          remark.contains("記2點") ||
          remark.contains("記3點") ||
          remark.contains("記點")

      ViolationItem(
        code = code,
        name = name,
        law = law,
        fineDescription = fineDescription,
        remark = remark,
        diffFrom2012 = "",
        sourceLaw = sourceLaw,
        category = category,
        fineSummary = fineSummary,
        isPendingConfirmation = isPending,
        hasPointsPenalty = hasPoints,
        transportMode = mode,
        officialSourceUrl = officialSourceUrl,
        verifiedDate = verifiedDate,
      )
    }
  }

  internal fun resolveCategory(code: String, law: String): ViolationCategory {
    return when {
      code in licensePlateCodes -> ViolationCategory.LICENSE_PLATE
      code in driverLicenseCodes -> ViolationCategory.DRIVER_LICENSE
      code in duiDrugsCodes -> ViolationCategory.DUI_DRUGS
      code in safetyExpresswayCodes -> ViolationCategory.SAFETY_EXPRESSWAY
      code in speedDangerPoliceCodes -> ViolationCategory.SPEED_DANGER_POLICE
      code in parkingCodes -> ViolationCategory.PARKING
      code in equipmentInsuranceCodes -> ViolationCategory.EQUIPMENT_INSURANCE
      // All remaining codes (第44/45/48/49/53/53-1/54/60-2-3條) belong to 行駛號誌
      law.contains("第55條") || law.contains("第56條") -> ViolationCategory.PARKING
      law.contains("第35條") -> ViolationCategory.DUI_DRUGS
      else -> ViolationCategory.DRIVING_SIGNALS
    }
  }

  internal fun extractFineSummary(fineDescription: String): String {
    if (fineDescription == "待確認") return "待確認"
    if (fineDescription.startsWith("待確認")) return "待確認（詳見說明）"
    if (fineDescription.startsWith("無對應罰則款")) return "無對應罰則款（待確認）"
    if (fineDescription.startsWith("無罰鍰")) return fineDescription

    val pendingSuffix = if (fineDescription.contains("待確認")) "（待確認）" else ""

    // Cases with multiple sub-tier rules (e.g., 554, NEW-24, 61122, 61132, 482, NEW-16)
    val deadlineMatches = deadlineAndMaxRegex.findAll(fineDescription).toList()
    if (deadlineMatches.size == 1 && !fineDescription.contains("致人受傷")) {
      val base = deadlineMatches[0].groupValues[1]
      val max = deadlineMatches[0].groupValues[2]
      return if (base == max) {
        "NT$$base$pendingSuffix"
      } else {
        "期限內 NT$$base（最高 $max）$pendingSuffix"
      }
    }

    val fourTierMatch = fourTierSameRegex.find(fineDescription)
    if (fourTierMatch != null && !fineDescription.contains("一年內第二次以上") && !fineDescription.contains("致人死亡")) {
      val amount = fourTierMatch.groupValues[1]
      return if (fineDescription.contains("定額")) {
        "NT$$amount 定額$pendingSuffix"
      } else {
        "NT$$amount（四級皆同）$pendingSuffix"
      }
    }

    singleBaseRegex.find(fineDescription)?.let { match ->
      return "機車基準 NT$${match.groupValues[1]}$pendingSuffix"
    }

    insuranceBaseRegex.find(fineDescription)?.let { match ->
      return "期限內 NT$${match.groupValues[1]}（肇事另計）"
    }

    if (fineDescription.startsWith("致人受傷")) {
      return "受傷 18,000–36,000／重傷死亡 36,000"
    }

    if (fineDescription.startsWith("闖紅燈機車")) {
      return "闖紅燈 3,600起／紅燈右轉 1,200起（待確認）"
    }

    if (fineDescription.startsWith("機車期限內基準")) {
      startingBaseRegex.find(fineDescription)?.let { match ->
        return "NT$${match.groupValues[1]}起$pendingSuffix"
      }
    }

    // Fallback: use the statutory range prefix before the first semicolon (verbatim numbers)
    val statutoryPart = fineDescription.substringBefore("；").trim()
    return "$statutoryPart$pendingSuffix"
  }

  private fun parseRfc4180Rows(input: String): List<List<String>> {
    val rows = mutableListOf<List<String>>()
    val currentRow = mutableListOf<String>()
    val currentField = StringBuilder()
    var inQuotes = false
    var i = 0

    while (i < input.length) {
      val ch = input[i]
      if (inQuotes) {
        if (ch == '"') {
          if (i + 1 < input.length && input[i + 1] == '"') {
            currentField.append('"')
            i++
          } else {
            inQuotes = false
          }
        } else {
          currentField.append(ch)
        }
      } else {
        when (ch) {
          '"' -> inQuotes = true
          ',' -> {
            currentRow.add(currentField.toString())
            currentField.setLength(0)
          }
          '\r' -> {
            if (i + 1 < input.length && input[i + 1] == '\n') {
              i++
            }
            currentRow.add(currentField.toString())
            currentField.setLength(0)
            if (currentRow.any { it.isNotBlank() }) {
              rows.add(currentRow.toList())
            }
            currentRow.clear()
          }
          '\n' -> {
            currentRow.add(currentField.toString())
            currentField.setLength(0)
            if (currentRow.any { it.isNotBlank() }) {
              rows.add(currentRow.toList())
            }
            currentRow.clear()
          }
          else -> currentField.append(ch)
        }
      }
      i++
    }

    if (currentField.isNotEmpty() || currentRow.isNotEmpty()) {
      currentRow.add(currentField.toString())
      if (currentRow.any { it.isNotBlank() }) {
        rows.add(currentRow.toList())
      }
    }

    return rows
  }
}
