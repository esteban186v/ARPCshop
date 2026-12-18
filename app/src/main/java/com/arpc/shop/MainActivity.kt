package com.arpc.shop

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.arpc.shop.core.theme.ARPCShopTheme
import com.arpc.shop.features.home.HomeScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ARPCShopTheme {
                HomeScreen()
            }
        }
    }
}
