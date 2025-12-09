package com.asm.dev.furnitureapp.ViewModels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.asm.dev.furnitureapp.models.Product
import com.asm.dev.furnitureapp.retrofit.RetrofitService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProductViewModel : ViewModel() {
    private val retrofitService = RetrofitService.service

    private val _products = MutableStateFlow<List<Product>>(emptyList())
    val products: StateFlow<List<Product>> = _products.asStateFlow()

    private val _productState = MutableStateFlow<ProductState>(ProductState.Idle)
    val productState: StateFlow<ProductState> = _productState.asStateFlow()
    
    // State for single product detail
    private val _selectedProduct = MutableStateFlow<Product?>(null)
    val selectedProduct: StateFlow<Product?> = _selectedProduct.asStateFlow()

    init {
        fetchProducts()
    }

    fun fetchProducts() {
        viewModelScope.launch {
            _productState.value = ProductState.Loading
            try {
                val productList = retrofitService.getProducts()
                _products.value = productList
                _productState.value = ProductState.Success(productList)
            } catch (e: Exception) {
                _productState.value = ProductState.Error(e.message ?: "Failed to fetch products")
            }
        }
    }

    fun getProductById(id: String) {
        viewModelScope.launch {
            _productState.value = ProductState.Loading
            try {
                val product = retrofitService.getProductById(id)
                _selectedProduct.value = product
                _productState.value = ProductState.Success(emptyList()) // Or create a separate state for detail
            } catch (e: Exception) {
                _productState.value = ProductState.Error(e.message ?: "Failed to fetch product detail")
            }
        }
    }
    
    fun clearSelectedProduct() {
        _selectedProduct.value = null
    }
}

sealed class ProductState {
    object Idle : ProductState()
    object Loading : ProductState()
    data class Success(val products: List<Product>) : ProductState()
    data class Error(val message: String) : ProductState()
}
