package az.example.kurs.ui.converter

import az.example.kurs.domain.model.Currency

sealed interface ConverterAction {

    data object LoadCurrencies : ConverterAction
    data class FromCurrencySelected( val currency : Currency ): ConverterAction
    data class ToCurrencySelected(val currency : Currency) : ConverterAction
    data object ConvertButtonClicked : ConverterAction
    data object HistoryButtonClicked : ConverterAction
    data class AmountChanged(val amount: String): ConverterAction

}