package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ViolationRepository(private val context: Context) {
  suspend fun loadViolations(): List<ViolationItem> =
    withContext(Dispatchers.IO) {
      val csvText =
        context.assets.open(ASSET_FILE_NAME).bufferedReader(Charsets.UTF_8).use { it.readText() }
      ViolationCsvParser.parse(csvText)
    }

  companion object {
    const val ASSET_FILE_NAME = "violation-2026-draft.csv"
  }
}
