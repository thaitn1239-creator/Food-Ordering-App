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
fun CheckoutPaymentScreen(
    cartItems: List<CartItem>,
    currentBranch: String,
    discount: Double,
    initialName: String,
    initialPhone: String,
    initialAddress: String,
    onBack: () -> Unit,
    onContinue: (String, Double, String, String, String) -> Unit
) {
    var selectedMethod by remember { mutableStateOf("Ví Momo") }
    var promoCode by remember { mutableStateOf("") }
    var appliedDiscount by remember { mutableStateOf(discount) }
    var receiverName by remember { mutableStateOf(initialName) }
    var receiverPhone by remember { mutableStateOf(initialPhone) }
    var receiverAddress by remember { mutableStateOf(initialAddress) }
    var showAddressError by remember { mutableStateOf(false) }

    val isAddressValid = receiverName.isNotBlank() &&
            receiverPhone.length >= 9 &&
            receiverAddress.isNotBlank()
    var promoMessage by remember { mutableStateOf("") }

    val subtotal = cartItems.sumOf { (it.item.price + it.extraPrice) * it.quantity }
    val shippingFee = if (cartItems.isNotEmpty()) 15000.0 else 0.0
    val total = subtotal + shippingFee - appliedDiscount

    val methods = listOf(
        Triple("Tiền Mặt", "", "Thanh toán khi nhận hàng"),
        Triple("Ví MoMo", "", "Thanh toán qua ví MoMo"),
        Triple("Zalopay", "", "Thanh toán qua ví Zalopay")
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F4F6))
    ) {
        RedTopBar(title = "Thanh Toán", onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // ----- Đơn hàng -----
            item {
                SectionCard {
                    Text(
                        "ĐƠN HÀNG",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    cartItems.forEach { OrderLineRow(it) }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("📍 $currentBranch", fontSize = 11.sp, color = Color.Gray)
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = Color.LightGray.copy(0.4f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Tạm tính", fontSize = 12.sp, color = Color.Gray)
                        Text(formatMoney(subtotal), fontSize = 12.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Phí giao hàng", fontSize = 12.sp, color = Color.Gray)
                        Text(formatMoney(shippingFee), fontSize = 12.sp)
                    }
                    if (appliedDiscount > 0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Giảm giá", fontSize = 12.sp, color = Color(0xFF4CAF50))
                            Text(
                                "-${formatMoney(appliedDiscount)}",
                                fontSize = 12.sp,
                                color = Color(0xFF4CAF50)
                            )
                        }
                    }
                    HorizontalDivider(
                        modifier = Modifier.padding(vertical = 10.dp),
                        color = Color.LightGray.copy(0.4f)
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Tổng cộng", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(
                            formatMoney(total),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Color(0xFFE53935)
                        )
                    }
                }
            }
            // ----- Địa chỉ nhận hàng -----
            item {
                SectionCard {
                    Text("📍 Địa chỉ nhận hàng", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(10.dp))

                    OutlinedTextField(
                        value = receiverName,
                        onValueChange = { receiverName = it },
                        label = { Text("Họ tên người nhận", fontSize = 12.sp) },
                        isError = showAddressError && receiverName.isBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = receiverPhone,
                        onValueChange = { input ->
                            receiverPhone = input.filter { it.isDigit() }.take(11)
                        },
                        label = { Text("Số điện thoại", fontSize = 12.sp) },
                        isError = showAddressError && receiverPhone.length < 9,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = receiverAddress,
                        onValueChange = { receiverAddress = it },
                        label = { Text("Địa chỉ (số nhà, đường, phường, quận)", fontSize = 12.sp) },
                        isError = showAddressError && receiverAddress.isBlank(),
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 3
                    )

                    if (showAddressError && !isAddressValid) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Vui lòng nhập đầy đủ họ tên, số điện thoại (từ 9 số) và địa chỉ",
                            fontSize = 11.sp,
                            color = Color(0xFFE53935)
                        )
                    }
                }
            }
            // ----- Phương thức thanh toán -----
            item {
                Text(
                    "Phương Thức Thanh Toán",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.Black
                )
            }
            items(methods) { (name, _, desc) ->
                val isSelected = selectedMethod == name
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedMethod = name },
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (isSelected) Color(0xFFFFF5F5) else Color.White
                    ),
                    border = BorderStroke(
                        if (isSelected) 1.5.dp else 1.dp,
                        if (isSelected) Color(0xFFE53935) else Color.LightGray.copy(0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        PaymentLogo(name)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                if (isSelected) {
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "ĐÃ CHỌN",
                                        fontSize = 8.sp,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier
                                            .background(Color(0xFFE53935), RoundedCornerShape(4.dp))
                                            .padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(desc, fontSize = 11.sp, color = Color.Gray)
                        }
                        RadioButton(
                            selected = isSelected,
                            onClick = { selectedMethod = name },
                            colors = RadioButtonDefaults.colors(selectedColor = Color(0xFFE53935))
                        )
                    }
                }
            }

            // ----- Ghi chú phương thức đã chọn -----
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))
                ) {
                    Text(
                        text = "Phương thức thanh toán đã chọn: $selectedMethod",
                        fontSize = 11.sp,
                        color = Color(0xFF8D6E00),
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }

            // ----- Mã giảm giá -----
            item {
                SectionCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = promoCode,
                            onValueChange = { promoCode = it },
                            placeholder = { Text("Mã giảm giá ", fontSize = 12.sp) },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                if (promoCode.filter { !it.isWhitespace() }.equals("GIAM5K", ignoreCase = true)) {
                                    appliedDiscount = 5000.0
                                    promoMessage = "Đã áp dụng giảm 5,000đ!"
                                } else {
                                    appliedDiscount = 0.0
                                    promoMessage = "Mã không hợp lệ!"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                        ) {
                            Text("Áp dụng", color = Color.White, fontSize = 12.sp)
                        }
                    }
                    if (promoMessage.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            promoMessage,
                            fontSize = 11.sp,
                            color = if (appliedDiscount > 0) Color(0xFF4CAF50) else Color(0xFFE53935)
                        )
                    }
                }
            }
        }

        // ----- Thanh dưới cùng -----
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text("Tổng thanh toán", fontSize = 11.sp, color = Color.Gray)
                Text(
                    formatMoney(total),
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFE53935)
                )
                Text(selectedMethod, fontSize = 10.sp, color = Color.Gray)
            }
            Button(
                onClick = {
                    if (isAddressValid) {
                        onContinue(
                            selectedMethod,
                            appliedDiscount,
                            receiverName.trim(),
                            receiverPhone,
                            receiverAddress.trim()
                        )
                    } else {
                        showAddressError = true
                    }
                },
                modifier = Modifier
                    .height(50.dp)
                    .width(170.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                shape = RoundedCornerShape(10.dp),
                enabled = cartItems.isNotEmpty()
            ) {
                Text("TIẾP TỤC", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}