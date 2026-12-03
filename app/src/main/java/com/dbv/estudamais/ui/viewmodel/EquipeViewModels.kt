package com.dbv.estudamais.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dbv.estudamais.data.Cargo
import com.dbv.estudamais.data.ClubeComRegiao
import com.dbv.estudamais.data.ContaRepositorio
import com.dbv.estudamais.data.EquipeRepositorio
import com.dbv.estudamais.data.EstudoRepositorio
import com.dbv.estudamais.data.Especialidade
import com.dbv.estudamais.data.InvestiduraItem
import com.dbv.estudamais.data.ItemEquipe
import com.dbv.estudamais.data.PedidoItem
import com.dbv.estudamais.data.Pessoa
import com.dbv.estudamais.data.Regiao
import com.dbv.estudamais.data.TurmaItem
import com.dbv.estudamais.data.Usuario
import com.dbv.estudamais.data.capturar
import com.dbv.estudamais.data.mensagemAmigavel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

/** Resultado da última ação, mostrado em uma faixa na tela. */
data class Aviso(val texto: String, val erro: Boolean)

/** Base das telas da equipe: executa uma ação e mostra sucesso ou erro sem fechar o app. */
open class AcoesViewModel : ViewModel() {
    val aviso = MutableStateFlow<Aviso?>(null)
    val ocupado = MutableStateFlow(false)

    protected fun executar(sucesso: String?, bloco: suspend () -> Unit) {
        if (ocupado.value) return
        ocupado.value = true
        viewModelScope.launch {
            capturar { bloco() }
                .onSuccess { aviso.value = sucesso?.let { Aviso(it, erro = false) } }
                .onFailure { aviso.value = Aviso(mensagemAmigavel(it), erro = true) }
            ocupado.value = false
        }
    }

    /** Esconde a faixa de aviso. */
    fun limparAviso() {
        aviso.value = null
    }
}

/** Cadastros pendentes que este usuário pode aprovar. */
class AprovacoesViewModel(private val contas: ContaRepositorio, private val usuario: Usuario) : AcoesViewModel() {
    val pendentes: StateFlow<List<Pessoa>> = contas.pendentesPara(usuario).comoEstado(viewModelScope, emptyList())

    /** Aprova o cadastro da pessoa. */
    fun aprovar(p: Pessoa) = executar("${p.nome} foi aprovado(a).") { contas.aprovar(usuario.id, p.id) }
    /** Recusa o cadastro da pessoa. */
    fun recusar(p: Pessoa) = executar("Cadastro de ${p.nome} recusado.") { contas.recusar(usuario.id, p.id) }
}

/** Painel do desenvolvedor. */
class DesenvolvedorViewModel(private val contas: ContaRepositorio, private val usuario: Usuario) : AcoesViewModel() {
    val regioes: StateFlow<List<Regiao>> = contas.regioes().comoEstado(viewModelScope, emptyList())
    val clubes: StateFlow<List<ClubeComRegiao>> = contas.clubesComRegiao(null).comoEstado(viewModelScope, emptyList())
    val regionais: StateFlow<List<Pessoa>> = contas.regionais().comoEstado(viewModelScope, emptyList())

    /** Cria uma região e limpa o formulário. */
    fun criarRegiao(nome: String, numero: String, associacao: String, aoCriar: () -> Unit) =
        executar("Região $nome criada.") {
            contas.criarRegiao(usuario.id, nome, numero, associacao)
            aoCriar()
        }
}

/** Painel do regional. */
class RegionalViewModel(
    private val contas: ContaRepositorio,
    private val equipe: EquipeRepositorio,
    private val usuario: Usuario,
) : AcoesViewModel() {
    val clubes: StateFlow<List<ClubeComRegiao>> = contas.clubesComRegiao(usuario.regiaoId).comoEstado(viewModelScope, emptyList())
    val investiduras: StateFlow<List<InvestiduraItem>> =
        (usuario.regiaoId?.let { equipe.investidurasDaRegiao(it) } ?: flowOf(emptyList())).comoEstado(viewModelScope, emptyList())
    val regiao = MutableStateFlow<Regiao?>(null)

    init {
        viewModelScope.launch { regiao.value = capturar { contas.regiao(usuario.regiaoId) }.getOrNull() }
    }

    /** Cria um clube e limpa o formulário. */
    fun criarClube(nome: String, aoCriar: () -> Unit) = executar("Clube $nome criado.") {
        contas.criarClube(usuario.id, nome)
        aoCriar()
    }

    /** Confirma a presença do regional na investidura. */
    fun confirmarPresenca(item: InvestiduraItem) =
        executar("Presença confirmada na investidura de ${item.clubeNome}.") { equipe.confirmarPresenca(usuario, item.investidura.id) }
}

/** Painel do instrutor. */
class InstrutorViewModel(private val equipe: EquipeRepositorio, private val estudo: EstudoRepositorio, private val usuario: Usuario) : AcoesViewModel() {
    private val clubeId = usuario.clubeId ?: 0L
    val pedidos: StateFlow<List<ItemEquipe>> = equipe.pedidosDeLiberacao(clubeId).comoEstado(viewModelScope, emptyList())
    val paraAvaliar: StateFlow<List<ItemEquipe>> = equipe.paraAvaliar(clubeId).comoEstado(viewModelScope, emptyList())
    val aprovados: StateFlow<List<ItemEquipe>> = equipe.aprovadosNaoEnviados(clubeId).comoEstado(viewModelScope, emptyList())

    /** Libera a prova com o tempo escolhido. */
    fun liberar(item: ItemEquipe, tempoMin: Int) = executar("Prova liberada para ${item.desbravadorNome}.") {
        estudo.liberar(usuario, item.liberacaoId ?: 0L, tempoMin)
    }

    /** Envia a lista de aprovados à secretaria. */
    fun enviarASecretaria(lista: List<ItemEquipe>) = executar("Lista enviada à secretaria.") {
        equipe.enviarASecretaria(usuario, lista.mapNotNull { it.avaliacaoId })
    }
}

/** Painel da secretaria. */
class SecretariaViewModel(private val equipe: EquipeRepositorio, private val contas: ContaRepositorio, private val usuario: Usuario) : AcoesViewModel() {
    private val clubeId = usuario.clubeId ?: 0L
    val paraRegistrar: StateFlow<List<ItemEquipe>> = equipe.paraRegistrar(clubeId).comoEstado(viewModelScope, emptyList())
    val registrados: StateFlow<List<ItemEquipe>> = equipe.registrados(clubeId).comoEstado(viewModelScope, emptyList())
    val membros: StateFlow<List<Pessoa>> = contas.membros(clubeId, listOf(Cargo.DESBRAVADOR)).comoEstado(viewModelScope, emptyList())
    val regiao = MutableStateFlow<Regiao?>(null)

    /** Marcação de "lançado no SGC" de cada inscrição, antes de registrar no passaporte. */
    val lancadosNoSgc = MutableStateFlow<Set<Long>>(emptySet())

    init {
        viewModelScope.launch { regiao.value = capturar { contas.regiao(usuario.regiaoId) }.getOrNull() }
    }

    /** Marca ou desmarca a inscrição como lançada no SGC. */
    fun alternarSgc(inscricaoId: Long) {
        val atual = lancadosNoSgc.value
        lancadosNoSgc.value = if (inscricaoId in atual) atual - inscricaoId else atual + inscricaoId
    }

    /** Registra a especialidade no passaporte. */
    fun registrar(item: ItemEquipe) = executar("${item.especialidade} registrada no passaporte de ${item.desbravadorNome}.") {
        equipe.registrar(usuario, item)
    }

    /** Atualiza a classe do desbravador no ano. */
    fun mudarClasse(p: Pessoa, classe: String) = executar("Classe de ${p.nome} atualizada para $classe.") {
        contas.definirClasse(usuario.id, p.id, classe)
    }
}

/** Painel da diretoria. */
class DiretoriaViewModel(
    private val equipe: EquipeRepositorio,
    private val contas: ContaRepositorio,
    estudo: EstudoRepositorio,
    private val usuario: Usuario,
) : AcoesViewModel() {
    private val clubeId = usuario.clubeId ?: 0L
    val turmas: StateFlow<List<TurmaItem>> = equipe.turmas(clubeId).comoEstado(viewModelScope, emptyList())
    val instrutores: StateFlow<List<Pessoa>> =
        contas.membros(clubeId, listOf(Cargo.INSTRUTOR, Cargo.DIRETOR)).comoEstado(viewModelScope, emptyList())
    /** Obrigatórias na ordem das classes, de Amigo até Líder. */
    val obrigatorias: StateFlow<List<Especialidade>> = estudo.obrigatorias()
        .map { lista -> lista.sortedBy { e -> com.dbv.estudamais.data.CLASSES.indexOfFirst { it.nome == e.classe }.let { if (it < 0) 99 else it } } }
        .comoEstado(viewModelScope, emptyList())
    val semPedido: StateFlow<List<ItemEquipe>> = equipe.semPedido(clubeId).comoEstado(viewModelScope, emptyList())
    val pedidos: StateFlow<List<PedidoItem>> = equipe.pedidos(clubeId).comoEstado(viewModelScope, emptyList())
    val prontos: StateFlow<List<ItemEquipe>> = equipe.prontosParaInvestidura(clubeId).comoEstado(viewModelScope, emptyList())
    val investiduras: StateFlow<List<InvestiduraItem>> = equipe.investidurasDoClube(clubeId).comoEstado(viewModelScope, emptyList())
    val membros: StateFlow<List<Pessoa>> = contas.membros(clubeId, listOf(Cargo.INSTRUTOR, Cargo.SECRETARIA, Cargo.DESBRAVADOR))
        .comoEstado(viewModelScope, emptyList())
    val regiao = MutableStateFlow<Regiao?>(null)

    init {
        viewModelScope.launch { regiao.value = capturar { contas.regiao(usuario.regiaoId) }.getOrNull() }
    }

    /** Coloca uma especialidade no calendário do clube. */
    fun planejar(codigo: String, periodo: String, instrutorId: Long?, aoCriar: () -> Unit) = executar("Especialidade adicionada ao calendário.") {
        equipe.planejar(usuario, codigo, periodo, instrutorId)
        aoCriar()
    }

    /** Troca o instrutor de uma turma. */
    fun designar(turmaId: Long, instrutorId: Long?) = executar("Instrutor designado.") { equipe.designarInstrutor(usuario, turmaId, instrutorId) }

    /** Pede à Associação todas as insígnias registradas. */
    fun fazerPedido() = executar("Pedido enviado à Associação.") { equipe.fazerPedido(usuario, semPedido.value.mapNotNull { it.registroId }) }

    /** Marca as insígnias do pedido como recebidas. */
    fun marcarRecebido(p: PedidoItem) = executar("Insígnias do pedido ${p.pedido.codigo} recebidas.") { equipe.marcarRecebido(usuario, p.pedido.id) }

    /** Agenda a investidura e convida o regional. */
    fun agendar(quando: String, local: String, aoAgendar: () -> Unit) = executar("Investidura agendada. O regional recebeu o convite.") {
        equipe.agendarInvestidura(usuario, quando, local, prontos.value.mapNotNull { it.registroId })
        aoAgendar()
    }

    /** Conclui a investidura depois da presença confirmada. */
    fun concluir(item: InvestiduraItem) = executar("Investidura concluída. As insígnias já podem ir para a faixa.") {
        equipe.concluirInvestidura(usuario, item.investidura.id)
    }
}

/** Itens que o instrutor confere na prova prática. */
data class DadosAvaliacao(
    val tentativa: com.dbv.estudamais.data.TentativaItem,
    val respostas: List<com.dbv.estudamais.data.RespostaDetalhe>,
    val itensPraticos: List<String>,
)

/** Avaliação prática e nota de um desbravador. */
class AvaliacaoViewModel(
    private val equipe: EquipeRepositorio,
    private val estudo: EstudoRepositorio,
    private val usuario: Usuario,
    private val inscricaoId: Long,
    tentativaId: Long,
    desbravadorNome: String,
) : AcoesViewModel() {
    val nomeDesbravador = desbravadorNome
    val dados = MutableStateFlow<DadosAvaliacao?>(null)
    val marcados = MutableStateFlow<Set<Int>>(emptySet())
    val nota = MutableStateFlow(9.0)
    val observacao = MutableStateFlow("")

    /** Aprovada ou reprovada depois que o instrutor decide. */
    val decisao = MutableStateFlow<Boolean?>(null)

    init {
        viewModelScope.launch {
            capturar {
                val t = estudo.tentativa(tentativaId) ?: throw com.dbv.estudamais.data.ErroDeRegra("Prova não encontrada.")
                val praticos = estudo.requisitosPraticos(t.tentativa.especialidadeCodigo).map { it.texto }
                    .ifEmpty { listOf("Cumpriu os requisitos práticos da especialidade na presença do instrutor") }
                DadosAvaliacao(t, estudo.respostas(tentativaId), praticos)
            }.onSuccess { dados.value = it }
                .onFailure { aviso.value = Aviso(mensagemAmigavel(it), erro = true) }
        }
    }

    /** Marca ou desmarca um item da prática. */
    fun alternar(i: Int) {
        marcados.value = if (i in marcados.value) marcados.value - i else marcados.value + i
    }

    /** A nota anda de meio em meio ponto, entre 0 e 10. */
    fun mudarNota(passo: Double) {
        nota.value = (nota.value + passo).coerceIn(0.0, 10.0)
    }

    /** Aprova com a nota escolhida. */
    fun aprovar() = executar(null) {
        equipe.avaliar(usuario, inscricaoId, nota.value, observacao.value, aprovado = true)
        decisao.value = true
    }

    /** Reprova e manda o desbravador de volta aos requisitos. */
    fun reprovar() = executar(null) {
        equipe.avaliar(usuario, inscricaoId, nota.value, observacao.value, aprovado = false)
        decisao.value = false
    }
}
