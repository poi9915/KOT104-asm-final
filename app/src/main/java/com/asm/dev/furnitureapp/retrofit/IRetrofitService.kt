package com.asm.dev.furnitureapp.retrofit

import com.asm.dev.furnitureapp.models.Cart
import com.asm.dev.furnitureapp.models.Product
import com.asm.dev.furnitureapp.models.User
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface IRetrofitService {
    @GET("products")
    suspend fun getProducts(): List<Product>

    @GET("products/{id}")
    suspend fun getProductById(@Path("id") id: String): Product

    @GET("users")
    suspend fun getUsers(): List<User>

    @GET("users")
    suspend fun checkLogin(@Query("email") email: String, @Query("password") password: String): List<User>

    @POST("users")
    suspend fun registerUser(@Body user: User): User

    @GET("carts")
    suspend fun getCarts(@Query("userId") userId: Int): List<Cart>

    // Dùng PUT để cập nhật toàn bộ object giỏ hàng
    @PUT("carts/{id}")
    suspend fun updateCart(@Path("id") id: String, @Body cart: Cart): Cart
}
