package com.example.chayungdungbanhmi.ui.screens.profile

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
fun ProfileMenuScreen(
    userName: String,
    onBack: () -> Unit,
    onNavigateToFavorites: () -> Unit,
    onNavigateToPayment: () -> Unit,
    onNavigateToDiet: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToSafetySettings: () -> Unit,
    onNavigateToLanguage: () -> Unit,
    onNavigateToCalendar: () -> Unit,
    onNavigateToSavedLocations: () -> Unit,
    onNavigateToHelpCenter: () -> Unit,
    onOpenFeedback: () -> Unit,
    onNavigateToOrders: () -> Unit,
    onLogout: () -> Unit
) {
    var showLogoutDialog by remember { mutableStateOf(false) }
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
            Text(text = userName, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                ProfileMenuItem(
                    title = "Lịch sử đơn hàng",
                    isNew = false,
                    onClick = onNavigateToOrders
                )
            }
            item {
                ProfileMenuItem(
                    title = "Món yêu thích",
                    isNew = false,
                    onClick = onNavigateToFavorites
                )
            }
            item {
                ProfileMenuItem(
                    title = "Phương thức thanh toán",
                    isNew = false,
                    onClick = onNavigateToPayment
                )
            }
            item {
                ProfileMenuItem(
                    title = "Cài đặt",
                    isNew = false,
                    onClick = onNavigateToSettings
                )
            }
            item {
                ProfileMenuItem(
                    title = "Cài đặt an toàn",
                    isNew = true,
                    onClick = onNavigateToSafetySettings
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
                    title = "Địa điểm đã lưu",
                    isNew = false,
                    onClick = onNavigateToSavedLocations
                )
            }
            item {
                ProfileMenuItem(
                    title = "Calendars",
                    isNew = true,
                    onClick = onNavigateToCalendar
                )
            }

            item {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Hỗ trợ",
                    fontWeight = FontWeight.Bold,
                    color = Color.Gray,
                    fontSize = 14.sp
                )
            }
            item {
                ProfileMenuItem(
                    title = "Trung tâm trợ giúp",
                    isNew = false,
                    onClick = onNavigateToHelpCenter
                )
            }
            item {
                ProfileMenuItem(
                    title = "Chia sẻ phản hồi",
                    isNew = false,
                    onClick = onOpenFeedback
                )
            }
            item {
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = { showLogoutDialog = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        "Đăng xuất",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }   // đóng LazyColumn
    }       // đóng Column

    // AlertDialog nằm NGOÀI LazyColumn và NGOÀI Column
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Đăng xuất", fontWeight = FontWeight.Bold) },
            text = { Text("Bạn có chắc muốn đăng xuất khỏi tài khoản?") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    onLogout()
                }) {
                    Text("Đăng xuất", color = Color(0xFFE53935), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Hủy", color = Color.Gray)
                }
            }
        )
    }
}
