package com.example.mybitcoinproject.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mybitcoinproject.data.BtcPrices
import com.example.mybitcoinproject.data.BitcoinRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class Currency(val code: String) {
    RUB("RUB"),
    USD("USD"),
    EUR("EUR"),
}

data class UiState(
    val isLoading: Boolean = false,
    val prices: BtcPrices? = null,
    val errorMessage: String? = null,
    val selectedCurrency: Currency = Currency.RUB,
    val btcAmountInput: String = "1",
)

class MainViewModel(
    private val repository: BitcoinRepository,
) : ViewModel() {

    private val _state = MutableStateFlow(UiState(isLoading = true))
    val state: StateFlow<UiState> = _state.asStateFlow()

    private var refreshJob: Job? = null

    init {
        refreshOnce()
        startAutoRefresh()
    }

    fun onAmountChanged(newValue: String) {
        val sanitized = newValue
            .replace(',', '.')
            .filter { it.isDigit() || it == '.' }
        _state.update { it.copy(btcAmountInput = sanitized) }
    }

    fun onCurrencySelected(currency: Currency) {
        _state.update { it.copy(selectedCurrency = currency) }
    }

    fun refreshOnce() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            runCatching { repository.fetchPrices() }
                .onSuccess { prices ->
                    _state.update { it.copy(isLoading = false, prices = prices, errorMessage = null) }
                }
                .onFailure { e ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = e.message ?: "Ошибка загрузки",
                        )
                    }
                }
        }
    }

    private fun startAutoRefresh(periodMs: Long = 60_000L) {
        refreshJob?.cancel()
        refreshJob = viewModelScope.launch {
            while (true) {
                delay(periodMs)
                refreshOnce()
            }
        }
    }
}

