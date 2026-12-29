package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.R
import com.example.model.DeliveryOption
import com.example.model.PaymentBrand
import com.example.model.PaymentMethod
import com.example.model.Product
import com.example.model.ProductCategory
import com.example.model.ProductColor
import com.example.model.ProductEdition
import com.example.model.ProductReview
import com.example.model.ShippingAddress

object CatalogData {

    val popularSearches = listOf(
        "Headphones", "Table Lamp", "Daypack", "Pour-Over", "Desk Set", "Waxed Canvas"
    )

    val products: List<Product> = listOf(
        Product(
            id = "sonor-anc",
            name = "Sonor 01 Wireless",
            brandTag = "AUDIO STUDIO",
            subtitle = "Active noise cancelling · Brushed aluminum",
            category = ProductCategory.AUDIO,
            basePrice = 340.0,
            compareAtPrice = 390.0,
            rating = 4.9f,
            reviewCount = 128,
            imageRes = R.drawable.img_prod_headphones,
            badge = "Bestseller",
            description = "Engineered for quiet focus and warm, uncolored playback. Milled aluminum yokes meet soft lambskin-alternative cushions with 42 hours of battery life and USB-C lossless audio.",
            specs = listOf(
                "Drivers" to "40mm custom titanium diaphragm",
                "Battery" to "42 hrs (ANC on) · 10 min = 5 hrs",
                "Weight" to "268 g",
                "Connectivity" to "Bluetooth 5.4, Multipoint, USB-C"
            ),
            colors = listOf(
                ProductColor("Obsidian", Color(0xFF1F1E1C)),
                ProductColor("Champagne", Color(0xFFCBBBA2)),
                ProductColor("Slate", Color(0xFF565E66))
            ),
            editions = listOf(
                ProductEdition("Standard", 0.0),
                ProductEdition("Studio Kit", 45.0)
            ),
            reviews = listOf(
                ProductReview("Maya L.", 5, "2 weeks ago", "Balanced soundstage without harsh highs. Easily the most comfortable headphones I have worn on a long flight."),
                ProductReview("Daniel K.", 5, "1 month ago", "Build quality feels architectural. The physical dials beat capacitive touch controls every time.")
            )
        ),
        Product(
            id = "solis-lamp",
            name = "Solis Dome Lamp",
            brandTag = "HOME LIGHTING",
            subtitle = "Cordless terracotta shade · Warm dimmer",
            category = ProductCategory.HOME,
            basePrice = 165.0,
            rating = 4.8f,
            reviewCount = 84,
            imageRes = R.drawable.img_prod_lamp,
            badge = "New",
            description = "A sculptural cordless luminaire with a hand-finished matte clay dome resting over a weighted brushed brass column. Three-stage warm touch dimming brings campfire intimacy to any desk or terrace.",
            specs = listOf(
                "Light Temp" to "2200K – 2700K warm LED",
                "Runtime" to "Up to 36 hrs wireless",
                "Height" to "28.5 cm × 16 cm diameter",
                "Materials" to "Matte terracotta clay, solid brass"
            ),
            colors = listOf(
                ProductColor("Terracotta", Color(0xFFC84B31)),
                ProductColor("Warm Bone", Color(0xFFEAE3D5)),
                ProductColor("Umber", Color(0xFF4A3A31))
            ),
            editions = listOf(
                ProductEdition("Single Lamp", 0.0),
                ProductEdition("Pair (Save $30)", 135.0)
            ),
            reviews = listOf(
                ProductReview("Nora B.", 5, "5 days ago", "The glow underneath the terracotta shade is extraordinary. Completely transforms our dining table at night."),
                ProductReview("Tomasz R.", 4, "3 weeks ago", "Heavy, substantial base and effortless charging. Wish I had bought two right away.")
            )
        ),
        Product(
            id = "ridge-daypack",
            name = "Field Daypack 20L",
            brandTag = "EVERYDAY CARRY",
            subtitle = "Waxed canvas · Vegetable-tanned leather",
            category = ProductCategory.CARRY,
            basePrice = 220.0,
            rating = 4.9f,
            reviewCount = 156,
            imageRes = R.drawable.img_prod_backpack,
            badge = "Limited",
            description = "Built to develop character with every commute. Heavy 14oz dry-waxed cotton canvas shrugs off rain, anchored by a full-grain cognac leather base and a suspended 16-inch laptop sleeve.",
            specs = listOf(
                "Capacity" to "20 Liters",
                "Laptop Fit" to "Up to 16\" suspended sleeve",
                "Shell" to "14oz water-resistant waxed canvas",
                "Hardware" to "Matte black YKK AquaGuard zips"
            ),
            colors = listOf(
                ProductColor("Olive Charcoal", Color(0xFF3E4039)),
                ProductColor("Saddle Brown", Color(0xFF8C5332)),
                ProductColor("Onyx", Color(0xFF1D1D1C))
            ),
            editions = listOf(
                ProductEdition("20L Compact", 0.0),
                ProductEdition("26L Weekender", 35.0)
            ),
            reviews = listOf(
                ProductReview("Aisha P.", 5, "1 week ago", "Holds my laptop, camera cube, and rain jacket without losing its crisp upright silhouette."),
                ProductReview("Owen M.", 5, "1 month ago", "The leather base and straps break in beautifully. Zero sag even when loaded.")
            )
        ),
        Product(
            id = "kiln-pourover",
            name = "Kiln Pour-Over Set",
            brandTag = "CERAMIC OBJECTS",
            subtitle = "Speckled stoneware · Carafe & tumbler",
            category = ProductCategory.HOME,
            basePrice = 78.0,
            rating = 4.7f,
            reviewCount = 63,
            imageRes = R.drawable.img_prod_ceramic,
            description = "Wheel-thrown inspired matte stoneware featuring subtle mineral speckling and heat-retaining walls. Includes a precision-ribbed V60 dripper, 500ml carafe, and matching handleless tumbler.",
            specs = listOf(
                "Volume" to "500 ml carafe · 210 ml tumbler",
                "Material" to "High-fired matte stoneware",
                "Care" to "Dishwasher & microwave safe",
                "Included" to "Dripper, carafe, 1 tumbler, 25 filters"
            ),
            colors = listOf(
                ProductColor("Speckled Sand", Color(0xFFE4DDD1)),
                ProductColor("Ash Clay", Color(0xFFABA397)),
                ProductColor("Kiln Black", Color(0xFF282623))
            ),
            editions = listOf(
                ProductEdition("Carafe + 1 Cup", 0.0),
                ProductEdition("Carafe + 2 Cups", 22.0)
            ),
            reviews = listOf(
                ProductReview("Chloe W.", 5, "4 days ago", "Makes my morning coffee feel like a quiet weekend ritual. Pours cleanly with zero drip."),
                ProductReview("Sam T.", 4, "2 weeks ago", "Texture feels wonderful in the hand and retains heat well.")
            )
        ),
        Product(
            id = "desk-sanctuary-set",
            name = "Desk Sanctuary Set",
            brandTag = "CURATED BUNDLE",
            subtitle = "Sonor 01 + Solis Dome · Save $55",
            category = ProductCategory.SETS,
            basePrice = 450.0,
            compareAtPrice = 505.0,
            rating = 5.0f,
            reviewCount = 41,
            imageRes = R.drawable.img_prod_headphones,
            secondaryImageRes = R.drawable.img_prod_lamp,
            badge = "Save $55",
            description = "Our signature workspace pairing: quiet studio acoustics meet warm directional light. Packaged in reusable archival linen boxes ready for gifting or upgrading your daily desk.",
            specs = listOf(
                "Includes" to "Sonor 01 Wireless + Solis Dome Lamp",
                "Savings" to "$55 bundle discount applied",
                "Packaging" to "Archival unbleached linen box",
                "Warranty" to "2-year unified studio coverage"
            ),
            colors = listOf(
                ProductColor("Obsidian + Clay", Color(0xFFC84B31)),
                ProductColor("Obsidian + Bone", Color(0xFFE4DDD1))
            ),
            editions = listOf(
                ProductEdition("Core Bundle", 0.0),
                ProductEdition("Gift Wrapped", 12.0)
            ),
            reviews = listOf(
                ProductReview("Elena S.", 5, "6 days ago", "Transformed my home office immediately. Arrived beautifully packed.")
            )
        ),
        Product(
            id = "morning-travel-kit",
            name = "Commuter Ritual Kit",
            brandTag = "CURATED BUNDLE",
            subtitle = "Field Daypack + Kiln Set · Save $38",
            category = ProductCategory.SETS,
            basePrice = 260.0,
            compareAtPrice = 298.0,
            rating = 4.9f,
            reviewCount = 29,
            imageRes = R.drawable.img_prod_backpack,
            secondaryImageRes = R.drawable.img_prod_ceramic,
            badge = "Save $38",
            description = "From slow pour-over mornings at home to seamless daily transit. Pairs the weatherproof Field Daypack 20L with our tactile Kiln Pour-Over stoneware set.",
            specs = listOf(
                "Includes" to "Field Daypack 20L + Kiln Pour-Over Set",
                "Savings" to "$38 bundle discount applied",
                "Shipping" to "Ships free via Express",
                "Returns" to "30-day studio trial"
            ),
            colors = listOf(
                ProductColor("Olive + Sand", Color(0xFF3E4039)),
                ProductColor("Onyx + Ash", Color(0xFF1D1D1C))
            ),
            editions = listOf(
                ProductEdition("20L Kit", 0.0),
                ProductEdition("26L Kit", 35.0)
            ),
            reviews = listOf(
                ProductReview("Priya N.", 5, "2 weeks ago", "Bought as an anniversary gift and my partner uses both pieces every single day.")
            )
        )
    )

    val defaultAddresses = listOf(
        ShippingAddress(
            id = "addr-home",
            label = "Home",
            fullName = "Jordan Avery",
            street = "412 Mercer St, Apt 4B",
            cityStateZip = "San Francisco, CA 94107"
        ),
        ShippingAddress(
            id = "addr-studio",
            label = "Studio",
            fullName = "Jordan Avery",
            street = "880 Valencia St, Floor 2",
            cityStateZip = "San Francisco, CA 94110"
        )
    )

    val deliveryOptions = listOf(
        DeliveryOption(
            id = "del-standard",
            title = "Standard Ground",
            eta = "Arrives in 4–6 business days",
            baseCost = 8.0,
            freeOverSubtotal = 150.0
        ),
        DeliveryOption(
            id = "del-express",
            title = "Express Courier",
            eta = "Arrives in 2–3 business days",
            baseCost = 16.0
        ),
        DeliveryOption(
            id = "del-overnight",
            title = "Next-Day Air",
            eta = "Arrives tomorrow by 5 PM",
            baseCost = 28.0
        )
    )

    val defaultPaymentMethods = listOf(
        PaymentMethod(
            id = "pay-visa",
            brand = PaymentBrand.VISA,
            displayTitle = "Visa ending in 4242",
            subtitle = "Expires 09/28"
        ),
        PaymentMethod(
            id = "pay-wallet",
            brand = PaymentBrand.DIGITAL_WALLET,
            displayTitle = "Express Wallet",
            subtitle = "One-tap tokenized checkout"
        ),
        PaymentMethod(
            id = "pay-mc",
            brand = PaymentBrand.MASTERCARD,
            displayTitle = "Mastercard ending in 8819",
            subtitle = "Expires 03/27"
        )
    )
}
