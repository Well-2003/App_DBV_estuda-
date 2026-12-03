package com.dbv.estudamais.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbv.estudamais.data.AREAS
import com.dbv.estudamais.data.Cargo
import com.dbv.estudamais.data.ContaRepositorio
import com.dbv.estudamais.data.EspecialidadeItem
import com.dbv.estudamais.data.Especialidade
import com.dbv.estudamais.data.EstudoRepositorio
import com.dbv.estudamais.data.Inscricao
import com.dbv.estudamais.data.Liberacao
import com.dbv.estudamais.data.Licao
import com.dbv.estudamais.data.LicaoItem
import com.dbv.estudamais.data.Matricula
import com.dbv.estudamais.data.Pergunta
import com.dbv.estudamais.data.Pessoa
import com.dbv.estudamais.data.Processo
import com.dbv.estudamais.data.Regiao
import com.dbv.estudamais.data.Requisito
import com.dbv.estudamais.data.Usuario
import com.dbv.estudamais.data.capturar
import com.dbv.estudamais.data.mensagemAmigavel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import java.text.Normalizer

/** Tira acentos e deixa minúsculo, para a busca achar com ou sem acento. */
fun normalizar(texto: String): String =
    Normalizer.normalize(texto.lowercase().trim(), Normalizer.Form.NFD).replace(Regex("\\p{M}"), "")

/** Processos do desbravador, usados no início, passaporte, acompanhar e investidura. */
class ProcessosViewModel(estudo: EstudoRepositorio, contas: ContaRepositorio, usuario: Usuario) : ViewModel() {
    val processos: StateFlow<List<Processo>?> = estudo.processos(usuario.id).comoEstado(viewModelScope, null)
    val matriculas: StateFlow<List<Matricula>> = contas.matriculas(usuario.id).comoEstado(viewModelScope, emptyList())
    val instrutores: StateFlow<List<Pessoa>> =
        (usuario.clubeId?.let { contas.membros(it, listOf(Cargo.INSTRUTOR)) } ?: flowOf(emptyList())).comoEstado(viewModelScope, emptyList())
    val regiao = MutableStateFlow<Regiao?>(null)
    val clubeNome = MutableStateFlow("")

    init {
        viewModelScope.launch {
            capturar {
                regiao.value = contas.regiao(usuario.regiaoId)
                clubeNome.value = contas.clube(usuario.clubeId)?.nome ?: ""
            }
        }
    }
}

/** Filtros do catálogo: área, busca e obrigatórias de classe. */
data class FiltroCatalogo(val area: String? = null, val busca: String = "", val obrigatorias: Boolean = false)

/** Catálogo de especialidades com filtros. */
class CatalogoViewModel(estudo: EstudoRepositorio, usuario: Usuario) : ViewModel() {
    val filtro = MutableStateFlow(FiltroCatalogo())
    private val todas = estudo.catalogo(usuario.id)

    /** A lista filtrada é recalculada quando muda o banco ou o filtro. */
    val lista: StateFlow<List<EspecialidadeItem>?> = combine(todas, filtro) { itens, f ->
        val busca = normalizar(f.busca)
        itens.filter { item ->
            val e = item.especialidade
            (f.area == null || e.area == f.area) &&
                (!f.obrigatorias || e.classe != null) &&
                (busca.isEmpty() || normalizar(e.nome).contains(busca) || normalizar(e.codigo).contains(busca))
        }
    }.comoEstado(viewModelScope, null)

    val total: StateFlow<Int> = todas.map { it.size }.comoEstado(viewModelScope, 0)
    val areas = AREAS.entries.toList()

    /** Filtra por área, ou mostra todas com null. */
    fun escolherArea(area: String?) { filtro.value = filtro.value.copy(area = area) }
    /** Filtra pelo nome ou código. */
    fun buscar(texto: String) { filtro.value = filtro.value.copy(busca = texto) }
    /** Liga ou desliga o filtro de obrigatórias de classe. */
    fun alternarObrigatorias() { filtro.value = filtro.value.copy(obrigatorias = !filtro.value.obrigatorias) }
    /** Volta todos os filtros ao padrão. */
    fun limpar() { filtro.value = FiltroCatalogo() }
}

/** Requisitos, estudo e teste de uma especialidade. */
@OptIn(ExperimentalCoroutinesApi::class)
class DetalheViewModel(
    private val estudo: EstudoRepositorio,
    private val usuario: Usuario,
    val codigo: String,
) : AcoesViewModel() {
    val especialidade: StateFlow<Especialidade?> = estudo.especialidade(codigo).comoEstado(viewModelScope, null)
    val requisitos: StateFlow<List<Requisito>> = estudo.requisitos(codigo).comoEstado(viewModelScope, emptyList())
    val licoes: StateFlow<List<LicaoItem>> = estudo.licoes(codigo, usuario.id).comoEstado(viewModelScope, emptyList())
    val perguntas: StateFlow<List<Pergunta>> = estudo.perguntas(codigo).comoEstado(viewModelScope, emptyList())
    val inscricao: StateFlow<Inscricao?> = estudo.inscricao(usuario.id, codigo).comoEstado(viewModelScope, null)

    /** A última liberação acompanha a inscrição atual. */
    val liberacao: StateFlow<Liberacao?> = estudo.inscricao(usuario.id, codigo)
        .flatMapLatest { i -> if (i == null) flowOf(null) else estudo.ultimaLiberacao(i.id) }
        .comoEstado(viewModelScope, null)

    val instrutorDesignado: StateFlow<String?> = estudo.processos(usuario.id)
        .map { lista -> lista.firstOrNull { it.inscricao.especialidadeCodigo == codigo }?.instrutorDesignado }
        .comoEstado(viewModelScope, null)

    val pendente = usuario.situacao != com.dbv.estudamais.data.Situacao.APROVADO

    /** Coloca a especialidade no passaporte do desbravador. */
    fun comecar() = executar("Especialidade adicionada ao seu passaporte.") { estudo.comecar(usuario, codigo) }

    /** Pede ao instrutor a liberação da prova. */
    fun pedirLiberacao() = executar("Pedido enviado ao instrutor.") {
        val i = inscricao.value ?: throw com.dbv.estudamais.data.ErroDeRegra("Comece a especialidade primeiro.")
        estudo.pedirLiberacao(usuario, i.id)
    }
}

/** Leitura de uma lição. */
class LicaoViewModel(private val estudo: EstudoRepositorio, private val usuario: Usuario, licaoId: Long) : ViewModel() {
    val licao = MutableStateFlow<Licao?>(null)
    val concluida = MutableStateFlow(false)
    val erro = MutableStateFlow<String?>(null)

    init {
        viewModelScope.launch {
            capturar { estudo.licao(licaoId) }
                .onSuccess { licao.value = it }
                .onFailure { erro.value = mensagemAmigavel(it) }
        }
    }

    /** Marca a lição como lida. */
    fun concluir() {
        val l = licao.value ?: return
        viewModelScope.launch {
            capturar { estudo.marcarLida(usuario.id, l.id) }
                .onSuccess { concluida.value = true }
                .onFailure { erro.value = mensagemAmigavel(it) }
        }
    }
}

/** Obrigatórias de classe com o andamento do desbravador. */
class ClassesViewModel(estudo: EstudoRepositorio, usuario: Usuario) : ViewModel() {
    val obrigatorias: StateFlow<List<Especialidade>> = estudo.obrigatorias().comoEstado(viewModelScope, emptyList())
    val processos: StateFlow<List<Processo>> = estudo.processos(usuario.id).comoEstado(viewModelScope, emptyList())
}

/** Marca da insígnia costurada na faixa. */
class FaixaViewModel(private val estudo: EstudoRepositorio) : ViewModel() {
    /** Marca ou desmarca a insígnia como costurada. */
    fun costurar(inscricaoId: Long, costurada: Boolean) {
        viewModelScope.launch { capturar { estudo.costurarFaixa(inscricaoId, costurada) } }
    }
}
