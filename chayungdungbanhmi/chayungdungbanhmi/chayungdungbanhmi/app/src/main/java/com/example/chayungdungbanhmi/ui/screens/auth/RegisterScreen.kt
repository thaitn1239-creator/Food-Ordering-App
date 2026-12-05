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
fun RegisterScreen(
    onRegisterSuccess: (String, String, String) -> Unit,
    backToLogin: () -> Unit,
    goToGoogleSelection: () -> Unit,
    errorMessage: String = ""
) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var isAgreed by remember { mutableStateOf(true) }
    var hasSubmitted by remember { mutableStateOf(false) }

    val isNameError = hasSubmitted && name.isBlank()
    val isEmailError = hasSubmitted && email.isBlank()
    val isPasswordError = hasSubmitted && password.isBlank()
    val isConfirmError = hasSubmitted && (confirmPassword.isBlank() || confirmPassword != password)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(horizontal = 24.dp, vertical = 16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "‹  Đăng ký",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black,
                modifier = Modifier.clickable(onClick = backToLogin)
            )
        }

        Spacer(modifier = Modifier.height(20.dp))
        Text("Tạo tài khoản", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Color.Black)
        Spacer(modifier = Modifier.height(4.dp))
        Text("Lưu món muốn ăn, check-in và nhận huy hiệu", fontSize = 12.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            "Họ và tên",
            fontSize = 12.sp,
            color = if (isNameError) Color(0xFFE53935) else Color.Gray,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            placeholder = { Text("Họ và tên", fontSize = 13.sp, color = Color.LightGray) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = if (isNameError) Color(0xFFE53935) else Color.LightGray.copy(
                    0.5f
                ),
                focusedBorderColor = if (isNameError) Color(0xFFE53935) else Color(0xFFE53935)
            ),
            singleLine = true
        )
        if (isNameError) {
            Text("Vui lòng nhập họ và tên", fontSize = 10.sp, color = Color(0xFFE53935))
        }

        Spacer(modifier = Modifier.height(12.dp))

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
            placeholder = { Text("Email", fontSize = 13.sp, color = Color.LightGray) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = if (isEmailError) Color(0xFFE53935) else Color.LightGray.copy(
                    0.5f
                ),
                focusedBorderColor = if (isEmailError) Color(0xFFE53935) else Color(0xFFE53935)
            ),
            singleLine = true
        )
        if (isEmailError) {
            Text("Vui lòng nhập email", fontSize = 10.sp, color = Color(0xFFE53935))
        }

        Spacer(modifier = Modifier.height(12.dp))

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
            placeholder = {
                Text(
                    "Mật khẩu ít nhất 8 ký tự",
                    fontSize = 13.sp,
                    color = Color.LightGray
                )
            },
            visualTransformation = PasswordVisualTransformation(),
            trailingIcon = { Text("👁️", fontSize = 14.sp) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = if (isPasswordError) Color(0xFFE53935) else Color.LightGray.copy(
                    0.5f
                ),
                focusedBorderColor = if (isPasswordError) Color(0xFFE53935) else Color(0xFFE53935)
            ),
            singleLine = true
        )
        if (isPasswordError) {
            Text("Vui lòng nhập mật khẩu", fontSize = 10.sp, color = Color(0xFFE53935))
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            "Nhập lại mật khẩu",
            fontSize = 12.sp,
            color = if (isConfirmError) Color(0xFFE53935) else Color.Gray,
            fontWeight = FontWeight.Medium
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            placeholder = { Text("Nhập lại mật khẩu", fontSize = 13.sp, color = Color.LightGray) },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(10.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                unfocusedBorderColor = if (isConfirmError) Color(0xFFE53935) else Color.LightGray.copy(
                    0.5f
                ),
                focusedBorderColor = if (isConfirmError) Color(0xFFE53935) else Color(0xFFE53935)
            ),
            singleLine = true
        )
        if (isConfirmError) {
            Text(
                "Mật khẩu nhập lại không khớp hoặc để trống",
                fontSize = 10.sp,
                color = Color(0xFFE53935)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            Checkbox(
                checked = isAgreed,
                onCheckedChange = { isAgreed = it },
                colors = CheckboxDefaults.colors(checkedColor = Color(0xFFE53935))
            )
            Text("Tôi đồng ý với ", fontSize = 11.sp, color = Color.Gray)
            Text(
                "Điều khoản ",
                fontSize = 11.sp,
                color = Color(0xFFE53935),
                fontWeight = FontWeight.Bold
            )
            Text("và ", fontSize = 11.sp, color = Color.Gray)
            Text(
                "Chính sách",
                fontSize = 11.sp,
                color = Color(0xFFE53935),
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                fontSize = 12.sp,
                color = Color(0xFFE53935),
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        if (errorMessage.isNotEmpty()) {
            Text(
                text = errorMessage,
                fontSize = 12.sp,
                color = Color(0xFFE53935),
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(8.dp))
        }
        Button(
            onClick = {
                hasSubmitted = true
                if (name.isNotBlank() && email.isNotBlank() && password.isNotBlank() && confirmPassword.isNotBlank() && password == confirmPassword) {
                    onRegisterSuccess(name.trim(), email.trim(), password)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
            shape = RoundedCornerShape(10.dp)
        ) {
            Text("Đăng ký", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            HorizontalDivider(modifier = Modifier.weight(1f), color = Color.LightGray.copy(0.5f))
            Text("  hoặc đăng ký bằng  ", fontSize = 11.sp, color = Color.Gray)
            HorizontalDivider(modifier = Modifier.weight(1f), color = Color.LightGray.copy(0.5f))
        }

        Spacer(modifier = Modifier.height(12.dp))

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

        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            Text("Đã có tài khoản? ", fontSize = 12.sp, color = Color.Gray)
            Text(
                "Đăng nhập",
                fontSize = 12.sp,
                color = Color(0xFFE53935),
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable(onClick = backToLogin)
            )
        }
    }
}
