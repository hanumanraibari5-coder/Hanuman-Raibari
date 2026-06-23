package com.example.data.repository

import com.example.data.db.CartDao
import com.example.data.db.FavoriteDao
import com.example.data.model.CartItem
import com.example.data.model.FavoriteItem
import com.example.data.model.Product
import kotlinx.coroutines.flow.Flow

class ShopRepository(
    private val cartDao: CartDao,
    private val favoriteDao: FavoriteDao
) {
    val allProducts: List<Product> = Product.SAMPLE_PRODUCTS

    val cartItems: Flow<List<CartItem>> = cartDao.getCartItems()
    val favoriteItems: Flow<List<FavoriteItem>> = favoriteDao.getFavoriteItems()

    suspend fun addToCart(product: Product, quantity: Int = 1) {
        val cartItem = CartItem(
            productId = product.id,
            name = product.name,
            price = product.price,
            category = product.category,
            image = product.image,
            quantity = quantity,
            stock = product.stock
        )
        cartDao.insertCartItem(cartItem)
    }

    suspend fun updateCartQuantity(productId: Int, quantity: Int) {
        if (quantity <= 0) {
            cartDao.deleteCartItem(productId)
        } else {
            val product = allProducts.find { it.id == productId } ?: return
            val cartItem = CartItem(
                productId = product.id,
                name = product.name,
                price = product.price,
                category = product.category,
                image = product.image,
                quantity = quantity,
                stock = product.stock
            )
            cartDao.insertCartItem(cartItem)
        }
    }

    suspend fun removeFromCart(productId: Int) {
        cartDao.deleteCartItem(productId)
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }

    suspend fun toggleFavorite(product: Product) {
        val exists = favoriteDao.isFavoriteState(product.id)
        if (exists) {
            favoriteDao.deleteFavoriteItem(product.id)
        } else {
            val favoriteItem = FavoriteItem(
                productId = product.id,
                name = product.name,
                price = product.price,
                category = product.category,
                image = product.image
            )
            favoriteDao.insertFavoriteItem(favoriteItem)
        }
    }
}
