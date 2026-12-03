package com.dbv.estudamais.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbv.estudamais.data.EstudoRepositorio
import com.dbv.estudamais.data.Modo
import com.dbv.estudamais.data.PERGUNTAS_POR_PROVA
import com.dbv.estudamais.data.Questao
import com.dbv.estudamais.data.RespostaDetalhe
import com.dbv.estudamais.data.TentativaItem
import com.dbv.estudamais.data.Usuario
import com.dbv.estudamais.data.capturar
import com.dbv.estudamais.data.mensagemAmigavel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Estado do treino ou da prova na tela. */
data class EstadoQuiz(
    val carregando: Boolean = true,
    val questoes: List<Questao> = emptyList(),
    val indice: Int = 0,
    /** Escolha de cada pergunta na ordem em que as opções aparecem na tela. */
    val escolhas: List<Int?> = emptyList(),
    /** No treino a resposta é conferida na hora, na prova só no final. */
    val conferida: Boolean = false,
    val segundosRestantes: Int? = null,
    val entregando: Boolean = false,
    val erro: String? = null,
    val tentativaId: Long? = null,
) {
    val atual: Questao? get() = questoes.getOrNull(indice)
    val ultima: Boolean get() = indice == questoes.lastIndex
}

/** Treino livre ou prova liberada pelo instrutor. */
class QuizViewModel(
    private val estudo: EstudoRepositorio,
    private val usuario: Usuario,
    private val codigo: String,
    val modo: String,
    private val liberacaoId: Long?,
) : ViewModel() {
    private val _estado = MutableStateFlow(EstadoQuiz())
    val estado: StateFlow<EstadoQuiz> = _estado
    val especialidade = estudo.especialidade(codigo).comoEstado(viewModelScope, null)
    private val inicio = System.currentTimeMillis()
    private var cronometro: Job? = null

    init {
        viewModelScope.launch {
            capturar {
                var tempo = 0
                if (modo == Modo.PROVA) tempo = estudo.iniciarProva(usuario, liberacaoId ?: 0L).tempoLimiteMin
                tempo to estudo.montarQuestoes(codigo, PERGUNTAS_POR_PROVA)
            }.onSuccess { (tempo, questoes) ->
                _estado.value = EstadoQuiz(
                    carregando = false, questoes = questoes, escolhas = List(questoes.size) { null },
                    segundosRestantes = if (tempo > 0) tempo * 60 else null,
                )
                if (tempo > 0) iniciarCronometro()
            }.onFailure { e -> _estado.value = EstadoQuiz(carregando = false, erro = mensagemAmigavel(e)) }
        }
    }

    /** Conta o tempo da prova e entrega sozinho quando ele acaba. */
    private fun iniciarCronometro() {
        cronometro = viewModelScope.launch {
            while ((_estado.value.segundosRestantes ?: 0) > 0) {
                delay(1_000)
                _estado.update { it.copy(segundosRestantes = (it.segundosRestantes ?: 1) - 1) }
            }
            entregar()
        }
    }

    /** Escolhe uma opção da pergunta atual. */
    fun escolher(opcao: Int) {
        val e = _estado.value
        if (e.conferida || e.entregando || e.tentativaId != null) return
        _estado.value = e.copy(escolhas = e.escolhas.toMutableList().also { it[e.indice] = opcao })
    }

    /** Botão principal: no treino confere e depois avança, na prova só avança. */
    fun avancar() {
        val e = _estado.value
        if (e.escolhas.getOrNull(e.indice) == null) return
        when {
            modo == Modo.TREINO && !e.conferida -> _estado.value = e.copy(conferida = true)
            e.ultima -> entregar()
            else -> _estado.value = e.copy(indice = e.indice + 1, conferida = false)
        }
    }

    /** Volta para a pergunta anterior, só na prova. */
    fun voltar() {
        val e = _estado.value
        if (modo == Modo.PROVA && e.indice > 0 && !e.entregando) _estado.value = e.copy(indice = e.indice - 1)
    }

    /**
     * Depois da primeira tentativa de entrega as respostas ficam congeladas.
     * Se gravar falhar, o botão Tentar de novo reenvia as mesmas respostas.
     */
    fun entregar() {
        val e = _estado.value
        if (e.tentativaId != null || (e.entregando && e.erro == null)) return
        cronometro?.cancel()
        _estado.value = e.copy(entregando = true, erro = null)
        viewModelScope.launch {
            capturar { estudo.entregar(usuario, codigo, modo, liberacaoId, inicio, e.questoes, e.escolhas) }
                .onSuccess { id -> _estado.update { it.copy(tentativaId = id) } }
                .onFailure { err -> _estado.update { it.copy(erro = mensagemAmigavel(err, "Não foi possível salvar a prova.")) } }
        }
    }
}

/** Resultado de uma tentativa com as respostas. */
class ResultadoViewModel(private val estudo: EstudoRepositorio, tentativaId: Long) : ViewModel() {
    val tentativa = MutableStateFlow<TentativaItem?>(null)
    val respostas = MutableStateFlow<List<RespostaDetalhe>>(emptyList())
    val erro = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            capturar {
                tentativa.value = estudo.tentativa(tentativaId)
                respostas.value = estudo.respostas(tentativaId)
            }.onFailure { erro.value = mensagemAmigavel(it) }
        }
    }
}
