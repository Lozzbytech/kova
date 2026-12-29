package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CartItem
import com.example.model.formatCurrency
import com.example.model.formatCurrencyExact
import com.example.ui.ShopUiState
import com.example.ui.components.EmptyStateView
import com.example.ui.components.KovaProductImage
import com.example.ui.theme.KovaThemeExtras

@Composable
fun CartScreen(
    uiState: ShopUiState,
    onQuantityChange: (cartItemId: String, delta: Int) -> Unit,
    onRemoveItem: (cartItemId: String) -> Unit,
    onPromoInputChange: (String) -> Unit,
    onApplyPromo: (String?) -> Unit,
    onRemovePromo: () -> Unit,
    onProductClick: (String) -> Unit,
    onProceedToCheckout: () -> Unit,
    onBrowseCatalog: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shippingProgress by animateFloatAsState(
        targetValue = uiState.freeShippingProgress,
        animationSpec = tween(400),
        label = "shipping_progress"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        if (uiState.cartItems.isEmpty()) {
            Column(modifier = Modifier.fillMaxSize()) {
                Text(
                    text = stringResource(R.string.bag_title),
                    style = MaterialTheme.typography.headlineLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                )
                EmptyStateView(
                    icon = Icons.Outlined.ShoppingBag,
                    title = stringResource(R.string.bag_empty_title),
                    body = stringResource(R.string.bag_empty_body),
                    ctaLabel = stringResource(R.string.saved_browse_cta),
                    onCtaClick = onBrowseCatalog,
                    ctaTestTag = "bag_browse_button"
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
                    .align(Alignment.TopCenter),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 128.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    Column {
                        Text(
                            text = stringResource(R.string.bag_title),
                            style = MaterialTheme.typography.headlineLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${uiState.totalBagCount} ${if (uiState.totalBagCount == 1) "item" else "items"}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                // Free Shipping Progress Banner
                item {
                    val unlocked = uiState.remainingForFreeShipping <= 0.0
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = if (unlocked) KovaThemeExtras.colors.successContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = if (unlocked) Icons.Filled.CheckCircle else Icons.Outlined.LocalShipping,
                                    contentDescription = null,
                                    tint = if (unlocked) KovaThemeExtras.colors.success else MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (unlocked) {
                                        stringResource(R.string.bag_free_shipping_unlocked)
                                    } else {
                                        "Add ${formatCurrency(uiState.remainingForFreeShipping)} more for free shipping"
                                    },
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (unlocked) KovaThemeExtras.colors.success else MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            LinearProgressIndicator(
                                progress = { shippingProgress },
                                color = if (unlocked) KovaThemeExtras.colors.success else MaterialTheme.colorScheme.primary,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(CircleShape)
                            )
                        }
                    }
                }

                // Cart Items
                items(uiState.cartItems, key = { it.id }) { item ->
                    CartItemRow(
                        item = item,
                        onOpenProduct = { onProductClick(item.product.id) },
                        onDecrement = { onQuantityChange(item.id, -1) },
                        onIncrement = { onQuantityChange(item.id, +1) },
                        onRemove = { onRemoveItem(item.id) }
                    )
                }

                // Promo Code Card
                item {
                    Surface(
                        shape = MaterialTheme.shapes.medium,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, KovaThemeExtras.colors.hairline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            if (uiState.appliedPromoCode != null) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(
                                            text = "${uiState.appliedPromoCode} applied",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = KovaThemeExtras.colors.success
                                        )
                                        Text(
                                            text = stringResource(R.string.bag_promo_applied),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    IconButton(
                                        onClick = onRemovePromo,
                                        modifier = Modifier.testTag("bag_remove_promo")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Outlined.Close,
                                            contentDescription = stringResource(R.string.action_remove),
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedTextField(
                                        value = uiState.promoCodeInput,
                                        onValueChange = onPromoInputChange,
                                        placeholder = { Text(stringResource(R.string.bag_promo_placeholder)) },
                                        singleLine = true,
                                        isError = uiState.promoError,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                                            unfocusedBorderColor = KovaThemeExtras.colors.hairline
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("bag_promo_input")
                                    )
                                    Button(
                                        onClick = { onApplyPromo(null) },
                                        shape = CircleShape,
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MaterialTheme.colorScheme.secondary,
                                            contentColor = MaterialTheme.colorScheme.onSecondary
                                        ),
                                        modifier = Modifier
                                            .height(52.dp)
                                            .testTag("bag_promo_apply_button")
                                    ) {
                                        Text(stringResource(R.string.bag_promo_apply))
                                    }
                                }
                                AnimatedVisibility(visible = uiState.promoError) {
                                    Text(
                                        text = stringResource(R.string.bag_promo_invalid),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }
                                if (!uiState.promoError) {
                                    TextButton(
                                        onClick = { onApplyPromo("KOVA10") },
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 4.dp),
                                        modifier = Modifier.testTag("bag_promo_hint_chip")
                                    ) {
                                        Text(
                                            text = stringResource(R.string.bag_promo_hint),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Order Breakdown Card
                item {
                    OrderCostBreakdownCard(
                        subtotal = uiState.subtotal,
                        discount = uiState.discountAmount,
                        shipping = uiState.shippingCost,
                        tax = uiState.taxAmount,
                        total = uiState.orderTotal
                    )
                }
            }

            // Sticky Bottom Checkout Bar
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
                tonalElevation = 6.dp,
                border = BorderStroke(1.dp, KovaThemeExtras.colors.hairline)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.bag_total),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = formatCurrencyExact(uiState.orderTotal),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                    Button(
                        onClick = onProceedToCheckout,
                        shape = CircleShape,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("bag_checkout_button")
                    ) {
                        Text(
                            text = stringResource(R.string.bag_checkout_cta),
                            style = MaterialTheme.typography.labelLarge
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CartItemRow(
    item: CartItem,
    onOpenProduct: () -> Unit,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, KovaThemeExtras.colors.hairline.copy(alpha = 0.7f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("cart_item_${item.product.id}")
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top
        ) {
            Surface(
                onClick = onOpenProduct,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.size(88.dp)
            ) {
                KovaProductImage(
                    primaryRes = item.product.imageRes,
                    secondaryRes = item.product.secondaryImageRes,
                    contentDescription = item.product.name,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.product.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${item.colorName} · ${item.editionLabel}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onRemove,
                        modifier = Modifier.testTag("cart_remove_${item.product.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = stringResource(R.string.action_remove),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Accessible 48.dp Stepper
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, KovaThemeExtras.colors.hairline)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = onDecrement,
                                modifier = Modifier.testTag("cart_dec_${item.product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Remove,
                                    contentDescription = stringResource(R.string.bag_decrease_qty),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "${item.quantity}",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                            IconButton(
                                onClick = onIncrement,
                                modifier = Modifier.testTag("cart_inc_${item.product.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = stringResource(R.string.bag_increase_qty),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = formatCurrency(item.lineTotal),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun OrderCostBreakdownCard(
    subtotal: Double,
    discount: Double,
    shipping: Double,
    tax: Double,
    total: Double,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, KovaThemeExtras.colors.hairline),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            SummaryLine(stringResource(R.string.bag_subtotal), formatCurrencyExact(subtotal))
            if (discount > 0.0) {
                SummaryLine(
                    label = stringResource(R.string.bag_discount),
                    value = "-${formatCurrencyExact(discount)}",
                    valueColor = KovaThemeExtras.colors.success
                )
            }
            SummaryLine(
                label = stringResource(R.string.bag_shipping),
                value = if (shipping == 0.0) stringResource(R.string.bag_free) else formatCurrencyExact(shipping),
                valueColor = if (shipping == 0.0) KovaThemeExtras.colors.success else MaterialTheme.colorScheme.onSurface
            )
            SummaryLine(stringResource(R.string.bag_tax), formatCurrencyExact(tax))
            HorizontalDivider(color = KovaThemeExtras.colors.hairline)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.bag_total),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = formatCurrencyExact(total),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }
        }
    }
}

@Composable
private fun SummaryLine(
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall,
            color = valueColor
        )
    }
}
