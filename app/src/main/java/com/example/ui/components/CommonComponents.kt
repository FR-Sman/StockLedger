package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.OrderStatus
import com.example.ui.MonthlySpendPoint
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.KroyKhataTokens
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun formatCurrency(amount: Double, symbol: String): String {
  val df = if (amount % 1.0 == 0.0) DecimalFormat("#,##0") else DecimalFormat("#,##0.00")
  return "$symbol${df.format(amount)}"
}

fun formatShortDate(millis: Long): String {
  if (millis <= 0L) return "Never"
  return SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(millis))
}

fun formatDateTime(millis: Long): String {
  if (millis <= 0L) return "Not saved yet"
  return SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault()).format(Date(millis))
}

@Composable
fun BrandHeaderBar(
  businessName: String,
  autoBackupEnabled: Boolean,
  isBackupBusy: Boolean,
  onBackupBadgeClick: () -> Unit,
) {
  val isPreview = LocalInspectionMode.current
  val logoPlaceholder = if (isPreview) painterResource(R.drawable.ic_kroykhata_mark) else null

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .padding(horizontal = 16.dp, vertical = 12.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Row(
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(10.dp),
      modifier = Modifier.weight(1f),
    ) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, KroyKhataTokens.semantic.border),
        modifier = Modifier.size(38.dp),
      ) {
        AsyncImage(
          model = R.drawable.ic_kroykhata_mark,
          contentDescription = "KroyKhata logo",
          placeholder = logoPlaceholder,
          error = logoPlaceholder,
          contentScale = ContentScale.Crop,
          modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp)),
        )
      }
      Column {
        Text(
          text = "KroyKhata",
          style = MaterialTheme.typography.titleLarge,
          color = MaterialTheme.colorScheme.onBackground,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
        Text(
          text = businessName.ifBlank { "Buyer Purchase Ledger" },
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
    }

    val badgeColor = when {
      isBackupBusy -> MaterialTheme.colorScheme.primary
      autoBackupEnabled -> KroyKhataTokens.semantic.success
      else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val badgeBg = when {
      isBackupBusy -> KroyKhataTokens.semantic.warningContainer
      autoBackupEnabled -> KroyKhataTokens.semantic.successContainer
      else -> MaterialTheme.colorScheme.surfaceVariant
    }
    val badgeText = when {
      isBackupBusy -> "Syncing"
      autoBackupEnabled -> "Auto-Saved"
      else -> "Manual"
    }

    Surface(
      onClick = onBackupBadgeClick,
      shape = CircleShape,
      color = badgeBg,
      border = BorderStroke(1.dp, badgeColor.copy(alpha = 0.38f)),
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
      ) {
        Icon(
          imageVector = if (isBackupBusy) Icons.Rounded.Sync else Icons.Rounded.CheckCircle,
          contentDescription = badgeText,
          tint = badgeColor,
          modifier = Modifier.size(14.dp),
        )
        Text(
          text = badgeText,
          style = MaterialTheme.typography.labelMedium,
          color = badgeColor,
        )
      }
    }
  }
}

@Composable
fun OrderStatusBadge(statusRaw: String) {
  val status = OrderStatus.fromRaw(statusRaw)
  val (fg, bg) = when (status) {
    OrderStatus.PAID -> KroyKhataTokens.semantic.success to KroyKhataTokens.semantic.successContainer
    OrderStatus.PARTIAL -> KroyKhataTokens.semantic.warning to KroyKhataTokens.semantic.warningContainer
    OrderStatus.DUE -> KroyKhataTokens.semantic.danger to KroyKhataTokens.semantic.dangerContainer
  }
  Surface(
    shape = CircleShape,
    color = bg,
    border = BorderStroke(1.dp, fg.copy(alpha = 0.35f)),
  ) {
    Text(
      text = status.label,
      style = MaterialTheme.typography.labelSmall,
      color = fg,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
    )
  }
}

@Composable
fun PaymentProgressBar(
  progress: Float,
  modifier: Modifier = Modifier,
) {
  val animated by animateFloatAsState(
    targetValue = progress.coerceIn(0f, 1f),
    animationSpec = tween(durationMillis = 450),
    label = "payment_progress",
  )
  val trackColor = KroyKhataTokens.semantic.danger.copy(alpha = 0.72f)
  val fillColor = KroyKhataTokens.semantic.success
  val emptyTrack = MaterialTheme.colorScheme.surfaceVariant

  Canvas(
    modifier = modifier
      .fillMaxWidth()
      .height(10.dp)
      .clip(CircleShape),
  ) {
    val bg = if (animated == 0f) emptyTrack else trackColor
    drawRoundRect(
      color = bg,
      cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
    )
    if (animated > 0f) {
      drawRoundRect(
        color = fillColor,
        size = Size(width = (size.width * animated).coerceAtLeast(size.height), height = size.height),
        cornerRadius = CornerRadius(size.height / 2f, size.height / 2f),
      )
    }
  }
}

@Composable
fun MonthlySpendChart(
  points: List<MonthlySpendPoint>,
  currencySymbol: String,
  modifier: Modifier = Modifier,
) {
  val maxVal = (points.maxOfOrNull { it.amount } ?: 0.0).coerceAtLeast(1.0)
  val barColor = MaterialTheme.colorScheme.primary
  val emptyColor = MaterialTheme.colorScheme.surfaceVariant

  Column(modifier = modifier.fillMaxWidth()) {
    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(110.dp),
    ) {
      if (points.isEmpty()) return@Canvas
      val count = points.size
      val spacing = 14.dp.toPx()
      val barWidth = ((size.width - spacing * (count - 1)) / count).coerceAtLeast(8f)
      points.forEachIndexed { idx, pt ->
        val x = idx * (barWidth + spacing)
        val fraction = (pt.amount / maxVal).toFloat().coerceIn(0f, 1f)
        val barHeight = if (pt.amount > 0.0) (size.height * fraction).coerceAtLeast(8.dp.toPx()) else 6.dp.toPx()
        val y = size.height - barHeight
        drawRoundRect(
          color = if (pt.amount > 0.0) barColor.copy(alpha = 0.85f) else emptyColor,
          topLeft = Offset(x, y),
          size = Size(barWidth, barHeight),
          cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx()),
        )
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      points.forEach { pt ->
        Column(
          horizontalAlignment = Alignment.CenterHorizontally,
          modifier = Modifier.weight(1f),
        ) {
          Text(
            text = pt.label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
          if (pt.amount > 0.0) {
            Text(
              text = formatCurrency(pt.amount, currencySymbol).take(7),
              style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMono),
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
fun SectionHeader(
  title: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = title,
      style = MaterialTheme.typography.titleMedium,
      color = MaterialTheme.colorScheme.onBackground,
    )
    if (actionLabel != null && onAction != null) {
      Surface(
        onClick = onAction,
        shape = RoundedCornerShape(8.dp),
        color = Color.Transparent,
      ) {
        Text(
          text = actionLabel,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
          modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
        )
      }
    }
  }
}

@Composable
fun EmptyStateCard(
  icon: ImageVector,
  title: String,
  subtitle: String,
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null,
) {
  Surface(
    shape = RoundedCornerShape(18.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, KroyKhataTokens.semantic.border),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = KroyKhataTokens.semantic.warningContainer,
        modifier = Modifier.size(52.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(26.dp),
          )
        }
      }
      Spacer(modifier = Modifier.height(12.dp))
      Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
      )
      Spacer(modifier = Modifier.height(4.dp))
      Text(
        text = subtitle,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      if (actionLabel != null && onAction != null) {
        Spacer(modifier = Modifier.height(14.dp))
        Surface(
          onClick = onAction,
          shape = RoundedCornerShape(12.dp),
          color = MaterialTheme.colorScheme.primary,
        ) {
          Text(
            text = actionLabel,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimary,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp),
          )
        }
      }
    }
  }
}

@Composable
fun MetricPill(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier,
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = KroyKhataTokens.semantic.cardElevated,
    border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
    modifier = modifier,
  ) {
    Column(modifier = Modifier.padding(12.dp)) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
          modifier = Modifier
            .size(8.dp)
            .clip(CircleShape)
            .background(accent),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
          text = label,
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
        )
      }
      Spacer(modifier = Modifier.height(6.dp))
      Text(
        text = value,
        style = MaterialTheme.typography.titleMedium.copy(fontFamily = JetBrainsMono),
        color = accent,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
      )
    }
  }
}
