package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.db.AppDatabase
import com.example.data.model.CartItem
import com.example.data.model.Product
import com.example.data.repository.ShopRepository
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.ChatMessage
import com.example.ui.viewmodel.ChatState
import com.example.ui.viewmodel.PriceSort
import com.example.ui.viewmodel.ShopViewModel
import com.example.ui.viewmodel.ShopViewModelFactory

// --- Color Scheme Constants (Elegant Dark Theme) ---
val DarkBackgroundStart = Color(0xFF1C1B1F) // Theme deep dark backdrop
val DarkBackgroundEnd = Color(0xFF0F0F0F)   // Dark-slate solid tone transition
val CardBackground = Color(0xFF2B2930)      // Premium containers (from design: bg-[#2B2930])
val BorderColor = Color(0xFF49454F)         // Thin sleek outline borders (from design: border-[#49454F])
val AccentGold = Color(0xFFD0BCFF)          // Elegant Material 3 Lavender Accent (from design: text-[#D0BCFF])
val ButtonGreen = Color(0xFFD0BCFF)         // Action buttons (from design: bg-[#D0BCFF])
val ButtonGreenHover = Color(0xFFB59BFB)    // Active/hover states for actions
val PurpleHighlight = Color(0xFFEFB8C8)     // Code secondary highlight pink (from design: text-[#EFB8C8])
val LightGrayText = Color(0xFFCAC4D0)       // Secondary styling info text (from design: text-[#CAC4D0])
val IceBlue = Color(0xFFE6E1E5)             // Primary body headings text (from design: text-[#E6E1E5])

class MainActivity : ComponentActivity() {

    private val viewModel: ShopViewModel by viewModels {
        val database = AppDatabase.getDatabase(applicationContext)
        val repository = ShopRepository(database.cartDao(), database.favoriteDao())
        ShopViewModelFactory(application, repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                MainScreen(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun MainScreen(viewModel: ShopViewModel) {
    var activeTab by remember { mutableStateOf("Shop") }
    var showCheckoutSheet by remember { mutableStateOf(false) }

    val cartItems by viewModel.cartItems.collectAsStateWithLifecycle()
    val favoriteItems by viewModel.favoriteItems.collectAsStateWithLifecycle()
    val selectedProduct by viewModel.selectedProduct.collectAsStateWithLifecycle()

    val backgroundBrush = remember {
        Brush.verticalGradient(
            colors = listOf(DarkBackgroundStart, DarkBackgroundEnd)
        )
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            ShopNavigationBar(
                activeTab = activeTab,
                onTabSelected = { activeTab = it },
                cartCount = cartItems.sumOf { it.quantity }
            )
        },
        contentWindowInsets = WindowInsets(0.dp) // Manual inset control
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .drawBehind {
                    drawRect(backgroundBrush)
                }
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (activeTab) {
                "Shop" -> ShopTab(viewModel = viewModel)
                "Cart" -> CartTab(
                    viewModel = viewModel,
                    cartItems = cartItems,
                    onCheckout = { showCheckoutSheet = true }
                )
                "Favorites" -> FavoritesTab(
                    viewModel = viewModel,
                    favoriteItems = favoriteItems
                )
                "Assistant" -> AssistantTab(viewModel = viewModel)
            }

            // Product Detail modal state
            selectedProduct?.let { product ->
                ProductDetailModal(
                    product = product,
                    viewModel = viewModel,
                    isFavorite = favoriteItems.any { it.productId == product.id },
                    onClose = { viewModel.selectProduct(null) }
                )
            }

            // Checkout state flow sheet mockup
            if (showCheckoutSheet) {
                CheckoutDialog(
                    cartItems = cartItems,
                    onDismiss = { showCheckoutSheet = false },
                    onComplete = {
                        viewModel.clearCart()
                        showCheckoutSheet = false
                    }
                )
            }
        }
    }
}

@Composable
fun ShopNavigationBar(
    activeTab: String,
    onTabSelected: (String) -> Unit,
    cartCount: Int
) {
    NavigationBar(
        modifier = Modifier
            .navigationBarsPadding()
            .shadow(16.dp),
        containerColor = CardBackground,
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            modifier = Modifier.testTag("nav_shop"),
            selected = activeTab == "Shop",
            onClick = { onTabSelected("Shop") },
            icon = {
                Icon(
                    imageVector = Icons.Default.Home,
                    contentDescription = "Shop Catalog"
                )
            },
            label = { Text("Shop", fontSize = 12.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentGold,
                selectedTextColor = AccentGold,
                indicatorColor = BorderColor,
                unselectedIconColor = LightGrayText,
                unselectedTextColor = LightGrayText
            )
        )

        NavigationBarItem(
            modifier = Modifier.testTag("nav_cart"),
            selected = activeTab == "Cart",
            onClick = { onTabSelected("Cart") },
            icon = {
                Box {
                    Icon(
                        imageVector = Icons.Default.ShoppingCart,
                        contentDescription = "Cart"
                    )
                    if (cartCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .size(18.dp)
                                .background(ButtonGreen, CircleShape)
                                .border(1.dp, CardBackground, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = cartCount.toString(),
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            label = { Text("Cart", fontSize = 12.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentGold,
                selectedTextColor = AccentGold,
                indicatorColor = BorderColor,
                unselectedIconColor = LightGrayText,
                unselectedTextColor = LightGrayText
            )
        )

        NavigationBarItem(
            modifier = Modifier.testTag("nav_favorites"),
            selected = activeTab == "Favorites",
            onClick = { onTabSelected("Favorites") },
            icon = {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Favorites"
                )
            },
            label = { Text("Favorites", fontSize = 12.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentGold,
                selectedTextColor = AccentGold,
                indicatorColor = BorderColor,
                unselectedIconColor = LightGrayText,
                unselectedTextColor = LightGrayText
            )
        )

        NavigationBarItem(
            modifier = Modifier.testTag("nav_assistant"),
            selected = activeTab == "Assistant",
            onClick = { onTabSelected("Assistant") },
            icon = {
                Text(text = "✨", fontSize = 22.sp)
            },
            label = { Text("Assistant", fontSize = 12.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = AccentGold,
                selectedTextColor = AccentGold,
                indicatorColor = BorderColor,
                unselectedIconColor = LightGrayText,
                unselectedTextColor = LightGrayText
            )
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShopTab(viewModel: ShopViewModel) {
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val priceSort by viewModel.priceSort.collectAsStateWithLifecycle()
    val products by viewModel.filteredProducts.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        // App Header Title
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "ShopMart",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White,
                    letterSpacing = (-0.5).sp
                )
                Text(
                    text = "Aesthetic products list",
                    fontSize = 13.sp,
                    color = LightGrayText
                )
            }
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(BorderColor),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "👤", fontSize = 20.sp)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Large Premium Search Bar
        CustomSearchBar(
            value = searchQuery,
            onValueChange = { viewModel.updateSearchQuery(it) },
            onClear = { viewModel.updateSearchQuery("") },
            placeholder = "Search catalog or features..."
        )

        Spacer(modifier = Modifier.height(14.dp))

        // Categories & Sorting Selector Row
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            viewModel.categories.forEach { category ->
                val isSelected = category == selectedCategory
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(32.dp))
                        .background(if (isSelected) PurpleHighlight else CardBackground)
                        .border(1.dp, if (isSelected) Color.Transparent else BorderColor, RoundedCornerShape(32.dp))
                        .clickable { viewModel.selectCategory(category) }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = category,
                        color = if (isSelected) Color.White else IceBlue,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            // Sorting quick chip
            val sortText = when (priceSort) {
                PriceSort.NONE -> "Sort by Price"
                PriceSort.LOW_TO_HIGH -> "Price: Low ➔ High"
                PriceSort.HIGH_TO_LOW -> "Price: High ➔ Low"
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(32.dp))
                    .background(BorderColor)
                    .clickable {
                        val nextSort = when (priceSort) {
                            PriceSort.NONE -> PriceSort.LOW_TO_HIGH
                            PriceSort.LOW_TO_HIGH -> PriceSort.HIGH_TO_LOW
                            PriceSort.HIGH_TO_LOW -> PriceSort.NONE
                        }
                        viewModel.setPriceSort(nextSort)
                    }
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) {
                Text(
                    text = sortText,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Products Grid
        if (products.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "❌", fontSize = 48.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No products found",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Try refining your search text or category tag",
                        color = LightGrayText,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                items(products, key = { it.id }) { product ->
                    ProductCard(
                        product = product,
                        onClick = { viewModel.selectProduct(product) }
                    )
                }
            }
        }
    }
}

@Composable
fun ProductCard(
    product: Product,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("product_item_${product.id}")
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() }
            .border(1.dp, BorderColor, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            // Circle preview for Emoji graphic
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(BorderColor),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = product.image,
                    fontSize = 48.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Details
            Text(
                text = product.name,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = product.category,
                fontSize = 11.sp,
                color = LightGrayText,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$${product.price}",
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 15.sp,
                    color = AccentGold
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "⭐", fontSize = 11.sp)
                    Spacer(modifier = Modifier.width(2.dp))
                    Text(
                        text = product.rating.toString(),
                        fontSize = 12.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun CustomSearchBar(
    value: String,
    onValueChange: (String) -> Unit,
    onClear: () -> Unit,
    placeholder: String
) {
    val focusManager = LocalFocusManager.current

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(CardBackground)
            .border(1.dp, BorderColor, RoundedCornerShape(14.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Search,
            contentDescription = "Search",
            tint = LightGrayText,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = LightGrayText,
                    fontSize = 14.sp
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Default
                ),
                cursorBrush = SolidColor(AccentGold),
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = { focusManager.clearFocus() }
                ),
                maxLines = 1,
                modifier = Modifier.fillMaxWidth()
            )
        }
        if (value.isNotEmpty()) {
            IconButton(
                onClick = onClear,
                modifier = Modifier.size(20.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = "Clear",
                    tint = LightGrayText
                )
            }
        }
    }
}

@Composable
fun CartTab(
    viewModel: ShopViewModel,
    cartItems: List<com.example.data.model.CartItem>,
    onCheckout: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Shopping Cart",
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
            letterSpacing = (-0.5).sp
        )
        Text(
            text = "${cartItems.sumOf { it.quantity }} items waiting for checkout",
            fontSize = 13.sp,
            color = LightGrayText
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (cartItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "🛒", fontSize = 64.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Your cart is empty",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Add some goods from the shop catalog!",
                        color = LightGrayText,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(cartItems, key = { it.productId }) { item ->
                    CartItemRow(item = item, viewModel = viewModel)
                }
            }

            // Calculation panel
            val subtotal = cartItems.sumOf { it.price * it.quantity }
            val tax = subtotal * 0.08
            val freeShippingThreshold = 100.0
            val shipping = if (subtotal >= freeShippingThreshold) 0.0 else 9.99
            val total = subtotal + tax + shipping

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, BorderColor, RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = CardBackground),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Free shipping indicator progress bar
                    if (subtotal < freeShippingThreshold) {
                        val needed = freeShippingThreshold - subtotal
                        Text(
                            text = "Spend $${String.format("%.2f", needed)} more for FREE SHIPPING! 📦",
                            color = AccentGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    } else {
                        Text(
                            text = "Congrats, you qualified for FREE SHIPPING! 🥳📦",
                            color = ButtonGreen,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Subtotal", color = LightGrayText, fontSize = 13.sp)
                        Text("$${String.format("%.2f", subtotal)}", color = Color.White, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Tax (8%)", color = LightGrayText, fontSize = 13.sp)
                        Text("$${String.format("%.2f", tax)}", color = Color.White, fontSize = 13.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Shipping", color = LightGrayText, fontSize = 13.sp)
                        Text(
                            text = if (shipping == 0.0) "FREE" else "$${String.format("%.2f", shipping)}",
                            color = if (shipping == 0.0) ButtonGreen else Color.White,
                            fontSize = 13.sp,
                            fontWeight = if (shipping == 0.0) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(BorderColor)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Total Amount", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                        Text(
                            text = "$${String.format("%.2f", total)}",
                            color = AccentGold,
                            fontWeight = FontWeight.Black,
                            fontSize = 19.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("checkout_btn")
                            .height(46.dp),
                        onClick = onCheckout,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ButtonGreen,
                            contentColor = Color(0xFF381E72)
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Checkout Securely ➔", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun CartItemRow(
    item: com.example.data.model.CartItem,
    viewModel: ShopViewModel
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderColor, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BorderColor),
                contentAlignment = Alignment.Center
            ) {
                Text(text = item.image, fontSize = 26.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.category,
                    color = LightGrayText,
                    fontSize = 11.sp
                )
                Text(
                    text = "$${item.price}",
                    color = AccentGold,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // Simple increment decrement count
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                IconButton(
                    modifier = Modifier
                        .size(28.dp)
                        .background(BorderColor, CircleShape),
                    onClick = { viewModel.updateCartQuantity(item.productId, item.quantity - 1) }
                ) {
                    Text("-", color = Color.White, fontWeight = FontWeight.Black, fontSize = 16.sp)
                }

                Text(
                    text = item.quantity.toString(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    modifier = Modifier.padding(horizontal = 6.dp)
                )

                IconButton(
                    modifier = Modifier
                        .size(28.dp)
                        .background(BorderColor, CircleShape),
                    onClick = {
                        if (item.quantity < item.stock) {
                            viewModel.updateCartQuantity(item.productId, item.quantity + 1)
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                IconButton(
                    onClick = { viewModel.removeFromCart(item.productId) }
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete",
                        tint = Color.Red,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun FavoritesTab(
    viewModel: ShopViewModel,
    favoriteItems: List<com.example.data.model.FavoriteItem>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "Your Wishlist",
            fontSize = 28.sp,
            fontWeight = FontWeight.Black,
            color = Color.White,
            letterSpacing = (-0.5).sp
        )
        Text(
            text = "${favoriteItems.size} absolute favorites",
            fontSize = 13.sp,
            color = LightGrayText
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (favoriteItems.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "💖", fontSize = 64.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Your Wishlist is empty",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Save products you love to keep track of them!",
                        color = LightGrayText,
                        fontSize = 14.sp
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(favoriteItems, key = { it.productId }) { item ->
                    FavoriteItemRow(item = item, viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun FavoriteItemRow(
    item: com.example.data.model.FavoriteItem,
    viewModel: ShopViewModel
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, BorderColor, RoundedCornerShape(12.dp)),
        colors = CardDefaults.cardColors(containerColor = CardBackground),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(BorderColor),
                contentAlignment = Alignment.Center
            ) {
                Text(text = item.image, fontSize = 26.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.name,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = item.category,
                    color = LightGrayText,
                    fontSize = 11.sp
                )
                Text(
                    text = "$${item.price}",
                    color = AccentGold,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 13.sp,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }

            // Quick actions
            IconButton(
                onClick = {
                    val originalProduct = Product.SAMPLE_PRODUCTS.find { it.id == item.productId }
                    if (originalProduct != null) {
                        viewModel.toggleFavorite(originalProduct)
                    }
                }
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Unfavorite",
                    tint = Color.Red,
                    modifier = Modifier.size(24.dp)
                )
            }

            Button(
                onClick = {
                    val originalProduct = Product.SAMPLE_PRODUCTS.find { it.id == item.productId }
                    if (originalProduct != null) {
                        viewModel.addToCart(originalProduct, 1)
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = ButtonGreen,
                    contentColor = Color(0xFF381E72)
                ),
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text("+ Cart", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun AssistantTab(viewModel: ShopViewModel) {
    val chatHistory by viewModel.chatHistory.collectAsStateWithLifecycle()
    val chatState by viewModel.chatState.collectAsStateWithLifecycle()
    var inputMessage by remember { mutableStateOf("") }
    val focusManager = LocalFocusManager.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "AI Shopping Helper",
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                letterSpacing = (-0.5).sp
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(text = "✨", fontSize = 24.sp)
        }
        Text(
            text = "Powered by Gemini for product queries",
            fontSize = 13.sp,
            color = LightGrayText
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Chats lists
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(chatHistory) { msg ->
                ChatBubble(msg = msg)
            }

            if (chatState is ChatState.Loading) {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp),
                        horizontalArrangement = Arrangement.Start,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            color = AccentGold,
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "AI is drafting a recommendation...",
                            color = LightGrayText,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }

        // Quick Suggestion Chips
        val suggestions = listOf("Best electronics?", "Recommend sneakers", "Under $50 gifts")
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            suggestions.forEach { suggest ->
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(32.dp))
                        .background(CardBackground)
                        .border(1.dp, BorderColor, RoundedCornerShape(32.dp))
                        .clickable { viewModel.sendChatMessage(suggest) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(suggest, color = IceBlue, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Message input bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 12.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(CardBackground)
                .border(1.dp, BorderColor, RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (inputMessage.isEmpty()) {
                    Text(
                        text = "Ask about products, features, or prices...",
                        color = LightGrayText,
                        fontSize = 14.sp
                    )
                }
                BasicTextField(
                    value = inputMessage,
                    onValueChange = { inputMessage = it },
                    textStyle = TextStyle(
                        color = Color.White,
                        fontSize = 14.sp,
                        fontFamily = FontFamily.Default
                    ),
                    cursorBrush = SolidColor(AccentGold),
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Send
                    ),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (inputMessage.isNotBlank()) {
                                viewModel.sendChatMessage(inputMessage)
                                inputMessage = ""
                                focusManager.clearFocus()
                            }
                        }
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            IconButton(
                onClick = {
                    if (inputMessage.isNotBlank()) {
                        viewModel.sendChatMessage(inputMessage)
                        inputMessage = ""
                        focusManager.clearFocus()
                    }
                },
                modifier = Modifier.size(24.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Send,
                    contentDescription = "Send",
                    tint = AccentGold
                )
            }
        }
    }
}

@Composable
fun ChatBubble(msg: ChatMessage) {
    val isUser = msg.sender == "user"
    val bubbleColor = if (isUser) PurpleHighlight else CardBackground
    val align = if (isUser) Alignment.End else Alignment.Start

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = align
    ) {
        Box(
            modifier = Modifier
                .clip(
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isUser) 16.dp else 2.dp,
                        bottomEnd = if (isUser) 2.dp else 16.dp
                    )
                )
                .background(bubbleColor)
                .border(
                    width = 1.dp,
                    color = if (msg.isError) Color.Red else BorderColor,
                    shape = RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (isUser) 16.dp else 2.dp,
                        bottomEnd = if (isUser) 2.dp else 16.dp
                    )
                )
                .padding(12.dp)
                .widthIn(max = 280.dp)
        ) {
            Text(
                text = msg.text,
                color = if (msg.isError) Color.Red else Color.White,
                fontSize = 14.sp,
                lineHeight = 20.sp
            )
        }
        Text(
            text = if (isUser) "You" else "Shop Assistant",
            fontSize = 10.sp,
            color = LightGrayText,
            modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp)
        )
    }
}

@Composable
fun ProductDetailModal(
    product: Product,
    viewModel: ShopViewModel,
    isFavorite: Boolean,
    onClose: () -> Unit
) {
    var detailsCount by remember { mutableStateOf(1) }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(DarkBackgroundStart)
                .border(1.dp, BorderColor, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)),
            color = DarkBackgroundStart
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp)
            ) {
                // Header closing handles
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(BorderColor)
                            .clickable { onClose() }
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("➔ Close", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }

                    IconButton(
                        onClick = { viewModel.toggleFavorite(product) }
                    ) {
                        Icon(
                            imageVector = if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite Toggle",
                            tint = if (isFavorite) Color.Red else Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Product image backdrop sphere
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardBackground)
                        .border(1.dp, BorderColor, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = product.image, fontSize = 80.sp)
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Metadata details
                Text(
                    text = product.name,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black,
                    color = Color.White
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = product.category,
                        color = LightGrayText,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "⭐", fontSize = 14.sp)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${product.rating} (${product.reviews} reviews)",
                            fontSize = 14.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "$${product.price}",
                    color = AccentGold,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Description
                Text(
                    text = "Description",
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 14.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                LazyColumn(
                    modifier = Modifier.weight(1f)
                ) {
                    item {
                        Text(
                            text = product.description,
                            color = IceBlue,
                            fontSize = 14.sp,
                            lineHeight = 22.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Stock indicator
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val stockColor = if (product.stock > 10) ButtonGreen else Color.Red
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .background(stockColor, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "In Stock (${product.stock} available)",
                        fontSize = 13.sp,
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Picker and CTA Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            modifier = Modifier
                                .size(36.dp)
                                .background(BorderColor, CircleShape),
                            onClick = { if (detailsCount > 1) detailsCount-- }
                        ) {
                            Text("-", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }

                        Text(
                            text = detailsCount.toString(),
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(horizontal = 8.dp)
                        )

                        IconButton(
                            modifier = Modifier
                                .size(36.dp)
                                .background(BorderColor, CircleShape),
                            onClick = { if (detailsCount < product.stock) detailsCount++ }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = "Add",
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }

                    Button(
                        modifier = Modifier
                            .height(48.dp)
                            .weight(1f)
                            .padding(start = 16.dp),
                        onClick = {
                            viewModel.addToCart(product, detailsCount)
                            onClose()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ButtonGreen,
                            contentColor = Color(0xFF381E72)
                        )
                    ) {
                        Text("Add to Cart - $${String.format("%.2f", product.price * detailsCount)}", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun CheckoutDialog(
    cartItems: List<com.example.data.model.CartItem>,
    onDismiss: () -> Unit,
    onComplete: () -> Unit
) {
    var step by remember { mutableStateOf(1) }
    var address by remember { mutableStateOf("") }
    var cardNumber by remember { mutableStateOf("") }
    var cardName by remember { mutableStateOf("") }

    val subtotal = cartItems.sumOf { it.price * it.quantity }
    val tax = subtotal * 0.08
    val shipping = if (subtotal >= 100.0) 0.0 else 9.99
    val finalAmount = subtotal + tax + shipping

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(dismissOnBackPress = true, dismissOnClickOutside = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .border(1.dp, BorderColor, RoundedCornerShape(24.dp)),
            colors = CardDefaults.cardColors(containerColor = CardBackground),
            shape = RoundedCornerShape(24.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (step < 3) {
                    // Title Progress indicator
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Checkout Order",
                            fontWeight = FontWeight.Black,
                            fontSize = 18.sp,
                            color = Color.White
                        )
                        Text(
                            text = "Step $step of 2",
                            fontSize = 12.sp,
                            color = AccentGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                when (step) {
                    1 -> {
                        // Step 1: Delivery Details
                        Text(
                            text = "Where should we deliver?",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        CustomFormInput(
                            value = address,
                            onValueChange = { address = it },
                            placeholder = "Enter full delivery address"
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Standard Ground Shipping", color = LightGrayText, fontSize = 13.sp)
                            Text(if (shipping == 0.0) "FREE" else "$${shipping}", color = Color.White, fontSize = 13.sp)
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Button(
                                onClick = onDismiss,
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.White)
                            ) {
                                Text("Cancel")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { if (address.isNotBlank()) step = 2 },
                                enabled = address.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ButtonGreen,
                                    contentColor = Color(0xFF381E72)
                                )
                            ) {
                                Text("Next: Payment", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    2 -> {
                        // Step 2: Payment Simulation
                        Text(
                            text = "Simulated Card Details",
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        CustomFormInput(
                            value = cardNumber,
                            onValueChange = { cardNumber = it },
                            placeholder = "16-digit card number"
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        CustomFormInput(
                            value = cardName,
                            onValueChange = { cardName = it },
                            placeholder = "Cardholder's full name"
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Due Now:", color = LightGrayText, fontSize = 13.sp)
                            Text("$${String.format("%.2f", finalAmount)}", color = AccentGold, fontWeight = FontWeight.Black, fontSize = 18.sp)
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Button(
                                onClick = { step = 1 },
                                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent, contentColor = Color.White)
                            ) {
                                Text("Back")
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Button(
                                onClick = { if (cardNumber.isNotBlank() && cardName.isNotBlank()) step = 3 },
                                enabled = cardNumber.isNotBlank() && cardName.isNotBlank(),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = ButtonGreen,
                                    contentColor = Color(0xFF381E72)
                                )
                            ) {
                                Text("Authorize Charge", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    3 -> {
                        // Success Order Confirmation page
                        Text(text = "🎉", fontSize = 64.sp, textAlign = TextAlign.Center)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Order Placed Successfully!",
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            color = Color.White,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "We have received your payment and will dispatch your package to: $address shortly. Transaction Simulated.",
                            fontSize = 13.sp,
                            color = LightGrayText,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = onComplete,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ButtonGreen,
                                contentColor = Color(0xFF381E72)
                            )
                        ) {
                            Text("Awesome! Return to Shop", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomFormInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(BorderColor)
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.CenterStart
        ) {
            if (value.isEmpty()) {
                Text(
                    text = placeholder,
                    color = LightGrayText,
                    fontSize = 14.sp
                )
            }
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = TextStyle(
                    color = Color.White,
                    fontSize = 14.sp,
                    fontFamily = FontFamily.Default
                ),
                cursorBrush = SolidColor(AccentGold),
                maxLines = 1,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
