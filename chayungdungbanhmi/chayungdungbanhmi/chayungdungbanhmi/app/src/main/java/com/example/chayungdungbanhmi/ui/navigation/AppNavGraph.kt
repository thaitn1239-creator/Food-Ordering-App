package com.example.chayungdungbanhmi.ui.navigation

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
import com.example.chayungdungbanhmi.data.remote.lastGoogleError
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
fun MainAppNav() {
    val context = LocalContext.current
    val repo = remember { AppRepository(AppDatabase.get(context)) }
    val scope = rememberCoroutineScope()

    var currentUserId by remember { mutableStateOf(0L) }
    var authError by remember { mutableStateOf("") }// 0 = khách
    var currentScreen by remember { mutableStateOf<Screen>(Screen.Login) }
    var selectedBranch by remember { mutableStateOf("Bùi Viện") }
    var currentUserName by remember { mutableStateOf("Khách") }
    var currentAppLang by remember { mutableStateOf("Tiếng Việt") }
    var showFeedbackDialog by remember { mutableStateOf(false) }
    var orderSnapshot by remember { mutableStateOf<List<CartItem>>(emptyList()) }
    var orderPayment by remember { mutableStateOf("Ví điện tử Momo") }
    var deliveryName by remember { mutableStateOf("") }
    var deliveryPhone by remember { mutableStateOf("") }
    var deliveryAddress by remember { mutableStateOf("") }
    var lastOrderId by remember { mutableStateOf(0L) }
    val orders by repo.observeOrders(currentUserId).collectAsState(initial = emptyList())

    // Đổi tên ảnh (lưu trong database) thành id drawable
    fun imageOf(name: String): Int {
        val id = context.resources.getIdentifier(name, "drawable", context.packageName)
        return if (id != 0) id else android.R.drawable.ic_menu_gallery
    }

    fun FoodEntity.toUi() = FoodItem(id, name, description, price, rating, time, imageOf(imageName))

    // Món ăn và giỏ hàng lấy từ database
    val foodEntities by repo.observeFoods().collectAsState(initial = emptyList())
    val foodList = foodEntities.map { it.toUi() }
    // ----- Địa điểm đã lưu của người dùng đang đăng nhập -----
    val locFlow = remember(currentUserId) { repo.observeLocations(currentUserId) }
    val savedLocations by locFlow.collectAsState(initial = emptyList())
    // ----- Món yêu thích của người dùng đang đăng nhập -----
    val favFlow = remember(currentUserId) { repo.observeFavorites(currentUserId) }
    val favEntities by favFlow.collectAsState(initial = emptyList())
    val favoriteItems = favEntities.map { it.toUi() }
    val favoriteIds = favoriteItems.map { it.id }.toSet()

    // Bấm tim: có rồi thì bỏ, chưa có thì thêm
    fun toggleFavorite(food: FoodItem) {
        scope.launch {
            if (food.id in favoriteIds) repo.removeFavorite(currentUserId, food.id)
            else repo.addFavorite(currentUserId, food.id)
        }
    }

    val cartRows by repo.observeCart(currentUserId).collectAsState(initial = emptyList())
    val cartItems = cartRows.map {
        CartItem(it.food.toUi(), it.cart.quantity, it.toppingList, it.cart.extraPrice)
    }
    // Đăng nhập Google thật qua Credential Manager
    fun googleLogin() {
        scope.launch {
            val cred = signInWithGoogle(context)
            if (cred != null) {
                val user = repo.loginWithGoogle(
                    cred.displayName ?: "Người dùng",
                    cred.id            // cred.id chính là email Gmail
                )
                currentUserId = user.id
                currentUserName = user.name
                currentScreen = Screen.Home
            } else {
                android.widget.Toast.makeText(
                    context,
                    "Google: $lastGoogleError",
                    android.widget.Toast.LENGTH_LONG
                ).show()
            }
        }
    }
    Box(modifier = Modifier.fillMaxSize()) {
        when (val screen = currentScreen) {
            is Screen.Splash -> SplashScreen(onGetStarted = { currentScreen = Screen.Login })
            is Screen.Login -> LoginScreen(
                errorMessage = authError,
                onLoginSuccess = { email, password ->
                    scope.launch {
                        when (val r = repo.login(email, password)) {
                            is AuthResult.Success -> {
                                authError = ""
                                currentUserId = r.user.id
                                currentUserName = r.user.name
                                currentScreen = Screen.Home
                            }

                            is AuthResult.Error -> authError = r.message
                        }
                    }
                },
                goToRegister = { authError = ""; currentScreen = Screen.Register },
                goToForgotPassword = { currentScreen = Screen.ForgotPassword },
                goToGoogleSelection = { googleLogin() },
                onGuestLogin = {
                    authError = ""
                    currentUserId = 0L
                    currentUserName = "Khách"
                    currentScreen = Screen.Home
                }
            )

            is Screen.GoogleAccountSelection -> GoogleAccountSelectionScreen(
                onAccountSelected = { name, email ->
                    scope.launch {
                        val user = repo.loginWithGoogle(name, email)
                        currentUserId = user.id
                        currentUserName = user.name
                        currentScreen = Screen.Home
                    }
                },
                onBack = { currentScreen = Screen.Login }
            )

            is Screen.Register -> RegisterScreen(
                errorMessage = authError,
                onRegisterSuccess = { name, email, password ->
                    scope.launch {
                        when (val r = repo.register(name, email, password)) {
                            is AuthResult.Success -> {
                                authError = ""
                                currentUserId = r.user.id
                                currentUserName = r.user.name
                                currentScreen = Screen.Home
                            }

                            is AuthResult.Error -> authError = r.message
                        }
                    }
                },
                backToLogin = { authError = ""; currentScreen = Screen.Login },
                goToGoogleSelection = {googleLogin()}
            )

            is Screen.ForgotPassword -> ForgotPasswordScreen(
                onBackToLogin = { currentScreen = Screen.Login }
            )
            // ----- HOME: món lấy từ database, thêm nhanh vào giỏ -----
            is Screen.Home -> HomeScreen(
                bestsellers = foodList,
                currentBranch = selectedBranch,
                onItemClick = { clickedItem ->
                    if (clickedItem.id == "5") {
                        currentScreen = Screen.CustomBanhMiDetail(clickedItem)
                    } else {
                        currentScreen = Screen.Detail(clickedItem)
                    }
                },
                onSelectBranchClick = { currentScreen = Screen.SelectBranch },
                onAvatarClick = { currentScreen = Screen.ProfileMenu },
                onCartClick = { currentScreen = Screen.Cart },
                onAddToCartQuick = { food ->
                    scope.launch { repo.addToCart(currentUserId, food.id, 1) }
                },
                favoriteIds = favoriteIds,
                onToggleFavorite = { toggleFavorite(it) }
            )

            is Screen.ProfileMenu -> ProfileMenuScreen(
                userName = currentUserName,
                onBack = { currentScreen = Screen.Home },
                onNavigateToFavorites = { currentScreen = Screen.Favorites },
                onNavigateToPayment = { currentScreen = Screen.PaymentMethods },
                onNavigateToDiet = { currentScreen = Screen.DietPreferences },
                onNavigateToSettings = { currentScreen = Screen.SettingsMenu },
                onNavigateToSafetySettings = { currentScreen = Screen.SafetySettings },
                onNavigateToLanguage = { currentScreen = Screen.LanguageSettings },
                onNavigateToCalendar = { currentScreen = Screen.CalendarSettings },
                onNavigateToSavedLocations = { currentScreen = Screen.SavedLocations },
                onNavigateToHelpCenter = { currentScreen = Screen.HelpCenter },
                onOpenFeedback = { showFeedbackDialog = true },
                onNavigateToOrders = { currentScreen = Screen.MySupportRequests },
                onLogout = {
                    currentUserId = 0L
                    currentUserName = "Khách"
                    authError = ""
                    orderSnapshot = emptyList()
                    currentScreen = Screen.Login
                }
            )

            is Screen.SavedLocations -> SavedLocationsDbScreen(
                locations = savedLocations,
                onBack = { currentScreen = Screen.ProfileMenu },
                onSelectLocationType = { locType -> currentScreen = Screen.AddLocationInput(locType) },
                onDelete = { id -> scope.launch { repo.deleteLocation(id) } }
            )

            is Screen.AddLocationInput -> AddLocationDbScreen(
                locationType = screen.locationType,
                onBack = { currentScreen = Screen.SavedLocations },
                onSave = { address ->
                    scope.launch { repo.saveLocation(currentUserId, screen.locationType, address) }
                    currentScreen = Screen.SavedLocations
                }
            )

            is Screen.HelpCenter -> HelpCenterScreen(
                onBack = { currentScreen = Screen.ProfileMenu },
                onNavigateToFAQ = { currentScreen = Screen.FAQScreen },
                onNavigateToMyRequests = { currentScreen = Screen.MySupportRequests },
                onNavigateToSafetyEmergency = { currentScreen = Screen.SafetyEmergencyHelp }
            )

            is Screen.SafetyEmergencyHelp -> SafetyEmergencyHelpScreen(
                onBack = { currentScreen = Screen.HelpCenter }
            )

            is Screen.FAQScreen -> FAQScreen(onBack = { currentScreen = Screen.HelpCenter })
            is Screen.MySupportRequests -> MySupportRequestsScreen(
                orders = orders,
                onBack = { currentScreen = Screen.ProfileMenu }
            )

            is Screen.RatingScreen -> RatingScreen(
                onBack = { currentScreen = Screen.ProfileMenu },
                onSubmitRating = { stars ->
                    scope.launch { repo.submitRating(currentUserId, stars, "") }
                    currentScreen = Screen.ThankYouRatingScreen(stars)
                }
            )

            is Screen.ThankYouRatingScreen -> ThankYouRatingScreen(
                stars = screen.stars,
                onBackHome = { currentScreen = Screen.Home }
            )

            is Screen.Favorites -> FavoritesScreen(
                favorites = favoriteItems,
                onBack = { currentScreen = Screen.ProfileMenu },
                onItemClick = { clickedItem ->
                    currentScreen =
                        if (clickedItem.id == "5") Screen.CustomBanhMiDetail(clickedItem)
                        else Screen.Detail(clickedItem)
                },
                onToggleFavorite = { toggleFavorite(it) },
                onAddToCartQuick = { food ->
                    scope.launch { repo.addToCart(currentUserId, food.id, 1) }
                }
            )

            is Screen.DietPreferences -> DietPreferencesScreen(onBack = {
                currentScreen = Screen.ProfileMenu
            })

            is Screen.PaymentMethods -> PaymentMethodsScreen(
                onBack = { currentScreen = Screen.ProfileMenu },
                onSelectCard = { currentScreen = Screen.AddCard },
                onSelectWallet = { walletName -> currentScreen = Screen.LinkAppWallet(walletName) }
            )

            is Screen.AddCard -> AddCardScreen(onBack = { currentScreen = Screen.PaymentMethods })
            is Screen.LinkAppWallet -> LinkAppWalletScreen(
                appName = screen.appName,
                onBack = { currentScreen = Screen.PaymentMethods })

            is Screen.SettingsMenu -> SettingsMenuScreen(
                onBack = { currentScreen = Screen.ProfileMenu },
                onNavigateToMedia = { currentScreen = Screen.MediaInteraction },
                onNavigateToAds = { currentScreen = Screen.AdsSettings },
                onNavigateToLocation = { currentScreen = Screen.LocationSharing },
                onNavigateToAccountSecurity = { currentScreen = Screen.AccountSecurity },
                onNavigateToQuickReply = { currentScreen = Screen.QuickReplyManagement },
                onNavigateToLanguage = { currentScreen = Screen.LanguageSettings }
            )

            is Screen.MediaInteraction -> MediaInteractionScreen(onBack = {
                currentScreen = Screen.SettingsMenu
            })

            is Screen.AdsSettings -> AdsSettingsScreen(onBack = {
                currentScreen = Screen.SettingsMenu
            })

            is Screen.LocationSharing -> LocationSharingScreen(onBack = {
                currentScreen = Screen.SettingsMenu
            })

            is Screen.AccountSecurity -> AccountSecurityScreen(
                onBack = { currentScreen = Screen.SettingsMenu },
                onNavigateToPhone = { currentScreen = Screen.SecurityPhone },
                onNavigateToEmail = { currentScreen = Screen.SecurityEmail },
                onNavigateToPin = { currentScreen = Screen.SecurityPin },
                onNavigateToFacebook = { currentScreen = Screen.SecurityFacebook }
            )

            is Screen.SecurityPhone -> SecurityPhoneScreen(onBack = {
                currentScreen = Screen.AccountSecurity
            })

            is Screen.SecurityEmail -> SecurityEmailScreen(onBack = {
                currentScreen = Screen.AccountSecurity
            })

            is Screen.SecurityPin -> SecurityPinScreen(onBack = {
                currentScreen = Screen.AccountSecurity
            })

            is Screen.SecurityFacebook -> SecurityFacebookScreen(onBack = {
                currentScreen = Screen.AccountSecurity
            })

            is Screen.QuickReplyManagement -> QuickReplyManagementScreen(onBack = {
                currentScreen = Screen.SettingsMenu
            })

            is Screen.SafetySettings -> SafetySettingsScreen(onBack = {
                currentScreen = Screen.ProfileMenu
            })

            is Screen.LanguageSettings -> LanguageSettingsScreen(
                onBack = { currentScreen = Screen.SettingsMenu },
                onNavigateToAppLanguage = { currentScreen = Screen.AppLanguageSelection },
                selectedLang = currentAppLang
            )

            is Screen.AppLanguageSelection -> AppLanguageSelectionScreen(
                currentLang = currentAppLang,
                onLangSelected = { chosenLang ->
                    currentAppLang = chosenLang
                    currentScreen = Screen.LanguageSettings
                },
                onBack = { currentScreen = Screen.LanguageSettings }
            )

            is Screen.CalendarSettings -> CalendarSettingsScreen(onBack = {
                currentScreen = Screen.ProfileMenu
            })

            // ----- DETAIL: thêm vào giỏ qua database -----
            is Screen.Detail -> DetailScreen(
                item = screen.item,
                onBack = { currentScreen = Screen.Home },
                onAddToCart = { qty ->
                    scope.launch { repo.addToCart(currentUserId, screen.item.id, qty) }
                    currentScreen = Screen.Home
                },
                onAddToCartAndGo = { qty ->
                    scope.launch { repo.addToCart(currentUserId, screen.item.id, qty) }
                    currentScreen = Screen.Cart
                }
            )

            // ----- BÁNH MÌ TỰ CHỌN: lưu topping + tiền thêm -----
            is Screen.CustomBanhMiDetail -> CustomBanhMiDetailScreen(
                item = screen.item,
                onBack = { currentScreen = Screen.Home },
                onAddToCart = { qty, toppings, extra ->
                    scope.launch {
                        repo.addToCart(
                            currentUserId,
                            screen.item.id,
                            qty,
                            toppings,
                            extra
                        )
                    }
                    currentScreen = Screen.Home
                },
                onAddToCartAndGo = { qty, toppings, extra ->
                    scope.launch {
                        repo.addToCart(
                            currentUserId,
                            screen.item.id,
                            qty,
                            toppings,
                            extra
                        )
                    }
                    currentScreen = Screen.Cart
                }
            )

            // ----- GIỎ HÀNG: đọc/sửa/xóa qua database -----
            is Screen.Cart -> CartScreen(
                cartItems = cartItems,
                currentBranch = selectedBranch,
                onBack = { currentScreen = Screen.Home },
                onProceedToCheckout = { discountAmount ->
                    currentScreen = Screen.Checkout(discountAmount)
                },
                onRemoveItem = { index ->
                    cartRows.getOrNull(index)?.let { row ->
                        scope.launch { repo.removeFromCart(row.cart.id) }
                    }
                },
                onUpdateQuantity = { index, newQty ->
                    cartRows.getOrNull(index)?.let { row ->
                        scope.launch { repo.updateQuantity(row.cart.id, newQty) }
                    }
                },
                onAddMoreItems = { currentScreen = Screen.Home },
                onSelectBranch = { currentScreen = Screen.SelectBranch }
            )

            // ----- MÀN 1: THANH TOÁN -----
            is Screen.Checkout -> CheckoutPaymentScreen(
                cartItems = cartItems,
                currentBranch = selectedBranch,
                discount = screen.discount,
                initialName = if (deliveryName.isNotBlank()) deliveryName
                else if (currentUserName != "Khách") currentUserName else "",
                initialPhone = deliveryPhone,
                initialAddress = deliveryAddress,
                onBack = { currentScreen = Screen.Cart },
                onContinue = { method, finalDiscount, name, phone, address ->
                    deliveryName = name
                    deliveryPhone = phone
                    deliveryAddress = address
                    currentScreen = Screen.OrderConfirm(finalDiscount, method)
                }
            )

            is Screen.OrderConfirm -> OrderConfirmScreen(
                cartItems = cartItems,
                currentBranch = selectedBranch,
                discount = screen.discount,
                paymentMethod = screen.paymentMethod,
                receiverName = deliveryName,
                receiverPhone = deliveryPhone,
                receiverAddress = deliveryAddress,
                onBack = { currentScreen = Screen.Checkout(screen.discount) },
                onConfirm = {
                    orderSnapshot = cartItems
                    orderPayment = screen.paymentMethod
                    scope.launch {
                        lastOrderId = repo.placeOrder(
                            userId = currentUserId,
                            branch = selectedBranch,
                            discount = screen.discount,
                            paymentMethod = screen.paymentMethod,
                            receiverName = deliveryName,
                            receiverPhone = deliveryPhone,
                            receiverAddress = deliveryAddress
                        )
                        currentScreen = Screen.OrderTracking(screen.discount)
                    }
                }
            )

            is Screen.OrderTracking -> OrderTrackingScreen(
                cartItems = orderSnapshot,
                currentBranch = selectedBranch,
                discount = screen.discount,
                paymentMethod = orderPayment,
                orderId = lastOrderId,                  // <-- THÊM
                onBack = { currentScreen = Screen.Home },
                onCompleteOrder = {
                    scope.launch { repo.updateOrderStatus(lastOrderId, "DONE") }
                    currentScreen = Screen.CheckoutSuccess
                }
            )

            is Screen.CheckoutSuccess -> SuccessScreen(onGoHome = {
                currentScreen = Screen.Home     // giỏ đã được xóa trong database lúc đặt đơn
            })

            is Screen.SelectBranch -> SelectBranchScreen(
                currentBranch = selectedBranch,
                onBranchSelected = { chosenBranch ->
                    selectedBranch = chosenBranch
                    currentScreen = Screen.Cart
                }
            )
        }

        if (showFeedbackDialog) {
            FeedbackBottomSheet(
                onDismiss = { showFeedbackDialog = false },
                onNavigateToRating = {
                    showFeedbackDialog = false
                    currentScreen = Screen.RatingScreen
                }
            )
        }
    }
}
