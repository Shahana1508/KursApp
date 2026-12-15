package az.example.kurs.ui.converter

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import az.example.kurs.domain.model.ConversionResult
import az.example.kurs.domain.model.CurrenciesResult
import az.example.kurs.domain.model.CurrencyPair
import az.example.kurs.domain.usecase.ConvertAmountUseCase
import az.example.kurs.domain.usecase.GetCurrenciesUseCase
import az.example.kurs.domain.usecase.ParseAmountUseCase
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ConverterViewModel(
    private val getCurrenciesUseCase: GetCurrenciesUseCase,
    private val convertAmountUseCase: ConvertAmountUseCase,
    private val parseAmountUseCase: ParseAmountUseCase
) : ViewModel() {
    private val _state = MutableStateFlow(ConverterState())
    val state: StateFlow<ConverterState> = _state.asStateFlow()

    private val _effect = Channel<ConverterEffect>(Channel.BUFFERED)
    val effect = _effect.receiveAsFlow()

    fun onAction(action: ConverterAction) {
        when (action) {
            is ConverterAction.AmountChanged -> {
               onAmountChanged(action.amount)
            }

            is ConverterAction.ConvertButtonClicked -> {
                convertAmount()
            }

            is ConverterAction.FromCurrencySelected -> {
                _state.update {
                    it.copy(fromCurrency = action.currency,
                        convertedAmount = "", error = null)
                }
            }

            is ConverterAction.LoadCurrencies -> loadCurrencies()
            is ConverterAction.ToCurrencySelected -> {
                _state.update {
                    it.copy(toCurrency = action.currency,
                        convertedAmount = "",
                        error = null
                    )
                }
            }

            ConverterAction.HistoryButtonClicked -> openRateHistory()
        }
    }

    private fun openRateHistory(){
        val currentState = _state.value

        val from = currentState.fromCurrency ?: return
        val to = currentState.toCurrency ?: return

        viewModelScope.launch {
            _effect.send(
                ConverterEffect.OpenRateHistory(
                    CurrencyPair(
                        base = from,
                        quote = to
                    )
                )
            )
        }
    }
    private fun loadCurrencies() {
        viewModelScope.launch {

            _state.update {
                it.copy(
                    isLoadingCurrencies = true,
                    error = null
                )
            }

            val result = getCurrenciesUseCase()
            when (result) {

                is CurrenciesResult.Success -> {
                    _state.update {
                        it.copy(
                            currencies = result.currencies,
                            fromCurrency = it.fromCurrency ?: result.currencies.firstOrNull(),
                            toCurrency = it.toCurrency ?: result.currencies.getOrNull(1),
                            isLoadingCurrencies = false,
                            error = null
                        )
                    }
                }
                is CurrenciesResult.Failed -> {
                    _state.update {
                        it.copy(
                            isLoadingCurrencies = false,
                            error = result.error
                        )
                    }
                }
            }
        }
    }

    private fun convertAmount() {
        viewModelScope.launch {
            _state.update {
                it.copy(
                    isConverting = true,
                    error = null
                )
            }
            val result = convertAmountUseCase(
                ConvertAmountUseCase.Params(
                    amount = state.value.amount,
                    state.value.fromCurrency, state.value.toCurrency
                )
            )
            when (result) {
                is ConversionResult.Success -> {
                    _state.update {
                        it.copy(convertedAmount = result.amount.toString(),
                            error = null,
                            isConverting = false)
                    }
                }

                is ConversionResult.Failed -> {
                    _state.update {
                        it.copy(error = result.error, isConverting = false)
                    }
                }
            }

        }
    }
    private fun onAmountChanged(value: String) {
        val result = parseAmountUseCase.parse(value)
        _state.update {
            it.copy(
                amountText = result.value,
                amount = result.amount,
                amountError = result.errorMessage,
                convertedAmount = ""
            )
        }
    }
}
