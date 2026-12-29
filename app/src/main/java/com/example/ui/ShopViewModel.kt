package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CatalogData
import com.example.data.ThemePreferences
import com.example.model.CartItem
import com.example.model.CheckoutStep
import com.example.model.DeliveryOption
import com.example.model.PaymentBrand
import com.example.model.PaymentMethod
import com.example.model.PlacedOrder
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ShippingAddress
import com.example.model.SortOption
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

data class ShopUiState(
    val products: List<Product> = CatalogData.products,
    val selectedCategory: ProductCategory = ProductCategory.ALL,
    val searchQuery: String = "",
    val sortOption: SortOption = SortOption.FEATURED,
    val favoriteIds: Set<String> = setOf("solis-lamp"),
    val cartItems: List<CartItem> = listOf(
        CartItem(
            id = "sonor-anc|Obsidian|Standard",
            product = CatalogData.products.first(),
            colorName = "Obsidian",
            editionLabel = "Standard",
            unitPrice = 340.0,
            quantity = 1
        )
    ),
    val lastRemovedItem: CartItem? = null,
    val promoCodeInput: String = "",
    val appliedPromoCode: String? = null,
    val promoError: Boolean = false,
    val addresses: List<ShippingAddress> = CatalogData.defaultAddresses,
    val selectedAddressId: String = CatalogData.defaultAddresses.first().id,
    val deliveryOptions: List<DeliveryOption> = CatalogData.deliveryOptions,
    val selectedDeliveryId: String = CatalogData.deliveryOptions.first().id,
    val paymentMethods: List<PaymentMethod> = CatalogData.defaultPaymentMethods,
    val selectedPaymentId: String = CatalogData.defaultPaymentMethods.first().id,
    val billingSameAsShipping: Boolean = true,
    val checkoutStep: CheckoutStep = CheckoutStep.SHIPPING,
    val isPlacingOrder: Boolean = false,
    val latestOrder: PlacedOrder? = null,
    val orderHistory: List<PlacedOrder> = emptyList()
) {
    val totalBagCount: Int
        get() = cartItems.sumOf { it.quantity }

    val subtotal: Double
        get() = cartItems.sumOf { it.lineTotal }

    val discountAmount: Double
        get() = if (appliedPromoCode != null) subtotal * 0.10 else 0.0

    val selectedDelivery: DeliveryOption
        get() = deliveryOptions.firstOrNull { it.id == selectedDeliveryId } ?: deliveryOptions.first()

    val shippingCost: Double
        get() = if (cartItems.isEmpty()) 0.0 else selectedDelivery.costFor(subtotal - discountAmount)

    val taxAmount: Double
        get() = ((subtotal - discountAmount).coerceAtLeast(0.0)) * 0.0825

    val orderTotal: Double
        get() = (subtotal - discountAmount).coerceAtLeast(0.0) + shippingCost + taxAmount

    val freeShippingProgress: Float
        get() = (subtotal / 150.0).toFloat().coerceIn(0f, 1f)

    val remainingForFreeShipping: Double
        get() = (150.0 - subtotal).coerceAtLeast(0.0)

    val selectedAddress: ShippingAddress
        get() = addresses.firstOrNull { it.id == selectedAddressId } ?: addresses.first()

    val selectedPayment: PaymentMethod
        get() = paymentMethods.firstOrNull { it.id == selectedPaymentId } ?: paymentMethods.first()

    val homeFilteredProducts: List<Product>
        get() = if (selectedCategory == ProductCategory.ALL) {
            products
        } else {
            products.filter { it.category == selectedCategory }
        }

    val exploreFilteredProducts: List<Product>
        get() {
            val q = searchQuery.trim().lowercase(Locale.US)
            val base = products.filter { product ->
                val matchesCategory = selectedCategory == ProductCategory.ALL || product.category == selectedCategory
                val matchesQuery = q.isEmpty() ||
                    product.name.lowercase(Locale.US).contains(q) ||
                    product.subtitle.lowercase(Locale.US).contains(q) ||
                    product.brandTag.lowercase(Locale.US).contains(q) ||
                    product.category.label.lowercase(Locale.US).contains(q)
                matchesCategory && matchesQuery
            }
            return when (sortOption) {
                SortOption.FEATURED -> base
                SortOption.PRICE_LOW -> base.sortedBy { it.basePrice }
                SortOption.PRICE_HIGH -> base.sortedByDescending { it.basePrice }
                SortOption.TOP_RATED -> base.sortedByDescending { it.rating }
            }
        }

    val favoriteProducts: List<Product>
        get() = products.filter { it.id in favoriteIds }
}

class ShopViewModel(application: Application) : AndroidViewModel(application) {

    private val prefs = ThemePreferences(application)

    val themeMode: StateFlow<ThemeMode> = prefs.themeMode
        .stateIn(viewModelScope, SharingStarted.Eagerly, ThemeMode.SYSTEM)

    val notificationsEnabled: StateFlow<Boolean> = prefs.notificationsEnabled
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    private val _uiState = MutableStateFlow(ShopUiState())
    val uiState: StateFlow<ShopUiState> = _uiState.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { prefs.setThemeMode(mode) }
    }

    fun toggleQuickTheme(currentlyDark: Boolean) {
        val next = if (currentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
        setThemeMode(next)
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { prefs.setNotificationsEnabled(enabled) }
    }

    fun selectCategory(category: ProductCategory) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun selectSortOption(option: SortOption) {
        _uiState.update { it.copy(sortOption = option) }
    }

    fun clearExploreFilters() {
        _uiState.update {
            it.copy(
                searchQuery = "",
                selectedCategory = ProductCategory.ALL,
                sortOption = SortOption.FEATURED
            )
        }
    }

    fun toggleFavorite(productId: String) {
        _uiState.update { state ->
            val updated = if (productId in state.favoriteIds) {
                state.favoriteIds - productId
            } else {
                state.favoriteIds + productId
            }
            state.copy(favoriteIds = updated)
        }
    }

    fun addToBag(
        product: Product,
        colorName: String = product.colors.first().name,
        editionLabel: String = product.editions.first().label,
        editionPriceDelta: Double = product.editions.first().priceDelta
    ) {
        val unitPrice = product.basePrice + editionPriceDelta
        val key = "${product.id}|$colorName|$editionLabel"
        _uiState.update { state ->
            val existing = state.cartItems.firstOrNull { it.id == key }
            val updated = if (existing != null) {
                state.cartItems.map { item ->
                    if (item.id == key) item.copy(quantity = item.quantity + 1) else item
                }
            } else {
                state.cartItems + CartItem(
                    id = key,
                    product = product,
                    colorName = colorName,
                    editionLabel = editionLabel,
                    unitPrice = unitPrice,
                    quantity = 1
                )
            }
            state.copy(cartItems = updated)
        }
    }

    fun updateQuantity(cartItemId: String, delta: Int) {
        _uiState.update { state ->
            val target = state.cartItems.firstOrNull { it.id == cartItemId } ?: return@update state
            val newQty = target.quantity + delta
            if (newQty <= 0) {
                state.copy(
                    cartItems = state.cartItems.filterNot { it.id == cartItemId },
                    lastRemovedItem = target
                )
            } else {
                state.copy(
                    cartItems = state.cartItems.map {
                        if (it.id == cartItemId) it.copy(quantity = newQty) else it
                    }
                )
            }
        }
    }

    fun removeCartItem(cartItemId: String) {
        _uiState.update { state ->
            val target = state.cartItems.firstOrNull { it.id == cartItemId }
            state.copy(
                cartItems = state.cartItems.filterNot { it.id == cartItemId },
                lastRemovedItem = target
            )
        }
    }

    fun undoRemoveCartItem() {
        _uiState.update { state ->
            val item = state.lastRemovedItem ?: return@update state
            state.copy(
                cartItems = state.cartItems + item,
                lastRemovedItem = null
            )
        }
    }

    fun updatePromoInput(code: String) {
        _uiState.update { it.copy(promoCodeInput = code, promoError = false) }
    }

    fun applyPromoCode(explicitCode: String? = null) {
        val code = (explicitCode ?: _uiState.value.promoCodeInput).trim().uppercase(Locale.US)
        if (code == "KOVA10") {
            _uiState.update {
                it.copy(
                    promoCodeInput = code,
                    appliedPromoCode = code,
                    promoError = false
                )
            }
        } else {
            _uiState.update { it.copy(promoError = true) }
        }
    }

    fun removePromoCode() {
        _uiState.update { it.copy(appliedPromoCode = null, promoCodeInput = "", promoError = false) }
    }

    fun resetCheckoutFlow() {
        _uiState.update { it.copy(checkoutStep = CheckoutStep.SHIPPING, isPlacingOrder = false) }
    }

    fun setCheckoutStep(step: CheckoutStep) {
        _uiState.update { it.copy(checkoutStep = step) }
    }

    fun selectAddress(id: String) {
        _uiState.update { it.copy(selectedAddressId = id) }
    }

    fun addAddress(fullName: String, street: String, cityStateZip: String) {
        val newAddr = ShippingAddress(
            id = "addr-${System.currentTimeMillis()}",
            label = "Saved",
            fullName = fullName.trim(),
            street = street.trim(),
            cityStateZip = cityStateZip.trim()
        )
        _uiState.update {
            it.copy(
                addresses = listOf(newAddr) + it.addresses,
                selectedAddressId = newAddr.id
            )
        }
    }

    fun selectDelivery(id: String) {
        _uiState.update { it.copy(selectedDeliveryId = id) }
    }

    fun selectPayment(id: String) {
        _uiState.update { it.copy(selectedPaymentId = id) }
    }

    fun addCard(digits: String, expiry: String) {
        val last4 = digits.filter { it.isDigit() }.takeLast(4)
        val brand = if (digits.trimStart().startsWith("5")) PaymentBrand.MASTERCARD else PaymentBrand.VISA
        val brandLabel = if (brand == PaymentBrand.MASTERCARD) "Mastercard" else "Visa"
        val newMethod = PaymentMethod(
            id = "pay-${System.currentTimeMillis()}",
            brand = brand,
            displayTitle = "$brandLabel ending in $last4",
            subtitle = "Expires ${expiry.trim()}"
        )
        _uiState.update {
            it.copy(
                paymentMethods = listOf(newMethod) + it.paymentMethods,
                selectedPaymentId = newMethod.id
            )
        }
    }

    fun setBillingSameAsShipping(same: Boolean) {
        _uiState.update { it.copy(billingSameAsShipping = same) }
    }

    fun placeOrder(onComplete: () -> Unit) {
        val snapshot = _uiState.value
        if (snapshot.isPlacingOrder || snapshot.cartItems.isEmpty()) return

        _uiState.update { it.copy(isPlacingOrder = true) }
        viewModelScope.launch {
            delay(850)
            val orderNum = "#KV-${Random.nextInt(1000, 9999)}"
            val dateStr = SimpleDateFormat("MMM d, yyyy", Locale.US).format(Date())
            val order = PlacedOrder(
                orderNumber = orderNum,
                dateLabel = dateStr,
                etaLabel = snapshot.selectedDelivery.eta.removePrefix("Arrives "),
                itemCount = snapshot.totalBagCount,
                total = snapshot.orderTotal,
                status = "Preparing dispatch",
                shippingSummary = "${snapshot.selectedAddress.street}, ${snapshot.selectedAddress.cityStateZip}",
                paymentSummary = snapshot.selectedPayment.displayTitle,
                previewImages = snapshot.cartItems.map { it.product.imageRes }.distinct().take(3)
            )
            _uiState.update { state ->
                state.copy(
                    isPlacingOrder = false,
                    latestOrder = order,
                    orderHistory = listOf(order) + state.orderHistory,
                    cartItems = emptyList(),
                    appliedPromoCode = null,
                    promoCodeInput = "",
                    promoError = false,
                    checkoutStep = CheckoutStep.SHIPPING
                )
            }
            onComplete()
        }
    }

    fun productById(id: String): Product? =
        _uiState.value.products.firstOrNull { it.id == id }
}
