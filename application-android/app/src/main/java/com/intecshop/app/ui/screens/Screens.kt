package com.intecshop.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.intecshop.app.data.model.Order
import com.intecshop.app.data.model.Product
import com.intecshop.app.data.remote.ApiClient
import com.intecshop.app.ui.components.EmptyContent
import com.intecshop.app.ui.components.LoadingContent
import com.intecshop.app.ui.components.ProductCard
import com.intecshop.app.ui.components.formatPrice
import com.intecshop.app.viewmodel.ShopState
import com.intecshop.app.viewmodel.ShopViewModel

@Composable
fun LoginScreen(viewModel: ShopViewModel, onRegister: () -> Unit, onSuccess: () -> Unit) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    val state by viewModel.state.collectAsStateWithLifecycle()
    AuthLayout(title = "Bon retour !", subtitle = "Connectez-vous à INTEC-SHOP") {
        OutlinedTextField(email, { email = it }, label = { Text("Adresse e-mail") },
            modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(password, { password = it }, label = { Text("Mot de passe") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation())
        Button(
            onClick = {
                if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() || password.isBlank()) {
                    viewModel.showError("Saisissez une adresse e-mail valide et votre mot de passe.")
                } else viewModel.login(email, password, onSuccess)
            },
            enabled = !state.loading,
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (state.loading) "Connexion…" else "Se connecter") }
        TextButton(onClick = onRegister, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("Créer un compte")
        }
    }
}

@Composable
fun RegisterScreen(viewModel: ShopViewModel, onLogin: () -> Unit, onSuccess: () -> Unit) {
    var nom by rememberSaveable { mutableStateOf("") }
    var prenom by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var telephone by rememberSaveable { mutableStateOf("") }
    var adresse by rememberSaveable { mutableStateOf("") }
    val state by viewModel.state.collectAsStateWithLifecycle()
    AuthLayout(title = "Créer un compte", subtitle = "Rejoignez INTEC-SHOP") {
        OutlinedTextField(nom, { nom = it }, label = { Text("Nom") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(prenom, { prenom = it }, label = { Text("Prénom") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(email, { email = it }, label = { Text("Adresse e-mail") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(password, { password = it }, label = { Text("Mot de passe (6 caractères minimum)") },
            modifier = Modifier.fillMaxWidth(), singleLine = true, visualTransformation = PasswordVisualTransformation())
        OutlinedTextField(telephone, { telephone = it }, label = { Text("Téléphone (facultatif)") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(adresse, { adresse = it }, label = { Text("Adresse (facultatif)") }, modifier = Modifier.fillMaxWidth())
        Button(
            onClick = {
                if (nom.isBlank() || prenom.isBlank() ||
                    !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() || password.length < 6) {
                    viewModel.showError("Nom, prénom, e-mail et mot de passe d’au moins 6 caractères sont obligatoires.")
                } else viewModel.register(nom, prenom, email, password, telephone, adresse, onSuccess)
            },
            enabled = !state.loading,
            modifier = Modifier.fillMaxWidth()
        ) { Text(if (state.loading) "Création…" else "Créer mon compte") }
        TextButton(onClick = onLogin, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("J’ai déjà un compte")
        }
    }
}

@Composable
private fun AuthLayout(title: String, subtitle: String, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 38.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Text("INTEC-SHOP", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Black,
            color = MaterialTheme.colorScheme.primary)
        Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text(subtitle, color = MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.height(8.dp))
        content()
    }
}

@Composable
fun HomeScreen(state: ShopState, viewModel: ShopViewModel, onProduct: (Long) -> Unit, onCatalog: () -> Unit) {
    var search by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(Unit) { viewModel.loadHome() }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("INTEC-SHOP", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black,
                        color = MaterialTheme.colorScheme.primary)
                    Text("Bonjour ${state.user?.prenom ?: state.user?.nom ?: ""} 👋", color = MaterialTheme.colorScheme.secondary)
                }
            }
        }
        item {
            OutlinedTextField(
                value = search,
                onValueChange = { search = it },
                label = { Text("Rechercher un produit") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                trailingIcon = {
                    IconButton(onClick = { viewModel.searchProducts(search); onCatalog() }) {
                        Icon(Icons.Default.Search, contentDescription = "Rechercher")
                    }
                }
            )
        }
        item {
            Card(shape = RoundedCornerShape(22.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary)) {
                Column(Modifier.fillMaxWidth().padding(22.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("La technologie, au quotidien.", color = androidx.compose.ui.graphics.Color.White,
                        style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Text("Découvrez le catalogue électronique INTEC-SHOP.", color = androidx.compose.ui.graphics.Color.White)
                    Button(onClick = onCatalog) { Text("Explorer les produits") }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Catégories", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                TextButton(onClick = onCatalog) { Text("Tout voir") }
            }
            if (state.categories.isEmpty() && state.loading) LoadingContent()
            else if (state.categories.isEmpty()) EmptyContent("Aucune catégorie disponible.")
            else Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                state.categories.take(4).forEach { category ->
                    FilterChip(selected = state.selectedCategoryId == category.id,
                        onClick = { viewModel.selectCategory(category.id); onCatalog() }, label = { Text(category.nom) })
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("À découvrir", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                TextButton(onClick = onCatalog) { Text("Tout voir") }
            }
        }
        if (state.loading && state.products.isEmpty()) item { LoadingContent() }
        if (state.products.isEmpty() && !state.loading) item { EmptyContent("Le catalogue ne contient pas encore de produits.") }
        items(state.products.take(6), key = { it.id }) { product ->
            ProductListRow(product, onClick = { onProduct(product.id) }, onAdd = { viewModel.addToCart(product.id) })
        }
    }
}

@Composable
fun CatalogScreen(state: ShopState, viewModel: ShopViewModel, onProduct: (Long) -> Unit) {
    var search by rememberSaveable { mutableStateOf(state.searchQuery) }
    LaunchedEffect(Unit) {
        viewModel.loadCategories()
        viewModel.loadProducts()
    }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        OutlinedTextField(
            value = search, onValueChange = { search = it; viewModel.searchProducts(it, state.selectedCategoryId) },
            label = { Text("Rechercher un produit") }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
            singleLine = true, shape = RoundedCornerShape(16.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(vertical = 10.dp).horizontalScroll(rememberScrollState())) {
            FilterChip(selected = state.selectedCategoryId == null, onClick = { viewModel.selectCategory(null, search) }, label = { Text("Tout") })
            state.categories.forEach { category ->
                FilterChip(
                    selected = state.selectedCategoryId == category.id,
                    onClick = { viewModel.selectCategory(category.id, search) },
                    label = { Text(category.nom) }
                )
            }
        }
        if (state.products.isEmpty() && state.loading) LoadingContent(Modifier.weight(1f))
        else if (state.products.isEmpty()) EmptyContent("Aucun produit ne correspond à votre recherche.", Modifier.weight(1f))
        else LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 165.dp),
            modifier = Modifier.weight(1f),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(bottom = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            gridItems(state.products, key = { it.id }) { product ->
                ProductCard(product, onClick = { onProduct(product.id) }, onAdd = { viewModel.addToCart(product.id) })
            }
        }
    }
}

@Composable
fun ProductDetailScreen(state: ShopState, viewModel: ShopViewModel, id: Long, onBack: () -> Unit) {
    LaunchedEffect(id) { viewModel.loadProduct(id) }
    ScreenColumn(title = "Détail du produit", onBack = onBack) {
        val product = state.selectedProduct?.takeIf { it.id == id }
        if (product == null) {
            if (state.loading) LoadingContent() else EmptyContent("Produit indisponible.")
        } else {
            AsyncImage(
                model = ApiClient.imageUrl(product.imageUrl ?: product.image ?: product.images?.firstOrNull()),
                contentDescription = product.nom,
                modifier = Modifier.fillMaxWidth().height(250.dp)
            )
            Text(product.nom, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text(formatPrice(product.prix), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            Text("Marque : ${product.marque ?: "Non renseignée"}")
            Text(if (product.stock > 0) "Stock disponible : ${product.stock}" else "Rupture de stock")
            Text(product.description ?: "Aucune description disponible.")
            (product.caracteristiquesTechniques ?: product.caracteristiques)?.let { Text("Caractéristiques : $it") }
            Button(onClick = { viewModel.addToCart(product.id) }, enabled = product.stock > 0, modifier = Modifier.fillMaxWidth()) {
                Text("Ajouter au panier")
            }
        }
    }
}

@Composable
fun CartScreen(state: ShopState, viewModel: ShopViewModel, onOrder: (Long) -> Unit) {
    var address by rememberSaveable(state.user?.adresse) { mutableStateOf(state.user?.adresse.orEmpty()) }
    LaunchedEffect(Unit) { viewModel.loadCart() }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Text("Mon panier", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 14.dp))
        val lines = state.cart?.panier?.lignes.orEmpty()
        if (lines.isEmpty()) {
            if (state.loading) LoadingContent(Modifier.weight(1f))
            else EmptyContent("Votre panier est vide.", Modifier.weight(1f))
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(lines, key = { it.id }) { line ->
                    Card {
                        Row(Modifier.fillMaxWidth().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text(line.produit.nom, fontWeight = FontWeight.SemiBold)
                                Text(formatPrice(line.produit.prix))
                                Text("Stock : ${line.produit.stock}", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { if (line.quantite > 1) viewModel.updateCartLine(line.id, line.quantite - 1) }) {
                                Icon(Icons.Default.Remove, contentDescription = "Diminuer la quantité")
                            }
                            Text(line.quantite.toString())
                            IconButton(onClick = { viewModel.updateCartLine(line.id, line.quantite + 1) },
                                enabled = line.quantite < line.produit.stock) {
                                Icon(Icons.Default.Add, contentDescription = "Augmenter la quantité")
                            }
                            IconButton(onClick = { viewModel.removeCartLine(line.id) }) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "Supprimer")
                            }
                        }
                    }
                }
            }
            OutlinedTextField(address, { address = it }, label = { Text("Adresse de livraison") },
                modifier = Modifier.fillMaxWidth(), minLines = 2)
            Text("Total : ${formatPrice(state.cart?.total ?: 0L)}",
                modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.padding(bottom = 10.dp)) {
                OutlinedButton(onClick = viewModel::clearCart, modifier = Modifier.weight(1f)) { Text("Vider") }
                Button(
                    onClick = {
                        if (address.isBlank()) viewModel.showError("Saisissez une adresse de livraison.")
                        else viewModel.checkout(address) { orderId -> viewModel.loadCart(); onOrder(orderId) }
                    },
                    enabled = !state.loading,
                    modifier = Modifier.weight(1f)
                ) { Text("Commander") }
            }
        }
    }
}

@Composable
fun OrdersScreen(state: ShopState, viewModel: ShopViewModel, onOrder: (Long) -> Unit) {
    LaunchedEffect(Unit) { viewModel.loadOrders() }
    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Text("Mes commandes", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(vertical = 14.dp))
        when {
            state.loading && state.orders.isEmpty() -> LoadingContent(Modifier.weight(1f))
            state.orders.isEmpty() -> EmptyContent("Vous n’avez pas encore passé de commande.", Modifier.weight(1f))
            else -> LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(state.orders, key = { it.id }) { order ->
                    OrderCard(order, onClick = { onOrder(order.id) })
                }
            }
        }
    }
}

@Composable
fun OrderDetailScreen(state: ShopState, viewModel: ShopViewModel, id: Long, onBack: () -> Unit, onPayment: (Long) -> Unit) {
    LaunchedEffect(id) { viewModel.loadOrder(id) }
    ScreenColumn(title = "Commande", onBack = onBack) {
        val order = state.selectedOrder?.takeIf { it.id == id }
        if (order == null) {
            if (state.loading) LoadingContent() else EmptyContent("Commande introuvable.")
        } else {
            Text(order.numero, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            StatusLabel(order.statut)
            Text("Adresse de livraison : ${order.adresseLivraison}")
            Text("Total : ${formatPrice(order.montantTotal)}", fontWeight = FontWeight.Bold)
            Text("Articles", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            order.lignes.forEach { line ->
                Text("${line.quantite} × ${line.produit?.nom ?: "Produit indisponible"} — ${formatPrice(line.prixUnitaire)}")
            }
            val payment = state.payment
            if (payment?.mode != null && payment.statut != null) {
                Text("Paiement : ${payment.mode} • ${payment.statut}")
                payment.montant?.let { Text("Montant : ${formatPrice(it)}") }
            } else {
                Text("Paiement : en attente")
            }
            if (order.statut == "en_attente" && payment == null) {
                Button(onClick = { onPayment(order.id) }, modifier = Modifier.fillMaxWidth()) { Text("Choisir un paiement") }
            }
            if (order.statut == "en_attente") {
                OutlinedButton(onClick = { viewModel.cancelOrder(order.id) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Annuler la commande")
                }
            }
        }
    }
}

@Composable
fun PaymentScreen(state: ShopState, viewModel: ShopViewModel, id: Long, onBack: () -> Unit) {
    var mode by rememberSaveable { mutableStateOf("a_la_livraison") }
    var reference by rememberSaveable { mutableStateOf("") }
    LaunchedEffect(id) { viewModel.loadOrder(id) }
    ScreenColumn(title = "Paiement de commande", onBack = onBack) {
        val order = state.selectedOrder?.takeIf { it.id == id }
        if (order == null) {
            if (state.loading) LoadingContent() else EmptyContent("Commande introuvable.")
        } else {
            Text("Commande ${order.numero}")
            Text("Montant : ${formatPrice(order.montantTotal)}", style = MaterialTheme.typography.titleLarge)
            Text("Choisissez le mode à enregistrer. L’application ne déclenche ni ne valide le paiement.")
            FilterChip(selected = mode == "a_la_livraison", onClick = { mode = "a_la_livraison" },
                label = { Text("Paiement à la livraison") })
            FilterChip(selected = mode == "mobile_money", onClick = { mode = "mobile_money" },
                label = { Text("Mobile Money") })
            if (mode == "mobile_money") {
                OutlinedTextField(reference, { reference = it }, label = { Text("Référence de transaction (facultatif)") },
                    modifier = Modifier.fillMaxWidth())
                Text("Utilisez cette option seulement si vous disposez d’une référence réelle. Le paiement restera en attente jusqu’au traitement côté backend.")
            }
            Button(
                onClick = { viewModel.createPayment(id, mode, reference, onBack) },
                enabled = state.payment == null && !state.loading,
                modifier = Modifier.fillMaxWidth()
            ) { Text(if (state.payment != null) "Paiement déjà enregistré" else "Enregistrer le mode de paiement") }
            state.payment?.let { payment ->
                Text("Statut backend : ${payment.statut ?: "inconnu"}. Aucun paiement n’a été simulé ni confirmé.")
            }
        }
    }
}

@Composable
fun ProfileScreen(state: ShopState, viewModel: ShopViewModel, onLogout: () -> Unit) {
    val user = state.user
    var nom by rememberSaveable(user?.id) { mutableStateOf(user?.nom.orEmpty()) }
    var telephone by rememberSaveable(user?.id) { mutableStateOf(user?.telephone.orEmpty()) }
    var adresse by rememberSaveable(user?.id) { mutableStateOf(user?.adresse.orEmpty()) }
    var oldPassword by rememberSaveable { mutableStateOf("") }
    var newPassword by rememberSaveable { mutableStateOf("") }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("Mon profil", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        if (user == null) {
            EmptyContent("Connectez-vous pour accéder au profil.")
            return@Column
        }
        Text(user.email, color = MaterialTheme.colorScheme.secondary)
        OutlinedTextField(nom, { nom = it }, label = { Text("Nom") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(telephone, { telephone = it }, label = { Text("Téléphone") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(adresse, { adresse = it }, label = { Text("Adresse") }, modifier = Modifier.fillMaxWidth())
        Button(onClick = { viewModel.updateProfile(nom, telephone, adresse) }, modifier = Modifier.fillMaxWidth()) {
            Text("Enregistrer le profil")
        }
        Text("Modifier le mot de passe", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        OutlinedTextField(oldPassword, { oldPassword = it }, label = { Text("Mot de passe actuel") },
            modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation())
        OutlinedTextField(newPassword, { newPassword = it }, label = { Text("Nouveau mot de passe (8 caractères minimum)") },
            modifier = Modifier.fillMaxWidth(), visualTransformation = PasswordVisualTransformation())
        Button(
            onClick = {
                if (oldPassword.isBlank() || newPassword.length < 8) viewModel.showError("Le mot de passe actuel et un nouveau mot de passe de 8 caractères sont requis.")
                else viewModel.changePassword(oldPassword, newPassword)
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Modifier le mot de passe") }
        OutlinedButton(onClick = { viewModel.logout(onLogout) }, modifier = Modifier.fillMaxWidth()) {
            Text("Se déconnecter")
        }
    }
}

@Composable
private fun ProductListRow(product: Product, onClick: () -> Unit, onAdd: () -> Unit) {
    Card(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = ApiClient.imageUrl(product.imageUrl ?: product.image ?: product.images?.firstOrNull()),
                contentDescription = product.nom,
                modifier = Modifier.size(82.dp)
            )
            Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                Text(product.nom, fontWeight = FontWeight.SemiBold)
                Text(formatPrice(product.prix), color = MaterialTheme.colorScheme.primary)
                Text("Stock : ${product.stock}", style = MaterialTheme.typography.bodySmall)
            }
            Button(onClick = onAdd, enabled = product.stock > 0) { Text("Ajouter") }
        }
    }
}

@Composable
private fun OrderCard(order: Order, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(order.numero, fontWeight = FontWeight.Bold)
            StatusLabel(order.statut)
            Text(formatPrice(order.montantTotal))
            order.dateCommande?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
        }
    }
}

@Composable
private fun StatusLabel(status: String) {
    Text(status.replace('_', ' ').replaceFirstChar { it.uppercase() },
        color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.SemiBold)
}

@Composable
private fun ScreenColumn(title: String, onBack: () -> Unit, content: @Composable ColumnScope.() -> Unit) {
    Scaffold(topBar = {
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Retour") }
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
    }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}
