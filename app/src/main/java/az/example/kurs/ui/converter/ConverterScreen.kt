package az.example.kurs.ui.converter

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import az.example.kurs.domain.model.Currency

@Composable
fun ConverterScreen(
    state: ConverterState,
    onAction :(ConverterAction)-> Unit
) {

    LaunchedEffect(Unit) {
       onAction(ConverterAction.LoadCurrencies)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF5F6FA))
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Converter",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(32.dp))

        when {
            state.isLoadingCurrencies -> {
                CircularProgressIndicator()
            }

            state.error != null -> {
                Text(
                    text = "Failed to load currencies: ${state.error}",
                    color = Color.Red
                )
            }

            state.currencies.isNotEmpty() -> {
                CurrencyRow(
                    label = "FROM",
                    currencies = state.currencies,
                    selectedCurrency = state.fromCurrency,
                    onCurrencySelected = {
                        onAction(
                            ConverterAction.FromCurrencySelected(it)
                        )
                    },
                    amount = state.amountText,
                    onAmountChanged = {
                        onAction(
                            ConverterAction.AmountChanged(it)
                        )
                    },
                    isAmountEditable = true,
                    amountError = state.amountError
                )

                Spacer(modifier = Modifier.height(16.dp))

                CurrencyRow(
                    label = "TO",
                    currencies = state.currencies,
                    selectedCurrency = state.toCurrency,
                    onCurrencySelected = {
                        onAction(
                            ConverterAction.ToCurrencySelected(it)
                        )
                    },
                    amount = state.convertedAmount,
                    isAmountEditable = false,
                )

                Spacer(modifier = Modifier.height(32.dp))

                Button(
                    onClick = {
                        onAction(
                            ConverterAction.ConvertButtonClicked
                        )
                    },
                    enabled = state.canConvert,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    if (state.isConverting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Convert")
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedButton(
                    onClick = {
                        onAction(
                            ConverterAction.HistoryButtonClicked
                        )
                    },
                    enabled = state.fromCurrency != null &&
                            state.toCurrency != null,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Rate History")
                }
            }
        }
    }
}

@Composable
private fun CurrencyRow(
    label: String,
    currencies: List<Currency>,
    selectedCurrency: Currency?,
    onCurrencySelected: (Currency) -> Unit,
    amount: String,
    isAmountEditable: Boolean,
    onAmountChanged: (String) -> Unit = {},
    amountError: String? = null
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = Color.White
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Text(
                text = label,
                color = Color.Gray,
                style = MaterialTheme.typography.labelSmall
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box {
                    OutlinedButton(
                        onClick = { expanded = true }
                    ) {
                        Text(selectedCurrency?.code ?: "Select")
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false }
                    ) {
                        currencies.forEach { currency ->
                            DropdownMenuItem(
                                text = {
                                    Text("${currency.code} - ${currency.name}")
                                },
                                onClick = {
                                    onCurrencySelected(currency)
                                    expanded = false
                                }
                            )
                        }
                    }
                }

                if (isAmountEditable) {
                    OutlinedTextField(
                        value = amount,
                        onValueChange = onAmountChanged,
                        singleLine = true,
                        isError = amountError != null,
                        placeholder = {
                            Text("Amount")
                        },
                        supportingText = {
                            amountError?.let {
                                Text(amountError)
                            }
//                           when(amountError){
//                              AmountError.INVALID ->  Text(amountError)
//                               AmountError.TOO_LARGE -> Text("Maximum amount is 1,000,000,000")
//                               null -> Unit
//                           }
                        }
                    )
                } else {
                    Text(
                        text = amount.ifBlank { "—" },
                        style = MaterialTheme.typography.headlineSmall
                    )
                }
            }
        }
    }
}

//@Preview
//@Composable
//private fun ConverterScreenPreview() {
//    ConverterScreen()
//}