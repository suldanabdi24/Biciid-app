package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics

/**
 * Hand-drawn vector ink signature rendering "S-abdi•" using smooth cubic Bézier curves
 * so it scales crisply in both light and dark themes without bitmap pixelation.
 */
@Composable
fun HandDrawnSignature(
    modifier: Modifier = Modifier,
    inkColor: Color = MaterialTheme.colorScheme.onSurface,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    Canvas(
        modifier = modifier.semantics {
            contentDescription = "Hand-drawn signature S-abdi dot"
        }
    ) {
        val w = size.width
        val h = size.height
        val mainStrokeWidth = (h * 0.052f).coerceIn(2.4f, 5.2f)
        val mainStroke = Stroke(
            width = mainStrokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        val thinStroke = Stroke(
            width = (mainStrokeWidth * 0.62f).coerceAtLeast(1.6f),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )

        // Helper mapping normalized coordinates (0..100, 0..42) onto canvas bounds
        fun x(nx: Float): Float = (nx / 100f) * w
        fun y(ny: Float): Float = (ny / 42f) * h

        // Flowing handwritten "S"
        val sPath = Path().apply {
            moveTo(x(19f), y(11f))
            cubicTo(x(16f), y(4f), x(6f), y(5f), x(6.5f), y(13f))
            cubicTo(x(7f), y(19.5f), x(21f), y(17.5f), x(20f), y(26f))
            cubicTo(x(19f), y(33.5f), x(7.5f), y(34.5f), x(3.5f), y(27.5f))
            // Subtle rising entry tail flair
            cubicTo(x(2.2f), y(25.2f), x(4.5f), y(23.5f), x(6.5f), y(24.5f))
        }
        drawPath(path = sPath, color = inkColor, style = mainStroke)

        // Quick confident hyphen "-"
        val dashPath = Path().apply {
            moveTo(x(23.5f), y(22.5f))
            cubicTo(x(26f), y(21.7f), x(28.5f), y(21.4f), x(31f), y(21.2f))
        }
        drawPath(path = dashPath, color = inkColor, style = mainStroke)

        // Connected cursive "abdi"
        val abdiPath = Path().apply {
            // 'a' bowl
            moveTo(x(43.5f), y(19.5f))
            cubicTo(x(39.5f), y(16.2f), x(33.2f), y(20.5f), x(34f), y(26f))
            cubicTo(x(34.8f), y(30.2f), x(40.5f), y(29.8f), x(43.2f), y(23.2f))
            // downstroke of 'a' and lead into 'b'
            cubicTo(x(43.6f), y(20.2f), x(43.2f), y(26.5f), x(44.2f), y(28.2f))
            cubicTo(x(46.2f), y(29.5f), x(49.8f), y(21.5f), x(52.2f), y(11.5f))
            // 'b' tall loop
            cubicTo(x(53.4f), y(6.8f), x(50.2f), y(4.5f), x(49.8f), y(10.5f))
            cubicTo(x(49.2f), y(18.5f), x(49.4f), y(27.5f), x(51.8f), y(28.6f))
            cubicTo(x(55.5f), y(30.2f), x(60.5f), y(25.2f), x(59.2f), y(20.5f))
            cubicTo(x(58.1f), y(16.8f), x(52.5f), y(19.2f), x(52.2f), y(23f))
            // connector across to 'd'
            cubicTo(x(52.1f), y(25.5f), x(59.5f), y(25.5f), x(63.2f), y(22.2f))
            // 'd' oval
            cubicTo(x(65.5f), y(19.5f), x(62.8f), y(16.8f), x(60.6f), y(20.5f))
            cubicTo(x(58.6f), y(24.5f), x(60.2f), y(29.8f), x(64.8f), y(28.2f))
            cubicTo(x(68.2f), y(27f), x(70.5f), y(18.2f), x(72.4f), y(8.2f))
            // 'd' tall stem down + link to 'i'
            cubicTo(x(73.1f), y(5.2f), x(71.8f), y(7.5f), x(70.4f), y(16.5f))
            cubicTo(x(69.2f), y(24.2f), x(69.5f), y(28.5f), x(72.6f), y(28.5f))
            cubicTo(x(75.5f), y(28.5f), x(78.8f), y(23.2f), x(80.5f), y(18.8f))
            // 'i' short stroke + sweeping exit flick
            cubicTo(x(79.6f), y(22.8f), x(79.2f), y(27.5f), x(81.8f), y(28.4f))
            cubicTo(x(84.2f), y(29.2f), x(87.2f), y(26.5f), x(89.5f), y(23.5f))
        }
        drawPath(path = abdiPath, color = inkColor, style = mainStroke)

        // Dot above 'i'
        drawCircle(
            color = inkColor,
            radius = (mainStrokeWidth * 0.72f).coerceAtLeast(1.8f),
            center = Offset(x(81.8f), y(13.2f))
        )

        // Bold accent signature terminal dot "•"
        drawCircle(
            color = accentColor,
            radius = (mainStrokeWidth * 1.15f).coerceAtLeast(2.8f),
            center = Offset(x(94.2f), y(25.2f))
        )

        // Delicate sweeping underline flourish
        val underlinePath = Path().apply {
            moveTo(x(8f), y(37.2f))
            cubicTo(x(34f), y(33.2f), x(68f), y(33.8f), x(91f), y(35.8f))
        }
        drawPath(path = underlinePath, color = accentColor.copy(alpha = 0.72f), style = thinStroke)
    }
}
