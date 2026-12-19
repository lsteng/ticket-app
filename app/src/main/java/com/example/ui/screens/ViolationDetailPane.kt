package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ViolationItem

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ViolationDetailPane(
  item: ViolationItem,
  showBackButton: Boolean,
  onBack: () -> Unit,
  modifier: Modifier = Modifier,
  contentPadding: PaddingValues = PaddingValues(0.dp),
) {
  if (showBackButton) {
    BackHandler(onBack = onBack)
  }

  Column(modifier = modifier.fillMaxSize().padding(contentPadding)) {
    if (showBackButton) {
      TopAppBar(
        title = {
          Text(
            text = stringResource(R.string.detail_title),
            style = MaterialTheme.typography.titleLarge,
          )
        },
        navigationIcon = {
          IconButton(
            onClick = onBack,
            modifier = Modifier.testTag("detail_back_button"),
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = stringResource(R.string.back_cd),
            )
          }
        },
        windowInsets = WindowInsets(0, 0, 0, 0),
        colors =
          TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
            titleContentColor = MaterialTheme.colorScheme.onSurface,
          ),
      )
    }

    Column(
      modifier =
        Modifier.fillMaxSize()
          .verticalScroll(rememberScrollState())
          .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 12.dp)
          .widthIn(max = 760.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Hero Ticket Header Card
      Card(
        modifier = Modifier.fillMaxWidth().testTag("detail_header_card"),
        shape = MaterialTheme.shapes.large,
        colors =
          CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
          ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            MetaPill(
              text = item.transportMode.displayName,
              containerColor = MaterialTheme.colorScheme.primary,
              contentColor = MaterialTheme.colorScheme.onPrimary,
            )
            MetaPill(
              text = item.category.displayName,
              containerColor = MaterialTheme.colorScheme.secondaryContainer,
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            )
            MetaPill(
              text = "${stringResource(R.string.label_code)} ${item.code}",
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

          Text(
            text = item.name,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
          )

          HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

          Row(
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = Icons.Filled.Gavel,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(top = 2.dp).size(18.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
              Text(
                text = stringResource(R.string.label_law),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = item.law,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
              )
            }
          }
        }
      }

      // Pending Confirmation Alert Banner
      if (item.isPendingConfirmation) {
        Surface(
          modifier = Modifier.fillMaxWidth().testTag("detail_pending_banner"),
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.tertiaryContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.35f)),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Filled.Info,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onTertiaryContainer,
              modifier = Modifier.padding(top = 2.dp).size(20.dp),
            )
            Text(
              text = stringResource(R.string.pending_confirm_notice),
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
          }
        }
      }

      // Full Fine Description Card (Verbatim)
      DetailSectionCard(
        title = stringResource(R.string.label_fine_full),
        body = item.fineDescription,
        icon = Icons.Filled.Payments,
        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
        accentColor = MaterialTheme.colorScheme.primary,
        borderColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
        emphasizeBody = true,
        testTag = "detail_fine_card",
      )

      // Remark & Additional Penalties (Verbatim, shown when non-empty)
      if (item.remark.isNotBlank()) {
        DetailSectionCard(
          title = stringResource(R.string.label_remark),
          body = item.remark,
          icon = Icons.Filled.WarningAmber,
          containerColor = MaterialTheme.colorScheme.surface,
          accentColor = MaterialTheme.colorScheme.tertiary,
          borderColor = MaterialTheme.colorScheme.outlineVariant,
          emphasizeBody = false,
          testTag = "detail_remark_card",
        )
      }

      // Differences from 2012 Edition (Verbatim, shown when non-empty)
      if (item.diffFrom2012.isNotBlank()) {
        DetailSectionCard(
          title = stringResource(R.string.label_diff_2012),
          body = item.diffFrom2012,
          icon = Icons.Filled.History,
          containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
          accentColor = MaterialTheme.colorScheme.secondary,
          borderColor = MaterialTheme.colorScheme.outlineVariant,
          emphasizeBody = false,
          testTag = "detail_diff2012_card",
        )
      }

      // Source Law & Official Reference (shown when non-empty)
      if (item.sourceLaw.isNotBlank() || item.officialSourceUrl.isNotBlank()) {
        SourceLawSectionCard(
          sourceLaw = item.sourceLaw,
          officialSourceUrl = item.officialSourceUrl,
          verifiedDate = item.verifiedDate,
        )
      }

      // Disclaimer Footer
      DataDisclaimerCard()
      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun SourceLawSectionCard(
  sourceLaw: String,
  officialSourceUrl: String,
  verifiedDate: String,
) {
  val context = LocalContext.current

  Card(
    modifier = Modifier.fillMaxWidth().testTag("detail_source_law_card"),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = Icons.Filled.MenuBook,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.secondary,
          modifier = Modifier.size(19.dp),
        )
        Text(
          text = stringResource(R.string.label_source_law),
          style = MaterialTheme.typography.titleSmall,
          color = MaterialTheme.colorScheme.secondary,
        )
      }

      if (sourceLaw.isNotBlank()) {
        Text(
          text = sourceLaw,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }

      if (verifiedDate.isNotBlank()) {
        Text(
          text = stringResource(R.string.label_verified_date, verifiedDate),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (officialSourceUrl.isNotBlank()) {
        Text(
          text = stringResource(R.string.label_official_source_url, officialSourceUrl),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        OutlinedButton(
          onClick = {
            runCatching {
              val intent = Intent(Intent.ACTION_VIEW, Uri.parse(officialSourceUrl))
              context.startActivity(intent)
            }
          },
          modifier = Modifier.padding(top = 4.dp).testTag("detail_open_source_url_button"),
        ) {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.OpenInNew,
            contentDescription = null,
            modifier = Modifier.size(16.dp),
          )
          Spacer(modifier = Modifier.size(6.dp))
          Text(text = stringResource(R.string.open_official_source))
        }
      }
    }
  }
}

@Composable
private fun DetailSectionCard(
  title: String,
  body: String,
  icon: ImageVector,
  containerColor: Color,
  accentColor: Color,
  borderColor: Color,
  emphasizeBody: Boolean,
  testTag: String,
) {
  Card(
    modifier = Modifier.fillMaxWidth().testTag(testTag),
    shape = MaterialTheme.shapes.medium,
    colors = CardDefaults.cardColors(containerColor = containerColor),
    border = BorderStroke(1.dp, borderColor),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(19.dp),
        )
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          color = accentColor,
        )
      }
      Text(
        text = body,
        style =
          if (emphasizeBody) {
            MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium)
          } else {
            MaterialTheme.typography.bodyMedium
          },
        color = MaterialTheme.colorScheme.onSurface,
      )
    }
  }
}

@Composable
fun MetaPill(
  text: String,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(6.dp),
    color = containerColor,
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      color = contentColor,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun DataDisclaimerCard(modifier: Modifier = Modifier) {
  Surface(
    modifier = modifier.fillMaxWidth().testTag("data_disclaimer_card"),
    shape = MaterialTheme.shapes.medium,
    color = MaterialTheme.colorScheme.surfaceContainer,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      verticalAlignment = Alignment.Top,
    ) {
      Icon(
        imageVector = Icons.Filled.Info,
        contentDescription = null,
        tint = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(top = 1.dp).size(16.dp),
      )
      Text(
        text = stringResource(R.string.data_disclaimer),
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
