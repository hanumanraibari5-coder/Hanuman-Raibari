package com.example.data.model

data class Product(
    val id: Int,
    val name: String,
    val price: Double,
    val category: String,
    val image: String, // Emoji representation
    val stock: Int,
    val rating: Double,
    val reviews: Int,
    val description: String
) {
    companion object {
        val SAMPLE_PRODUCTS = listOf(
            Product(1, "Wireless Headphones", 79.99, "Electronics", "🎧", 15, 4.5, 128, "Premium sound quality with 30hr battery life and adaptive hybrid active noise cancellation (ANC)."),
            Product(2, "Running Shoes", 120.00, "Footwear", "👟", 30, 4.7, 256, "Lightweight, breathable knit mesh upper with responsive foam cushioning for long-distance comfort."),
            Product(3, "Smart Watch", 199.99, "Electronics", "⌚", 10, 4.6, 89, "Tracks all your active wellness metrics including sleep cycles, heart rate, stress levels, and instant notifications."),
            Product(4, "Leather Backpack", 89.99, "Bags", "🎒", 20, 4.4, 67, "Constructed with handpicked premium genuine leather with a dedicated soft-padded laptop compartment (fits up to 15.6\")."),
            Product(5, "Sunglasses", 49.99, "Accessories", "🕶️", 50, 4.3, 145, "Polished scratch-resistant frames with classic polarized UV400 lenses providing absolute clarity in harsh light."),
            Product(6, "Coffee Maker", 59.99, "Home", "☕", 25, 4.5, 312, "Programmable digital brewing station with automated temperature stabilization for barista-quality morning drip."),
            Product(7, "Yoga Mat", 34.99, "Sports", "🧘", 40, 4.6, 198, "High-density thick eco-friendly non-slip texture ideal for yoga, pilates, and floor stretching routines."),
            Product(8, "Desk Lamp", 29.99, "Home", "💡", 35, 4.2, 88, "Eye-easy, adjustable LED task lamp featuring five brightness modes, touch sliders, and a high-speed built-in USB adapter."),
            Product(9, "Bluetooth Speaker", 49.99, "Electronics", "🔊", 18, 4.4, 203, "Waterproof IPX7 body delivering immersive 360-degree clear audio loops and deep bass with continuous 24hr playback."),
            Product(10, "Travel Mug", 24.99, "Kitchen", "🧃", 60, 4.7, 421, "Triple-wall vacuum insulation designed to maintain optimal beverage temperatures (keeps hot for 12hrs and cold for 24hrs)."),
            Product(11, "Notebook Set", 19.99, "Stationery", "📓", 75, 4.3, 55, "Set of 3 sleek hardcover journals crafted with premium acid-free 120GSM dotted sheets layflat binding."),
            Product(12, "Plant Pot Set", 39.99, "Home", "🪴", 25, 4.5, 78, "Set of 3 elegant stoneware planters with distinct geometric matte glazes, drainage ports, and solid bamboo water catchers.")
        )
    }
}
