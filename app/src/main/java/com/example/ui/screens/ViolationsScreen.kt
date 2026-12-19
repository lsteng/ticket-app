package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.FilterAltOff
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.TransportMode
import com.example.data.ViolationCategory
import com.example.data.ViolationItem
import com.example.ui.ViolationLoadState
import com.example.ui.ViolationUiState

private fun quickSearchKeywordsFor(mode: TransportMode): List<String> =
  when (mode) {
    TransportMode.MOTORCYCLE -> listOf("酒駕", "安全帽", "無照", "闖紅燈", "併排", "待確認")
    TransportMode.CAR -> listOf("酒駕", "安全帶", "超速", "闖紅燈", "無照", "未禮讓")
    TransportMode.PEDESTRIAN -> listOf("穿越", "紅燈", "人行道", "平交道", "奔跑", "寵物")
  }

@Composable
fun ViolationsScreen(
  uiState: ViolationUiState,
  isDualPane: Boolean,
  onTransportModeSelect: (TransportMode) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onCategorySelect: (ViolationCategory?) -> Unit,
  onResetFilters: () -> Unit,
  onViolationSelect: (ViolationItem) -> Unit,
  onClearSelectedViolation: () -> Unit,
  modifier: Modifier = Modifier,
) {
  when (val loadState = uiState.loadState) {
    is ViolationLoadState.Loading -> {
      Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
      }
    }
    is ViolationLoadState.Error -> {
      Box(
        modifier = modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Text(
          text = loadState.message,
          style = MaterialTheme.typography.bodyLarge,
          color = MaterialTheme.colorScheme.error,
        )
      }
    }
    is ViolationLoadState.Ready -> {
      if (isDualPane) {
        Row(modifier = modifier.fillMaxSize()) {
          ViolationsListPane(
            uiState = uiState,
            highlightedCode = (uiState.selectedViolation ?: uiState.filteredViolations.firstOrNull())?.code,
            onTransportModeSelect = onTransportModeSelect,
            onSearchQueryChange = onSearchQueryChange,
            onCategorySelect = onCategorySelect,
            onResetFilters = onResetFilters,
            onViolationSelect = onViolationSelect,
            modifier = Modifier.weight(0.45f).fillMaxHeight(),
          )
          VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          val activeItem = uiState.selectedViolation ?: uiState.filteredViolations.firstOrNull()
          if (activeItem != null) {
            ViolationDetailPane(
              item = activeItem,
              showBackButton = false,
              onBack = {},
              modifier = Modifier.weight(0.55f).fillMaxHeight(),
            )
          } else {
            Box(
              modifier = Modifier.weight(0.55f).fillMaxHeight().padding(32.dp),
              contentAlignment = Alignment.Center,
            ) {
              Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp),
              ) {
                Icon(
                  imageVector = Icons.Filled.ReceiptLong,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.outline,
                  modifier = Modifier.size(48.dp),
                )
                Text(
                  text = stringResource(R.string.select_violation_prompt),
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
        }
      } else {
        val selected = uiState.selectedViolation
        if (selected != null) {
          ViolationDetailPane(
            item = selected,
            showBackButton = true,
            onBack = onClearSelectedViolation,
            modifier = modifier.fillMaxSize(),
          )
        } else {
          ViolationsListPane(
            uiState = uiState,
            highlightedCode = null,
            onTransportModeSelect = onTransportModeSelect,
            onSearchQueryChange = onSearchQueryChange,
            onCategorySelect = onCategorySelect,
            onResetFilters = onResetFilters,
            onViolationSelect = onViolationSelect,
            modifier = modifier.fillMaxSize(),
          )
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun ViolationsListPane(
  uiState: ViolationUiState,
  highlightedCode: String?,
  onTransportModeSelect: (TransportMode) -> Unit,
  onSearchQueryChange: (String) -> Unit,
  onCategorySelect: (ViolationCategory?) -> Unit,
  onResetFilters: () -> Unit,
  onViolationSelect: (ViolationItem) -> Unit,
  modifier: Modifier = Modifier,
) {
  val focusManager = LocalFocusManager.current
  val hasActiveFilter = uiState.searchQuery.isNotBlank() || uiState.selectedCategory != null
  val activeMode = uiState.selectedTransportMode
  val searchPlaceholderRes =
    when (activeMode) {
      TransportMode.MOTORCYCLE -> R.string.search_placeholder
      TransportMode.CAR -> R.string.search_placeholder_car
      TransportMode.PEDESTRIAN -> R.string.search_placeholder_pedestrian
    }

  Column(modifier = modifier.fillMaxSize()) {
    // Compact Brand Header
    Row(
      modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 6.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        // 2012 原始 Icon-512.png 識別圖示（與 launcher icon 共用同一原圖資源）
        Image(
          painter = painterResource(id = R.drawable.ic_launcher_original),
          contentDescription = stringResource(R.string.app_name),
          modifier =
            Modifier.size(44.dp)
              .clip(RoundedCornerShape(8.dp))
              .testTag("header_seal_emblem"),
        )
        Column {
          Text(
            text = stringResource(R.string.app_name),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
          )
          Text(
            text =
              if (hasActiveFilter) {
                stringResource(
                  R.string.result_count_filtered,
                  activeMode.displayName,
                  uiState.filteredViolations.size,
                  uiState.currentModeViolations.size,
                )
              } else {
                stringResource(
                  R.string.result_count_all,
                  activeMode.displayName,
                  uiState.currentModeViolations.size,
                )
              },
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (hasActiveFilter) {
        AssistChip(
          onClick = onResetFilters,
          label = { Text(stringResource(R.string.reset_filters)) },
          leadingIcon = {
            Icon(
              imageVector = Icons.Filled.FilterAltOff,
              contentDescription = null,
              modifier = Modifier.size(16.dp),
            )
          },
          modifier = Modifier.testTag("reset_filters_chip"),
        )
      } else {
        MetaPill(
          text = "2026-12",
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        )
      }
    }

    // Transport Mode Switcher (機車 / 汽車 / 行人)
    SingleChoiceSegmentedButtonRow(
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 4.dp)
          .testTag("transport_mode_switcher"),
    ) {
      TransportMode.entries.forEachIndexed { index, mode ->
        val selected = mode == activeMode
        val modeCount = uiState.transportModeCounts[mode] ?: 0
        val modeIcon =
          when (mode) {
            TransportMode.MOTORCYCLE -> Icons.Filled.TwoWheeler
            TransportMode.CAR -> Icons.Filled.DirectionsCar
            TransportMode.PEDESTRIAN -> Icons.Filled.DirectionsWalk
          }
        SegmentedButton(
          selected = selected,
          onClick = { onTransportModeSelect(mode) },
          shape = SegmentedButtonDefaults.itemShape(index = index, count = TransportMode.entries.size),
          icon = {
            Icon(
              imageVector = modeIcon,
              contentDescription = null,
              modifier = Modifier.size(18.dp),
            )
          },
          colors =
            SegmentedButtonDefaults.colors(
              activeContainerColor = MaterialTheme.colorScheme.primary,
              activeContentColor = MaterialTheme.colorScheme.onPrimary,
              inactiveContainerColor = MaterialTheme.colorScheme.surface,
              inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
              activeBorderColor = MaterialTheme.colorScheme.primary,
              inactiveBorderColor = MaterialTheme.colorScheme.outlineVariant,
            ),
          modifier = Modifier.testTag("transport_mode_${mode.name.lowercase()}"),
        ) {
          Text(
            text = "${mode.displayName} $modeCount",
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.labelLarge,
          )
        }
      }
    }

    // Search Input
    OutlinedTextField(
      value = uiState.searchQuery,
      onValueChange = onSearchQueryChange,
      modifier =
        Modifier.fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 4.dp)
          .testTag("violation_search_input"),
      placeholder = {
        Text(
          text = stringResource(searchPlaceholderRes),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          style = MaterialTheme.typography.bodyMedium,
        )
      },
      leadingIcon = {
        Icon(
          imageVector = Icons.Filled.Search,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      },
      trailingIcon = {
        if (uiState.searchQuery.isNotEmpty()) {
          IconButton(
            onClick = { onSearchQueryChange("") },
            modifier = Modifier.testTag("clear_search_button"),
          ) {
            Icon(
              imageVector = Icons.Filled.Close,
              contentDescription = stringResource(R.string.search_clear_cd),
            )
          }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      colors =
        OutlinedTextFieldDefaults.colors(
          focusedContainerColor = MaterialTheme.colorScheme.surface,
          unfocusedContainerColor = MaterialTheme.colorScheme.surface,
          focusedBorderColor = MaterialTheme.colorScheme.primary,
          unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
        ),
      keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
      keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
    )

    // Category Filter Chips (scoped to active transport mode)
    LazyRow(
      modifier = Modifier.fillMaxWidth(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      item(key = "all") {
        FilterChip(
          selected = uiState.selectedCategory == null,
          onClick = { onCategorySelect(null) },
          label = {
            Text("${stringResource(R.string.category_all)} ${uiState.currentModeViolations.size}")
          },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier = Modifier.testTag("category_chip_all"),
        )
      }
      items(uiState.availableCategories, key = { it.name }) { category ->
        val count = uiState.categoryCounts[category] ?: 0
        FilterChip(
          selected = uiState.selectedCategory == category,
          onClick = { onCategorySelect(category) },
          label = { Text("${category.displayName} $count") },
          colors =
            FilterChipDefaults.filterChipColors(
              selectedContainerColor = MaterialTheme.colorScheme.primary,
              selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
            ),
          modifier = Modifier.testTag("category_chip_${category.name.lowercase()}"),
        )
      }
    }

    // Violations List or Empty State
    if (uiState.filteredViolations.isEmpty()) {
      Box(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        contentAlignment = Alignment.Center,
      ) {
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.SearchOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(48.dp),
          )
          Text(
            text = stringResource(R.string.empty_search_title),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
          )
          Text(
            text = stringResource(R.string.empty_search_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            quickSearchKeywordsFor(activeMode).forEach { keyword ->
              AssistChip(
                onClick = {
                  onCategorySelect(null)
                  onSearchQueryChange(keyword)
                },
                label = { Text(keyword) },
              )
            }
          }
          Spacer(modifier = Modifier.height(4.dp))
          Button(
            onClick = onResetFilters,
            modifier = Modifier.testTag("empty_reset_button"),
          ) {
            Text(stringResource(R.string.reset_filters))
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("violations_list"),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        item(key = "disclaimer_top") {
          Text(
            text = stringResource(R.string.data_disclaimer),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp),
          )
        }
        items(uiState.filteredViolations, key = { it.code }) { item ->
          ViolationListCard(
            item = item,
            isSelected = item.code == highlightedCode,
            onClick = { onViolationSelect(item) },
          )
        }
        item(key = "disclaimer_footer") {
          Spacer(modifier = Modifier.height(4.dp))
          DataDisclaimerCard()
        }
      }
    }
  }
}

@Composable
private fun ViolationListCard(
  item: ViolationItem,
  isSelected: Boolean,
  onClick: () -> Unit,
) {
  val accentColor =
    when {
      item.isPendingConfirmation -> MaterialTheme.colorScheme.tertiary
      item.category == ViolationCategory.DUI_DRUGS ||
        item.category == ViolationCategory.SPEED_DANGER_POLICE ||
        item.category == ViolationCategory.PEDESTRIAN_SAFETY -> MaterialTheme.colorScheme.primary
      else -> MaterialTheme.colorScheme.secondary
    }

  val containerColor =
    if (isSelected) {
      MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    } else {
      MaterialTheme.colorScheme.surface
    }

  val borderStroke =
    if (isSelected) {
      BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
    } else {
      BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    }

  Card(
    modifier =
      Modifier.fillMaxWidth()
        .clip(MaterialTheme.shapes.medium)
        .clickable(onClick = onClick)
        .testTag("violation_card_${item.code}"),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = containerColor),
    border = borderStroke,
    elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 2.dp else 0.5.dp),
  ) {
    Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
      // Ticket-stub left accent bar
      Box(
        modifier = Modifier.width(4.dp).fillMaxHeight().background(accentColor),
      )

      Column(
        modifier = Modifier.weight(1f).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        // Metadata badges row
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
          MetaPill(
            text = item.category.displayName,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
          )
          MetaPill(
            text = item.code,
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (item.hasPointsPenalty) {
            MetaPill(
              text = stringResource(R.string.badge_points),
              containerColor = MaterialTheme.colorScheme.primaryContainer,
              contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
          if (item.isPendingConfirmation) {
            MetaPill(
              text = stringResource(R.string.badge_pending_confirm),
              containerColor = MaterialTheme.colorScheme.tertiaryContainer,
              contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            )
          }
        }

        // Violation Name
        Text(
          text = item.name,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
        )

        // Law article
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
          Icon(
            imageVector = Icons.Filled.Gavel,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(14.dp),
          )
          Text(
            text = item.law,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
          )
        }

        // Official source caption for car/pedestrian items
        if (item.officialSourceUrl.isNotBlank() && item.verifiedDate.isNotBlank()) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.MenuBook,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.outline,
              modifier = Modifier.size(13.dp),
            )
            Text(
              text = stringResource(R.string.source_list_caption, item.verifiedDate),
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.outline,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
            )
          }
        }

        // Fine summary row
        Row(
          modifier = Modifier.fillMaxWidth().padding(top = 2.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color =
              if (item.isPendingConfirmation) {
                MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.7f)
              } else {
                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
              },
          ) {
            Text(
              text = item.fineSummary,
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color =
                if (item.isPendingConfirmation) {
                  MaterialTheme.colorScheme.onTertiaryContainer
                } else {
                  MaterialTheme.colorScheme.onPrimaryContainer
                },
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            )
          }

          Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}
