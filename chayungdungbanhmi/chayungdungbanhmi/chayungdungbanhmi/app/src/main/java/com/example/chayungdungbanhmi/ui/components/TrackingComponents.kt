package com.example.chayungdungbanhmi.ui.components

import android.app.Activity
import android.content.Intent
import android.content.Context
import android.net.Uri
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.chayungdungbanhmi.R
import com.example.chayungdungbanhmi.data.*
import com.example.chayungdungbanhmi.data.model.*
import com.example.chayungdungbanhmi.ui.components.*
import com.example.chayungdungbanhmi.util.*


@Composable
fun TrackingStep(title: String, isDone: Boolean = false, isCurrent: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.size(20.dp),
            shape = CircleShape,
            color = when {
                isCurrent -> Color(0xFFE53935)
                isDone -> Color(0xFFE53935)
                else -> Color.LightGray
            }
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (isDone || isCurrent) {
                    Text("✓", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = title,
            fontSize = 9.sp,
            color = if (isDone || isCurrent) Color(0xFFE53935) else Color.Gray,
            fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Normal
        )
    }
}

@Composable
fun TrackingLine(isDone: Boolean) {
    Box(
        modifier = Modifier
            .width(16.dp)
            .height(2.dp)
            .background(if (isDone) Color(0xFFE53935) else Color.LightGray)
    )
}

@Composable
fun DeliveryMapIllustration(branch: String, destination: String = "Nhà bạn") {
    val transition = rememberInfiniteTransition(label = "scooter")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "progress"
    )
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(170.dp)
            .background(Color(0xFFE8F0E4))
    ) {
        val w = maxWidth.value
        val h = maxHeight.value
        val pts = deliveryRoute.map { (fx, fy) -> fx * w to fy * h }
        val lens = pts.zipWithNext { a, b ->
            kotlin.math.hypot(b.first - a.first, b.second - a.second)
        }
        var remain = progress * lens.sum()
        var scooterX = pts.first().first
        var scooterY = pts.first().second
        for (i in lens.indices) {
            if (remain <= lens[i] || i == lens.lastIndex) {
                val f = (remain / lens[i]).coerceIn(0f, 1f)
                scooterX = pts[i].first + (pts[i + 1].first - pts[i].first) * f
                scooterY = pts[i].second + (pts[i + 1].second - pts[i].second) * f
                break
            }
            remain -= lens[i]
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            fun block(x1: Float, y1: Float, x2: Float, y2: Float, c: Color) {
                drawRoundRect(
                    color = c,
                    topLeft = Offset(size.width * x1, size.height * y1),
                    size = Size(size.width * (x2 - x1), size.height * (y2 - y1)),
                    cornerRadius = CornerRadius(12f, 12f)
                )
            }
            val building = Color(0xFFD9D9D2)
            block(0.16f, 0.34f, 0.40f, 0.66f, building)
            block(0.16f, 0.05f, 0.40f, 0.20f, building)
            block(0.50f, 0.05f, 0.80f, 0.20f, building)
            block(0.16f, 0.82f, 0.40f, 0.95f, building)
            block(0.50f, 0.82f, 0.80f, 0.95f, building)
            block(0.90f, 0.34f, 0.98f, 0.66f, building)
            block(0.50f, 0.34f, 0.80f, 0.66f, Color(0xFFCFE5C4))
            val roadWidth = 14.dp.toPx()
            listOf(0.26f, 0.74f).forEach { y ->
                drawLine(Color.White, Offset(0f, size.height * y), Offset(size.width, size.height * y), roadWidth)
            }
            listOf(0.12f, 0.45f, 0.86f).forEach { x ->
                drawLine(Color.White, Offset(size.width * x, 0f), Offset(size.width * x, size.height), roadWidth)
            }
            val path = Path().apply {
                deliveryRoute.forEachIndexed { i, (fx, fy) ->
                    val x = fx * size.width
                    val y = fy * size.height
                    if (i == 0) moveTo(x, y) else lineTo(x, y)
                }
            }
            drawPath(
                path = path,
                color = Color(0xFFE53935),
                style = Stroke(
                    width = 4.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(22f, 16f))
                )
            )
            val start = deliveryRoute.first()
            val end = deliveryRoute.last()
            drawCircle(Color(0xFFE53935), 11.dp.toPx(), Offset(start.first * size.width, start.second * size.height))
            drawCircle(Color.White, 5.dp.toPx(), Offset(start.first * size.width, start.second * size.height))
            drawCircle(Color(0xFF2E7D32), 11.dp.toPx(), Offset(end.first * size.width, end.second * size.height))
            drawCircle(Color.White, 5.dp.toPx(), Offset(end.first * size.width, end.second * size.height))
        }
        Text(
            text = "Minh họa • không phải vị trí thật",
            fontSize = 9.sp,
            color = Color.DarkGray,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .background(Color.White.copy(alpha = 0.8f), RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
        Text(
            text = "🏪 $branch",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFE53935),
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(start = 8.dp, bottom = 6.dp)
                .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
        Text(
            text = "🏠 $destination",
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2E7D32),
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 30.dp, end = 8.dp)
                .background(Color.White.copy(alpha = 0.9f), RoundedCornerShape(6.dp))
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
        Box(
            modifier = Modifier
                .offset(x = (scooterX - 15f).dp, y = (scooterY - 15f).dp)
                .size(30.dp)
                .background(Color.White, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text("🛵", fontSize = 18.sp)
        }
    }
}

@Composable
fun DriverInfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, fontSize = 12.sp, color = Color.Gray)
        Text(value, fontSize = 12.sp, color = Color.DarkGray, fontWeight = FontWeight.Medium)
    }
}
