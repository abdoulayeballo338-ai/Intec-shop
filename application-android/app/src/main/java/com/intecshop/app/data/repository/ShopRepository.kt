package com.intecshop.app.data.repository

import com.google.gson.JsonParser
import com.intecshop.app.data.model.*
import com.intecshop.app.data.remote.ApiService
import com.intecshop.app.data.remote.TokenStore
import retrofit2.HttpException
import java.io.IOException

class ShopRepository(
    private val api: ApiService,
    private val tokenStore: TokenStore
) {
    suspend fun token(): String? = tokenStore.getToken()
    suspend fun saveToken(token: String) = tokenStore.saveToken(token)
    suspend fun clearToken() = tokenStore.clear()
    suspend fun ping() = api.ping()
    suspend fun login(request: LoginRequest) = api.login(request)
    suspend fun register(request: RegisterRequest) = api.register(request)
    suspend fun user() = api.currentUser()
    suspend fun logout() = api.logout()
    suspend fun categories() = api.categories()
    suspend fun products(search: String? = null, categoryId: Long? = null) = api.products(search, categoryId)
    suspend fun product(id: Long) = api.product(id)
    suspend fun cart() = api.cart()
    suspend fun addToCart(productId: Long, quantity: Int) = api.addToCart(AddCartRequest(productId, quantity))
    suspend fun updateCart(lineId: Long, quantity: Int) = api.updateCartLine(lineId, QuantityRequest(quantity))
    suspend fun removeCart(lineId: Long) = api.removeCartLine(lineId)
    suspend fun clearCart() = api.clearCart()
    suspend fun orders() = api.orders()
    suspend fun createOrder(address: String) = api.createOrder(CreateOrderRequest(address))
    suspend fun order(id: Long) = api.order(id)
    suspend fun cancelOrder(id: Long) = api.cancelOrder(id)
    suspend fun createPayment(id: Long, mode: String, reference: String?) =
        api.createPayment(id, CreatePaymentRequest(mode, reference))

    suspend fun payment(id: Long): Payment? {
        val response = api.payment(id)
        if (response.code() == 404 || response.code() == 204) return null
        if (!response.isSuccessful) throw HttpException(response)
        return response.body()
    }

    suspend fun updateProfile(request: UpdateProfileRequest) = api.updateProfile(request)
    suspend fun changePassword(request: ChangePasswordRequest) = api.changePassword(request)
}

fun Throwable.userMessage(): String = when (this) {
    is HttpException -> {
        val body = response()?.errorBody()?.string()
        val backendMessage = try {
            body?.let { JsonParser.parseString(it).asJsonObject.get("message")?.asString }
        } catch (_: Exception) {
            null
        }
        when (code()) {
            401 -> backendMessage ?: "Session expirée ou identifiants incorrects."
            422 -> backendMessage ?: "Les informations envoyées ne sont pas valides."
            404 -> backendMessage ?: "Cette information est introuvable."
            else -> backendMessage ?: "Erreur du serveur (${code()})."
        }
    }
    is IOException -> "Impossible de joindre le serveur. Vérifiez l’adresse de l’API et votre connexion."
    else -> message ?: "Une erreur inattendue est survenue."
}
