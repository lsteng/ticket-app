package com.example.data

enum class ViolationCategory(val displayName: String) {
  LICENSE_PLATE("牌照行照"),
  DRIVER_LICENSE("駕照無照"),
  DUI_DRUGS("酒駕毒駕"),
  DRIVING_SIGNALS("行駛號誌"),
  SAFETY_EXPRESSWAY("裝備與快道"),
  SPEED_DANGER_POLICE("超速危駕稽查"),
  PARKING("停車臨停"),
  EQUIPMENT_INSURANCE("改裝噪音保險"),
}

data class ViolationItem(
  val code: String,
  val name: String,
  val law: String,
  val fineDescription: String,
  val remark: String,
  val diffFrom2012: String,
  val sourceLaw: String,
  val category: ViolationCategory,
  val fineSummary: String,
  val isPendingConfirmation: Boolean,
  val hasPointsPenalty: Boolean,
) {
  fun matchesQuery(normalizedQuery: String): Boolean {
    if (normalizedQuery.isEmpty()) return true
    return name.contains(normalizedQuery, ignoreCase = true) ||
      law.contains(normalizedQuery, ignoreCase = true) ||
      fineDescription.contains(normalizedQuery, ignoreCase = true) ||
      remark.contains(normalizedQuery, ignoreCase = true) ||
      code.contains(normalizedQuery, ignoreCase = true) ||
      diffFrom2012.contains(normalizedQuery, ignoreCase = true) ||
      sourceLaw.contains(normalizedQuery, ignoreCase = true) ||
      category.displayName.contains(normalizedQuery, ignoreCase = true)
  }
}
