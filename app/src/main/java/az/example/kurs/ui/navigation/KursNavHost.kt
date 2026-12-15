package az.example.kurs.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.res.integerResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import az.example.kurs.di.AppContainer
import az.example.kurs.domain.model.Currency
import az.example.kurs.domain.model.CurrencyPair
import az.example.kurs.domain.usecase.ParseAmountUseCase
import az.example.kurs.ui.converter.ConverterEffect
import az.example.kurs.ui.converter.ConverterScreen
import az.example.kurs.ui.converter.ConverterViewModel
import az.example.kurs.ui.rate_history.RateHistoryScreen
import az.example.kurs.ui.rate_history.RateHistoryViewModel

@Composable
fun KursNavHost(appContainer: AppContainer) {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Converter
    ) {
        composable<Converter> {
            val converterViewModel: ConverterViewModel = viewModel {
                ConverterViewModel(getCurrenciesUseCase = appContainer.getCurrenciesUseCase,
                    convertAmountUseCase = appContainer.convertAmountUseCase,
                    parseAmountUseCase = appContainer.parseAmountUseCase)
            }
            val state by converterViewModel.state.collectAsStateWithLifecycle()

            LaunchedEffect(Unit) {
                converterViewModel.effect.collect {
                    when (it) {
                        is ConverterEffect.OpenRateHistory -> {
                            navController.navigate(
                                RateHistory(
                                    fromCode = it.pair.base.code,
                                    fromSymbol = it.pair.base.symbol.orEmpty(),
                                    fromName = it.pair.base.name,
                                    toCode = it.pair.quote.code,
                                    toSymbol = it.pair.quote.symbol.orEmpty(),
                                    toName = it.pair.quote.name
                                )
                            )
                        }
                    }
                }
            }


            ConverterScreen(
                state = state,
                onAction = {
                    converterViewModel.onAction(it)
                })

        }
        composable<RateHistory> { backStackEntry ->
            val rateHistoryViewModel: RateHistoryViewModel = viewModel{
                RateHistoryViewModel(getRateTrendUseCase = appContainer.getRateTrendUseCase)
            }
            val state by rateHistoryViewModel.state.collectAsState()
            val route = backStackEntry.toRoute<RateHistory>()

            LaunchedEffect(route.fromCode, route.toCode) {
                val base = route.fromCode
                val quote = route.toCode
                    rateHistoryViewModel.loadRateHistory(
                        CurrencyPair(
                            base = Currency(code = base, route.fromName, route.fromSymbol),
                            quote = Currency(code = quote, route.toName, route.toSymbol)
                        )
                    )

            }
            RateHistoryScreen(
                from = route.fromCode,
                to = route.toCode,
                state = state,
                onBackClick = { navController.popBackStack() },
                onAction = {
                    rateHistoryViewModel.onAction(it)
                }
            )
        }
    }
}