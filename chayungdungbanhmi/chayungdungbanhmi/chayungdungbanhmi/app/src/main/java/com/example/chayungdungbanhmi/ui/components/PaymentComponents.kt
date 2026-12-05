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
fun PaymentLogo(method: String) {
    val green = Color(0xFF1B7F5C)
    Box(
        modifier = Modifier
            .size(40.dp)
            .clip(CircleShape)
            .background(
                when (method) {
                    "Ví MoMo" -> Color(0xFFA50064)
                    "Zalopay" -> Color.White
                    else -> Color(0xFFE6F4F1)
                }
            )
            .then(
                if (method == "Zalopay") Modifier.border(1.dp, Color.LightGray, CircleShape)
                else Modifier
            ),
        contentAlignment = Alignment.Center
    ) {
        when (method) {
            "Ví MoMo" -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("mo", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black, lineHeight = 11.sp)
                Text("mo", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Black, lineHeight = 11.sp)
            }
            "Zalopay" -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Zalo", color = Color(0xFF0068FF), fontSize = 10.sp, fontWeight = FontWeight.Black, lineHeight = 10.sp)
                Text("pay", color = Color(0xFF2EB85C), fontSize = 10.sp, fontWeight = FontWeight.Black, lineHeight = 10.sp)
            }
            "Tiền Mặt" -> Box(
                modifier = Modifier
                    .size(width = 22.dp, height = 15.dp)
                    .border(1.8.dp, green, RoundedCornerShape(3.dp)),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .border(1.8.dp, green, CircleShape)
                )
            }
            else -> Box(
                modifier = Modifier
                    .size(width = 22.dp, height = 16.dp)
                    .border(1.8.dp, green, RoundedCornerShape(3.dp))
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .fillMaxWidth()
                        .height(1.8.dp)
                        .background(green)
                )
            }
        }
    }
}
