package com.intecshop.app.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.intecshop.app.data.model.Product
import com.intecshop.app.data.remote.ApiClient

@Composable
fun ProductCard(
    product: Product,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onAdd: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            AsyncImage(
                model = ApiClient.imageUrl(product.imageUrl ?: product.image ?: product.images?.firstOrNull()),
                contentDescription = product.nom,
                modifier = Modifier.fillMaxWidth().size(130.dp)
            )
            Text(product.nom, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
                maxLines = 2, overflow = TextOverflow.Ellipsis)
            Text(formatPrice(product.prix), color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Text(if (product.stock > 0) "En stock : ${product.stock}" else "Rupture de stock",
                style = MaterialTheme.typography.bodySmall,
                color = if (product.stock > 0) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error)
            Button(
                onClick = onAdd,
                enabled = product.stock > 0,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) { Text("Ajouter au panier") }
        }
    }
}

@Composable
fun LoadingContent(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator()
        Text("Chargement…", modifier = Modifier.padding(top = 12.dp), color = MaterialTheme.colorScheme.secondary)
    }
}

@Composable
fun EmptyContent(message: String, modifier: Modifier = Modifier) {
    Text(message, modifier = modifier.fillMaxWidth().padding(28.dp),
        style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.secondary)
}

fun formatPrice(amount: Long): String = "%,d FCFA".format(amount).replace(',', ' ')
