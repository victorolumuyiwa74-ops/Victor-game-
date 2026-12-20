package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CompetitionType
import com.example.ui.theme.ChelseaBlue
import com.example.ui.theme.ChelseaBlueContainer
import com.example.ui.theme.ConferenceTeal
import com.example.ui.theme.DisplayFontFamily
import com.example.ui.theme.DrawSlate
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldPrimary
import com.example.ui.theme.EuropaAmber
import com.example.ui.theme.LossCrimson
import com.example.ui.theme.LossCrimsonContainer
import com.example.ui.theme.MonoFontFamily
import com.example.ui.theme.OnEmeraldContainer
import com.example.ui.theme.PitchBorder
import com.example.ui.theme.PitchSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.TrophyGold
import com.example.ui.theme.TrophyGoldContainer

@Composable
fun PitchCard(
    modifier: Modifier = Modifier,
    highlighted: Boolean = false,
    accentBorder: Color? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val border = when {
        accentBorder != null -> BorderStroke(1.dp, accentBorder.copy(alpha = 0.55f))
        highlighted -> BorderStroke(1.dp, EmeraldPrimary.copy(alpha = 0.5f))
        else -> BorderStroke(1.dp, PitchBorder)
    }
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = border,
        tonalElevation = if (highlighted) 2.dp else 0.dp
    ) {
        Column(modifier = Modifier.padding(16.dp), content = content)
    }
}

@Composable
fun SectionHeader(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    letterSpacing = 0.8.sp
                ),
                color = TextPrimary
            )
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }
        if (trailing != null) trailing()
    }
}

@Composable
fun StatBadge(
    text: String,
    containerColor: Color = EmeraldContainer,
    contentColor: Color = OnEmeraldContainer,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(containerColor)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
            color = contentColor,
            maxLines = 1
        )
    }
}

@Composable
fun CompetitionBadge(competition: CompetitionType, modifier: Modifier = Modifier) {
    val (bg, fg) = when (competition) {
        CompetitionType.PREMIER_LEAGUE -> EmeraldContainer to OnEmeraldContainer
        CompetitionType.CHAMPIONS_LEAGUE -> ChelseaBlueContainer to Color(0xFF93C5FD)
        CompetitionType.EUROPA_LEAGUE -> Color(0xFF2E2107) to EuropaAmber
        CompetitionType.CONFERENCE_LEAGUE -> Color(0xFF0A2A27) to ConferenceTeal
        CompetitionType.FA_CUP -> TrophyGoldContainer to TrophyGold
        CompetitionType.CARABAO_CUP -> Color(0xFF1F2937) to Color(0xFFCBD5E1)
        CompetitionType.COMMUNITY_SHIELD -> Color(0xFF271B2E) to Color(0xFFD8B4FE)
    }
    StatBadge(text = competition.shortName, containerColor = bg, contentColor = fg, modifier = modifier)
}

@Composable
fun FormPills(form: List<String>, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        form.takeLast(5).forEach { res ->
            val (bg, fg) = when (res) {
                "W" -> EmeraldPrimary to Color(0xFF052E16)
                "D" -> DrawSlate.copy(alpha = 0.25f) to TextPrimary
                else -> LossCrimsonContainer to LossCrimson
            }
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = res,
                    fontFamily = MonoFontFamily,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = fg
                )
            }
        }
    }
}

@Composable
fun MetricTile(
    label: String,
    value: String,
    sublabel: String? = null,
    accent: Color = EmeraldPrimary,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = MaterialTheme.shapes.small,
        color = PitchSurfaceVariant,
        border = BorderStroke(1.dp, PitchBorder)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontFamily = DisplayFontFamily,
                    fontWeight = FontWeight.Bold
                ),
                color = accent,
                maxLines = 1
            )
            if (sublabel != null) {
                Spacer(Modifier.height(2.dp))
                Text(
                    text = sublabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun PositionCodeChip(code: String) {
    val (bg, fg) = when (code) {
        "GK" -> Color(0xFF2E260A) to TrophyGold
        "CB", "LB", "RB" -> ChelseaBlueContainer to Color(0xFF93C5FD)
        "DM", "CM", "AM" -> EmeraldContainer to OnEmeraldContainer
        else -> LossCrimsonContainer to Color(0xFFFCA5A5)
    }
    Box(
        modifier = Modifier
            .width(34.dp)
            .clip(RoundedCornerShape(5.dp))
            .background(bg)
            .padding(vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = code,
            fontFamily = MonoFontFamily,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = fg
        )
    }
}

@Composable
fun RatingPill(rating: Int) {
    val (bg, fg) = when {
        rating >= 88 -> TrophyGoldContainer to TrophyGold
        rating >= 82 -> EmeraldContainer to OnEmeraldContainer
        rating >= 76 -> ChelseaBlueContainer to Color(0xFF93C5FD)
        else -> Color(0xFF1F2925) to TextSecondary
    }
    Box(
        modifier = Modifier
            .width(34.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(bg)
            .padding(vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = rating.toString(),
            fontFamily = MonoFontFamily,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = fg
        )
    }
}

@Composable
fun EmptyStatePanel(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Outlined.SportsSoccer,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(EmeraldContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = EmeraldPrimary,
                modifier = Modifier.size(28.dp)
            )
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodyMedium,
            color = TextSecondary
        )
    }
}

@Composable
fun ClubDot(isChelsea: Boolean, sizeDp: Int = 8) {
    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(if (isChelsea) ChelseaBlue else TextMuted.copy(alpha = 0.5f))
    )
}
