package com.intecshop.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.intecshop.app.data.model.*
import com.intecshop.app.data.repository.ShopRepository
import com.intecshop.app.data.repository.userMessage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

data class ShopState(
    val initialized: Boolean = false,
    val loading: Boolean = false,
    val user: User? = null,
    val categories: List<Category> = emptyList(),
    val products: List<Product> = emptyList(),
    val cart: CartResponse? = null,
    val orders: List<Order> = emptyList(),
    val selectedProduct: Product? = null,
    val selectedOrder: Order? = null,
    val payment: Payment? = null,
    val selectedCategoryId: Long? = null,
    val searchQuery: String = "",
    val error: String? = null,
    val notice: String? = null
) {
    val isAuthenticated: Boolean get() = user != null
}

class ShopViewModel(private val repository: ShopRepository) : ViewModel() {
    private val _state = MutableStateFlow(ShopState())
    val state: StateFlow<ShopState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            try {
                if (!repository.token().isNullOrBlank()) {
                    _state.update { it.copy(loading = true) }
                    val user = repository.user()
                    _state.update { it.copy(user = user) }
                }
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (error is HttpException && error.code() == 401) repository.clearToken()
                _state.update { it.copy(error = error.userMessage()) }
            } finally {
                _state.update { it.copy(initialized = true, loading = false) }
            }
        }
    }

    fun dismissMessages() = _state.update { it.copy(error = null, notice = null) }
    fun showError(message: String) = _state.update { it.copy(error = message) }

    fun login(email: String, password: String, onSuccess: () -> Unit) = action {
        val result = repository.login(LoginRequest(email.trim(), password))
        repository.saveToken(result.token)
        _state.update { it.copy(user = result.user, notice = "Connexion réussie.") }
        onSuccess()
    }

    fun register(
        nom: String,
        prenom: String,
        email: String,
        password: String,
        telephone: String,
        adresse: String,
        onSuccess: () -> Unit
    ) = action {
        val result = repository.register(
            RegisterRequest(nom.trim(), prenom.trim(), email.trim(), password,
                telephone.trim().ifBlank { null }, adresse.trim().ifBlank { null })
        )
        repository.saveToken(result.token)
        _state.update { it.copy(user = result.user, notice = "Compte créé avec succès.") }
        onSuccess()
    }

    fun loadHome() = action {
        coroutineScope {
            val categoriesRequest = async { repository.categories() }
            val productsRequest = async { repository.products() }
            val categories = categoriesRequest.await()
            val products = productsRequest.await()
            _state.update { it.copy(categories = categories, products = products) }
        }
    }

    fun searchProducts(search: String, categoryId: Long? = _state.value.selectedCategoryId) {
        _state.update { it.copy(searchQuery = search) }
        action {
            val products = repository.products(search.trim().ifBlank { null }, categoryId)
            _state.update { it.copy(products = products) }
        }
    }

    fun loadProducts() = action {
        val current = _state.value
        val products = repository.products(current.searchQuery.trim().ifBlank { null }, current.selectedCategoryId)
        _state.update { it.copy(products = products) }
    }

    fun selectCategory(categoryId: Long?, search: String = "") {
        _state.update { it.copy(selectedCategoryId = categoryId, searchQuery = search) }
        action {
            val products = repository.products(search.trim().ifBlank { null }, categoryId)
            _state.update { it.copy(products = products) }
        }
    }

    fun loadCategories() = action {
        val categories = repository.categories()
        _state.update { it.copy(categories = categories) }
    }

    fun loadProduct(id: Long) = action {
        _state.update { it.copy(selectedProduct = null) }
        val product = repository.product(id)
        _state.update { it.copy(selectedProduct = product) }
    }

    fun addToCart(productId: Long, quantity: Int = 1) = action {
        val cart = repository.addToCart(productId, quantity)
        _state.update { it.copy(cart = cart, notice = "Produit ajouté au panier.") }
    }

    fun loadCart() = action {
        val cart = repository.cart()
        _state.update { it.copy(cart = cart) }
    }

    fun updateCartLine(lineId: Long, quantity: Int) = action {
        val cart = repository.updateCart(lineId, quantity)
        _state.update { it.copy(cart = cart) }
    }

    fun removeCartLine(lineId: Long) = action {
        val cart = repository.removeCart(lineId)
        _state.update { it.copy(cart = cart, notice = "Article supprimé.") }
    }

    fun clearCart() = action {
        val cart = repository.clearCart()
        _state.update { it.copy(cart = cart, notice = "Panier vidé.") }
    }

    fun loadOrders() = action {
        val orders = repository.orders()
        _state.update { it.copy(orders = orders) }
    }

    fun loadOrder(id: Long) = action {
        _state.update { it.copy(selectedOrder = null, payment = null) }
        val order = repository.order(id)
        val payment = repository.payment(id)
        _state.update { it.copy(selectedOrder = order, payment = payment) }
    }

    fun checkout(address: String, onSuccess: (Long) -> Unit) = action {
        val order = repository.createOrder(address.trim())
        _state.update { it.copy(selectedOrder = order, notice = "Commande créée.") }
        onSuccess(order.id)
    }

    fun cancelOrder(id: Long) = action {
        val order = repository.cancelOrder(id)
        _state.update {
            it.copy(selectedOrder = order, notice = "Commande annulée.", orders =
                it.orders.map { existing -> if (existing.id == id) order else existing })
        }
    }

    fun createPayment(id: Long, mode: String, reference: String?, onSuccess: () -> Unit) = action {
        val payment = repository.createPayment(id, mode, reference?.trim()?.ifBlank { null })
        val order = repository.order(id)
        _state.update {
            it.copy(selectedOrder = order, payment = payment, notice = "Demande de paiement enregistrée en attente.")
        }
        onSuccess()
    }

    fun updateProfile(nom: String, telephone: String, adresse: String) = action {
        val updatedUser = repository.updateProfile(
            UpdateProfileRequest(nom.trim(), telephone.trim().ifBlank { null }, adresse.trim().ifBlank { null })
        )
        _state.update { it.copy(user = updatedUser, notice = "Profil mis à jour.") }
    }

    fun changePassword(oldPassword: String, newPassword: String) = action {
        val response = repository.changePassword(ChangePasswordRequest(oldPassword, newPassword))
        _state.update { it.copy(notice = response.message ?: "Mot de passe modifié.") }
    }

    fun logout(onComplete: () -> Unit = {}) = action {
        try {
            repository.logout()
        } finally {
            repository.clearToken()
            _state.update { ShopState(initialized = true, notice = "Déconnexion effectuée.") }
            onComplete()
        }
    }

    private fun action(block: suspend () -> Unit) {
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = null, notice = null) }
            try {
                block()
            } catch (error: CancellationException) {
                throw error
            } catch (error: Exception) {
                if (error is HttpException && error.code() == 401 && _state.value.isAuthenticated) {
                    repository.clearToken()
                    _state.update { it.copy(user = null) }
                }
                _state.update { it.copy(error = error.userMessage()) }
            } finally {
                _state.update { it.copy(loading = false) }
            }
        }
    }
}
