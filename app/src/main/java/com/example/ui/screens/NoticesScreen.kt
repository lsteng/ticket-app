package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.CreditCardOff
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R

@Composable
fun NoticesScreen(modifier: Modifier = Modifier) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter,
  ) {
    LazyColumn(
      modifier = Modifier.fillMaxSize().widthIn(max = 760.dp).testTag("notices_list"),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      item(key = "header") {
        NoticesHeroBanner()
      }

      item(key = "metric_strip") {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          MetricHighlightCard(
            value = "12 點",
            label = "1 年內達標\n吊扣駕照 2 個月",
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            modifier = Modifier.weight(1f),
          )
          MetricHighlightCard(
            value = "2 次",
            label = "2 年內吊扣 2 次\n再犯即吊銷駕照",
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer,
            modifier = Modifier.weight(1f),
          )
          MetricHighlightCard(
            value = "道安講習",
            label = "自費參加講習\n可折抵違規點數",
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.weight(1f),
          )
        }
      }

      item(key = "rule_1") {
        NoticeRuleCard(
          icon = Icons.Filled.Warning,
          accentColor = MaterialTheme.colorScheme.primary,
          title = "記點累計與吊扣駕照（1 年 12 點）",
          body =
            "駕駛人於 1 年內違反道路交通管理處罰條例所定記點項目，累計違規記點每達 12 點者，吊扣駕駛執照 2 個月，並須參加道路交通安全講習。記點係自違規日起算 1 年內累計計算。",
        )
      }

      item(key = "rule_2") {
        NoticeRuleCard(
          icon = Icons.Filled.CreditCardOff,
          accentColor = MaterialTheme.colorScheme.error,
          title = "累犯吊銷駕照（2 年內吊扣 2 次）",
          body =
            "於 2 年內經依記點累計規定吊扣駕駛執照 2 次，再經記違規點數者，將吊銷其駕駛執照（不得於一定期間內重新考領）。如於吊扣或吊銷期間仍駕車上路，將依第 21 條面臨高額罰鍰與車輛移置保管。",
        )
      }

      item(key = "rule_3") {
        NoticeRuleCard(
          icon = Icons.Filled.School,
          accentColor = MaterialTheme.colorScheme.secondary,
          title = "自費參加道安講習折抵記點",
          body =
            "1 年內記違規點數達一定門檻（現行實務通常為達 6 點以上）時，駕駛人得自費向監理機關申請參加道路交通安全講習；完成講習後可扣抵違規點數（現行原則 1 年內以申請 2 次、每次扣抵 2 點為限，實際申請門檻、次數與點數折抵規定請以最新法規公告為準）。",
        )
      }

      item(key = "rule_4") {
        NoticeRuleCard(
          icon = Icons.Filled.AssignmentTurnedIn,
          accentColor = MaterialTheme.colorScheme.tertiary,
          title = "當場舉發與逕行舉發／民眾檢舉說明",
          body =
            "現行違規記點制度原則以員警「當場舉發」為主；科技執法、逕行舉發或民眾檢舉案件是否適用記點及車主歸責方式，依道路交通管理處罰條例最新修法及監理機關認定標準辦理。",
        )
      }

      item(key = "rule_5") {
        NoticeRuleCard(
          icon = Icons.Filled.Schedule,
          accentColor = MaterialTheme.colorScheme.secondary,
          title = "繳納期限與四級逾期基準",
          body =
            "多數機車違規罰鍰依統一裁罰基準表分為四個級距：「期限內繳納」、「逾期 30 日內」、「逾期 30–60 日」、「逾期 60 日以上」逐級提高（部分重大違規如無牌、酒駕拒測、未戴安全帽等為定額或四級同額）。收到舉發通知單後請留意應到案日期，以免逾期加罰或移送強制執行。",
        )
      }

      item(key = "disclaimer") {
        Surface(
          modifier = Modifier.fillMaxWidth(),
          shape = MaterialTheme.shapes.medium,
          color = MaterialTheme.colorScheme.surfaceContainer,
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        ) {
          Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top,
          ) {
            Icon(
              imageVector = Icons.Filled.Info,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.padding(top = 2.dp).size(18.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text(
                text = stringResource(R.string.notices_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Text(
                text = stringResource(R.string.data_disclaimer),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(12.dp))
      }
    }
  }
}

@Composable
private fun NoticesHeroBanner() {
  val gradient =
    Brush.linearGradient(
      colors =
        listOf(
          MaterialTheme.colorScheme.primary,
          MaterialTheme.colorScheme.primary.copy(alpha = 0.82f),
        ),
    )

  Surface(
    modifier = Modifier.fillMaxWidth(),
    shape = MaterialTheme.shapes.large,
    color = Color.Transparent,
  ) {
    Box(modifier = Modifier.background(gradient).padding(20.dp)) {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.16f),
          ) {
            Icon(
              imageVector = Icons.Filled.Gavel,
              contentDescription = null,
              tint = MaterialTheme.colorScheme.onPrimary,
              modifier = Modifier.padding(8.dp).size(22.dp),
            )
          }
          Text(
            text = stringResource(R.string.notices_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onPrimary,
          )
        }
        Text(
          text = stringResource(R.string.notices_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.92f),
        )
      }
    }
  }
}

@Composable
private fun MetricHighlightCard(
  value: String,
  label: String,
  containerColor: Color,
  contentColor: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    modifier = modifier,
    shape = MaterialTheme.shapes.medium,
    color = containerColor,
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      Text(
        text = value,
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
        color = contentColor,
      )
      Text(
        text = label,
        style = MaterialTheme.typography.labelSmall,
        color = contentColor.copy(alpha = 0.9f),
      )
    }
  }
}

@Composable
private fun NoticeRuleCard(
  icon: ImageVector,
  accentColor: Color,
  title: String,
  body: String,
) {
  Card(
    modifier = Modifier.fillMaxWidth(),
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
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          imageVector = icon,
          contentDescription = null,
          tint = accentColor,
          modifier = Modifier.size(20.dp),
        )
        Text(
          text = title,
          style = MaterialTheme.typography.titleMedium,
          color = MaterialTheme.colorScheme.onSurface,
        )
      }
      Text(
        text = body,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
    }
  }
}
