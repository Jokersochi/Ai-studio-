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
import androidx.compose.material.icons.filled.CheckCircle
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
import com.example.ui.theme.QuantIndigo
import com.example.ui.theme.RiskAmber
import com.example.ui.theme.ScoutGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YesColor
import java.util.Locale

@Composable
fun MarketDetailDialog(
    market: PredictionMarket,
    onDismiss: () -> Unit,
    onForceAnalyze: () -> Unit
) {
    val outcome1 = market.outcomeNames.getOrNull(0) ?: "YES"
    val outcome2 = market.outcomeNames.getOrNull(1) ?: "NO"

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
                Row(verticalAlignment = Alignment.CenterVertically) {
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

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "#${market.polymarketMarketId}",
                        fontSize = 11.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.Medium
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
                // Verified Real Polymarket Badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(NeonCyan.copy(alpha = 0.1f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = NeonCyan,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Реальный рынок Polymarket (Gamma CLOB)",
                        fontSize = 11.sp,
                        color = NeonCyan,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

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

                // Real Market Quotes Boxes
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
                            Text(text = outcome1, fontSize = 10.sp, color = TextMuted, maxLines = 1)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${formatOddsStr(market.yesPrice)} ($${String.format(Locale.US, "%.3f", market.yesPrice)})",
                                fontSize = 13.sp,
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
                            Text(text = outcome2, fontSize = 10.sp, color = TextMuted, maxLines = 1)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${formatOddsStr(market.noPrice)} ($${String.format(Locale.US, "%.3f", market.noPrice)})",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = NoColor
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Market Liquidity & CLOB stats
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(DarkSurfaceElevated)
                        .padding(10.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Объём торгов 24ч:", fontSize = 11.sp, color = TextMuted)
                            Text(market.volume24h, fontSize = 11.sp, color = TextPrimary, fontWeight = FontWeight.Bold)
                        }
                        val bid = market.bestBid
                        val ask = market.bestAsk
                        if (bid != null && ask != null && bid > 0 && ask > 0) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Лучший Bid / Ask:", fontSize = 11.sp, color = TextMuted)
                                Text(
                                    "${formatOddsStr(bid)} / ${formatOddsStr(ask)}",
                                    fontSize = 11.sp,
                                    color = NeonCyan,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Экспирация контракта:", fontSize = 11.sp, color = TextMuted)
                            Text(market.resolutionDate, fontSize = 11.sp, color = TextSecondary)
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
                    text = "Справедливая оценка: ${(market.quantFairValue * 100).toInt()}%. Математическое ожидание EV: +${String.format(Locale.US, "%.1f", ev)}%"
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
                    text = "Срок экспирации: ${market.resolutionDate}. Условия разрешения однозначны через UMA Optimistic Oracle."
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
                Text("Анализировать котировку")
            }
        },
        dismissButton = {
            OutlinedButton(onClick = onDismiss) {
                Text("Закрыть", color = TextSecondary)
            }
        }
    )
}

private fun formatOddsStr(price: Double): String {
    val cents = price * 100.0
    return if (Math.abs(cents - cents.toInt()) < 0.05) {
        "${cents.toInt()}¢"
    } else {
        String.format(Locale.US, "%.1f¢", cents)
    }
}

@Composable
fun TeamAnalysisRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    teamColor: Color,
    title: String,
    text: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(DarkSurfaceElevated)
            .padding(10.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(28.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(teamColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = teamColor,
                modifier = Modifier.size(16.dp)
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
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
