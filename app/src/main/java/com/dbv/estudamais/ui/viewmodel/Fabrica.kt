package com.dbv.estudamais.ui.viewmodel

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.dbv.estudamais.AppContainer
import com.dbv.estudamais.ui.comum.container
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/**
 * Cria ou reaproveita um ViewModel que precisa do AppContainer.
 * Ele fica guardado na entrada da navegação, então sobrevive à rotação da tela.
 * A chave separa ViewModels da mesma classe na mesma tela.
 */
@Composable
inline fun <reified VM : ViewModel> viewModelDoApp(
    chave: String? = null,
    crossinline criar: (AppContainer) -> VM,
): VM {
    val c = container()
    return viewModel(key = chave, factory = viewModelFactory { initializer { criar(c) } })
}

/**
 * Transforma um Flow do Room em StateFlow para a tela.
 * Para de ouvir o banco 5 segundos depois que a tela some, o que evita reiniciar a consulta ao girar.
 */
fun <T> Flow<T>.comoEstado(escopo: CoroutineScope, inicial: T): StateFlow<T> =
    stateIn(escopo, SharingStarted.WhileSubscribed(5_000), inicial)
