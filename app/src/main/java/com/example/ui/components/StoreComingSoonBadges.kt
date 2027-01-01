package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalBaroColors

@Composable
fun StoreComingSoonRow(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        StoreBadgeCard(
            storeLabel = "Google Play",
            subLabel = "Coming Soon",
            iconContent = { PlayStoreVectorIcon(modifier = Modifier.size(22.dp)) },
            modifier = Modifier.weight(1f)
        )
        StoreBadgeCard(
            storeLabel = "App Store iOS",
            subLabel = "Coming Soon",
            iconContent = { AppStoreVectorIcon(modifier = Modifier.size(22.dp)) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StoreBadgeCard(
    storeLabel: String,
    subLabel: String,
    iconContent: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    val baro = LocalBaroColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            iconContent()
            Column {
                Text(
                    text = subLabel,
                    style = MaterialTheme.typography.labelSmall,
                    color = baro.mutedText,
                    maxLines = 1
                )
                Text(
                    text = storeLabel,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun PlayStoreVectorIcon(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier.semantics { contentDescription = "Google Play Store icon" }
    ) {
        val w = size.width
        val h = size.height
        val pad = w * 0.08f
        val left = pad
        val top = pad
        val bottom = h - pad
        val tipX = w * 0.92f
        val midY = h * 0.5f
        val crossX = w * 0.62f

        // Blue left triangle
        drawPath(
            path = Path().apply {
                moveTo(left, top)
                lineTo(crossX, midY)
                lineTo(left, bottom)
                close()
            },
            color = Color(0xFF4285F4)
        )
        // Green top facet
        drawPath(
            path = Path().apply {
                moveTo(left, top)
                lineTo(w * 0.72f, h * 0.34f)
                lineTo(crossX, midY)
                close()
            },
            color = Color(0xFF34A853)
        )
        // Red bottom facet
        drawPath(
            path = Path().apply {
                moveTo(left, bottom)
                lineTo(crossX, midY)
                lineTo(w * 0.72f, h * 0.66f)
                close()
            },
            color = Color(0xFFEA4335)
        )
        // Yellow right tip
        drawPath(
            path = Path().apply {
                moveTo(w * 0.72f, h * 0.34f)
                lineTo(tipX, midY)
                lineTo(w * 0.72f, h * 0.66f)
                lineTo(crossX, midY)
                close()
            },
            color = Color(0xFFFBBC04)
        )
    }
}

@Composable
fun AppStoreVectorIcon(modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier.semantics { contentDescription = "Apple App Store iOS icon" }
    ) {
        val w = size.width
        val h = size.height
        // Blue rounded badge
        drawRoundRect(
            color = Color(0xFF0A84FF),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.24f, h * 0.24f)
        )
        val stroke = Stroke(
            width = w * 0.095f,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        // Stylized App Store "A" bars
        drawLine(
            color = Color.White,
            start = Offset(w * 0.50f, h * 0.22f),
            end = Offset(w * 0.26f, h * 0.74f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color.White,
            start = Offset(w * 0.50f, h * 0.22f),
            end = Offset(w * 0.74f, h * 0.74f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round
        )
        drawLine(
            color = Color.White,
            start = Offset(w * 0.22f, h * 0.60f),
            end = Offset(w * 0.78f, h * 0.60f),
            strokeWidth = stroke.width,
            cap = StrokeCap.Round
        )
    }
}
