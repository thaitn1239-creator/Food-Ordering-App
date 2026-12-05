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
fun CartScreen(
    cartItems: List<CartItem>,
    currentBranch: String,
    onBack: () -> Unit,
    onProceedToCheckout: (Double) -> Unit,
    onRemoveItem: (Int) -> Unit,
    onUpdateQuantity: (Int, Int) -> Unit,
    onAddMoreItems: () -> Unit,
    onSelectBranch: () -> Unit
) {
    var promoCode by remember { mutableStateOf("") }
    var discount by remember { mutableStateOf(0.0) }
    var promoMessage by remember { mutableStateOf("") }


    val totalQuantity = cartItems.sumOf { it.quantity }

    val subtotal = cartItems.sumOf { (it.item.price + it.extraPrice) * it.quantity }
    val shippingFee = if (cartItems.isNotEmpty()) 15000.0 else 0.0
    val total = subtotal + shippingFee - discount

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
            Text(text = "Giỏ Hàng", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(16.dp))

        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(), contentAlignment = Alignment.Center
            ) {
                Text(text = "Giỏ hàng của bạn đang trống!", color = Color.Gray, fontSize = 14.sp)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    Text(
                        text = "SẢN PHẨM ĐÃ CHỌN",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.Gray
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                }

                items(cartItems.indices.toList()) { index ->
                    val cartItem = cartItems[index]
                    val itemSubtotal =
                        (cartItem.item.price + cartItem.extraPrice) * cartItem.quantity
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = cartItem.item.name, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = cartItem.item.description,
                                        fontSize = 12.sp,
                                        color = Color.Gray
                                    )

                                    if (cartItem.selectedToppings.isNotEmpty()) {
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Toppings & ăn kèm: ${
                                                cartItem.selectedToppings.joinToString(
                                                    ", "
                                                )
                                            }", fontSize = 11.sp, color = Color(0xFFE53935)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = formatMoney(itemSubtotal),
                                        color = Color(0xFFE53935),
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Button(
                                        onClick = {
                                            if (cartItem.quantity > 1) onUpdateQuantity(
                                                index,
                                                cartItem.quantity - 1
                                            ) else onRemoveItem(index)
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(
                                                0xFFE53935
                                            )
                                        ),
                                        modifier = Modifier.size(30.dp),
                                        contentPadding = PaddingValues(0.dp),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text("-", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                    Text(
                                        text = "${cartItem.quantity}",
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Button(
                                        onClick = {
                                            onUpdateQuantity(
                                                index,
                                                cartItem.quantity + 1
                                            )
                                        },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(
                                                0xFFE53935
                                            )
                                        ),
                                        modifier = Modifier.size(30.dp),
                                        contentPadding = PaddingValues(0.dp),
                                        shape = RoundedCornerShape(4.dp)
                                    ) {
                                        Text("+", color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }

                item {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "+ Thêm món khác",
                        color = Color(0xFFE53935),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .clickable(onClick = onAddMoreItems)
                            .padding(vertical = 4.dp)
                    )
                    Text(
                        text = "📍 Chọn Chi Nhánh: $currentBranch",
                        color = Color(0xFF1976D2),
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        modifier = Modifier
                            .clickable(onClick = onSelectBranch)
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "🛵 Giao hàng tận nơi - Phí: 15,000đ",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = promoCode,
                    onValueChange = { promoCode = it },
                    placeholder = { Text("Nhập mã") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        if (promoCode.filter { !it.isWhitespace() }.equals("GIAM5K", ignoreCase = true)) {
                            discount = 5000.0
                            promoMessage = "Đã áp dụng giảm 5,000đ!"
                        } else {
                            discount = 0.0
                            promoMessage = "Mã không hợp lệ!"
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935))
                ) {
                    Text("Áp dụng", color = Color.White)
                }
            }
        }
        if (promoMessage.isNotEmpty()) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = promoMessage,
                fontSize = 12.sp,
                color = if (discount > 0) Color(0xFF4CAF50) else Color(0xFFE53935)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tạm tính ($totalQuantity món):")
                    Text(formatMoney(subtotal))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Phí giao hàng:")
                    Text(formatMoney(shippingFee))
                }
                if (discount > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Giảm giá:", color = Color(0xFF4CAF50))
                        Text("-${formatMoney(discount)}", color = Color(0xFF4CAF50))
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Tổng cộng:", fontWeight = FontWeight.Bold)
                    Text(
                        formatMoney(total),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFE53935)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        Button(
            onClick = { if (cartItems.isNotEmpty()) onProceedToCheckout(discount) },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
            shape = RoundedCornerShape(8.dp),
            enabled = cartItems.isNotEmpty()
        ) {
            Text(text = "Tiến Hành Thanh Toán →", color = Color.White, fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(4.dp))
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Text(
                text = "Tiếp tục mua sắm",
                fontSize = 12.sp,
                color = Color.Gray,
                modifier = Modifier
                    .clickable(onClick = onAddMoreItems)
                    .padding(4.dp)
            )
        }
    }
}