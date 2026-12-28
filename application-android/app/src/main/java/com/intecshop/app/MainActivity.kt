package com.intecshop.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.intecshop.app.data.remote.ApiClient
import com.intecshop.app.data.remote.TokenStore
import com.intecshop.app.data.repository.ShopRepository
import com.intecshop.app.navigation.IntecShopNavigation
import com.intecshop.app.ui.theme.IntecShopTheme
import com.intecshop.app.viewmodel.ShopViewModel

class MainActivity : ComponentActivity() {
    @Suppress("UNCHECKED_CAST")
    private val shopViewModelFactory = object : ViewModelProvider.Factory {
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            val repository = ShopRepository(
                ApiClient.service(applicationContext),
                TokenStore(applicationContext)
            )
            return ShopViewModel(repository) as T
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            IntecShopTheme {
                val shopViewModel: ShopViewModel = viewModel(factory = shopViewModelFactory)
                IntecShopNavigation(shopViewModel)
            }
        }
    }
}
