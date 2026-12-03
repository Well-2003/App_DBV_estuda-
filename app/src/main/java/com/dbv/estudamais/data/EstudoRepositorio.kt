package com.dbv.estudamais.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

/** Uma pergunta pronta para a tela, com as opções em ordem embaralhada. */
data class Questao(val pergunta: Pergunta, val ordem: List<Int>) {
    /** Texto das opções na ordem em que aparecem na tela. */
    val opcoes: List<String> get() = ordem.map { pergunta.opcoes[it] }

    /** Posição da opção certa na tela. */
    val certaNaTela: Int get() = ordem.indexOf(pergunta.correta)
}

/** Catálogo, estudo, treino e prova do desbravador. */
class EstudoRepositorio(private val db: AppDatabase) {
    private val conteudo = db.conteudo()
    private val processos = db.processos()
    private val tentativas = db.tentativas()

    /** Catálogo completo com o andamento do usuário. */
    fun catalogo(usuarioId: Long): Flow<List<EspecialidadeItem>> = conteudo.catalogo(usuarioId)
    /** Acompanha uma especialidade pelo código. */
    fun especialidade(codigo: String): Flow<Especialidade?> = conteudo.especialidade(codigo)
    /** Especialidades obrigatórias de classe. */
    fun obrigatorias(): Flow<List<Especialidade>> = conteudo.obrigatorias()
    /** Requisitos de uma especialidade. */
    fun requisitos(codigo: String): Flow<List<Requisito>> = conteudo.requisitos(codigo)
    /** Lições de uma especialidade com a marca de lida. */
    fun licoes(codigo: String, usuarioId: Long): Flow<List<LicaoItem>> = conteudo.licoes(codigo, usuarioId)
    /** Perguntas de uma especialidade. */
    fun perguntas(codigo: String): Flow<List<Pergunta>> = conteudo.perguntas(codigo)
    /** Inscrição mais recente do usuário numa especialidade. */
    fun inscricao(usuarioId: Long, codigo: String): Flow<Inscricao?> = processos.inscricaoDe(usuarioId, codigo)
    /** Último pedido de prova de uma inscrição. */
    fun ultimaLiberacao(inscricaoId: Long): Flow<Liberacao?> = processos.ultimaLiberacao(inscricaoId)
    /** Todas as especialidades do usuário com os dados do passaporte. */
    fun processos(usuarioId: Long): Flow<List<Processo>> = processos.processos(usuarioId)

    /** Busca uma lição pelo id. */
    suspend fun licao(id: Long): Licao? = conteudo.licao(id)
    /** Requisitos práticos, usados na avaliação do instrutor. */
    suspend fun requisitosPraticos(codigo: String): List<Requisito> = conteudo.requisitosPraticos(codigo)
    /** Marca a lição como lida pelo usuário. */
    suspend fun marcarLida(usuarioId: Long, licaoId: Long) = conteudo.marcarLida(LicaoLida(usuarioId, licaoId))

    /** Começa a especialidade: se a diretoria planejou uma turma, ela já vem com o instrutor. */
    suspend fun comecar(usuario: Usuario, codigo: String): Long = db.withTransaction {
        exigir(usuario.cargo == Cargo.DESBRAVADOR) { "Só desbravadores fazem especialidades." }
        val turma = usuario.clubeId?.let { processos.turmaDe(it, codigo) }
        processos.inserirInscricao(Inscricao(desbravadorId = usuario.id, especialidadeCodigo = codigo, turmaId = turma?.id, etapasConcluidas = 1))
    }

    /** A prova só abre com liberação do instrutor, o treino é sempre livre. */
    suspend fun pedirLiberacao(usuario: Usuario, inscricaoId: Long) = db.withTransaction {
        exigir(usuario.situacao == Situacao.APROVADO) { "Seu cadastro ainda espera a aprovação do instrutor." }
        val inscricao = processos.inscricao(inscricaoId)
        exigir(inscricao != null && inscricao.desbravadorId == usuario.id) { "Especialidade não encontrada." }
        exigir(inscricao!!.etapasConcluidas == 1) { "A prova desta especialidade já foi feita." }
        exigir(conteudo.listaDePerguntas(inscricao.especialidadeCodigo).isNotEmpty()) { "Esta especialidade ainda não tem prova no app." }
        val ultima = processos.ultimaLiberacaoAgora(inscricaoId)
        exigir(ultima == null || ultima.iniciadaEm != null) { "Já existe um pedido de liberação em aberto." }
        processos.inserirLiberacao(Liberacao(inscricaoId = inscricaoId))
    }

    /** O instrutor libera a prova com o tempo escolhido. */
    suspend fun liberar(instrutor: Usuario, liberacaoId: Long, tempoMin: Int) = db.withTransaction {
        exigir(instrutor.cargo in listOf(Cargo.INSTRUTOR, Cargo.DIRETOR) && instrutor.situacao == Situacao.APROVADO) {
            "Só o instrutor ou o diretor liberam a prova."
        }
        val liberacao = processos.liberacao(liberacaoId)
        exigir(liberacao != null && liberacao.liberadoEm == null) { "Este pedido já foi liberado." }
        processos.atualizarLiberacao(liberacao!!.copy(liberadoPorId = instrutor.id, liberadoEm = System.currentTimeMillis(), tempoLimiteMin = tempoMin))
    }

    /** Busca uma liberação pelo id. */
    suspend fun liberacao(id: Long): Liberacao? = processos.liberacao(id)

    /** Marca a prova como aberta, a partir daqui a liberação não serve para outra tentativa. */
    suspend fun iniciarProva(usuario: Usuario, liberacaoId: Long): Liberacao = db.withTransaction {
        val liberacao = processos.liberacao(liberacaoId)
        exigir(liberacao != null && liberacao.liberadoEm != null) { "Esta prova não está liberada." }
        exigir(liberacao!!.iniciadaEm == null) { "Esta liberação já foi usada. Peça uma nova ao instrutor." }
        val inscricao = processos.inscricao(liberacao.inscricaoId)
        exigir(inscricao?.desbravadorId == usuario.id) { "Esta prova é de outro desbravador." }
        liberacao.copy(iniciadaEm = System.currentTimeMillis()).also { processos.atualizarLiberacao(it) }
    }

    /** Sorteia as perguntas e embaralha as opções de cada uma. */
    suspend fun montarQuestoes(codigo: String, quantidade: Int): List<Questao> {
        val todas = conteudo.listaDePerguntas(codigo)
        exigir(todas.isNotEmpty()) { "Esta especialidade ainda não tem perguntas." }
        return todas.shuffled().take(quantidade).map { p -> Questao(p, p.opcoes.indices.shuffled()) }
    }

    /** Grava a tentativa. Na prova também gasta a liberação e avança a etapa se passou. */
    suspend fun entregar(
        usuario: Usuario,
        codigo: String,
        modo: String,
        liberacaoId: Long?,
        inicio: Long,
        questoes: List<Questao>,
        escolhasNaTela: List<Int?>,
    ): Long = db.withTransaction {
        val respostas = questoes.mapIndexed { i, q ->
            val naTela = escolhasNaTela.getOrNull(i)
            val original = naTela?.let { q.ordem[it] } ?: -1
            Resposta(tentativaId = 0, perguntaId = q.pergunta.id, escolhida = original, correta = original == q.pergunta.correta)
        }
        val acertos = respostas.count { it.correta }
        val percentual = if (questoes.isEmpty()) 0 else acertos * 100 / questoes.size
        val aprovado = percentual >= PERCENTUAL_MINIMO

        var inscricaoId: Long? = null
        if (modo == Modo.PROVA) {
            val liberacao = liberacaoId?.let { processos.liberacao(it) }
            exigir(liberacao != null && liberacao.iniciadaEm != null && !liberacao.usada) { "Esta prova não está liberada." }
            processos.atualizarLiberacao(liberacao!!.copy(usada = true))
            inscricaoId = liberacao.inscricaoId
            if (aprovado) processos.definirEtapas(liberacao.inscricaoId, 2)
        }

        tentativas.salvar(
            Tentativa(
                usuarioId = usuario.id, especialidadeCodigo = codigo, inscricaoId = inscricaoId, modo = modo,
                inicio = inicio, fim = System.currentTimeMillis(),
                acertos = acertos, total = questoes.size, percentual = percentual, aprovado = aprovado,
            ),
            respostas,
        )
    }

    /** Busca uma tentativa com os dados da especialidade. */
    suspend fun tentativa(id: Long): TentativaItem? = tentativas.tentativa(id)
    /** Respostas de uma tentativa com as perguntas. */
    suspend fun respostas(tentativaId: Long): List<RespostaDetalhe> = tentativas.respostas(tentativaId)

    /** Marca ou desmarca a insígnia como costurada na faixa. */
    suspend fun costurarFaixa(inscricaoId: Long, costurada: Boolean) = processos.definirFaixa(inscricaoId, costurada)
}
