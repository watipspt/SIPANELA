package com.example.sipanela

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun SipanelaLogo(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val cx = width / 2f
        val cy = height / 2f
        val radius = minOf(width, height) * 0.44f

        val angles = listOf(-90.0, -30.0, 30.0, 90.0, 150.0, -150.0)
        val vertices = angles.map { angleDeg ->
            val rad = Math.toRadians(angleDeg)
            Offset(
                x = cx + (radius * cos(rad)).toFloat(),
                y = cy + (radius * sin(rad)).toFloat()
            )
        }

        val vTop = vertices[0]
        val vTopRight = vertices[1]
        val vBottomRight = vertices[2]
        val vBottom = vertices[3]
        val vBottomLeft = vertices[4]
        val vTopLeft = vertices[5]

        val hexPath = Path().apply {
            val cornerRadius = radius * 0.16f
            for (i in vertices.indices) {
                val current = vertices[i]
                val prev = vertices[(i + 5) % 6]
                val next = vertices[(i + 1) % 6]

                val dirPrev = (prev - current)
                val lenPrev = dirPrev.getDistance()
                val startP = current + (dirPrev / lenPrev) * minOf(cornerRadius, lenPrev * 0.3f)

                val dirNext = (next - current)
                val lenNext = dirNext.getDistance()
                val endP = current + (dirNext / lenNext) * minOf(cornerRadius, lenNext * 0.3f)

                if (i == 0) {
                    moveTo(startP.x, startP.y)
                } else {
                    lineTo(startP.x, startP.y)
                }
                quadraticTo(current.x, current.y, endP.x, endP.y)
            }
            close()
        }

        clipPath(hexPath) {
            val u = Offset(0.866025f, -0.5f)
            val n = Offset(0.5f, 0.866025f)

            val baseGradient = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF0038B8),
                    Color(0xFF0060F0),
                    Color(0xFF0088FF),
                    Color(0xFF00C8FF)
                ),
                start = Offset(cx - radius * 0.6f, cy - radius),
                end = Offset(cx + radius * 0.6f, cy + radius)
            )
            drawPath(path = hexPath, brush = baseGradient)

            val topFoldPath = Path().apply {
                moveTo(vTopLeft.x, vTopLeft.y)
                lineTo(vTop.x, vTop.y)
                lineTo(vTopRight.x, vTopRight.y)
                lineTo(vBottomRight.x, vBottomRight.y)
                cubicTo(
                    cx + radius * 0.4f, cy + radius * 0.05f,
                    cx - radius * 0.1f, cy - radius * 0.25f,
                    vTopLeft.x, vTopLeft.y
                )
                close()
            }

            val topFoldGradient = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF0044D0),
                    Color(0xFF0066FF),
                    Color(0xFF002080),
                    Color(0xFF000D44)
                ),
                start = Offset(cx - radius * 0.3f, cy - radius * 0.8f),
                end = Offset(cx + radius, cy + radius * 0.3f)
            )
            drawPath(path = topFoldPath, brush = topFoldGradient)

            val topShadowPath = Path().apply {
                moveTo(vTop.x, vTop.y)
                lineTo(vTopRight.x, vTopRight.y)
                lineTo(vBottomRight.x, vBottomRight.y)
                cubicTo(
                    cx + radius * 0.45f, cy - radius * 0.05f,
                    cx + radius * 0.15f, cy - radius * 0.35f,
                    vTop.x, vTop.y
                )
                close()
            }

            val topShadowGradient = Brush.linearGradient(
                colors = listOf(
                    Color(0x00000830),
                    Color(0xAA000C40),
                    Color(0xF0000828)
                ),
                start = Offset(cx, cy - radius * 0.5f),
                end = Offset(cx + radius * 0.85f, cy)
            )
            drawPath(path = topShadowPath, brush = topShadowGradient)

            val bottomRibbonPath = Path().apply {
                moveTo(vTopLeft.x, vTopLeft.y)
                cubicTo(
                    cx - radius * 0.2f, cy - radius * 0.05f,
                    cx + radius * 0.3f, cy + radius * 0.25f,
                    vBottomRight.x, vBottomRight.y
                )
                lineTo(vBottom.x, vBottom.y)
                lineTo(vBottomLeft.x, vBottomLeft.y)
                close()
            }

            val bottomRibbonGradient = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF0075FF),
                    Color(0xFF00A6FF),
                    Color(0xFF00D5FF)
                ),
                start = Offset(cx - radius * 0.8f, cy + radius * 0.2f),
                end = Offset(cx + radius * 0.4f, cy + radius)
            )
            drawPath(path = bottomRibbonPath, brush = bottomRibbonGradient)

            val seamShadowPath = Path().apply {
                moveTo(vTopLeft.x, vTopLeft.y)
                cubicTo(
                    cx - radius * 0.18f, cy - radius * 0.02f,
                    cx + radius * 0.28f, cy + radius * 0.28f,
                    vBottomRight.x, vBottomRight.y
                )
                lineTo(vBottomRight.x - 25f, vBottomRight.y + 25f)
                cubicTo(
                    cx + radius * 0.2f, cy + radius * 0.35f,
                    cx - radius * 0.25f, cy + radius * 0.08f,
                    vTopLeft.x, vTopLeft.y
                )
                close()
            }

            val seamShadowGradient = Brush.linearGradient(
                colors = listOf(
                    Color(0xCC000E38),
                    Color(0x88001448),
                    Color(0x00001448)
                ),
                start = Offset(cx, cy),
                end = Offset(cx - radius * 0.3f, cy + radius * 0.3f)
            )
            drawPath(path = seamShadowPath, brush = seamShadowGradient)

            val d = radius * 0.32f
            val lenTopArm = radius * 0.32f
            val lenMid = radius * 0.44f
            val lenBottomArm = radius * 0.32f

            val center = Offset(cx, cy)

            val a1 = center - n * d - u * (lenTopArm * 0.5f)
            val b1 = center - n * d + u * (lenTopArm * 0.9f)

            val b2 = center + u * (lenMid * 0.95f)
            val a2 = center - u * (lenMid * 0.95f)

            val a3 = center + n * d - u * (lenBottomArm * 0.9f)
            val b3 = center + n * d + u * (lenBottomArm * 0.5f)

            val c1 = b1 + u * (d * 0.65f)
            val c2 = b2 + u * (d * 0.65f)

            val c3 = a2 - u * (d * 0.65f)
            val c4 = a3 - u * (d * 0.65f)

            val whiteSPath = Path().apply {
                moveTo(a1.x, a1.y)
                lineTo(b1.x, b1.y)
                cubicTo(c1.x, c1.y, c2.x, c2.y, b2.x, b2.y)
                lineTo(a2.x, a2.y)
                cubicTo(c3.x, c3.y, c4.x, c4.y, a3.x, a3.y)
                lineTo(b3.x, b3.y)
            }

            drawPath(
                path = whiteSPath,
                color = Color.White,
                style = Stroke(
                    width = radius * 0.18f,
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )
        }
    }
}

@Composable
fun SipanelaScreen(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF6F8FA)),
        contentAlignment = Alignment.Center
    ) {
        SipanelaLogo(
            modifier = Modifier
                .size(320.dp)
                .padding(16.dp)
        )
    }
}

@Preview(showBackground = true, widthDp = 400, heightDp = 400)
@Composable
fun SipanelaLogoPreview() {
    SipanelaScreen()
}
