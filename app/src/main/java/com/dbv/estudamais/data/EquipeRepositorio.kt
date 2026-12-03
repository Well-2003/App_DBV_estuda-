package com.dbv.estudamais.data

import androidx.room.withTransaction
import kotlinx.coroutines.flow.Flow

/** Etapas do processo feitas pela equipe do clube e pelo regional. */
class EquipeRepositorio(private val db: AppDatabase) {
    private val dao = db.processos()
    private val usuarios = db.usuarios()

    /** Pedidos de prova esperando o instrutor. */
    fun pedidosDeLiberacao(clubeId: Long): Flow<List<ItemEquipe>> = dao.pedidosDeLiberacao(clubeId)
    /** Desbravadores que passaram na prova e esperam a avaliação prática. */
    fun paraAvaliar(clubeId: Long): Flow<List<ItemEquipe>> = dao.paraAvaliar(clubeId)
    /** Aprovados que ainda não foram enviados à secretaria. */
    fun aprovadosNaoEnviados(clubeId: Long): Flow<List<ItemEquipe>> = dao.aprovadosNaoEnviados(clubeId)
    /** Aprovados esperando o registro da secretaria. */
    fun paraRegistrar(clubeId: Long): Flow<List<ItemEquipe>> = dao.paraRegistrar(clubeId)
    /** Especialidades já registradas no clube. */
    fun registrados(clubeId: Long): Flow<List<ItemEquipe>> = dao.registrados(clubeId)
    /** Registros que ainda não entraram num pedido de insígnia. */
    fun semPedido(clubeId: Long): Flow<List<ItemEquipe>> = dao.semPedido(clubeId)
    /** Insígnias recebidas que ainda não têm investidura. */
    fun prontosParaInvestidura(clubeId: Long): Flow<List<ItemEquipe>> = dao.prontosParaInvestidura(clubeId)
    /** Quem recebe insígnia numa investidura. */
    fun daInvestidura(investiduraId: Long): Flow<List<ItemEquipe>> = dao.daInvestidura(investiduraId)
    /** Pedidos de insígnia do clube. */
    fun pedidos(clubeId: Long): Flow<List<PedidoItem>> = dao.pedidos(clubeId)
    /** Calendário de especialidades do clube. */
    fun turmas(clubeId: Long): Flow<List<TurmaItem>> = dao.turmas(clubeId)
    /** Investiduras de um clube. */
    fun investidurasDoClube(clubeId: Long): Flow<List<InvestiduraItem>> = dao.investiduras(clubeId, null)
    /** Investiduras de todos os clubes de uma região. */
    fun investidurasDaRegiao(regiaoId: Long): Flow<List<InvestiduraItem>> = dao.investiduras(null, regiaoId)

    /** Busca uma inscrição pelo id. */
    suspend fun inscricao(id: Long): Inscricao? = dao.inscricao(id)

    /** Etapa 3: nota mínima 7 e prática conferida para aprovar. */
    suspend fun avaliar(instrutor: Usuario, inscricaoId: Long, nota: Double, observacao: String, aprovado: Boolean) = db.withTransaction {
        exigirCargo(instrutor, Cargo.INSTRUTOR, Cargo.DIRETOR)
        val inscricao = dao.inscricao(inscricaoId)
        exigir(inscricao != null && inscricao.etapasConcluidas == 2) { "Este desbravador não está esperando avaliação." }
        exigir(nota in 0.0..10.0) { "A nota precisa estar entre 0 e 10." }
        if (aprovado) exigir(nota >= NOTA_MINIMA_AVALIACAO) { "Para aprovar, a nota precisa ser 7,0 ou mais." }
        dao.inserirAvaliacao(
            Avaliacao(inscricaoId = inscricaoId, instrutorId = instrutor.id, nota = nota, observacao = observacao.trim(), aprovado = aprovado),
        )
        // Reprovado volta para os requisitos e precisa de nova liberação
        if (!aprovado) dao.definirEtapas(inscricaoId, 1)
    }

    /** Envia os aprovados à secretaria e avança a etapa para o registro. */
    suspend fun enviarASecretaria(instrutor: Usuario, avaliacaoIds: List<Long>) = db.withTransaction {
        exigirCargo(instrutor, Cargo.INSTRUTOR, Cargo.DIRETOR)
        exigir(avaliacaoIds.isNotEmpty()) { "Não há aprovados para enviar." }
        dao.marcarEnviadas(avaliacaoIds, System.currentTimeMillis())
        dao.avancarParaRegistro(avaliacaoIds)
    }

    /** Etapa 4: a linha do passaporte guarda instrutor, nota, região e associação. */
    suspend fun registrar(secretaria: Usuario, item: ItemEquipe) = db.withTransaction {
        exigirCargo(secretaria, Cargo.SECRETARIA, Cargo.DIRETOR)
        val inscricao = dao.inscricao(item.inscricaoId)
        exigir(inscricao != null && inscricao.etapasConcluidas == 3) { "Esta especialidade não está esperando registro." }
        val regiao = secretaria.regiaoId?.let { usuarios.regiao(it) }
        exigir(regiao != null) { "Clube sem região cadastrada." }
        dao.inserirRegistro(
            Registro(
                inscricaoId = item.inscricaoId, secretariaId = secretaria.id,
                instrutorNome = item.instrutorNome ?: "", nota = item.nota ?: 0.0,
                regiaoNumero = regiao!!.numero, associacao = regiao.associacao,
            ),
        )
        dao.definirEtapas(item.inscricaoId, 4)
    }

    /** Etapa 5: um pedido junta todas as insígnias registradas que ainda não foram pedidas. */
    suspend fun fazerPedido(diretor: Usuario, registroIds: List<Long>) = db.withTransaction {
        exigirCargo(diretor, Cargo.DIRETOR)
        exigir(registroIds.isNotEmpty()) { "Não há insígnias para pedir." }
        val clubeId = diretor.clubeId!!
        val numero = dao.contarPedidos(clubeId) + 1
        val codigo = "P-${ContaRepositorio.anoAtual()}-%03d".format(numero)
        val pedidoId = dao.inserirPedido(PedidoInsignia(clubeId = clubeId, codigo = codigo))
        dao.ligarAoPedido(registroIds, pedidoId)
    }

    /** Marca o pedido como recebido e avança a etapa da insígnia. */
    suspend fun marcarRecebido(diretor: Usuario, pedidoId: Long) = db.withTransaction {
        exigirCargo(diretor, Cargo.DIRETOR)
        dao.marcarRecebido(pedidoId)
        dao.avancarDoPedido(pedidoId, 5)
    }

    /** Etapa 1: a diretoria põe a especialidade no calendário do clube. */
    suspend fun planejar(diretor: Usuario, codigo: String, periodo: String, instrutorId: Long?) {
        exigirCargo(diretor, Cargo.DIRETOR)
        exigir(periodo.isNotBlank()) { "Informe o período, por exemplo Ago a Out." }
        dao.inserirTurma(
            Turma(clubeId = diretor.clubeId!!, especialidadeCodigo = codigo, instrutorId = instrutorId, periodo = periodo.trim(), ano = ContaRepositorio.anoAtual()),
        )
    }

    /** Troca o instrutor de uma turma do calendário. */
    suspend fun designarInstrutor(diretor: Usuario, turmaId: Long, instrutorId: Long?) {
        exigirCargo(diretor, Cargo.DIRETOR)
        dao.definirInstrutor(turmaId, instrutorId)
    }

    /** Etapa 6: a investidura recebe todas as insígnias que já chegaram. */
    suspend fun agendarInvestidura(diretor: Usuario, quando: String, local: String, registroIds: List<Long>) = db.withTransaction {
        exigirCargo(diretor, Cargo.DIRETOR)
        exigir(quando.isNotBlank() && local.isNotBlank()) { "Informe data, hora e local." }
        exigir(registroIds.isNotEmpty()) { "Não há insígnias recebidas para entregar." }
        val id = dao.inserirInvestidura(Investidura(clubeId = diretor.clubeId!!, quando = quando.trim(), local = local.trim()))
        dao.ligarAInvestidura(registroIds, id)
    }

    /** O regional confirma que vai à investidura. */
    suspend fun confirmarPresenca(regional: Usuario, investiduraId: Long) = db.withTransaction {
        exigirCargo(regional, Cargo.REGIONAL)
        val inv = dao.investidura(investiduraId)
        exigir(inv != null && inv.situacao == SituacaoInvestidura.CONVITE) { "Esta investidura não espera confirmação." }
        val clube = usuarios.clube(inv!!.clubeId)
        exigir(clube?.regiaoId == regional.regiaoId) { "Esta investidura é de outra região." }
        dao.atualizarInvestidura(inv.copy(situacao = SituacaoInvestidura.CONFIRMADA, regionalId = regional.id))
    }

    /** Só conclui com o regional confirmado, porque a entrega é em cerimônia oficial. */
    suspend fun concluirInvestidura(diretor: Usuario, investiduraId: Long) = db.withTransaction {
        exigirCargo(diretor, Cargo.DIRETOR)
        val inv = dao.investidura(investiduraId)
        exigir(inv != null && inv.clubeId == diretor.clubeId) { "Investidura não encontrada." }
        exigir(inv!!.situacao == SituacaoInvestidura.CONFIRMADA) { "Espere o regional confirmar a presença." }
        dao.atualizarInvestidura(inv.copy(situacao = SituacaoInvestidura.REALIZADA, realizadaEm = System.currentTimeMillis()))
        dao.concluirDaInvestidura(investiduraId)
    }

    /** Garante que o usuário está aprovado num dos cargos pedidos. */
    private fun exigirCargo(u: Usuario, vararg cargos: String) {
        exigir(u.situacao == Situacao.APROVADO && u.cargo in cargos) { "Seu cargo não permite esta ação." }
    }
}
