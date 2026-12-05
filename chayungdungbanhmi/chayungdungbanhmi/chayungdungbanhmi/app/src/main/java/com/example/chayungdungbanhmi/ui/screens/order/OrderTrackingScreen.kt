package com.example.chayungdungbanhmi.ui.screens.order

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
fun OrderTrackingScreen(
    cartItems: List<CartItem>,
    currentBranch: String,
discount: Double,
    paymentMethod: String = "Ví điện tử Momo",
    orderId: Long = 0L,
    onBack: () -> Unit,
    onCompleteOrder: () -> Unit
) {
    val subtotal = cartItems.sumOf { (it.item.price + it.extraPrice) * it.quantity }
    val shippingFee = if (cartItems.isNotEmpty()) 15000.0 else 0.0
    val total = subtotal + shippingFee - discount

    // Mỗi đơn hàng chọn một tài xế khác nhau (đơn đầu tiên là Nguyễn Văn A)
    val driver = demoDrivers[((orderId  - 1).coerceAtLeast(0) % demoDrivers.size).toInt()]
    var dialogMessage by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F4F6))
    ) {
        // ----- Thanh tiêu đề đỏ -----
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFD32F2F))
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "←",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onBack)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Theo Dõi Đơn Hàng",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (orderId  > 0) "Đơn hàng #GT-$orderId " else "Đơn hàng minh họa",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.width(22.dp))
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ----- Bản đồ + banner "tài xế đang đến" -----
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column {
                        DeliveryMapIllustration(branch = currentBranch)

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0x00D32F2F))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🛵", fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "${driver.name} đang đến",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "Dự kiến đến trong 3 phút nữa",
                                            color = Color.White.copy(0.9f),
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                                Text(text = "3 phút", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }

            // ----- Trạng thái đơn hàng -----
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Trạng thái đơn hàng", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TrackingStep(title = "Đặt hàng", isDone = true)
                            TrackingLine(isDone = true)
                            TrackingStep(title = "Xác nhận", isDone = true)
                            TrackingLine(isDone = true)
                            TrackingStep(title = "Đang giao", isCurrent = true)
                            TrackingLine(isDone = false)
                            TrackingStep(title = "Hoàn thành", isDone = false)
                            TrackingLine(isDone = false)
                            TrackingStep(title = "Đã nhận", isDone = false)
                        }
                    }
                }
            }

            // ----- THẺ THÔNG TIN TÀI XẾ -----
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("TÀI XẾ GIAO HÀNG", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color.Gray)
                        Spacer(modifier = Modifier.height(10.dp))

                        // Ảnh đại diện + tên + đánh giá
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.size(54.dp),
                                shape = CircleShape,
                                color = Color(0xFF1E3A8A)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = driver.name.split(" ").last().take(1),
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 24.sp
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(driver.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = "⭐ ${driver.rating} • ${driver.trips} chuyến",
                                    fontSize = 12.sp,
                                    color = Color.DarkGray
                                )
                                Text(
                                    text = "✔ Đã xác minh",
                                    fontSize = 11.sp,
                                    color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = Color.LightGray.copy(0.4f)
                        )

                        // Chi tiết
                        DriverInfoRow("📞 Số điện thoại", driver.phone)
                        DriverInfoRow("🛵 Phương tiện", driver.vehicle)
                        DriverInfoRow("🔢 Biển số", driver.plate)
                        DriverInfoRow("📅 Tham gia từ", driver.joined)

                        Spacer(modifier = Modifier.height(12.dp))

                        // Nút Nhắn tin / Gọi
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { dialogMessage = "Đã mở khung nhắn tin với ${driver.name}.\n(Tính năng minh họa)" },
                                modifier = Modifier.weight(1f).height(44.dp),
                                shape = RoundedCornerShape(22.dp),
                                border = BorderStroke(1.dp, Color(0xFFE53935))
                            ) {
                                Text("💬 Nhắn tin", color = Color(0xFFE53935), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                            Button(
                                onClick = {
                                    dialogMessage = "Đang gọi ${driver.name}\n${driver.phone}\n\n(Cuộc gọi minh họa, số điện thoại được che để bảo mật)"
                                },
                                modifier = Modifier.weight(1f).height(44.dp),
                                shape = RoundedCornerShape(22.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                            ) {
                                Text("📞 Gọi", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Thông tin tài xế chỉ mang tính minh họa",
                            fontSize = 10.sp,
                            color = Color.LightGray
                        )
                    }
                }
            }

            // ----- Chi tiết đơn hàng -----
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Chi tiết đơn hàng", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Spacer(modifier = Modifier.height(12.dp))

                        cartItems.forEach { ci ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${ci.quantity}× ${ci.item.name}", fontSize = 13.sp, color = Color.DarkGray, fontWeight = FontWeight.Bold)
                                    if (ci.selectedToppings.isNotEmpty()) {
                                        Text("Topping: ${ci.selectedToppings.joinToString(", ")}", fontSize = 11.sp, color = Color.Gray)
                                    }
                                }
                                Text(
                                    "${((ci.item.price + ci.extraPrice) * ci.quantity).toInt()}đ",
                                    fontSize = 13.sp,
                                    color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        HorizontalDivider(color = Color.LightGray.copy(0.5f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Tạm tính", fontSize = 12.sp, color = Color.Gray)
                            Text("${subtotal.toInt()}đ", fontSize = 12.sp, color = Color.DarkGray)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Phí giao hàng", fontSize = 12.sp, color = Color.Gray)
                            Text("${shippingFee.toInt()}đ", fontSize = 12.sp, color = Color.DarkGray)
                        }
                        if (discount > 0) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Giảm giá", fontSize = 12.sp, color = Color(0xFF4CAF50))
                                Text("-${discount.toInt()}đ", fontSize = 12.sp, color = Color(0xFF4CAF50))
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = Color.LightGray.copy(0.5f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Tổng cộng", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("${total.toInt()}đ", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color(0xFFE53935))
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("📍 $currentBranch", fontSize = 11.sp, color = Color.Gray)
                            Text("💳 $paymentMethod", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }

            // ----- Nút hoàn tất -----
            item {
                OutlinedButton(
                    onClick = onCompleteOrder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE53935)),
                    border = BorderStroke(1.dp, Color(0xFFE53935))
                ) {
                    Text("Hỗ trợ đơn hàng / Hoàn tất", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }
        }
    }

    // ----- Hộp thoại khi bấm Gọi / Nhắn tin -----
    dialogMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { dialogMessage = null },
            title = { Text("Thông báo", fontWeight = FontWeight.Bold) },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { dialogMessage = null }) {
                    Text("Đóng", color = Color(0xFFE53935), fontWeight = FontWeight.Bold)
                }
            }
        )
    }
}

@Composable
fun OrderTrackingScreenOld(
    cartItems: List<CartItem>,
    currentBranch: String,
    discount: Double,
    paymentMethod: String = "Ví điện tử Momo",
    onBack: () -> Unit,
    onCompleteOrder: () -> Unit
) {
    val subtotal = cartItems.sumOf { (it.item.price + it.extraPrice) * it.quantity }
    val shippingFee = if (cartItems.isNotEmpty()) 15000.0 else 0.0
    val total = subtotal + shippingFee - discount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F4F6))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFFD32F2F))
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "←",
                    color = Color.White,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.clickable(onClick = onBack)
                )
                Spacer(modifier = Modifier.width(16.dp))
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Theo Dõi Đơn Hàng",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Đơn hàng minh họa #GT-0042",
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp
                    )
                }
                Spacer(modifier = Modifier.width(22.dp))
            }
        }

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .background(Color(0xFFE2ECE0)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        "🏪 $currentBranch",
                                        fontSize = 11.sp,
                                        color = Color.DarkGray
                                    )
                                    Text(
                                        " ---- 🛵 ---- ",
                                        color = Color(0xFFD32F2F),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text("🏠 UTH", fontSize = 11.sp, color = Color.DarkGray)
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Sơ đồ minh họa • Không phải vị trí trực tiếp",
                                    fontSize = 10.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color(0xFFD32F2F))
                                .padding(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text("🛵", fontSize = 20.sp)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column {
                                        Text(
                                            text = "Tài xế đang đến",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp
                                        )
                                        Text(
                                            text = "Dự kiến đến trong 3 phút nữa",
                                            color = Color.White.copy(0.9f),
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                                Text(
                                    text = "3 phút",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Trạng thái đơn hàng",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TrackingStep(title = "Đặt hàng", isDone = true)
                            TrackingLine(isDone = true)
                            TrackingStep(title = "Xác nhận", isDone = true)
                            TrackingLine(isDone = true)
                            TrackingStep(title = "Đang giao", isCurrent = true)
                            TrackingLine(isDone = false)
                            TrackingStep(title = "Hoàn thành", isDone = false)
                            TrackingLine(isDone = false)
                            TrackingStep(title = "Đã nhận", isDone = false)
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                modifier = Modifier.size(44.dp),
                                shape = RoundedCornerShape(22.dp),
                                color = Color(0xFF1E3A8A)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("👨‍✈️", fontSize = 20.sp)
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "Tài xế của bạn",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Tài xế giao hàng\nThông tin minh họa",
                                    fontSize = 11.sp,
                                    color = Color.Gray
                                )
                            }
                        }

                        Button(
                            onClick = {},
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Text(
                                "📞 Gọi",
                                color = Color.White,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "Chi tiết đơn hàng",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(12.dp))

                        cartItems.forEach { ci ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        "${ci.quantity}× ${ci.item.name}",
                                        fontSize = 13.sp,
                                        color = Color.DarkGray,
                                        fontWeight = FontWeight.Bold
                                    )
                                    if (ci.selectedToppings.isNotEmpty()) {
                                        Text(
                                            "Topping: ${ci.selectedToppings.joinToString(", ")}",
                                            fontSize = 11.sp,
                                            color = Color.Gray
                                        )
                                    }
                                }
                                Text(
                                    formatMoney((ci.item.price + ci.extraPrice) * ci.quantity),
                                    fontSize = 13.sp,
                                    color = Color(0xFF2E7D32),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                        HorizontalDivider(color = Color.LightGray.copy(0.5f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Tạm tính", fontSize = 12.sp, color = Color.Gray)
                            Text(formatMoney(subtotal), fontSize = 12.sp, color = Color.DarkGray)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Phí giao hàng", fontSize = 12.sp, color = Color.Gray)
                            Text(formatMoney(shippingFee), fontSize = 12.sp, color = Color.DarkGray)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = Color.LightGray.copy(0.5f))
                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Tổng cộng", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(
                                formatMoney(total),
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color(0xFFE53935)
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("📍 $currentBranch", fontSize = 11.sp, color = Color.Gray)
                            Text("💳 $paymentMethod", fontSize = 11.sp, color = Color.Gray)
                        }
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = onCompleteOrder,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFE53935)),
                    border = BorderStroke(1.dp, Color(0xFFE53935))
                ) {
                    Text(
                        "Hỗ trợ đơn hàng / Hoàn tất",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }
    }
}
