package com.dbv.estudamais.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbv.estudamais.data.Versiculo
import com.dbv.estudamais.data.VersiculoRepositorio
import com.dbv.estudamais.data.capturar
import com.dbv.estudamais.data.mensagemAmigavel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

/**
 * O versículo vem do banco e o erro vem da última tentativa de rede.
 * Os dois podem aparecer juntos: sem internet, mostrando o último salvo.
 */
data class EstadoVersiculo(
    val versiculo: Versiculo? = null,
    val buscando: Boolean = false,
    val erro: String? = null,
)

/** Card do versículo do dia. */
class VersiculoViewModel(private val repo: VersiculoRepositorio) : ViewModel() {
    private val buscando = MutableStateFlow(false)
    private val erro = MutableStateFlow<String?>(null)

    val estado: StateFlow<EstadoVersiculo> = combine(repo.observar(), buscando, erro) { v, b, e ->
        EstadoVersiculo(versiculo = v, buscando = b, erro = e)
    }.comoEstado(viewModelScope, EstadoVersiculo(buscando = true))

    init {
        // Só vai à internet se o versículo salvo não for de hoje
        viewModelScope.launch {
            if (capturar { repo.precisaAtualizar() }.getOrDefault(true)) buscar()
        }
    }

    /** Busca outro versículo. */
    fun outro() {
        viewModelScope.launch { buscar() }
    }

    /** Busca na API, uma requisição por vez. */
    private suspend fun buscar() {
        if (buscando.value) return
        buscando.value = true
        erro.value = null
        capturar { repo.atualizar() }
            .onFailure { erro.value = mensagemAmigavel(it, "Não foi possível buscar o versículo.") }
        buscando.value = false
    }
}

/** Situação do teste de conexão. */
enum class SituacaoConexao { Parado, Testando, Ok, Falhou }

/** Tela de conexão: testa a internet buscando um versículo e mostra o motivo da falha. */
class ConexaoViewModel(private val repo: VersiculoRepositorio) : ViewModel() {
    val situacao = MutableStateFlow(SituacaoConexao.Parado)
    val mensagem = MutableStateFlow<String?>(null)
    val tentativas = MutableStateFlow(0)

    init {
        testar()
    }

    /** Tenta buscar um versículo para testar a internet. */
    fun testar() {
        if (situacao.value == SituacaoConexao.Testando) return
        situacao.value = SituacaoConexao.Testando
        viewModelScope.launch {
            capturar { repo.atualizar() }
                .onSuccess { situacao.value = SituacaoConexao.Ok; mensagem.value = null }
                .onFailure {
                    tentativas.value += 1
                    mensagem.value = mensagemAmigavel(it)
                    situacao.value = SituacaoConexao.Falhou
                }
        }
    }
}
