package com.dbv.estudamais.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbv.estudamais.data.Cargo
import com.dbv.estudamais.data.Clube
import com.dbv.estudamais.data.ContaRepositorio
import com.dbv.estudamais.data.Local
import com.dbv.estudamais.data.Regiao
import com.dbv.estudamais.data.Usuario
import com.dbv.estudamais.data.capturar
import com.dbv.estudamais.data.mensagemAmigavel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Valores especiais dos campos Associação e Clube. */
const val EQUIPE_DO_APP = "EQUIPE"
const val DIRETORIA_REGIONAL = -1L

/** Decide a primeira tela: criar a conta de desenvolvedor ou seguir para o app. */
class AberturaViewModel(private val contas: ContaRepositorio) : ViewModel() {
    /** Fica null enquanto carrega e depois diz se já existe alguém cadastrado. */
    val existeUsuario = MutableStateFlow<Boolean?>(null)
    val erro = MutableStateFlow<String?>(null)

    init {
        verificar()
    }

    /** Espera a carga inicial e confere se já existe usuário. */
    fun verificar() {
        erro.value = null
        viewModelScope.launch {
            capturar { contas.existeAlgumUsuario() }
                .onSuccess { existeUsuario.value = it }
                .onFailure { erro.value = mensagemAmigavel(it, "Não foi possível preparar os dados do app.") }
        }
    }
}

/** Campos de nome e senha dos formulários de acesso. */
data class FormConta(
    val nome: String = "",
    val senha: String = "",
    val confirmar: String = "",
    val carregando: Boolean = false,
    val erro: String? = null,
)

/** Cria a conta de desenvolvedor na primeira abertura. */
class PrimeiroAcessoViewModel(private val contas: ContaRepositorio) : ViewModel() {
    private val _form = MutableStateFlow(FormConta())
    val form: StateFlow<FormConta> = _form

    /** Atualiza os campos e limpa o erro. */
    fun mudar(nome: String = _form.value.nome, senha: String = _form.value.senha, confirmar: String = _form.value.confirmar) =
        _form.update { it.copy(nome = nome, senha = senha, confirmar = confirmar, erro = null) }

    /** Confere as senhas e cria a conta de desenvolvedor. */
    fun criar(aoCriar: (Usuario) -> Unit) {
        val f = _form.value
        if (f.senha != f.confirmar) {
            _form.update { it.copy(erro = "As senhas não são iguais.") }
            return
        }
        _form.update { it.copy(carregando = true, erro = null) }
        viewModelScope.launch {
            capturar { contas.criarDesenvolvedor(f.nome, f.senha) }
                .onSuccess(aoCriar)
                .onFailure { e -> _form.update { it.copy(erro = mensagemAmigavel(e)) } }
            _form.update { it.copy(carregando = false) }
        }
    }
}

/** Estado dos campos Associação, Região e Clube, usado no login e no cadastro. */
data class Lugar(val associacao: String? = null, val regiaoId: Long? = null, val clubeId: Long? = null) {
    /** Converte a escolha dos campos no Local que o repositório entende. */
    fun paraLocal(): Local? = when {
        associacao == EQUIPE_DO_APP -> Local.EquipeDoApp
        regiaoId == null || clubeId == null -> null
        clubeId == DIRETORIA_REGIONAL -> Local.DiretoriaRegional(regiaoId)
        else -> Local.NoClube(regiaoId, clubeId)
    }
}

/** Campos de associação, região e clube, usados no login e no cadastro. */
@OptIn(ExperimentalCoroutinesApi::class)
open class EscolhaDeLugarViewModel(protected val contas: ContaRepositorio) : ViewModel() {
    val lugar = MutableStateFlow(Lugar())
    private val todasAsRegioes = contas.regioes()

    /** Quantas regiões existem, para avisar quando o banco ainda não tem nenhuma. */
    val totalDeRegioes: StateFlow<Int> = todasAsRegioes.map { it.size }.comoEstado(viewModelScope, -1)

    /** Só as regiões da associação escolhida. */
    val regioes: StateFlow<List<Regiao>> = combine(todasAsRegioes, lugar) { lista, l ->
        lista.filter { it.associacao == l.associacao }
    }.comoEstado(viewModelScope, emptyList())

    /** Os clubes mudam sempre que a região escolhida muda. */
    val clubes: StateFlow<List<Clube>> = lugar.flatMapLatest { l ->
        val id = l.regiaoId
        if (id == null) flowOf(emptyList()) else contas.clubes(id)
    }.comoEstado(viewModelScope, emptyList())

    /** Trocar a associação limpa a região e o clube escolhidos antes. */
    fun escolherAssociacao(sigla: String) = lugar.update { Lugar(associacao = sigla) }

    /** Escolhe a região e limpa o clube. */
    open fun escolherRegiao(id: Long) = lugar.update { it.copy(regiaoId = id, clubeId = null) }
    /** Escolhe o clube. */
    fun escolherClube(id: Long) = lugar.update { it.copy(clubeId = id) }
}

/** Estado e ação da tela de login. */
class LoginViewModel(contas: ContaRepositorio) : EscolhaDeLugarViewModel(contas) {
    private val _form = MutableStateFlow(FormConta())
    val form: StateFlow<FormConta> = _form

    /** Atualiza nome e senha e limpa o erro. */
    fun mudar(nome: String = _form.value.nome, senha: String = _form.value.senha) =
        _form.update { it.copy(nome = nome, senha = senha, erro = null) }

    /** Lista o que falta preencher, para o botão Entrar e a mensagem. */
    fun faltando(f: FormConta, l: Lugar): List<String> = buildList {
        if (f.nome.isBlank()) add("nome")
        if (f.senha.isEmpty()) add("senha")
        if (l.associacao == null) add("associação")
        if (l.associacao != EQUIPE_DO_APP && l.regiaoId == null) add("região")
        if (l.associacao != EQUIPE_DO_APP && l.clubeId == null) add("clube")
    }

    /** Tenta entrar com os dados digitados. */
    fun entrar(aoEntrar: (Usuario) -> Unit) {
        val f = _form.value
        val local = lugar.value.paraLocal() ?: return
        _form.update { it.copy(carregando = true, erro = null) }
        viewModelScope.launch {
            capturar { contas.entrar(f.nome, f.senha, local) }
                .onSuccess(aoEntrar)
                .onFailure { e -> _form.update { it.copy(erro = mensagemAmigavel(e)) } }
            _form.update { it.copy(carregando = false) }
        }
    }
}

/** Estado e ação da tela de cadastro. */
class CadastroViewModel(contas: ContaRepositorio) : EscolhaDeLugarViewModel(contas) {
    private val _form = MutableStateFlow(FormConta())
    val form: StateFlow<FormConta> = _form
    val cargo = MutableStateFlow(Cargo.DESBRAVADOR)
    val classe = MutableStateFlow<String?>(null)

    /** Atualiza os campos e limpa o erro. */
    fun mudar(nome: String = _form.value.nome, senha: String = _form.value.senha, confirmar: String = _form.value.confirmar) =
        _form.update { it.copy(nome = nome, senha = senha, confirmar = confirmar, erro = null) }

    /** Regional escolhe a região e a opção Diretoria regional, os outros escolhem o clube. */
    fun escolherCargo(novo: String) {
        cargo.value = novo
        lugar.update { it.copy(clubeId = if (novo == Cargo.REGIONAL) DIRETORIA_REGIONAL else null) }
    }

    /** Escolhe a região e, para regional, já marca a Diretoria regional. */
    override fun escolherRegiao(id: Long) =
        lugar.update { it.copy(regiaoId = id, clubeId = if (cargo.value == Cargo.REGIONAL) DIRETORIA_REGIONAL else null) }

    /** Confere as senhas e o local e envia o cadastro. */
    fun cadastrar(aoCadastrar: (Usuario) -> Unit) {
        val f = _form.value
        if (f.senha != f.confirmar) {
            _form.update { it.copy(erro = "As senhas não são iguais.") }
            return
        }
        val local = lugar.value.paraLocal()
        if (local == null || local == Local.EquipeDoApp) {
            _form.update { it.copy(erro = "Escolha a região e o clube.") }
            return
        }
        _form.update { it.copy(carregando = true, erro = null) }
        viewModelScope.launch {
            capturar { contas.cadastrar(f.nome, f.senha, cargo.value, local, classe.value) }
                .onSuccess(aoCadastrar)
                .onFailure { e -> _form.update { it.copy(erro = mensagemAmigavel(e)) } }
            _form.update { it.copy(carregando = false) }
        }
    }
}
