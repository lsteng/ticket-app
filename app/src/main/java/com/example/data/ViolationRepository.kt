package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ViolationRepository(private val context: Context) {
  suspend fun loadViolations(): List<ViolationItem> =
    withContext(Dispatchers.IO) {
      val motorcycleCsv =
        context.assets.open(MOTORCYCLE_ASSET_FILE_NAME).bufferedReader(Charsets.UTF_8).use {
          it.readText()
        }
      val extendedCsv =
        context.assets.open(EXTENDED_ASSET_FILE_NAME).bufferedReader(Charsets.UTF_8).use {
          it.readText()
        }
      ViolationCsvParser.parse(motorcycleCsv) + ViolationCsvParser.parseExtended(extendedCsv)
    }

  companion object {
    const val ASSET_FILE_NAME = "violation-2026-draft.csv"
    const val MOTORCYCLE_ASSET_FILE_NAME = ASSET_FILE_NAME
    const val EXTENDED_ASSET_FILE_NAME = "violation-car-pedestrian-2026.csv"
  }
}
