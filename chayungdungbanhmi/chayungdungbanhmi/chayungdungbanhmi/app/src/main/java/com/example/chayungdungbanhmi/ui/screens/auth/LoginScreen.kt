package com.example.chayungdungbanhmi.ui.screens.auth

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
fun LoginScreen(
    onLoginSuccess: (String, String) -> Unit,
    errorMessage: String = "",
    goToRegister: () -> Unit,
    goToForgotPassword: () -> Unit,
    goToGoogleSelection: () -> Unit,
    onGuestLogin: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var hasSubmitted by remember { mutableStateOf(false) }
    var passwordVisible by remember { mutableStateOf(false) }
    val isEmailError = hasSubmitted && email.isBlank()
    val isPasswordError = hasSubmitted && password.isBlank()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(30.dp))

        Surface(
            modifier = Modifier.size(60.dp),
            shape = CircleShape,
            color = Color(0xFFE53935)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text("📍", fontSize = 28.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        Text(
            "Chào mừng trở lại!",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = Color.Black
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text("Đăng nhập để check-in và lưu món muốn ăn", fontSize = 12.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(28.dp))

        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                "Email",
                fontSize = 12.sp,
                color = if (isEmailError) Color(0xFFE53935) else Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                placeholder = {
                    Text(
                        "Email hoặc số điện thoại",
                        fontSize = 13.sp,
                        color = Color.LightGray
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color(0xFFF7F7F8),
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = if (isEmailError) Color(0xFFE53935) else Color.Transparent,
                    focusedBorderColor = if (isEmailError) Color(0xFFE53935) else Color(0xFFE53935)
                ),
                singleLine = true
            )
            if (isEmailError) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    "Vui lòng nhập email hoặc số điện thoại",
                    fontSize = 10.sp,
                    color = Color(0xFFE53935)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                "Mật khẩu",
                fontSize = 12.sp,
                color = if (isPasswordError) Color(0xFFE53935) else Color.Gray,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(6.dp))
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                placeholder = { Text("Mật khẩu", fontSize = 13.sp, color = Color.LightGray) },
                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    Text(
                        text = if (passwordVisible) "🙈" else "👁️",
                        fontSize = 16.sp,
                        modifier = Modifier
                            .clip(CircleShape)
                            .clickable { passwordVisible = !passwordVisible }
                            .padding(8.dp)
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = Color(0xFFF7F7F8),
                    focusedContainerColor = Color.White,
                    unfocusedBorderColor = if (isPasswordError) Color(0xFFE53935) else Color.Transparent,
                    focusedBorderColor = if (isPasswordError) Color(0xFFE53935) else Color(
                        0xFFE53935
                    )
                ),
                singleLine = true
            )
            if (isPasswordError) {
                Spacer(modifier = Modifier.height(2.dp))
                Text("Vui lòng nhập mật khẩu", fontSize = 10.sp, color = Color(0xFFE53935))
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                Text(
                    text = "Quên mật khẩu?",
                    fontSize = 12.sp,
                    color = Color(0xFFE53935),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = goToForgotPassword)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                hasSubmitted = true
                if (email.isNotBlank() && password.isNotBlank()) {
                    onLoginSuccess(email.trim(), password)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Đăng nhập", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = Color.LightGray.copy(0.5f))
            Text("  hoặc đăng nhập bằng  ", fontSize = 11.sp, color = Color.Gray)
            HorizontalDivider(modifier = Modifier.weight(1f), color = Color.LightGray.copy(0.5f))
        }

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedButton(
            onClick = goToGoogleSelection,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(1.dp, Color.LightGray.copy(0.6f))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Surface(
                    modifier = Modifier.size(20.dp),
                    shape = CircleShape,
                    border = BorderStroke(1.dp, Color.Red)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text("G", color = Color.Red, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    "Tiếp tục với Google",
                    color = Color.DarkGray,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Row {
            Text("Chưa có tài khoản? ", fontSize = 12.sp, color = Color.Gray)
            Text(
                "Đăng ký",
                fontSize = 12.sp,
                color = Color(0xFFE53935),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(onClick = goToRegister)
            )
        }

        Spacer(modifier = Modifier.weight(1f))

        Card(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onGuestLogin),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F9FB))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        modifier = Modifier.size(32.dp),
                        shape = CircleShape,
                        color = Color.LightGray.copy(0.4f)
                    ) {
                        Box(contentAlignment = Alignment.Center) { Text("👤", fontSize = 16.sp) }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            "Dùng thử không cần tài khoản",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Text(
                            "Xem quán, bản đồ, đánh giá — chưa check-in được",
                            fontSize = 10.sp,
                            color = Color.Gray
                        )
                    }
                }
                Text(">", color = Color.Gray, fontSize = 14.sp)
            }
        }
    }
}
