package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CreditCard
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.CheckoutStep
import com.example.model.PaymentBrand
import com.example.model.formatCurrencyExact
import com.example.ui.ShopUiState
import com.example.ui.components.KovaProductImage
import com.example.ui.theme.KovaThemeExtras

@Composable
fun CheckoutScreen(
    uiState: ShopUiState,
    onBack: () -> Unit,
    onStepSelected: (CheckoutStep) -> Unit,
    onSelectAddress: (String) -> Unit,
    onAddAddress: (fullName: String, street: String, cityStateZip: String) -> Unit,
    onSelectDelivery: (String) -> Unit,
    onSelectPayment: (String) -> Unit,
    onAddCard: (digits: String, expiry: String) -> Unit,
    onBillingToggle: (Boolean) -> Unit,
    onPlaceOrder: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentStep = uiState.checkoutStep

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp)
                .align(Alignment.TopCenter)
        ) {
            // Top Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        when (currentStep) {
                            CheckoutStep.SHIPPING -> onBack()
                            CheckoutStep.PAYMENT -> onStepSelected(CheckoutStep.SHIPPING)
                            CheckoutStep.REVIEW -> onStepSelected(CheckoutStep.PAYMENT)
                        }
                    },
                    modifier = Modifier.testTag("checkout_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back)
                    )
                }
                Text(
                    text = stringResource(R.string.checkout_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Outlined.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(end = 14.dp)
                        .size(18.dp)
                )
            }

            // 3-Step Animated Indicator
            CheckoutStepIndicator(
                currentStep = currentStep,
                onStepClick = { step ->
                    if (step.index <= currentStep.index) onStepSelected(step)
                },
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
            )

            // Animated Step Content
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    val forward = targetState.index > initialState.index
                    val inOffset = if (forward) { { w: Int -> w / 3 } } else { { w: Int -> -w / 3 } }
                    val outOffset = if (forward) { { w: Int -> -w / 3 } } else { { w: Int -> w / 3 } }
                    (slideInHorizontally(tween(260), inOffset) + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(220), outOffset) + fadeOut(tween(180)))
                },
                label = "checkout_step_transition",
                modifier = Modifier.weight(1f)
            ) { step ->
                when (step) {
                    CheckoutStep.SHIPPING -> ShippingStepContent(
                        uiState = uiState,
                        onSelectAddress = onSelectAddress,
                        onAddAddress = onAddAddress,
                        onSelectDelivery = onSelectDelivery
                    )
                    CheckoutStep.PAYMENT -> PaymentStepContent(
                        uiState = uiState,
                        onSelectPayment = onSelectPayment,
                        onAddCard = onAddCard,
                        onBillingToggle = onBillingToggle
                    )
                    CheckoutStep.REVIEW -> ReviewStepContent(
                        uiState = uiState,
                        onJumpToStep = onStepSelected
                    )
                }
            }
        }

        // Sticky Bottom Step Action Bar
        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth(),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f),
            tonalElevation = 6.dp,
            border = BorderStroke(1.dp, KovaThemeExtras.colors.hairline)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 20.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (currentStep == CheckoutStep.REVIEW) {
                    Text(
                        text = stringResource(R.string.checkout_demo_notice),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }

                Button(
                    onClick = {
                        when (currentStep) {
                            CheckoutStep.SHIPPING -> onStepSelected(CheckoutStep.PAYMENT)
                            CheckoutStep.PAYMENT -> onStepSelected(CheckoutStep.REVIEW)
                            CheckoutStep.REVIEW -> onPlaceOrder()
                        }
                    },
                    enabled = !uiState.isPlacingOrder,
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("checkout_primary_cta")
                ) {
                    if (uiState.isPlacingOrder) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.checkout_processing),
                            style = MaterialTheme.typography.labelLarge
                        )
                    } else {
                        val label = when (currentStep) {
                            CheckoutStep.SHIPPING -> stringResource(R.string.checkout_continue_payment)
                            CheckoutStep.PAYMENT -> stringResource(R.string.checkout_continue_review)
                            CheckoutStep.REVIEW -> "${stringResource(R.string.checkout_place_order)} · ${formatCurrencyExact(uiState.orderTotal)}"
                        }
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CheckoutStepIndicator(
    currentStep: CheckoutStep,
    onStepClick: (CheckoutStep) -> Unit,
    modifier: Modifier = Modifier
) {
    val steps = listOf(
        CheckoutStep.SHIPPING to stringResource(R.string.checkout_step_shipping),
        CheckoutStep.PAYMENT to stringResource(R.string.checkout_step_payment),
        CheckoutStep.REVIEW to stringResource(R.string.checkout_step_review)
    )

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { idx, (step, label) ->
            val completed = step.index < currentStep.index
            val active = step == currentStep
            val circleColor by animateColorAsState(
                targetValue = when {
                    completed -> KovaThemeExtras.colors.success
                    active -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.surfaceContainerHigh
                },
                animationSpec = tween(220),
                label = "step_circle"
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clickable(enabled = step.index <= currentStep.index) { onStepClick(step) }
            ) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .background(circleColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    if (completed) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    } else {
                        Text(
                            text = "${idx + 1}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.width(6.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    color = if (active || completed) {
                        MaterialTheme.colorScheme.onBackground
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }
                )
            }

            if (idx < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 8.dp)
                        .height(2.dp)
                        .background(
                            if (step.index < currentStep.index) KovaThemeExtras.colors.success
                            else KovaThemeExtras.colors.hairline,
                            CircleShape
                        )
                )
            }
        }
    }
}

@Composable
private fun ShippingStepContent(
    uiState: ShopUiState,
    onSelectAddress: (String) -> Unit,
    onAddAddress: (String, String, String) -> Unit,
    onSelectDelivery: (String) -> Unit
) {
    var showNewForm by remember { mutableStateOf(false) }
    var fullName by remember { mutableStateOf("") }
    var street by remember { mutableStateOf("") }
    var cityStateZip by remember { mutableStateOf("") }
    var formError by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.checkout_shipping_address),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(
                    onClick = { showNewForm = !showNewForm },
                    modifier = Modifier.testTag("checkout_toggle_new_address")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.checkout_add_address))
                }
            }
        }

        item {
            AnimatedVisibility(visible = showNewForm) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it; formError = false },
                            label = { Text(stringResource(R.string.checkout_field_name)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = street,
                            onValueChange = { street = it; formError = false },
                            label = { Text(stringResource(R.string.checkout_field_street)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = cityStateZip,
                            onValueChange = { cityStateZip = it; formError = false },
                            label = { Text(stringResource(R.string.checkout_field_city)) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (formError) {
                            Text(
                                text = stringResource(R.string.checkout_error_required),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Button(
                            onClick = {
                                if (fullName.isBlank() || street.isBlank() || cityStateZip.isBlank()) {
                                    formError = true
                                } else {
                                    onAddAddress(fullName, street, cityStateZip)
                                    fullName = ""; street = ""; cityStateZip = ""
                                    showNewForm = false
                                }
                            },
                            shape = CircleShape,
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(stringResource(R.string.checkout_save_address))
                        }
                    }
                }
            }
        }

        items(uiState.addresses.size) { idx ->
            val addr = uiState.addresses[idx]
            val selected = addr.id == uiState.selectedAddressId
            SelectableOptionCard(
                selected = selected,
                onClick = { onSelectAddress(addr.id) },
                testTag = "address_option_${addr.id}"
            ) {
                Icon(
                    imageVector = Icons.Outlined.LocationOn,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = addr.fullName,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = addr.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = addr.street,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = addr.cityStateZip,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(8.dp))
            Text(
                text = stringResource(R.string.checkout_delivery_method),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(uiState.deliveryOptions.size) { idx ->
            val opt = uiState.deliveryOptions[idx]
            val cost = opt.costFor(uiState.subtotal - uiState.discountAmount)
            val selected = opt.id == uiState.selectedDeliveryId
            SelectableOptionCard(
                selected = selected,
                onClick = { onSelectDelivery(opt.id) },
                testTag = "delivery_option_${opt.id}"
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = opt.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = opt.eta,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Text(
                    text = if (cost == 0.0) stringResource(R.string.bag_free) else formatCurrencyExact(cost),
                    style = MaterialTheme.typography.titleSmall,
                    color = if (cost == 0.0) KovaThemeExtras.colors.success else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun PaymentStepContent(
    uiState: ShopUiState,
    onSelectPayment: (String) -> Unit,
    onAddCard: (String, String) -> Unit,
    onBillingToggle: (Boolean) -> Unit
) {
    var showCardForm by remember { mutableStateOf(false) }
    var cardNumber by remember { mutableStateOf("") }
    var expiry by remember { mutableStateOf("") }
    var cvc by remember { mutableStateOf("") }
    var cardError by remember { mutableStateOf(false) }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.checkout_payment_method),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                TextButton(
                    onClick = { showCardForm = !showCardForm },
                    modifier = Modifier.testTag("checkout_toggle_new_card")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(stringResource(R.string.checkout_add_card))
                }
            }
        }

        item {
            AnimatedVisibility(visible = showCardForm) {
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = cardNumber,
                            onValueChange = {
                                val digits = it.filter(Char::isDigit).take(16)
                                cardNumber = digits.chunked(4).joinToString(" ")
                                cardError = false
                            },
                            label = { Text(stringResource(R.string.checkout_field_card)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = expiry,
                                onValueChange = {
                                    expiry = it.take(5)
                                    cardError = false
                                },
                                label = { Text(stringResource(R.string.checkout_field_expiry)) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = cvc,
                                onValueChange = {
                                    cvc = it.filter(Char::isDigit).take(4)
                                    cardError = false
                                },
                                label = { Text(stringResource(R.string.checkout_field_cvc)) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (cardError) {
                            Text(
                                text = stringResource(R.string.checkout_error_card),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        Button(
                            onClick = {
                                if (cardNumber.filter(Char::isDigit).length < 16 || expiry.length < 4 || cvc.length < 3) {
                                    cardError = true
                                } else {
                                    onAddCard(cardNumber, expiry)
                                    cardNumber = ""; expiry = ""; cvc = ""
                                    showCardForm = false
                                }
                            },
                            shape = CircleShape,
                            modifier = Modifier.align(Alignment.End)
                        ) {
                            Text(stringResource(R.string.checkout_save_card))
                        }
                    }
                }
            }
        }

        items(uiState.paymentMethods.size) { idx ->
            val method = uiState.paymentMethods[idx]
            val selected = method.id == uiState.selectedPaymentId
            SelectableOptionCard(
                selected = selected,
                onClick = { onSelectPayment(method.id) },
                testTag = "payment_option_${method.id}"
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.size(width = 44.dp, height = 30.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (method.brand == PaymentBrand.DIGITAL_WALLET) {
                                Icons.Outlined.AccountBalanceWallet
                            } else {
                                Icons.Outlined.CreditCard
                            },
                            contentDescription = null,
                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = method.displayTitle,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = method.subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        item {
            Spacer(Modifier.height(6.dp))
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, KovaThemeExtras.colors.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.checkout_billing_same),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = uiState.billingSameAsShipping,
                        onCheckedChange = onBillingToggle
                    )
                }
            }
        }
    }
}

@Composable
private fun ReviewStepContent(
    uiState: ShopUiState,
    onJumpToStep: (CheckoutStep) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 140.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Summary Info Cards with Edit jump links
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, KovaThemeExtras.colors.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.checkout_shipping_address),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = uiState.selectedAddress.fullName,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${uiState.selectedAddress.street}, ${uiState.selectedAddress.cityStateZip}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${uiState.selectedDelivery.title} · ${uiState.selectedDelivery.eta}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        TextButton(onClick = { onJumpToStep(CheckoutStep.SHIPPING) }) {
                            Text(stringResource(R.string.checkout_edit))
                        }
                    }

                    HorizontalDivider(
                        color = KovaThemeExtras.colors.hairline,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.checkout_payment_method),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = uiState.selectedPayment.displayTitle,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = uiState.selectedPayment.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { onJumpToStep(CheckoutStep.PAYMENT) }) {
                            Text(stringResource(R.string.checkout_edit))
                        }
                    }
                }
            }
        }

        // Itemized Review List
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, KovaThemeExtras.colors.hairline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "${stringResource(R.string.checkout_review_items)} (${uiState.totalBagCount})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    uiState.cartItems.forEach { item ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            KovaProductImage(
                                primaryRes = item.product.imageRes,
                                secondaryRes = item.product.secondaryImageRes,
                                contentDescription = item.product.name,
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(MaterialTheme.shapes.small)
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.product.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${item.colorName} · ${item.editionLabel} · Qty ${item.quantity}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = formatCurrencyExact(item.lineTotal),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }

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
}

@Composable
private fun SelectableOptionCard(
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit
) {
    val borderColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primary else KovaThemeExtras.colors.hairline,
        animationSpec = tween(180),
        label = "opt_border"
    )
    Surface(
        onClick = onClick,
        shape = MaterialTheme.shapes.medium,
        color = if (selected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.25f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            content()
            Spacer(Modifier.width(8.dp))
            RadioButton(
                selected = selected,
                onClick = onClick
            )
        }
    }
}
