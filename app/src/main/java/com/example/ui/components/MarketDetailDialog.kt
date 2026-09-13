package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PredictionMarket
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceElevated
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NoColor
import com.example.ui.theme.PolyBlue
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.QuantIndigo
import com.example.ui.theme.RiskAmber
import com.example.ui.theme.ScoutGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YesColor

@Composable
fun MarketDetailDialog(
    market: PredictionMarket,
    onDismiss: () -> Unit,
    onForceAnalyze: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkSurface,
        modifier = Modifier.fillMaxWidth(),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(PolyBlue.copy(alpha = 0.2f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = market.category,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = NeonCyan
                    )
                }

                IconButton(onClick = onDismiss, modifier = Modifier.size(28.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = TextMuted
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = market.title,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextPrimary,
                    lineHeight = 20.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = market.description,
                    fontSize = 12.sp,
                    color = TextSecondary,
                    lineHeight = 16.sp
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Odds comparison box
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkSurfaceElevated)
                            .border(1.dp, YesColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(text = "Котировка YES", fontSize = 10.sp, color = TextMuted)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${(market.yesPrice * 100).toInt()}¢ ($${market.yesPrice})",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = YesColor
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(DarkSurfaceElevated)
                            .border(1.dp, NoColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .padding(10.dp)
                    ) {
                        Column {
                            Text(text = "Котировка NO", fontSize = 10.sp, color = TextMuted)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${(market.noPrice * 100).toInt()}¢ ($${market.noPrice})",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = NoColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "ОРКЕСТРАЦИОННЫЙ АНАЛИЗ СУБ-АГЕНТОВ:",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextMuted,
                    letterSpacing = 0.5.sp
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Scout breakdown
                TeamAnalysisRow(
                    icon = Icons.Default.Radar,
                    teamColor = ScoutGreen,
                    title = "Alpha Scout (Разведка)",
                    text = "Новостной катализатор: ${market.catalystHeadline}. Индекс настроений: ${market.scoutSentiment}%"
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Quant breakdown
                val ev = ((market.quantFairValue - market.yesPrice) / market.yesPrice) * 100.0
                TeamAnalysisRow(
                    icon = Icons.Default.Insights,
                    teamColor = QuantIndigo,
                    title = "ProbMatrix Quant (Вероятность)",
                    text = "Справедливая оценка: ${(market.quantFairValue * 100).toInt()}%. Математическое ожидание EV: +${String.format("%.1f", ev)}%"
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Risk breakdown
                TeamAnalysisRow(
                    icon = Icons.Default.Shield,
                    teamColor = RiskAmber,
                    title = "Capital Guard (Риск)",
                    text = "Уровень риска: ${market.riskScore}/10. Рекомендуемый размер ставки Келли: \$40 - \$90"
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Oracle breakdown
                TeamAnalysisRow(
                    icon = Icons.Default.Gavel,
                    teamColor = NeonCyan,
                    title = "Oracle Sentinel (Аудит UMA)",
                    text = "Срок экспирации: ${market.resolutionDate}. Условия разрешения однозначны."
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onForceAnalyze()
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = PolyBlue)
            ) {
                Text("Запустить цикл анализа")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Закрыть", color = TextSecondary)
            }
        }
    )
}

@Composable
fun TeamAnalysisRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    teamColor: Color,
    title: String,
    text: String
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(DarkSurfaceElevated)
            .border(1.dp, DarkBorder, RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = teamColor,
                modifier = Modifier
                    .size(16.dp)
                    .padding(top = 2.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = title,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = teamColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = text,
                    fontSize = 11.sp,
                    color = TextSecondary,
                    lineHeight = 15.sp
                )
            }
        }
    }
}
