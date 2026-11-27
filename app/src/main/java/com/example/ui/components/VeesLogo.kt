package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.Gold400
import com.example.ui.theme.Gold500
import com.example.ui.theme.Navy600
import java.io.File

@Composable
fun StoreLogoAvatar(
    logoValue: String,
    size: Dp,
    borderWidth: Dp = 2.dp,
    borderColor: Color = Gold400,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.White)
            .border(borderWidth, borderColor, CircleShape)
            .padding(2.dp)
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        if (logoValue.isBlank() || logoValue == "DEFAULT_SVG") {
            DefaultVeesVectorLogo(modifier = Modifier.fillMaxSize())
        } else {
            val modelData: Any = if (logoValue.startsWith("/")) File(logoValue) else logoValue
            AsyncImage(
                model = modelData,
                contentDescription = stringResource(R.string.cd_store_logo),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
    }
}

@Composable
fun DefaultVeesVectorLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val s = minOf(w, h) / 220f

        drawCircle(color = Color.White, radius = 106f * s, center = Offset(cx, cy))

        // Top Gold Arc & Bottom Navy Arc
        drawArc(
            color = Gold500,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - 100f * s, cy - 100f * s),
            size = Size(200f * s, 200f * s),
            style = Stroke(width = 9f * s)
        )
        drawArc(
            color = Navy600,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = false,
            topLeft = Offset(cx - 100f * s, cy - 100f * s),
            size = Size(200f * s, 200f * s),
            style = Stroke(width = 9f * s)
        )

        // Dashed gold inner ring
        drawCircle(
            color = Gold400,
            radius = 91f * s,
            center = Offset(cx, cy),
            style = Stroke(
                width = 2.5f * s,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(3f * s, 5f * s), 0f)
            )
        )

        // Warm yellow inner glow
        drawCircle(
            color = Color(0xFFFEF9C3).copy(alpha = 0.8f),
            radius = 48f * s,
            center = Offset(cx, cy - 2f * s)
        )

        // Lightbulb rays
        val bx = cx - 2f * s
        val by = cy - 34f * s
        val rayStroke = Stroke(width = 3.2f * s, cap = StrokeCap.Round)
        drawLine(Gold500, Offset(bx, by - 26f * s), Offset(bx, by - 34f * s), strokeWidth = rayStroke.width, cap = StrokeCap.Round)
        drawLine(Gold500, Offset(bx - 15f * s, by - 21f * s), Offset(bx - 21f * s, by - 28f * s), strokeWidth = rayStroke.width, cap = StrokeCap.Round)
        drawLine(Gold500, Offset(bx + 15f * s, by - 21f * s), Offset(bx + 21f * s, by - 28f * s), strokeWidth = rayStroke.width, cap = StrokeCap.Round)
        drawLine(Gold500, Offset(bx - 23f * s, by - 8f * s), Offset(bx - 31f * s, by - 10f * s), strokeWidth = rayStroke.width, cap = StrokeCap.Round)
        drawLine(Gold500, Offset(bx + 23f * s, by - 8f * s), Offset(bx + 31f * s, by - 10f * s), strokeWidth = rayStroke.width, cap = StrokeCap.Round)

        // Lightbulb dome + base
        drawCircle(color = Gold400, radius = 15f * s, center = Offset(bx, by - 10f * s))
        drawCircle(color = Gold500, radius = 15f * s, center = Offset(bx, by - 10f * s), style = Stroke(width = 1.6f * s))
        drawRoundRect(
            color = Gold400,
            topLeft = Offset(bx - 8f * s, by + 1f * s),
            size = Size(16f * s, 10f * s),
            cornerRadius = CornerRadius(3f * s, 3f * s)
        )
        drawRoundRect(
            color = Gold500,
            topLeft = Offset(bx - 6f * s, by + 13f * s),
            size = Size(12f * s, 3.2f * s),
            cornerRadius = CornerRadius(1.5f * s, 1.5f * s)
        )
        drawRoundRect(
            color = Navy600,
            topLeft = Offset(bx - 4f * s, by + 17.5f * s),
            size = Size(8f * s, 2.8f * s),
            cornerRadius = CornerRadius(1.4f * s, 1.4f * s)
        )

        // Shopping cart
        val tx = cx - 55f * s
        val ty = cy - 26f * s
        val cartPath = Path().apply {
            moveTo(tx + 4f * s, ty + 4f * s)
            lineTo(tx + 22f * s, ty + 4f * s)
            lineTo(tx + 33f * s, ty + 44f * s)
            lineTo(tx + 84f * s, ty + 44f * s)
            lineTo(tx + 94f * s, ty + 16f * s)
            lineTo(tx + 26f * s, ty + 16f * s)
        }
        drawPath(
            path = cartPath,
            color = Navy600,
            style = Stroke(width = 5.5f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Orange highlight line on cart
        val cartHighlight = Path().apply {
            moveTo(tx + 27f * s, ty + 13f * s)
            lineTo(tx + 94f * s, ty + 13f * s)
            lineTo(tx + 84f * s, ty + 41f * s)
        }
        drawPath(
            path = cartHighlight,
            color = Gold500,
            style = Stroke(width = 2.6f * s, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )

        // Cart grid lines
        drawLine(Navy600, Offset(tx + 42f * s, ty + 16f * s), Offset(tx + 46f * s, ty + 44f * s), strokeWidth = 2.5f * s)
        drawLine(Navy600, Offset(tx + 58f * s, ty + 16f * s), Offset(tx + 60f * s, ty + 44f * s), strokeWidth = 2.5f * s)
        drawLine(Navy600, Offset(tx + 74f * s, ty + 16f * s), Offset(tx + 73f * s, ty + 44f * s), strokeWidth = 2.5f * s)
        drawLine(Navy600, Offset(tx + 30f * s, ty + 29f * s), Offset(tx + 89f * s, ty + 29f * s), strokeWidth = 2.5f * s)

        // Cart wheels
        drawCircle(Navy600, radius = 7f * s, center = Offset(tx + 42f * s, ty + 54f * s))
        drawCircle(Gold500, radius = 3f * s, center = Offset(tx + 42f * s, ty + 54f * s))
        drawCircle(Navy600, radius = 7f * s, center = Offset(tx + 76f * s, ty + 54f * s))
        drawCircle(Gold500, radius = 3f * s, center = Offset(tx + 76f * s, ty + 54f * s))

        // Orange swoosh under cart
        val swoosh = Path().apply {
            moveTo(tx + 15f * s, ty + 63f * s)
            quadraticTo(tx + 55f * s, ty + 72f * s, tx + 95f * s, ty + 61f * s)
        }
        drawPath(swoosh, color = Gold500, style = Stroke(width = 3.2f * s, cap = StrokeCap.Round))
    }
}
