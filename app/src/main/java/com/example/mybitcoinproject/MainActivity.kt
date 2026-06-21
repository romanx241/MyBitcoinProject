package com.example.mybitcoinproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import com.example.mybitcoinproject.data.BitcoinRepository
import com.example.mybitcoinproject.data.CoinGeckoApi
import com.example.mybitcoinproject.ui.MainScreen
import com.example.mybitcoinproject.ui.MainViewModel
import com.example.mybitcoinproject.ui.MainViewModelFactory
import com.example.mybitcoinproject.ui.theme.MyBitcoinProjectTheme
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels {
        MainViewModelFactory(repository = provideRepository())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyBitcoinProjectTheme(darkTheme = isSystemInDarkTheme()) {
                MainScreen(viewModel = viewModel)
            }
        }
    }

    private fun provideRepository(): BitcoinRepository {
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .build()

        val moshi = Moshi.Builder()
            .add(KotlinJsonAdapterFactory())
            .build()

        val retrofit = Retrofit.Builder()
            .baseUrl("https://api.coingecko.com/")
            .client(client)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()

        val api = retrofit.create(CoinGeckoApi::class.java)
        return BitcoinRepository(api)
    }
}

