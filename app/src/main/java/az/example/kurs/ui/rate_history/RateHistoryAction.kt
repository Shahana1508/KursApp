package az.example.kurs.ui.rate_history

sealed interface RateHistoryAction {
    data object RetryClicked : RateHistoryAction
}