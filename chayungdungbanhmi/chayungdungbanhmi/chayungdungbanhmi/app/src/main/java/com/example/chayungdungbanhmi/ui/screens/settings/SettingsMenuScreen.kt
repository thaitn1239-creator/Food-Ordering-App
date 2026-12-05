package com.example.chayungdungbanhmi.ui.screens.settings

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.ui.graphics.Color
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
import com.example.chayungdungbanhmi.data.remote.*
import com.example.chayungdungbanhmi.ui.components.*
import com.example.chayungdungbanhmi.ui.navigation.*
import com.example.chayungdungbanhmi.ui.screens.auth.*
import com.example.chayungdungbanhmi.ui.screens.help.*
import com.example.chayungdungbanhmi.ui.screens.home.*
import com.example.chayungdungbanhmi.ui.screens.order.*
import com.example.chayungdungbanhmi.ui.screens.profile.*
import com.example.chayungdungbanhmi.ui.screens.settings.*
import com.example.chayungdungbanhmi.util.*
import kotlinx.coroutines.launch


@Composable
fun SettingsMenuScreen(
    onBack: () -> Unit,
    onNavigateToMedia: () -> Unit,
    onNavigateToAds: () -> Unit,
    onNavigateToLocation: () -> Unit,
    onNavigateToAccountSecurity: () -> Unit,
    onNavigateToQuickReply: () -> Unit,
    onNavigateToLanguage: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(containerColor = Color.LightGray)
            ) {
                Text("←", color = Color.Black)
            }
            Spacer(modifier = Modifier.width(16.dp))
            Text(text = "Cài đặt", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                ProfileMenuItem(
                    title = "Tương tác truyền thông",
                    isNew = false,
                    onClick = onNavigateToMedia
                )
            }
            item { ProfileMenuItem(title = "Quảng cáo", isNew = false, onClick = onNavigateToAds) }
            item {
                ProfileMenuItem(
                    title = "Chia sẻ vị trí",
                    isNew = false,
                    onClick = onNavigateToLocation
                )
            }
            item {
                ProfileMenuItem(
                    title = "Ngôn ngữ",
                    isNew = false,
                    onClick = onNavigateToLanguage
                )
            }
            item {
                ProfileMenuItem(
                    title = "Bảo mật tài khoản",
                    isNew = false,
                    onClick = onNavigateToAccountSecurity
                )
            }
            item {
                ProfileMenuItem(
                    title = "Quản lý Trả lời nhanh",
                    isNew = false,
                    onClick = onNavigateToQuickReply
                )
            }
        }
    }
}
