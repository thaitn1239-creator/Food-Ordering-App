package com.example.chayungdungbanhmi.util

import java.text.NumberFormat
import java.util.Locale

fun formatMoney(amount: Double): String =
    NumberFormat.getNumberInstance(Locale.forLanguageTag("vi-VN"))
        .format(amount.toLong()) + "đ"

fun orderStatusLabel(status: String) = when (status) {
    "PLACED" -> "Đã đặt"
    "CONFIRMED" -> "Đã xác nhận"
    "DELIVERING" -> "Đang giao"
    "DONE" -> "Hoàn thành"
    "RECEIVED" -> "Đã nhận"
    else -> status
}

fun locationLabel(type: String) = when (type) {
    "Thêm Nhà" -> "🏠 Nhà"
    "Thêm Công ty" -> "🏢 Công ty"
    else -> "📍 Địa chỉ khác"
}
