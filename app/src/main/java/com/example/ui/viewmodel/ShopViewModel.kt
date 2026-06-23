package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.BuildConfig
import com.example.data.api.GeminiContent
import com.example.data.api.GeminiPart
import com.example.data.api.GeminiRequest
import com.example.data.api.RetrofitClient
import com.example.data.db.AppDatabase
import com.example.data.model.CartItem
import com.example.data.model.FavoriteItem
import com.example.data.model.Product
import com.example.data.repository.ShopRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class PriceSort {
    NONE, LOW_TO_HIGH, HIGH_TO_LOW
}

sealed interface ChatState {
    object Idle : ChatState
    object Loading : ChatState
    data class Success(val reply: String) : ChatState
    data class Error(val message: String) : ChatState
}

data class ChatMessage(
    val sender: String, // "user" or "assistant"
    val text: String,
    val isError: Boolean = false
)

class ShopViewModel(
    application: Application,
    private val repository: ShopRepository
) : AndroidViewModel(application) {

    // Filtering inputs
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow("All")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _priceSort = MutableStateFlow(PriceSort.NONE)
    val priceSort: StateFlow<PriceSort> = _priceSort.asStateFlow()

    // Cart and Wishlist from Room
    val cartItems: StateFlow<List<CartItem>> = repository.cartItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val favoriteItems: StateFlow<List<FavoriteItem>> = repository.favoriteItems
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    // Filtered products flow
    val filteredProducts: StateFlow<List<Product>> = combine(
        _searchQuery,
        _selectedCategory,
        _priceSort
    ) { query, category, sort ->
        var list = repository.allProducts

        if (category != "All") {
            list = list.filter { it.category.equals(category, ignoreCase = true) }
        }

        if (query.isNotEmpty()) {
            list = list.filter {
                it.name.contains(query, ignoreCase = true) ||
                        it.description.contains(query, ignoreCase = true) ||
                        it.category.contains(query, ignoreCase = true)
            }
        }

        when (sort) {
            PriceSort.LOW_TO_HIGH -> list = list.sortedBy { it.price }
            PriceSort.HIGH_TO_LOW -> list = list.sortedByDescending { it.price }
            PriceSort.NONE -> { /* keep default */ }
        }

        list
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = repository.allProducts
    )

    // Categories list based on products catalog
    val categories: List<String> = listOf("All") + repository.allProducts.map { it.category }.distinct()

    // Gemini Assistant chat flows
    private val _chatHistory = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage("assistant", "Hi! I am your Shop Assistant. Ask me anything about our products, or get recommendations! 🎁✨")
        )
    )
    val chatHistory: StateFlow<List<ChatMessage>> = _chatHistory.asStateFlow()

    private val _chatState = MutableStateFlow<ChatState>(ChatState.Idle)
    val chatState: StateFlow<ChatState> = _chatState.asStateFlow()

    // UI Interactive States
    private val _selectedProduct = MutableStateFlow<Product?>(null)
    val selectedProduct: StateFlow<Product?> = _selectedProduct.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setPriceSort(sort: PriceSort) {
        _priceSort.value = sort
    }

    fun selectProduct(product: Product?) {
        _selectedProduct.value = product
    }

    // Database updates via VM Scope
    fun toggleFavorite(product: Product) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.toggleFavorite(product)
        }
    }

    fun addToCart(product: Product, quantity: Int = 1) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.addToCart(product, quantity)
        }
    }

    fun updateCartQuantity(productId: Int, quantity: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateCartQuantity(productId, quantity)
        }
    }

    fun removeFromCart(productId: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.removeFromCart(productId)
        }
    }

    fun clearCart() {
        viewModelScope.launch(Dispatchers.IO) {
            repository.clearCart()
        }
    }

    // AI Call
    fun sendChatMessage(userInput: String) {
        if (userInput.isBlank()) return

        // Append user prompt to list
        val currentList = _chatHistory.value.toMutableList()
        currentList.add(ChatMessage("user", userInput))
        _chatHistory.value = currentList

        _chatState.value = ChatState.Loading

        viewModelScope.launch(Dispatchers.IO) {
            val systemInstructionsPrompt = "You are the ShopApp AI Assistant, a friendly mobile shopping helper. " +
                    "You have direct real-time view of our offline inventory. Below is our complete list of available products: " +
                    repository.allProducts.joinToString("\n") { p ->
                        "- ${p.image} ${p.name} [ID: ${p.id}]: category: ${p.category}, Price: \$${p.price}, Rating: ${p.rating} (${p.reviews} reviews). Description: ${p.description}. Current Stock: ${p.stock}."
                    } +
                    "\n\nRules for you:\n" +
                    "1. Focus strictly on these products when asked for recommendations or details. If a user asks for something we do not sell, politely reply that we do not carry it but suggest something similar from our inventory.\n" +
                    "2. Give helpful, informative, and inspiring descriptions with emojis, recommending pairs or highlights.\n" +
                    "3. Be concise and conversational, friendly to mobile shoppers."

            // Build payload containing the exact model instructions
            val sysContent = GeminiContent(parts = listOf(GeminiPart(text = systemInstructionsPrompt)))

            // Construct contents list using the conversation logs
            val contents = currentList.map { msg ->
                GeminiContent(parts = listOf(GeminiPart(text = msg.text)))
            }

            val request = GeminiRequest(
                contents = contents,
                systemInstruction = sysContent
            )

            val apiKey = BuildConfig.GEMINI_API_KEY

            try {
                if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
                    // Fallback simulated reply if API key is not configured securely
                    val simulatedReply = simulateFallbackReply(userInput, repository.allProducts)
                    _chatHistory.value = _chatHistory.value.toMutableList().apply {
                        add(ChatMessage("assistant", simulatedReply))
                    }
                    _chatState.value = ChatState.Success(simulatedReply)
                } else {
                    val response = RetrofitClient.service.generateContent(apiKey, request)
                    val textReply = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                        ?: "I couldn't generate a recommendation. Please try rephrasing!"
                    
                    _chatHistory.value = _chatHistory.value.toMutableList().apply {
                        add(ChatMessage("assistant", textReply))
                    }
                    _chatState.value = ChatState.Success(textReply)
                }
            } catch (e: Exception) {
                val errorMsg = "Sorry, I had trouble talking to the AI service. error: ${e.localizedMessage ?: e.message}"
                _chatHistory.value = _chatHistory.value.toMutableList().apply {
                    add(ChatMessage("assistant", errorMsg, isError = true))
                }
                _chatState.value = ChatState.Error(errorMsg)
            }
        }
    }

    private fun simulateFallbackReply(userInput: String, products: List<Product>): String {
        val query = userInput.lowercase()
        val foundProduct = products.find { query.contains(it.name.lowercase()) || query.contains(it.category.lowercase()) }
        return if (foundProduct != null) {
            "I highly recommend the **${foundProduct.name}** (${foundProduct.image})! It costs \$${foundProduct.price} with a fantastic rating of ${foundProduct.rating}⭐. ${foundProduct.description} Would you like to add it to your shopping cart? 🛍️✨"
        } else {
            "I see you're looking for recommendations! We have amazing options in our Store. Some popular items include our **Wireless Headphones** (🎧) for high quality sound, **Coffee Maker** (☕) for perfect morning brews, or **Running Shoes** (👟) for active comfort. Feel free to browse our full selection! 🎁⭐"
        }
    }
}

class ShopViewModelFactory(
    private val application: Application,
    private val repository: ShopRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ShopViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ShopViewModel(application, repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
