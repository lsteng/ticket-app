package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.Gavel
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ads.AdMobBanner
import com.example.ui.screens.NoticesScreen
import com.example.ui.screens.OfficialQueryScreen
import com.example.ui.screens.ViolationsScreen
import com.example.ui.theme.heritagePaperBackground
import kotlinx.coroutines.launch

private data class NavItemSpec(
  val tab: MainTab,
  val labelRes: Int,
  val selectedIcon: ImageVector,
  val unselectedIcon: ImageVector,
  val testTag: String,
)

private val NAV_ITEMS =
  listOf(
    NavItemSpec(
      tab = MainTab.VIOLATIONS,
      labelRes = R.string.nav_violations,
      selectedIcon = Icons.Filled.ReceiptLong,
      unselectedIcon = Icons.Outlined.ReceiptLong,
      testTag = "nav_tab_violations",
    ),
    NavItemSpec(
      tab = MainTab.NOTICES,
      labelRes = R.string.nav_notices,
      selectedIcon = Icons.Filled.Gavel,
      unselectedIcon = Icons.Outlined.Gavel,
      testTag = "nav_tab_notices",
    ),
    NavItemSpec(
      tab = MainTab.OFFICIAL_QUERY,
      labelRes = R.string.nav_official_query,
      selectedIcon = Icons.Filled.Public,
      unselectedIcon = Icons.Outlined.Public,
      testTag = "nav_tab_official_query",
    ),
  )

@Composable
fun ScooterTicketApp(viewModel: ViolationViewModel) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  val scope = rememberCoroutineScope()

  BoxWithConstraints(modifier = Modifier.fillMaxSize().heritagePaperBackground()) {
    val isExpanded = maxWidth >= 840.dp
    val showBottomNav =
      !isExpanded && !(uiState.activeTab == MainTab.VIOLATIONS && uiState.selectedViolation != null)

    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = Color.Transparent,
      contentWindowInsets = WindowInsets.safeDrawing,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      bottomBar = {
        if (!isExpanded) {
          Column(modifier = Modifier.fillMaxWidth()) {
            // 標準橫幅廣告（320×50dp）固定於底部導覽列上方（詳情頁則貼合手勢列上方），不遮擋內容與導覽
            AdMobBanner(
              modifier =
                if (showBottomNav) {
                  Modifier
                } else {
                  Modifier.navigationBarsPadding()
                },
            )
            if (showBottomNav) {
              NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
              ) {
                NAV_ITEMS.forEach { spec ->
                  val selected = uiState.activeTab == spec.tab
                  val label = stringResource(spec.labelRes)
                  NavigationBarItem(
                    selected = selected,
                    onClick = { viewModel.selectTab(spec.tab) },
                    icon = {
                      Icon(
                        imageVector = if (selected) spec.selectedIcon else spec.unselectedIcon,
                        contentDescription = label,
                      )
                    },
                    label = { Text(label) },
                    modifier = Modifier.testTag(spec.testTag),
                  )
                }
              }
            }
          }
        }
      },
    ) { innerPadding ->
      if (isExpanded) {
        Row(
          modifier =
            Modifier.fillMaxSize()
              .padding(innerPadding),
        ) {
          NavigationRail(
            containerColor = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxHeight().windowInsetsPadding(WindowInsets(0, 0, 0, 0)),
          ) {
            NAV_ITEMS.forEach { spec ->
              val selected = uiState.activeTab == spec.tab
              val label = stringResource(spec.labelRes)
              NavigationRailItem(
                selected = selected,
                onClick = { viewModel.selectTab(spec.tab) },
                icon = {
                  Icon(
                    imageVector = if (selected) spec.selectedIcon else spec.unselectedIcon,
                    contentDescription = label,
                  )
                },
                label = { Text(label) },
                modifier = Modifier.testTag(spec.testTag),
              )
            }
          }
          VerticalDivider(color = MaterialTheme.colorScheme.outlineVariant)
          Column(modifier = Modifier.weight(1f).fillMaxHeight()) {
            MainTabContent(
              uiState = uiState,
              isDualPane = true,
              viewModel = viewModel,
              onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
              modifier = Modifier.weight(1f).fillMaxWidth(),
            )
            AdMobBanner()
          }
        }
      } else {
        Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
          MainTabContent(
            uiState = uiState,
            isDualPane = false,
            viewModel = viewModel,
            onShowMessage = { msg -> scope.launch { snackbarHostState.showSnackbar(msg) } },
            modifier = Modifier.fillMaxSize(),
          )
        }
      }
    }
  }
}

@Composable
private fun MainTabContent(
  uiState: ViolationUiState,
  isDualPane: Boolean,
  viewModel: ViolationViewModel,
  onShowMessage: (String) -> Unit,
  modifier: Modifier = Modifier,
) {
  when (uiState.activeTab) {
    MainTab.VIOLATIONS -> {
      ViolationsScreen(
        uiState = uiState,
        isDualPane = isDualPane,
        onTransportModeSelect = viewModel::selectTransportMode,
        onSearchQueryChange = viewModel::updateSearchQuery,
        onCategorySelect = viewModel::selectCategory,
        onResetFilters = viewModel::resetFilters,
        onViolationSelect = viewModel::selectViolation,
        onClearSelectedViolation = viewModel::clearSelectedViolation,
        modifier = modifier,
      )
    }
    MainTab.NOTICES -> {
      NoticesScreen(modifier = modifier)
    }
    MainTab.OFFICIAL_QUERY -> {
      OfficialQueryScreen(
        onShowMessage = onShowMessage,
        modifier = modifier,
      )
    }
  }
}
