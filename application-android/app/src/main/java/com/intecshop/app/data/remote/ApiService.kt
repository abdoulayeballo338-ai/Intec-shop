package com.intecshop.app.data.remote

import com.intecshop.app.data.model.*
import retrofit2.Response
import retrofit2.http.*

interface ApiService {
    @GET("ping") suspend fun ping(): MessageResponse
    @POST("register") suspend fun register(@Body request: RegisterRequest): AuthResponse
    @POST("login") suspend fun login(@Body request: LoginRequest): AuthResponse
    @POST("logout") suspend fun logout(): MessageResponse
    @GET("user") suspend fun currentUser(): User

    @GET("categories") suspend fun categories(): List<Category>
    @GET("categories/{id}") suspend fun category(@Path("id") id: Long): Category
    @GET("produits") suspend fun products(
        @Query("recherche") search: String? = null,
        @Query("categorie_id") categoryId: Long? = null
    ): List<Product>
    @GET("produits/{id}") suspend fun product(@Path("id") id: Long): Product

    @GET("panier") suspend fun cart(): CartResponse
    @POST("panier/ajouter") suspend fun addToCart(@Body request: AddCartRequest): CartResponse
    @PUT("panier/lignes/{id}") suspend fun updateCartLine(
        @Path("id") lineId: Long,
        @Body request: QuantityRequest
    ): CartResponse
    @DELETE("panier/lignes/{id}") suspend fun removeCartLine(@Path("id") lineId: Long): CartResponse
    @DELETE("panier") suspend fun clearCart(): CartResponse

    @GET("commandes") suspend fun orders(): List<Order>
    @POST("commandes") suspend fun createOrder(@Body request: CreateOrderRequest): Order
    @GET("commandes/{id}") suspend fun order(@Path("id") orderId: Long): Order
    @POST("commandes/{id}/annuler") suspend fun cancelOrder(@Path("id") orderId: Long): Order
    @POST("commandes/{id}/paiement") suspend fun createPayment(
        @Path("id") orderId: Long,
        @Body request: CreatePaymentRequest
    ): Payment
    @GET("commandes/{id}/paiement") suspend fun payment(@Path("id") orderId: Long): Response<Payment>

    @PUT("profil") suspend fun updateProfile(@Body request: UpdateProfileRequest): User
    @PUT("profil/mot-de-passe") suspend fun changePassword(@Body request: ChangePasswordRequest): MessageResponse
}
