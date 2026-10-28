package com.example.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PredictionMarket
import com.example.ui.theme.DarkBorder
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NoColor
import com.example.ui.theme.PolyBlue
import com.example.ui.theme.ProfitGreen
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.YesColor
import java.util.Locale

@Composable
fun MarketsListView(
    markets: List<PredictionMarket>,
    onSelectMarket: (PredictionMarket) -> Unit,
    modifier: Modifier = Modifier,
    isLiveSyncing: Boolean = false,
    isLiveFeedConnected: Boolean = true,
    lastSyncTimestamp: Long = 0L,
    onRefreshQuotes: () -> Unit = {}
) {
    var selectedCategory by remember { mutableStateOf("Все") }
    val categories = listOf("Все", "Macro & Fed", "Sports & Esports", "Politics & Geopolitics", "Crypto", "Tech & AI")

    val filteredMarkets = remember(selectedCategory, markets) {
        if (selectedCategory == "Все") markets
        else markets.filter { it.category == selectedCategory }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .testTag("markets_list_view"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            // Polymarket live feed header banner
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(DarkBorder))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        // Pulsing Live Indicator
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(
                                    if (isLiveFeedConnected) ProfitGreen.copy(alpha = pulseAlpha)
                                    else Color(0xFFFFA000)
                                )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = "POLYMARKET LIVE QUOTES",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    letterSpacing = 0.5.sp
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Verified Real",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                            Text(
                                text = if (isLiveSyncing) "Синхронизация Gamma API..."
                                else "${filteredMarkets.size} реальных рынков с ончейн-объемом",
                                fontSize = 10.sp,
                                color = if (isLiveSyncing) NeonCyan else TextSecondary
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = onRefreshQuotes,
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("refresh_quotes_button")
                        ) {
                            if (isLiveSyncing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = NeonCyan
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Обновить котировки",
                                    tint = NeonCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        item {
            // Category horizontal filter chips
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(categories) { cat ->
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = {
                            Text(
                                text = cat,
                                fontSize = 11.sp,
                                fontWeight = if (selectedCategory == cat) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = DarkSurface,
                            selectedContainerColor = PolyBlue.copy(alpha = 0.3f),
                            labelColor = TextSecondary,
                            selectedLabelColor = NeonCyan
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = if (selectedCategory == cat) PolyBlue else DarkBorder,
                            enabled = true,
                            selected = selectedCategory == cat
                        )
                    )
                }
            }
        }

        items(filteredMarkets, key = { it.id }) { market ->
            MarketCardItem(
                market = market,
                onClick = { onSelectMarket(market) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun MarketCardItem(
    market: PredictionMarket,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("market_card_${market.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(DarkBorder))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Category & Expire & Polymarket ID
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(PolyBlue.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = market.category,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = NeonCyan
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Text(
                        text = "#${market.polymarketMarketId}",
                        fontSize = 10.sp,
                        color = TextMuted,
                        fontWeight = FontWeight.Medium
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Timer,
                        contentDescription = null,
                        tint = TextMuted,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = market.resolutionDate,
                        fontSize = 11.sp,
                        color = TextMuted
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Market Question Title
            Text(
                text = market.title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary,
                lineHeight = 18.sp
            )

            Spacer(modifier = Modifier.height(6.dp))

            // Catalyst / Market Context snippet
            Text(
                text = "⚡ ${market.catalystHeadline}",
                fontSize = 11.sp,
                color = TextSecondary,
                maxLines = 1
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Real Outcome Quotes: Box 1 & Box 2
            val outcome1 = market.outcomeNames.getOrNull(0) ?: "YES"
            val outcome2 = market.outcomeNames.getOrNull(1) ?: "NO"

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Outcome 1 box (e.g. YES / Team 1)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(YesColor.copy(alpha = 0.12f))
                        .border(1.dp, YesColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = outcome1.take(12),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = YesColor,
                            maxLines = 1
                        )
                        Text(
                            text = formatOdds(market.yesPrice),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = YesColor
                        )
                    }
                }

                // Outcome 2 box (e.g. NO / Team 2)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(NoColor.copy(alpha = 0.12f))
                        .border(1.dp, NoColor.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = outcome2.take(12),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = NoColor,
                            maxLines = 1
                        )
                        Text(
                            text = formatOdds(market.noPrice),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = NoColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // AI Multi-Agent Consensus Bar & 24h Volume
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.ShowChart,
                        contentDescription = null,
                        tint = ProfitGreen,
                        modifier = Modifier.size(13.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Оценка: ${market.scoutSentiment}% | EV: +${String.format(Locale.US, "%.1f", ((market.quantFairValue - market.yesPrice) / market.yesPrice) * 100.0)}%",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = ProfitGreen
                    )
                }

                Text(
                    text = "Объём 24ч: ${market.volume24h}",
                    fontSize = 11.sp,
                    color = TextMuted
                )
            }
        }
    }
}

private fun formatOdds(price: Double): String {
    val cents = price * 100.0
    return if (Math.abs(cents - cents.toInt()) < 0.05) {
        "${cents.toInt()}¢"
    } else {
        String.format(Locale.US, "%.1f¢", cents)
    }
}
