package com.example.chayungdungbanhmi.data

import android.content.Context
import androidx.room.*
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.flow.Flow
import java.security.MessageDigest

// =====================================================================
// 1. ENTITIES (các bảng)
// =====================================================================

/** Tài khoản người dùng (đăng ký / đăng nhập / Google). Khách = userId 0, không lưu bảng này. */
@Entity(tableName = "users", indices = [Index(value = ["email"], unique = true)])
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val passwordHash: String? = null,   // null nếu đăng nhập bằng Google
    val phone: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

/** Món ăn (Bestsellers) */
@Entity(tableName = "foods")
data class FoodEntity(
    @PrimaryKey val id: String,
    val name: String,
    val description: String,
    val price: Double,
    val rating: Double,
    val time: String,
    val imageName: String               // tên drawable, vd: "banh_mi_dac_biet"
)

/** Topping & món ăn kèm của Bánh Mì Tự Chọn */
@Entity(tableName = "options")
data class OptionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val price: Double,
    val category: String,               // "TOPPING" hoặc "SIDE"
    val defaultChecked: Boolean,
    val imageName: String
)

/** Giỏ hàng (mỗi người dùng một giỏ, userId = 0 cho khách) */
@Entity(
    tableName = "cart_items",
    foreignKeys = [ForeignKey(
        entity = FoodEntity::class,
        parentColumns = ["id"], childColumns = ["foodId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("userId"), Index("foodId")]
)
data class CartEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val foodId: String,
    val quantity: Int,
    val selectedToppings: String = "",  // nối bằng "|"
    val extraPrice: Double = 0.0
)

data class CartWithFood(
    @Embedded val cart: CartEntity,
    @Relation(parentColumn = "foodId", entityColumn = "id") val food: FoodEntity
) {
    val toppingList: List<String>
        get() = if (cart.selectedToppings.isBlank()) emptyList() else cart.selectedToppings.split("|")
    val lineTotal: Double get() = (food.price + cart.extraPrice) * cart.quantity
}

/** Đơn hàng */
@Entity(tableName = "orders", indices = [Index("userId")])
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val branchName: String,
    val subtotal: Double,
    val shippingFee: Double,
    val discount: Double,
    val total: Double,
    val paymentMethod: String,
    val status: String = "PLACED",      // PLACED, CONFIRMED, DELIVERING, DONE, RECEIVED
    val createdAt: Long = System.currentTimeMillis(),
    @ColumnInfo(defaultValue = "''") val receiverName: String = "",
    @ColumnInfo(defaultValue = "''") val receiverPhone: String = "",
    @ColumnInfo(defaultValue = "''") val receiverAddress: String = ""
)

/** Chi tiết đơn hàng (lưu snapshot tên/giá tại thời điểm đặt) */
@Entity(
    tableName = "order_items",
    foreignKeys = [ForeignKey(
        entity = OrderEntity::class,
        parentColumns = ["id"], childColumns = ["orderId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("orderId")]
)
data class OrderItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val orderId: Long,
    val foodId: String,
    val foodName: String,
    val unitPrice: Double,
    val quantity: Int,
    val selectedToppings: String = "",
    val extraPrice: Double = 0.0
)

data class OrderWithItems(
    @Embedded val order: OrderEntity,
    @Relation(parentColumn = "id", entityColumn = "orderId") val items: List<OrderItemEntity>
)

/** Chi nhánh */
@Entity(tableName = "branches")
data class BranchEntity(
    @PrimaryKey val name: String,
    val address: String,
    val distance: String
)

/** Món yêu thích */
@Entity(tableName = "favorites", primaryKeys = ["userId", "foodId"])
data class FavoriteEntity(val userId: Long, val foodId: String)

/** Địa điểm đã lưu (Nhà / Công ty / Mới) */
@Entity(tableName = "saved_locations", indices = [Index("userId")])
data class SavedLocationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val type: String,                   // "Thêm Nhà", "Thêm Công ty", "Thêm mới"
    val address: String
)

/** Mẫu tin nhắn trả lời nhanh (tối đa 3) */
@Entity(tableName = "quick_replies", indices = [Index("userId")])
data class QuickReplyEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val text: String
)

/** Đánh giá ứng dụng */
@Entity(tableName = "ratings")
data class RatingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val stars: Int,
    val review: String,
    val createdAt: Long = System.currentTimeMillis()
)

/** Mã giảm giá */
@Entity(tableName = "promo_codes")
data class PromoEntity(
    @PrimaryKey val code: String,
    val discount: Double,
    val active: Boolean = true
)

/** Phương thức thanh toán (thẻ / ví) */
@Entity(tableName = "payment_methods", indices = [Index("userId")])
data class PaymentMethodEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val type: String,                   // "CARD", "MoMo", "Zalopay"
    val maskedNumber: String = ""       // chỉ lưu 4 số cuối, KHÔNG lưu số thẻ đầy đủ
)

/** Cài đặt dạng key-value: quảng cáo, vị trí, ngôn ngữ, thông báo, an toàn... */
@Entity(tableName = "settings", primaryKeys = ["userId", "key"])
data class SettingEntity(val userId: Long, val key: String, val value: String)

// =====================================================================
// 2. DAOs
// =====================================================================

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insert(user: UserEntity): Long

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun findByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE email = :email AND passwordHash = :hash LIMIT 1")
    suspend fun login(email: String, hash: String): UserEntity?

    @Update
    suspend fun update(user: UserEntity)
}

@Dao
interface FoodDao {
    @Query("SELECT * FROM foods ORDER BY id")
    fun observeAll(): Flow<List<FoodEntity>>

    @Query("SELECT * FROM foods WHERE id = :id")
    suspend fun getById(id: String): FoodEntity?

    @Query("SELECT * FROM options WHERE category = :category ORDER BY id")
    suspend fun getOptions(category: String): List<OptionEntity>
}

@Dao
interface CartDao {
    @Transaction
    @Query("SELECT * FROM cart_items WHERE userId = :userId ORDER BY id")
    fun observeCart(userId: Long): Flow<List<CartWithFood>>

    @Transaction
    @Query("SELECT * FROM cart_items WHERE userId = :userId ORDER BY id")
    suspend fun getCartOnce(userId: Long): List<CartWithFood>

    @Query("SELECT * FROM cart_items WHERE userId = :userId AND foodId = :foodId AND selectedToppings = :toppings LIMIT 1")
    suspend fun findSame(userId: Long, foodId: String, toppings: String): CartEntity?

    @Insert suspend fun insert(item: CartEntity): Long
    @Update suspend fun update(item: CartEntity)

    @Query("UPDATE cart_items SET quantity = :qty WHERE id = :id")
    suspend fun setQuantity(id: Long, qty: Int)

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM cart_items WHERE userId = :userId")
    suspend fun clear(userId: Long)

    @Query("SELECT userId FROM cart_items WHERE id = :id")
    suspend fun ownerOf(id: Long): Long?
}

@Dao
interface OrderDao {
    @Insert suspend fun insertOrder(order: OrderEntity): Long
    @Insert suspend fun insertItems(items: List<OrderItemEntity>)

    @Query("UPDATE orders SET status = :status WHERE id = :orderId")
    suspend fun updateStatus(orderId: Long, status: String)

    @Transaction
    @Query("SELECT * FROM orders WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeOrders(userId: Long): Flow<List<OrderWithItems>>

    @Transaction
    @Query("SELECT * FROM orders WHERE id = :orderId")
    suspend fun getOrder(orderId: Long): OrderWithItems?
}

@Dao
interface BranchDao {
    @Query("SELECT * FROM branches ORDER BY CAST(REPLACE(distance, ' km', '') AS REAL)")
    fun observeAll(): Flow<List<BranchEntity>>
}

@Dao
interface FavoriteDao {
    @Query("SELECT f.* FROM foods f INNER JOIN favorites v ON v.foodId = f.id WHERE v.userId = :userId")
    fun observeFavorites(userId: Long): Flow<List<FoodEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE) suspend fun add(fav: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE userId = :userId AND foodId = :foodId")
    suspend fun remove(userId: Long, foodId: String)
}

@Dao
interface LocationDao {
    @Query("SELECT * FROM saved_locations WHERE userId = :userId")
    fun observe(userId: Long): Flow<List<SavedLocationEntity>>

    @Insert suspend fun insert(loc: SavedLocationEntity): Long

    @Query("DELETE FROM saved_locations WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface QuickReplyDao {
    @Query("SELECT * FROM quick_replies WHERE userId = :userId ORDER BY id")
    fun observe(userId: Long): Flow<List<QuickReplyEntity>>

    @Query("SELECT COUNT(*) FROM quick_replies WHERE userId = :userId")
    suspend fun count(userId: Long): Int

    @Insert suspend fun insert(reply: QuickReplyEntity): Long
    @Update suspend fun update(reply: QuickReplyEntity)

    @Query("DELETE FROM quick_replies WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface RatingDao {
    @Insert suspend fun insert(rating: RatingEntity): Long
}

@Dao
interface PromoDao {
    @Query("SELECT * FROM promo_codes WHERE code = :code AND active = 1 LIMIT 1")
    suspend fun find(code: String): PromoEntity?
}

@Dao
interface PaymentMethodDao {
    @Query("SELECT * FROM payment_methods WHERE userId = :userId")
    fun observe(userId: Long): Flow<List<PaymentMethodEntity>>

    @Insert suspend fun insert(pm: PaymentMethodEntity): Long

    @Query("DELETE FROM payment_methods WHERE id = :id")
    suspend fun delete(id: Long)
}

@Dao
interface SettingDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun put(setting: SettingEntity)

    @Query("SELECT value FROM settings WHERE userId = :userId AND `key` = :key")
    suspend fun get(userId: Long, key: String): String?

    @Query("SELECT * FROM settings WHERE userId = :userId")
    fun observeAll(userId: Long): Flow<List<SettingEntity>>
}

// =====================================================================
// 3. DATABASE
// =====================================================================

@Database(
    entities = [
        UserEntity::class, FoodEntity::class, OptionEntity::class, CartEntity::class,
        OrderEntity::class, OrderItemEntity::class, BranchEntity::class, FavoriteEntity::class,
        SavedLocationEntity::class, QuickReplyEntity::class, RatingEntity::class,
        PromoEntity::class, PaymentMethodEntity::class, SettingEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun foodDao(): FoodDao
    abstract fun cartDao(): CartDao
    abstract fun orderDao(): OrderDao
    abstract fun branchDao(): BranchDao
    abstract fun favoriteDao(): FavoriteDao
    abstract fun locationDao(): LocationDao
    abstract fun quickReplyDao(): QuickReplyDao
    abstract fun ratingDao(): RatingDao
    abstract fun promoDao(): PromoDao
    abstract fun paymentMethodDao(): PaymentMethodDao
    abstract fun settingDao(): SettingDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        // Nâng cấp từ version 1 lên 2: thêm thông tin người nhận vào bảng orders
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE orders ADD COLUMN receiverName TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE orders ADD COLUMN receiverPhone TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE orders ADD COLUMN receiverAddress TEXT NOT NULL DEFAULT ''")
            }
        }

        fun get(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "greattaste.db"
                )
                    .addMigrations(MIGRATION_1_2)
                    .addCallback(SeedCallback)
                    .build()
                    .also { INSTANCE = it }
            }

        /** Dữ liệu mẫu, chạy 1 lần khi database được tạo lần đầu */
        private val SeedCallback = object : Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)

                // --- Món ăn ---
                db.execSQL("""INSERT INTO foods (id,name,description,price,rating,time,imageName) VALUES
                    ('1','Bánh Mì Đặc Biệt','Pate, Giò, Chả, Thịt',65000,4.8,'8-10 mins','banh_mi_dac_biet'),
                    ('2','Bánh Mì Gà Nướng','Gà ướp sả, rau thơm',60000,4.9,'10-12 mins','banh_mi_ga_nuong'),
                    ('3','Bánh Mì Chả Cá','Chả cá chiên, dưa góp',58000,4.9,'10-12 mins','banh_mi_cha_ca'),
                    ('4','Bánh Mì Chay Đậu Hũ','Đậu hũ rim, rau thơm',45000,4.8,'10-12 mins','banh_mi_dau_hu'),
                    ('5','Bánh Mì Tự Chọn','Tự chọn nhân, topping và món kèm theo sở thích',75000,5.0,'10-15 mins','banh_mi_dac_biet')""")

                // --- Topping & món kèm ---
                db.execSQL("""INSERT INTO options (name,price,category,defaultChecked,imageName) VALUES
                    ('Heo quay',15000,'TOPPING',1,'topping_heo_quay'),
                    ('Chả lụa',10000,'TOPPING',0,'topping_cha_lua'),
                    ('Thịt nguội',12000,'TOPPING',0,'topping_thit_nguoi'),
                    ('Chả cá',10000,'TOPPING',0,'topping_cha_ca'),
                    ('Trứng chiên',8000,'TOPPING',0,'topping_trung_chien'),
                    ('Chả bông',10000,'TOPPING',0,'topping_cha_bong'),
                    ('Xíu mại',15000,'TOPPING',0,'topping_xiu_mai'),
                    ('Thịt nướng',15000,'TOPPING',0,'topping_thit_nuong'),
                    ('Pate',5000,'SIDE',1,'side_pate'),
                    ('Salad',5000,'SIDE',1,'side_salad'),
                    ('Dưa leo',3000,'SIDE',1,'side_dua_leo'),
                    ('Đồ chua',3000,'SIDE',1,'side_do_chua')""")

                // --- Chi nhánh ---
                db.execSQL("""INSERT INTO branches (name,address,distance) VALUES
                    ('Bùi Viện','Bùi Viện, Quận 1, TP.HCM','1.2 km'),
                    ('Nguyễn Trãi','Nguyễn Trãi, Quận 5, TP.HCM','3.5 km'),
                    ('Lê Văn Sỹ','Lê Văn Sỹ, Quận 3, TP.HCM','4.8 km'),
                    ('Hoàng Văn Thụ','Phú Nhuận, TP.HCM','6.1 km')""")

                // --- Mã giảm giá ---
                db.execSQL("INSERT INTO promo_codes (code,discount,active) VALUES ('GIAM5K',5000,1)")
            }
        }
    }
}

// =====================================================================
// 4. REPOSITORY (gom logic nghiệp vụ)
// =====================================================================

const val SHIPPING_FEE = 15000.0

fun sha256(input: String): String =
    MessageDigest.getInstance("SHA-256")
        .digest(input.toByteArray())
        .joinToString("") { "%02x".format(it) }

sealed class AuthResult {
    data class Success(val user: UserEntity) : AuthResult()
    data class Error(val message: String) : AuthResult()
}

class AppRepository(private val db: AppDatabase) {

    // ---------- Auth ----------
    suspend fun register(name: String, email: String, password: String): AuthResult {
        if (db.userDao().findByEmail(email) != null) return AuthResult.Error("Email đã được đăng ký")
        val id = db.userDao().insert(UserEntity(name = name, email = email, passwordHash = sha256(password)))
        val user = UserEntity(id, name, email, sha256(password))
        CloudSync.saveUser(user)
        return AuthResult.Success(user)
    }

    suspend fun login(email: String, password: String): AuthResult {
        val user = db.userDao().login(email, sha256(password))
        return if (user != null) {
            CloudSync.saveUser(user)
            AuthResult.Success(user)
        } else AuthResult.Error("Sai email hoặc mật khẩu")
    }

    /** Đăng nhập bằng Google: có rồi thì lấy, chưa có thì tạo */
    suspend fun loginWithGoogle(name: String, email: String): UserEntity {
        val existing = db.userDao().findByEmail(email)
        val user = existing ?: run {
            val id = db.userDao().insert(UserEntity(name = name, email = email))
            UserEntity(id, name, email)
        }
        CloudSync.saveUser(user)
        return user
    }

    // ---------- Giỏ hàng ----------
    fun observeCart(userId: Long) = db.cartDao().observeCart(userId)

    private suspend fun syncCart(userId: Long) =
        CloudSync.saveCart(userId, db.cartDao().getCartOnce(userId))

    suspend fun addToCart(
        userId: Long, foodId: String, qty: Int,
        toppings: List<String> = emptyList(), extra: Double = 0.0
    ) {
        val key = toppings.joinToString("|")
        val existing = db.cartDao().findSame(userId, foodId, key)
        if (existing != null) {
            db.cartDao().setQuantity(existing.id, existing.quantity + qty)
        } else {
            db.cartDao().insert(CartEntity(userId = userId, foodId = foodId, quantity = qty, selectedToppings = key, extraPrice = extra))
        }
        syncCart(userId)
    }

    suspend fun updateQuantity(cartId: Long, qty: Int) {
        val owner = db.cartDao().ownerOf(cartId)
        if (qty <= 0) db.cartDao().delete(cartId) else db.cartDao().setQuantity(cartId, qty)
        if (owner != null) syncCart(owner)
    }

    suspend fun removeFromCart(cartId: Long) {
        val owner = db.cartDao().ownerOf(cartId)
        db.cartDao().delete(cartId)
        if (owner != null) syncCart(owner)
    }

    // ---------- Mã giảm giá ----------
    suspend fun applyPromo(code: String): Double =
        db.promoDao().find(code.trim().uppercase())?.discount ?: 0.0

    // ---------- Đặt hàng (1 transaction: tạo đơn -> chép món -> xoá giỏ) ----------
    suspend fun placeOrder(
        userId: Long,
        branch: String,
        discount: Double,
        paymentMethod: String,
        receiverName: String = "",
        receiverPhone: String = "",
        receiverAddress: String = ""
    ): Long {
        val orderId = db.withTransaction {
            val cart = db.cartDao().getCartOnce(userId)
            require(cart.isNotEmpty()) { "Giỏ hàng trống" }

            val subtotal = cart.sumOf { it.lineTotal }
            val total = subtotal + SHIPPING_FEE - discount

            val newId = db.orderDao().insertOrder(
                OrderEntity(
                    userId = userId, branchName = branch, subtotal = subtotal,
                    shippingFee = SHIPPING_FEE, discount = discount, total = total,
                    paymentMethod = paymentMethod,
                    receiverName = receiverName,
                    receiverPhone = receiverPhone,
                    receiverAddress = receiverAddress
                )
            )
            db.orderDao().insertItems(cart.map {
                OrderItemEntity(
                    orderId = newId, foodId = it.food.id, foodName = it.food.name,
                    unitPrice = it.food.price, quantity = it.cart.quantity,
                    selectedToppings = it.cart.selectedToppings, extraPrice = it.cart.extraPrice
                )
            })
            db.cartDao().clear(userId)
            newId
        }
        db.orderDao().getOrder(orderId)?.let { CloudSync.saveOrder(it) }
        CloudSync.saveCart(userId, emptyList())
        return orderId
    }

    suspend fun updateOrderStatus(orderId: Long, status: String) {
        db.orderDao().updateStatus(orderId, status)
        db.orderDao().getOrder(orderId)?.let { CloudSync.saveOrder(it) }
    }

    fun observeOrders(userId: Long) = db.orderDao().observeOrders(userId)

    // ---------- Món ăn / chi nhánh ----------
    fun observeFoods() = db.foodDao().observeAll()
    fun observeBranches() = db.branchDao().observeAll()
    suspend fun getOptions(category: String) = db.foodDao().getOptions(category)

    // ---------- Yêu thích ----------
    fun observeFavorites(userId: Long) = db.favoriteDao().observeFavorites(userId)
    suspend fun addFavorite(userId: Long, foodId: String) {
        db.favoriteDao().add(FavoriteEntity(userId, foodId))
        CloudSync.setFavorite(userId, foodId, true)
    }

    suspend fun removeFavorite(userId: Long, foodId: String) {
        db.favoriteDao().remove(userId, foodId)
        CloudSync.setFavorite(userId, foodId, false)
    }

    // ---------- Địa điểm đã lưu ----------
    fun observeLocations(userId: Long) = db.locationDao().observe(userId)
    suspend fun saveLocation(userId: Long, type: String, address: String) =
        db.locationDao().insert(SavedLocationEntity(userId = userId, type = type, address = address))
    suspend fun deleteLocation(id: Long) = db.locationDao().delete(id)

    // ---------- Trả lời nhanh (tối đa 3) ----------
    fun observeQuickReplies(userId: Long) = db.quickReplyDao().observe(userId)
    suspend fun addQuickReply(userId: Long, text: String): Boolean {
        if (db.quickReplyDao().count(userId) >= 3) return false
        db.quickReplyDao().insert(QuickReplyEntity(userId = userId, text = text))
        return true
    }

    // ---------- Đánh giá ----------
    suspend fun submitRating(userId: Long, stars: Int, review: String) {
        db.ratingDao().insert(RatingEntity(userId = userId, stars = stars, review = review))
        CloudSync.saveRating(userId, stars, review)
    }

    // ---------- Thanh toán ----------
    fun observePaymentMethods(userId: Long) = db.paymentMethodDao().observe(userId)
    suspend fun addCard(userId: Long, cardNumber: String) =
        db.paymentMethodDao().insert(PaymentMethodEntity(userId = userId, type = "CARD", maskedNumber = "**** " + cardNumber.takeLast(4)))

    // ---------- Cài đặt (key-value) ----------
    suspend fun setSetting(userId: Long, key: String, value: Boolean) =
        db.settingDao().put(SettingEntity(userId, key, value.toString()))

    suspend fun getBoolSetting(userId: Long, key: String, default: Boolean = false): Boolean =
        db.settingDao().get(userId, key)?.toBooleanStrictOrNull() ?: default
}