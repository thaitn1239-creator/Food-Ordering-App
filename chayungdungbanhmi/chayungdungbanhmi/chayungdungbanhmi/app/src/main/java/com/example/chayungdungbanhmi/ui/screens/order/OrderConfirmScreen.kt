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
fun OrderConfirmScreen(
    cartItems: List<CartItem>,
    currentBranch: String,
    discount: Double,
    paymentMethod: String,
    receiverName: String,
    receiverPhone: String,
    receiverAddress: String,
    onBack: () -> Unit,
    onConfirm: () -> Unit
) {
    var note by remember { mutableStateOf("") }

    val totalQuantity = cartItems.sumOf { it.quantity }
    val subtotal = cartItems.sumOf { (it.item.price + it.extraPrice) * it.quantity }
    val shippingFee = if (cartItems.isNotEmpty()) 15000.0 else 0.0
    val total = subtotal + shippingFee - discount

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF4F4F6))
    ) {
        RedTopBar(title = "Xác Nhận Đơn Hàng", onBack = onBack)

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                SectionCard {
                    Text("Sản phẩm đã chọn", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(4.dp))
                    cartItems.forEach { OrderLineRow(it) }
                }
            }
            item {
                SectionCard {
                    Text("Địa chỉ giao hàng", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "👤 $receiverName • $receiverPhone",
                        fontSize = 12.sp,
                        color = Color.DarkGray
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text("🏠 $receiverAddress", fontSize = 12.sp, color = Color.Gray)
                }
            }
            item {
                SectionCard {
                    Text("Chi nhánh nhận hàng", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("📍 GreatTaste – $currentBranch", fontSize = 12.sp, color = Color.DarkGray)
                    Text("TP. Hồ Chí Minh", fontSize = 11.sp, color = Color.Gray)
                }
            }
            item {
                SectionCard {
                    Text("Phương thức thanh toán", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(paymentMethod, fontSize = 12.sp, color = Color.DarkGray)
                        Text("✓", color = Color(0xFF2E7D32), fontWeight = FontWeight.Bold)
                    }
                }
            }
            item {
                SectionCard {
                    Text("Ghi chú", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        placeholder = {
                            Text(
                                "Không có ghi chú (không bắt buộc)",
                                fontSize = 12.sp
                            )
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
            item {
                SectionCard {
                    Text("Chi tiết thanh toán", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Tạm tính ($totalQuantity món)", fontSize = 12.sp, color = Color.Gray)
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
                    if (discount > 0) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Giảm giá", fontSize = 12.sp, color = Color(0xFF4CAF50))
                            Text(
                                "-${formatMoney(discount)}",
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
                            fontSize = 15.sp,
                            color = Color(0xFFE53935)
                        )
                    }
                }
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp)
        ) {
            Button(
                onClick = onConfirm,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE53935)),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text("XÁC NHẬN & THANH TOÁN", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}
