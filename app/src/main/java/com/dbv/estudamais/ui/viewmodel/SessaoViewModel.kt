package com.dbv.estudamais.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbv.estudamais.data.ContaRepositorio
import com.dbv.estudamais.data.Sessao
import com.dbv.estudamais.data.Usuario
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map

/** Situação da sessão: carregando, sem login ou com usuário. */
sealed class EstadoSessao {
    /** Ainda lendo a sessão salva. */
    data object Carregando : EstadoSessao()
    /** Ninguém logado. */
    data object Deslogado : EstadoSessao()
    /** Usuário logado, sempre lido do banco. */
    data class Logado(val usuario: Usuario) : EstadoSessao()
}

/**
 * Acompanha quem está logado, lendo do banco sempre que a sessão ou o cadastro mudam.
 * Assim uma aprovação aparece na hora, sem precisar sair e entrar de novo.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class SessaoViewModel(private val sessao: Sessao, private val contas: ContaRepositorio) : ViewModel() {
    val estado: StateFlow<EstadoSessao> = sessao.usuarioId.flatMapLatest { id ->
        if (id == null) flowOf(EstadoSessao.Deslogado)
        else contas.observar(id).map { u -> if (u == null) EstadoSessao.Deslogado else EstadoSessao.Logado(u) }
    }.comoEstado(viewModelScope, EstadoSessao.Carregando)

    /** Encerra a sessão. */
    fun sair() = contas.sair()
}
