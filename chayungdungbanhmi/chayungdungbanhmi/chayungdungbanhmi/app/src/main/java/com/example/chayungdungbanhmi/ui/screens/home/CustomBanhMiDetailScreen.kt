package com.example.chayungdungbanhmi.ui.screens.home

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
fun CustomBanhMiDetailScreen(
    item: FoodItem,
    onBack: () -> Unit,
    onAddToCart: (Int, List<String>, Double) -> Unit,
    onAddToCartAndGo: (Int, List<String>, Double) -> Unit
) {
    var quantity by remember { mutableStateOf(2) }
    var spicyLevel by remember { mutableStateOf(0.7f) }

    val toppings = listOf(
        OptionItem("Heo quay", 15000.0, true, R.drawable.topping_heo_quay),
        OptionItem("Chả lụa", 10000.0, false, R.drawable.topping_cha_lua),
        OptionItem("Thịt nguội", 12000.0, false, R.drawable.topping_thit_nguoi),
        OptionItem("Chả cá", 10000.0, false, R.drawable.topping_cha_ca),
        OptionItem("Trứng chiên", 8000.0, false, R.drawable.topping_trung_chien),
        OptionItem("Chả bông", 10000.0, false, R.drawable.topping_cha_bong),
        OptionItem("Xíu mại", 15000.0, false, R.drawable.topping_xiu_mai),
        OptionItem("Thịt nướng", 15000.0, false, R.drawable.topping_thit_nuong)
    )

    val sides = listOf(
        OptionItem("Pate", 5000.0, true, R.drawable.side_pate),
        OptionItem("Salad", 5000.0, true, R.drawable.side_salad),
        OptionItem("Dưa leo", 3000.0, true, R.drawable.side_dua_leo),
        OptionItem("Đồ chua", 3000.0, true, R.drawable.side_do_chua)
    )

    val toppingChecked = remember { toppings.map { it.defaultChecked }.toMutableStateList() }
    val sideChecked = remember { sides.map { it.defaultChecked }.toMutableStateList() }

    // Tính danh sách đã chọn + tiền thêm
    fun collectSelection(): Pair<List<String>, Double> {
        val selected = mutableListOf<String>()
        var extra = 0.0
        toppings.forEachIndexed { i, t ->
            if (toppingChecked[i]) {
                selected.add("${t.name} (${formatMoney(t.price)})")
                extra += t.price
            }
        }
        sides.forEachIndexed { i, s ->
            if (sideChecked[i]) {
                selected.add("${s.name} (${formatMoney(s.price)})")
                extra += s.price
            }
        }
        return Pair(selected, extra)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF8F9FA))
    ) {
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // ---- Phần đầu: ảnh lớn + thông tin ----
            item {
                Row(modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier
                            .width(130.dp)
                            .height(230.dp)
                            .clip(RoundedCornerShape(12.dp))
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.banh_mi_dac_biet),
                            contentDescription = item.name,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .padding(8.dp)
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.9f))
                                .clickable(onClick = onBack),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "←",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.name,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("Giá món", fontSize = 11.sp, color = Color.Gray)
                                Text(
                                    formatMoney(item.price),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }
                            Text(
                                text = "Có sẵn",
                                fontSize = 10.sp,
                                color = Color(0xFFE53935),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .background(Color(0xFFFFEBEE), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            "Độ cay",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Black
                        )
                        Slider(
                            value = spicyLevel,
                            onValueChange = { spicyLevel = it },
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFFE53935),
                                activeTrackColor = Color(0xFFE53935),
                                inactiveTrackColor = Color(0xFFE0E0E0)
                            )
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                "Ít cay",
                                fontSize = 10.sp,
                                color = Color(0xFF2E7D32),
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                "Cay",
                                fontSize = 10.sp,
                                color = Color(0xFFE53935),
                                fontWeight = FontWeight.Medium
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Đang chọn: cay. Điều chỉnh theo khẩu vị.",
                            fontSize = 11.sp,
                            color = Color.Gray
                        )
                    }
                }
            }

            // ---- Số lượng ----
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = BorderStroke(1.dp, Color.LightGray.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Số lượng", fontSize = 13.sp, color = Color.Gray)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFE53935))
                                    .clickable { if (quantity > 1) quantity-- },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "−",
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "$quantity",
                                modifier = Modifier.padding(horizontal = 16.dp),
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFE53935))
                                    .clickable { quantity++ },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    "+",
                                    color = Color.White,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // ---- Toppings ----
            item {
                Text(
                    "Toppings & nhân thêm",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.Black
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    toppings.chunked(4).forEachIndexed { rowIndex, rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEachIndexed { colIndex, opt ->
                                val idx = rowIndex * 4 + colIndex
                                OptionCard(
                                    option = opt,
                                    isChecked = toppingChecked[idx],
                                    onToggle = { toppingChecked[idx] = !toppingChecked[idx] },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(4 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                }
            }

            // ---- Món ăn kèm ----
            item {
                Text(
                    "Món ăn kèm",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.Black
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    sides.chunked(4).forEachIndexed { rowIndex, rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            rowItems.forEachIndexed { colIndex, opt ->
                                val idx = rowIndex * 4 + colIndex
                                OptionCard(
                                    option = opt,
                                    isChecked = sideChecked[idx],
                                    onToggle = { sideChecked[idx] = !sideChecked[idx] },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            repeat(4 - rowItems.size) { Spacer(modifier = Modifier.weight(1f)) }
                        }
                    }
                }
            }
        }

        // ---- Nút dưới cùng ----
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        val (list, extra) = collectSelection()
                        onAddToCart(quantity, list, extra)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, Color(0xFF2C2C2C))
                ) {
                    Text(
                        "Thêm vào giỏ",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
                Button(
                    onClick = {
                        val (list, extra) = collectSelection()
                        onAddToCartAndGo(quantity, list, extra)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2C2C2C)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                ) {
                    Text(
                        "ĐẶT NGAY",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}
