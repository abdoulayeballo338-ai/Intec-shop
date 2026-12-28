package com.intecshop.app.data.model

import com.google.gson.annotations.SerializedName

data class User(
    val id: Long,
    val nom: String,
    val prenom: String? = null,
    val email: String,
    val telephone: String? = null,
    val adresse: String? = null,
    val role: String? = null
)

data class AuthResponse(val token: String, val user: User)

data class Category(
    val id: Long,
    val nom: String,
    val description: String? = null,
    val image: String? = null,
    @SerializedName("produits_count") val produitsCount: Int? = null
)

data class Product(
    val id: Long,
    @SerializedName("categorie_id") val categorieId: Long,
    val reference: String? = null,
    val nom: String,
    val marque: String? = null,
    val description: String? = null,
    @SerializedName("caracteristiques_techniques") val caracteristiquesTechniques: String? = null,
    val caracteristiques: String? = null,
    val prix: Long,
    val stock: Int,
    val image: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null,
    val images: List<String>? = null,
    val categorie: Category? = null
)

data class CartLine(
    val id: Long,
    @SerializedName("produit_id") val productId: Long,
    val quantite: Int,
    val produit: Product
)

data class Cart(val id: Long? = null, val lignes: List<CartLine> = emptyList())
data class CartResponse(val panier: Cart, val total: Long)

data class OrderLine(
    val id: Long,
    val quantite: Int,
    @SerializedName("prix_unitaire") val prixUnitaire: Long,
    val produit: Product? = null
)

data class Order(
    val id: Long,
    val numero: String,
    @SerializedName("date_commande") val dateCommande: String? = null,
    @SerializedName("montant_total") val montantTotal: Long,
    @SerializedName("adresse_livraison") val adresseLivraison: String,
    val statut: String,
    val lignes: List<OrderLine> = emptyList()
)

data class Payment(
    val id: Long,
    @SerializedName("commande_id") val commandeId: Long,
    val mode: String? = null,
    val statut: String? = null,
    val montant: Long? = null,
    @SerializedName("reference_transaction") val referenceTransaction: String? = null,
    @SerializedName("date_paiement") val datePaiement: String? = null
)

data class MessageResponse(val message: String? = null)
data class AddCartRequest(@SerializedName("produit_id") val productId: Long, val quantite: Int)
data class QuantityRequest(val quantite: Int)
data class CreateOrderRequest(@SerializedName("adresse_livraison") val deliveryAddress: String)
data class CreatePaymentRequest(val mode: String, @SerializedName("reference_transaction") val reference: String?)
data class UpdateProfileRequest(val nom: String, val telephone: String?, val adresse: String?)
data class ChangePasswordRequest(
    @SerializedName("ancien_mot_de_passe") val oldPassword: String,
    @SerializedName("nouveau_mot_de_passe") val newPassword: String
)
data class RegisterRequest(
    val nom: String,
    val prenom: String,
    val email: String,
    val password: String,
    val telephone: String?,
    val adresse: String?
)
data class LoginRequest(val email: String, val password: String)
