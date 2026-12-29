package com.example.model

import androidx.annotation.DrawableRes
import androidx.compose.ui.graphics.Color
import java.text.NumberFormat
import java.util.Locale

enum class ProductCategory(val label: String) {
    ALL("All"),
    AUDIO("Audio"),
    HOME("Home"),
    CARRY("Carry"),
    SETS("Sets")
}

enum class SortOption(val label: String) {
    FEATURED("Featured"),
    PRICE_LOW("Price: Low to High"),
    PRICE_HIGH("Price: High to Low"),
    TOP_RATED("Top Rated")
}

data class ProductColor(
    val name: String,
    val swatch: Color
)

data class ProductEdition(
    val label: String,
    val priceDelta: Double = 0.0
)

data class ProductReview(
    val author: String,
    val rating: Int,
    val date: String,
    val body: String
)

data class Product(
    val id: String,
    val name: String,
    val brandTag: String,
    val subtitle: String,
    val category: ProductCategory,
    val basePrice: Double,
    val compareAtPrice: Double? = null,
    val rating: Float,
    val reviewCount: Int,
    @DrawableRes val imageRes: Int,
    @DrawableRes val secondaryImageRes: Int? = null,
    val badge: String? = null,
    val description: String,
    val specs: List<Pair<String, String>>,
    val colors: List<ProductColor>,
    val editions: List<ProductEdition>,
    val reviews: List<ProductReview>
)

data class CartItem(
    val id: String,
    val product: Product,
    val colorName: String,
    val editionLabel: String,
    val unitPrice: Double,
    val quantity: Int
) {
    val lineTotal: Double get() = unitPrice * quantity
}

data class ShippingAddress(
    val id: String,
    val label: String,
    val fullName: String,
    val street: String,
    val cityStateZip: String
)

data class DeliveryOption(
    val id: String,
    val title: String,
    val eta: String,
    val baseCost: Double,
    val freeOverSubtotal: Double? = null
) {
    fun costFor(subtotal: Double): Double {
        if (freeOverSubtotal != null && subtotal >= freeOverSubtotal) return 0.0
        return baseCost
    }
}

enum class PaymentBrand {
    VISA, MASTERCARD, DIGITAL_WALLET
}

data class PaymentMethod(
    val id: String,
    val brand: PaymentBrand,
    val displayTitle: String,
    val subtitle: String
)

enum class CheckoutStep(val index: Int) {
    SHIPPING(0),
    PAYMENT(1),
    REVIEW(2)
}

data class PlacedOrder(
    val orderNumber: String,
    val dateLabel: String,
    val etaLabel: String,
    val itemCount: Int,
    val total: Double,
    val status: String,
    val shippingSummary: String,
    val paymentSummary: String,
    @DrawableRes val previewImages: List<Int>
)

fun formatCurrency(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    if (amount % 1.0 == 0.0) {
        formatter.maximumFractionDigits = 0
        formatter.minimumFractionDigits = 0
    } else {
        formatter.maximumFractionDigits = 2
        formatter.minimumFractionDigits = 2
    }
    return formatter.format(amount)
}

fun formatCurrencyExact(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale.US)
    formatter.minimumFractionDigits = 2
    formatter.maximumFractionDigits = 2
    return formatter.format(amount)
}
