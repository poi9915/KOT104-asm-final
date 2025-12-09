package com.asm.dev.furnitureapp.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.asm.dev.furnitureapp.models.Cart
import com.asm.dev.furnitureapp.models.CartItem
import com.asm.dev.furnitureapp.models.CartProduct
import com.asm.dev.furnitureapp.models.Product
import com.asm.dev.furnitureapp.retrofit.RetrofitService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CartViewModel : ViewModel() {
    private val retrofitService = RetrofitService.service

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    private val _totalPrice = MutableStateFlow(0.0)
    val totalPrice: StateFlow<Double> = _totalPrice.asStateFlow()

    private val _cartState = MutableStateFlow<CartState>(CartState.Idle)
    val cartState: StateFlow<CartState> = _cartState.asStateFlow()
    
    // Store current cart object to update later
    private var currentCart: Cart? = null
    
    // Hardcoded userId = 1 for demo. Should be dynamic.
    private val currentUserId = 1

    init {
        fetchCart(currentUserId)
    }

    fun fetchCart(userId: Int) {
        viewModelScope.launch {
            _cartState.value = CartState.Loading
            try {
                val cart = getCartFromApi(userId)
                if (cart != null) {
                    currentCart = cart
                    updateCartItemsState(cart)
                    _cartState.value = CartState.Success
                } else {
                    // Handle empty/new cart
                    _cartItems.value = emptyList()
                    _totalPrice.value = 0.0
                    _cartState.value = CartState.Success
                }
            } catch (e: Exception) {
                _cartState.value = CartState.Error(e.message ?: "Failed to load cart")
            }
        }
    }

    private suspend fun getCartFromApi(userId: Int): Cart? {
        val carts = retrofitService.getCarts(userId)
        return carts.firstOrNull()
    }

    private suspend fun updateCartItemsState(cart: Cart) {
        try {
            val allProducts = retrofitService.getProducts()
            val mappedItems = cart.products.mapNotNull { cartProduct ->
                val product = allProducts.find { it.id == cartProduct.productId }
                if (product != null) {
                    CartItem(product = product, quantity = cartProduct.quantity)
                } else {
                    null
                }
            }
            _cartItems.value = mappedItems
            calculateTotal(mappedItems)
        } catch (e: Exception) {
            // Handle error fetching products
        }
    }

    fun addToCart(product: Product, quantity: Int = 1) {
        viewModelScope.launch {
            try {
                var cart = currentCart
                // Ensure we have the cart loaded
                if (cart == null) {
                    cart = getCartFromApi(currentUserId)
                    if (cart == null) {
                        // Logic to create new cart if it doesn't exist could go here
                        return@launch
                    }
                    currentCart = cart
                }
                
                // Now we definitely have a cart
                val existingProducts = cart!!.products.toMutableList()
                val existingItemIndex = existingProducts.indexOfFirst { it.productId == product.id }

                if (existingItemIndex != -1) {
                    // Update quantity
                    val existingItem = existingProducts[existingItemIndex]
                    existingProducts[existingItemIndex] = existingItem.copy(quantity = existingItem.quantity + quantity)
                } else {
                    // Add new item
                    existingProducts.add(CartProduct(productId = product.id, quantity = quantity))
                }

                // Update cart on server
                val updatedCart = cart.copy(products = existingProducts)
                val responseCart = retrofitService.updateCart(updatedCart.id, updatedCart)
                
                // Refresh local state
                currentCart = responseCart
                updateCartItemsState(responseCart)
                
            } catch (e: Exception) {
                _cartState.value = CartState.Error(e.message ?: "Failed to add to cart")
            }
        }
    }

    private fun calculateTotal(items: List<CartItem>) {
        val total = items.sumOf { it.product.price * it.quantity }
        _totalPrice.value = total
    }
}

sealed class CartState {
    object Idle : CartState()
    object Loading : CartState()
    object Success : CartState()
    data class Error(val message: String) : CartState()
}
