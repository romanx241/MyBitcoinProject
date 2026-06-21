package com.example.mybitcoinproject.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.mybitcoinproject.data.BtcPrices
import com.example.mybitcoinproject.ui.formatting.formatMoney
import com.example.mybitcoinproject.ui.formatting.parseBtcAmount
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private val updatedFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss").withZone(ZoneId.systemDefault())

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(viewModel: MainViewModel) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Bitcoin: цена и конвертация") },
            )
        },
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CurrencySelector(
                selected = state.selectedCurrency,
                onSelected = viewModel::onCurrencySelected,
            )

            OutlinedTextField(
                modifier = Modifier.fillMaxWidth(),
                value = state.btcAmountInput,
                onValueChange = viewModel::onAmountChanged,
                label = { Text("Количество BTC") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
            )

            PriceCard(
                isLoading = state.isLoading,
                prices = state.prices,
                selected = state.selectedCurrency,
                btcAmountInput = state.btcAmountInput,
                errorMessage = state.errorMessage,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Button(
                    onClick = viewModel::refreshOnce,
                    enabled = !state.isLoading,
                ) {
                    Text("Обновить")
                }

                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.height(20.dp),
                        strokeWidth = 2.dp,
                    )
                }
            }
        }
    }
}

@Composable
private fun CurrencySelector(
    selected: Currency,
    onSelected: (Currency) -> Unit,
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        Currency.entries.forEachIndexed { index, c ->
            SegmentedButton(
                selected = c == selected,
                onClick = { onSelected(c) },
                shape = SegmentedButtonDefaults.itemShape(index, Currency.entries.size),
            ) {
                Text(c.code)
            }
        }
    }
}

@Composable
private fun PriceCard(
    isLoading: Boolean,
    prices: BtcPrices?,
    selected: Currency,
    btcAmountInput: String,
    errorMessage: String?,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Текущая цена 1 BTC",
                style = MaterialTheme.typography.titleMedium,
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (prices != null) {
                val oneBtc = when (selected) {
                    Currency.RUB -> prices.rub
                    Currency.USD -> prices.usd
                    Currency.EUR -> prices.eur
                }

                Text(
                    text = "${formatMoney(oneBtc)} ${selected.code}",
                    style = MaterialTheme.typography.headlineMedium,
                )

                val amount = parseBtcAmount(btcAmountInput)
                if (amount != null) {
                    Spacer(modifier = Modifier.height(10.dp))
                    val converted = oneBtc * amount
                    Text(
                        text = "Конвертация: ${formatMoney(converted)} ${selected.code}",
                        style = MaterialTheme.typography.titleLarge,
                    )
                } else {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Введите корректное число BTC",
                        color = MaterialTheme.colorScheme.error,
                    )
                }

                prices.lastUpdatedAtSeconds?.let { sec ->
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Обновлено: ${updatedFormatter.format(Instant.ofEpochSecond(sec))}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else if (isLoading) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Загрузка…")
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage ?: "Нет данных",
                    color = MaterialTheme.colorScheme.error,
                )
            }
        }
    }
}

