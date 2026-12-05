package com.example.chayungdungbanhmi.data

import android.os.Build
import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions

/**
 * Đẩy dữ liệu lên Firestore. Không bao giờ đẩy mật khẩu. Khách (userId = 0) bị bỏ qua.
 *
 * Emulator (Android Studio) ghi vào dev_users / dev_orders.
 * Điện thoại thật ghi vào users / orders.
 * => Test trên máy ảo không lẫn với dữ liệu của bạn bè.
 */
object CloudSync {
    private const val TAG = "CloudSync"
    private val fs by lazy { FirebaseFirestore.getInstance() }
    private val emailById = HashMap<Long, String>()

    private val isEmulator: Boolean =
        Build.FINGERPRINT.startsWith("generic") ||
                Build.FINGERPRINT.contains("emulator") ||
                Build.HARDWARE.contains("goldfish") ||
                Build.HARDWARE.contains("ranchu") ||
                Build.MODEL.contains("Emulator") ||
                Build.MODEL.contains("Android SDK built for") ||
                Build.PRODUCT.contains("sdk")

    private val prefix = if (isEmulator) "dev_" else ""
    private val usersCol get() = fs.collection("${prefix}users")
    private val ordersCol get() = fs.collection("${prefix}orders")

    private fun userDoc(userId: Long) =
        emailById[userId]?.let { usersCol.document(it) }

    private fun log(what: String): (Exception) -> Unit =
        { Log.e(TAG, "$what thất bại: ${it.message}") }

    fun saveUser(u: UserEntity) {
        val email = u.email.trim().lowercase()
        emailById[u.id] = email
        usersCol.document(email)
            .set(
                mapOf(
                    "name" to u.name,
                    "email" to email,
                    "phone" to u.phone,
                    "createdAt" to u.createdAt
                ),
                SetOptions.merge()
            )
            .addOnFailureListener(log("saveUser"))
    }

    fun saveCart(userId: Long, items: List<CartWithFood>) {
        val list = items.map {
            mapOf(
                "foodId" to it.food.id,
                "foodName" to it.food.name,
                "unitPrice" to it.food.price,
                "quantity" to it.cart.quantity,
                "toppings" to it.toppingList,
                "extraPrice" to it.cart.extraPrice
            )
        }
        userDoc(userId)?.collection("cart")?.document("current")
            ?.set(
                mapOf(
                    "items" to list,
                    "total" to items.sumOf { it.lineTotal },
                    "updatedAt" to System.currentTimeMillis()
                )
            )
            ?.addOnFailureListener(log("saveCart"))
    }

    fun setFavorite(userId: Long, foodId: String, on: Boolean) {
        val ref = userDoc(userId)?.collection("favorites")?.document(foodId) ?: return
        if (on) {
            ref.set(mapOf("foodId" to foodId, "at" to System.currentTimeMillis()))
                .addOnFailureListener(log("addFavorite"))
        } else {
            ref.delete().addOnFailureListener(log("removeFavorite"))
        }
    }

    fun saveOrder(o: OrderWithItems) {
        val email = emailById[o.order.userId] ?: return
        val items = o.items.map {
            mapOf(
                "foodId" to it.foodId,
                "foodName" to it.foodName,
                "unitPrice" to it.unitPrice,
                "quantity" to it.quantity,
                "toppings" to it.selectedToppings,
                "extraPrice" to it.extraPrice
            )
        }
        ordersCol.document("${email}_${o.order.createdAt}")
            .set(
                mapOf(
                    "userEmail" to email,
                    "branchName" to o.order.branchName,
                    "subtotal" to o.order.subtotal,
                    "shippingFee" to o.order.shippingFee,
                    "discount" to o.order.discount,
                    "total" to o.order.total,
                    "paymentMethod" to o.order.paymentMethod,
                    "status" to o.order.status,
                    "receiverName" to o.order.receiverName,
                    "receiverPhone" to o.order.receiverPhone,
                    "receiverAddress" to o.order.receiverAddress,
                    "createdAt" to o.order.createdAt,
                    "items" to items
                ),
                SetOptions.merge()
            )
            .addOnFailureListener(log("saveOrder"))
    }

    fun saveRating(userId: Long, stars: Int, review: String) {
        userDoc(userId)?.collection("ratings")?.add(
            mapOf("stars" to stars, "review" to review, "at" to System.currentTimeMillis())
        )?.addOnFailureListener(log("saveRating"))
    }
}