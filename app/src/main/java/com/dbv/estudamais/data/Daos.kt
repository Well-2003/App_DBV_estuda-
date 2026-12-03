package com.dbv.estudamais.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Usuários, regiões, clubes e matrículas. */
@Dao
interface UsuarioDao {
    /** Insere um usuário e devolve o id. */
    @Insert
    suspend fun inserir(u: Usuario): Long

    /** Quantidade de usuários. */
    @Query("SELECT COUNT(*) FROM usuarios")
    suspend fun contar(): Int

    /** Busca um usuário pelo id. */
    @Query("SELECT * FROM usuarios WHERE id = :id")
    suspend fun porId(id: Long): Usuario?

    /** Acompanha um usuário. */
    @Query("SELECT * FROM usuarios WHERE id = :id")
    fun observar(id: Long): Flow<Usuario?>

    /** Login de quem não pertence a clube. */
    @Query("SELECT * FROM usuarios WHERE nome = :nome COLLATE NOCASE AND cargo = :cargo AND (:regiaoId IS NULL OR regiaoId = :regiaoId) AND clubeId IS NULL LIMIT 1")
    suspend fun semClube(nome: String, cargo: String, regiaoId: Long?): Usuario?

    /** Login de quem pertence a um clube. */
    @Query("SELECT * FROM usuarios WHERE nome = :nome COLLATE NOCASE AND clubeId = :clubeId LIMIT 1")
    suspend fun doClube(nome: String, clubeId: Long): Usuario?

    /** Grava a decisão sobre o cadastro e quem decidiu. */
    @Query("UPDATE usuarios SET situacao = :situacao, aprovadoPorId = :porId WHERE id = :id")
    suspend fun definirSituacao(id: Long, situacao: String, porId: Long)

    /** Muda a classe do desbravador. */
    @Query("UPDATE usuarios SET classe = :classe WHERE id = :id")
    suspend fun definirClasse(id: Long, classe: String)

    @Query(
        """SELECT u.id, u.nome, u.cargo, u.situacao, u.classe, u.criadoEm,
           c.nome AS clubeNome, r.nome AS regiaoNome
           FROM usuarios u LEFT JOIN clubes c ON c.id = u.clubeId LEFT JOIN regioes r ON r.id = u.regiaoId
           WHERE u.situacao = 'PENDENTE' AND u.cargo IN (:cargos)
           AND (:clubeId IS NULL OR u.clubeId = :clubeId)
           AND (:regiaoId IS NULL OR u.regiaoId = :regiaoId)
           ORDER BY u.criadoEm"""
    )
    /** Cadastros pendentes nos cargos pedidos, filtrados por clube ou região. */
    fun pendentes(cargos: List<String>, clubeId: Long?, regiaoId: Long?): Flow<List<Pessoa>>

    @Query(
        """SELECT u.id, u.nome, u.cargo, u.situacao, u.classe, u.criadoEm,
           c.nome AS clubeNome, r.nome AS regiaoNome
           FROM usuarios u LEFT JOIN clubes c ON c.id = u.clubeId LEFT JOIN regioes r ON r.id = u.regiaoId
           WHERE u.situacao = 'APROVADO' AND u.cargo IN (:cargos)
           AND (:clubeId IS NULL OR u.clubeId = :clubeId)
           AND (:regiaoId IS NULL OR u.regiaoId = :regiaoId)
           ORDER BY u.nome"""
    )
    /** Usuários aprovados nos cargos pedidos, filtrados por clube ou região. */
    fun aprovados(cargos: List<String>, clubeId: Long?, regiaoId: Long?): Flow<List<Pessoa>>

    /** Insere uma região. */
    @Insert
    suspend fun inserirRegiao(r: Regiao): Long

    /** Todas as regiões, por associação e número. */
    @Query("SELECT * FROM regioes ORDER BY associacao, CAST(numero AS INTEGER), nome")
    fun regioes(): Flow<List<Regiao>>

    /** Busca uma região pelo id. */
    @Query("SELECT * FROM regioes WHERE id = :id")
    suspend fun regiao(id: Long): Regiao?

    /** Quantas regiões têm o mesmo nome na associação. */
    @Query("SELECT COUNT(*) FROM regioes WHERE nome = :nome COLLATE NOCASE AND associacao = :associacao COLLATE NOCASE")
    suspend fun contarRegioesComNome(nome: String, associacao: String): Int

    /** Quantidade de regiões. */
    @Query("SELECT COUNT(*) FROM regioes")
    suspend fun contarRegioes(): Int

    /** Busca a região pela sigla da associação e pelo número. */
    @Query("SELECT * FROM regioes WHERE associacao = :associacao AND numero = :numero LIMIT 1")
    suspend fun regiaoPor(associacao: String, numero: String): Regiao?

    /** Busca um clube pelo nome dentro da região. */
    @Query("SELECT * FROM clubes WHERE regiaoId = :regiaoId AND nome = :nome COLLATE NOCASE LIMIT 1")
    suspend fun clubePorNome(regiaoId: Long, nome: String): Clube?

    /** Insere várias regiões. */
    @Insert
    suspend fun inserirRegioes(lista: List<Regiao>)

    /** Insere um clube e devolve o id. */
    @Insert
    suspend fun inserirClube(c: Clube): Long

    /** Clubes de uma região. */
    @Query("SELECT * FROM clubes WHERE regiaoId = :regiaoId ORDER BY nome")
    fun clubesDaRegiao(regiaoId: Long): Flow<List<Clube>>

    /** Busca um clube pelo id. */
    @Query("SELECT * FROM clubes WHERE id = :id")
    suspend fun clube(id: Long): Clube?

    /** Quantos clubes têm o mesmo nome na região. */
    @Query("SELECT COUNT(*) FROM clubes WHERE regiaoId = :regiaoId AND nome = :nome COLLATE NOCASE")
    suspend fun contarClubesComNome(regiaoId: Long, nome: String): Int

    @Query(
        """SELECT c.*, r.nome AS regiaoNome, r.numero AS regiaoNumero, r.associacao AS associacao,
           (SELECT COUNT(*) FROM usuarios u WHERE u.clubeId = c.id AND u.situacao = 'APROVADO') AS membros
           FROM clubes c JOIN regioes r ON r.id = c.regiaoId
           WHERE (:regiaoId IS NULL OR c.regiaoId = :regiaoId) ORDER BY c.nome"""
    )
    /** Clubes com os dados da região e a quantidade de membros. */
    fun clubesComRegiao(regiaoId: Long?): Flow<List<ClubeComRegiao>>

    /** Insere um bloco de identificação. */
    @Insert
    suspend fun inserirMatricula(m: Matricula): Long

    /** Blocos de identificação de um desbravador. */
    @Query("SELECT * FROM matriculas WHERE usuarioId = :usuarioId ORDER BY ano")
    fun matriculas(usuarioId: Long): Flow<List<Matricula>>

    /** Bloco de identificação de um ano. */
    @Query("SELECT * FROM matriculas WHERE usuarioId = :usuarioId AND ano = :ano LIMIT 1")
    suspend fun matricula(usuarioId: Long, ano: Int): Matricula?

    /** Atualiza um bloco de identificação. */
    @Update
    suspend fun atualizarMatricula(m: Matricula)
}

/** Catálogo, requisitos, lições e perguntas. */
@Dao
interface ConteudoDao {
    /** Insere ou substitui especialidades. */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun inserirEspecialidades(lista: List<Especialidade>)

    /** Insere requisitos. */
    @Insert
    suspend fun inserirRequisitos(lista: List<Requisito>)

    /** Insere lições. */
    @Insert
    suspend fun inserirLicoes(lista: List<Licao>)

    /** Insere perguntas. */
    @Insert
    suspend fun inserirPerguntas(lista: List<Pergunta>)

    /** Quantidade de especialidades. */
    @Query("SELECT COUNT(*) FROM especialidades")
    suspend fun contarEspecialidades(): Int

    @Query(
        """SELECT e.*,
           (SELECT COUNT(*) FROM perguntas p WHERE p.especialidadeCodigo = e.codigo) AS qtdPerguntas,
           (SELECT MAX(i.etapasConcluidas) FROM inscricoes i WHERE i.especialidadeCodigo = e.codigo AND i.desbravadorId = :usuarioId) AS etapas
           FROM especialidades e ORDER BY e.area, e.codigo"""
    )
    /** Catálogo com a quantidade de perguntas e o andamento do usuário. */
    fun catalogo(usuarioId: Long): Flow<List<EspecialidadeItem>>

    /** Acompanha uma especialidade. */
    @Query("SELECT * FROM especialidades WHERE codigo = :codigo")
    fun especialidade(codigo: String): Flow<Especialidade?>

    /** Especialidades obrigatórias de classe. */
    @Query("SELECT * FROM especialidades WHERE classe IS NOT NULL ORDER BY codigo")
    fun obrigatorias(): Flow<List<Especialidade>>

    /** Requisitos de uma especialidade, na ordem. */
    @Query("SELECT * FROM requisitos WHERE especialidadeCodigo = :codigo ORDER BY ordem")
    fun requisitos(codigo: String): Flow<List<Requisito>>

    /** Só os requisitos práticos. */
    @Query("SELECT * FROM requisitos WHERE especialidadeCodigo = :codigo AND pratico = 1 ORDER BY ordem")
    suspend fun requisitosPraticos(codigo: String): List<Requisito>

    @Query(
        """SELECT l.*, EXISTS(SELECT 1 FROM licoes_lidas ll WHERE ll.licaoId = l.id AND ll.usuarioId = :usuarioId) AS lida
           FROM licoes l WHERE l.especialidadeCodigo = :codigo ORDER BY l.ordem"""
    )
    /** Lições com a marca de lida pelo usuário. */
    fun licoes(codigo: String, usuarioId: Long): Flow<List<LicaoItem>>

    /** Busca uma lição pelo id. */
    @Query("SELECT * FROM licoes WHERE id = :id")
    suspend fun licao(id: Long): Licao?

    /** Marca uma lição como lida, sem repetir. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun marcarLida(l: LicaoLida)

    /** Acompanha as perguntas de uma especialidade. */
    @Query("SELECT * FROM perguntas WHERE especialidadeCodigo = :codigo ORDER BY id")
    fun perguntas(codigo: String): Flow<List<Pergunta>>

    /** Perguntas de uma especialidade, para montar a prova. */
    @Query("SELECT * FROM perguntas WHERE especialidadeCodigo = :codigo")
    suspend fun listaDePerguntas(codigo: String): List<Pergunta>
}

/** Inscrições e as etapas até a investidura. */
@Dao
interface ProcessoDao {
    /** Insere uma inscrição. */
    @Insert
    suspend fun inserirInscricao(i: Inscricao): Long

    /** Busca uma inscrição pelo id. */
    @Query("SELECT * FROM inscricoes WHERE id = :id")
    suspend fun inscricao(id: Long): Inscricao?

    /** Inscrição mais recente do usuário numa especialidade. */
    @Query("SELECT * FROM inscricoes WHERE desbravadorId = :usuarioId AND especialidadeCodigo = :codigo ORDER BY id DESC LIMIT 1")
    fun inscricaoDe(usuarioId: Long, codigo: String): Flow<Inscricao?>

    /** Grava quantas etapas foram concluídas. */
    @Query("UPDATE inscricoes SET etapasConcluidas = :etapas WHERE id = :id")
    suspend fun definirEtapas(id: Long, etapas: Int)

    /** Grava se a insígnia foi costurada na faixa. */
    @Query("UPDATE inscricoes SET faixaCosturada = :costurada WHERE id = :id")
    suspend fun definirFaixa(id: Long, costurada: Boolean)

    @Query(
        """SELECT i.*, e.nome AS nome, e.area AS area, e.imagem AS imagem,
           (SELECT u.nome FROM turmas t JOIN usuarios u ON u.id = t.instrutorId WHERE t.id = i.turmaId) AS instrutorDesignado,
           r.data AS registroData, r.instrutorNome AS registroInstrutor, r.nota AS registroNota,
           r.regiaoNumero AS reg, r.associacao AS associacao,
           inv.quando AS investiduraQuando, inv.situacao AS investiduraSituacao
           FROM inscricoes i JOIN especialidades e ON e.codigo = i.especialidadeCodigo
           LEFT JOIN registros r ON r.inscricaoId = i.id
           LEFT JOIN investiduras inv ON inv.id = r.investiduraId
           WHERE i.desbravadorId = :usuarioId ORDER BY i.criadaEm DESC"""
    )
    /** Especialidades do usuário com registro e investidura. */
    fun processos(usuarioId: Long): Flow<List<Processo>>

    /** Insere um pedido de prova. */
    @Insert
    suspend fun inserirLiberacao(l: Liberacao): Long

    /** Atualiza um pedido de prova. */
    @Update
    suspend fun atualizarLiberacao(l: Liberacao)

    /** Acompanha o último pedido de prova da inscrição. */
    @Query("SELECT * FROM liberacoes WHERE inscricaoId = :inscricaoId ORDER BY id DESC LIMIT 1")
    fun ultimaLiberacao(inscricaoId: Long): Flow<Liberacao?>

    /** Busca um pedido de prova pelo id. */
    @Query("SELECT * FROM liberacoes WHERE id = :id")
    suspend fun liberacao(id: Long): Liberacao?

    /** Último pedido de prova da inscrição, lido uma vez. */
    @Query("SELECT * FROM liberacoes WHERE inscricaoId = :inscricaoId ORDER BY id DESC LIMIT 1")
    suspend fun ultimaLiberacaoAgora(inscricaoId: Long): Liberacao?

    /** Aba Liberar do instrutor. */
    @Query(
        """SELECT i.id AS inscricaoId, u.id AS desbravadorId, u.nome AS desbravadorNome, u.classe AS classe,
           e.codigo AS codigo, e.nome AS especialidade, e.imagem AS imagem, l.pedidoEm AS quando, l.id AS liberacaoId
           FROM liberacoes l JOIN inscricoes i ON i.id = l.inscricaoId
           JOIN usuarios u ON u.id = i.desbravadorId JOIN especialidades e ON e.codigo = i.especialidadeCodigo
           WHERE l.liberadoEm IS NULL AND u.clubeId = :clubeId ORDER BY l.pedidoEm"""
    )
    fun pedidosDeLiberacao(clubeId: Long): Flow<List<ItemEquipe>>

    /** Aba Avaliar do instrutor: passou na prova e ainda não tem avaliação aprovada. */
    @Query(
        """SELECT i.id AS inscricaoId, u.id AS desbravadorId, u.nome AS desbravadorNome, u.classe AS classe,
           e.codigo AS codigo, e.nome AS especialidade, e.imagem AS imagem, t.fim AS quando,
           t.percentual AS percentual, t.id AS tentativaId
           FROM inscricoes i JOIN usuarios u ON u.id = i.desbravadorId
           JOIN especialidades e ON e.codigo = i.especialidadeCodigo
           JOIN tentativas t ON t.id = (SELECT t2.id FROM tentativas t2 WHERE t2.inscricaoId = i.id AND t2.modo = 'PROVA' AND t2.aprovado = 1 ORDER BY t2.fim DESC LIMIT 1)
           WHERE i.etapasConcluidas = 2 AND u.clubeId = :clubeId
           AND NOT EXISTS (SELECT 1 FROM avaliacoes a WHERE a.inscricaoId = i.id AND a.aprovado = 1)
           ORDER BY t.fim"""
    )
    fun paraAvaliar(clubeId: Long): Flow<List<ItemEquipe>>

    /** Insere uma avaliação. */
    @Insert
    suspend fun inserirAvaliacao(a: Avaliacao): Long

    /** Aba Aprovados do instrutor: aprovados que ainda não foram para a secretaria. */
    @Query(
        """SELECT i.id AS inscricaoId, u.id AS desbravadorId, u.nome AS desbravadorNome, u.classe AS classe,
           e.codigo AS codigo, e.nome AS especialidade, e.imagem AS imagem, a.data AS quando,
           a.id AS avaliacaoId, a.nota AS nota
           FROM avaliacoes a JOIN inscricoes i ON i.id = a.inscricaoId
           JOIN usuarios u ON u.id = i.desbravadorId JOIN especialidades e ON e.codigo = i.especialidadeCodigo
           WHERE a.aprovado = 1 AND a.enviadaEm IS NULL AND u.clubeId = :clubeId ORDER BY a.data"""
    )
    fun aprovadosNaoEnviados(clubeId: Long): Flow<List<ItemEquipe>>

    /** Marca avaliações como enviadas à secretaria. */
    @Query("UPDATE avaliacoes SET enviadaEm = :agora WHERE id IN (:ids)")
    suspend fun marcarEnviadas(ids: List<Long>, agora: Long)

    /** Leva as inscrições das avaliações para a etapa de registro. */
    @Query("UPDATE inscricoes SET etapasConcluidas = 3 WHERE id IN (SELECT inscricaoId FROM avaliacoes WHERE id IN (:avaliacaoIds))")
    suspend fun avancarParaRegistro(avaliacaoIds: List<Long>)

    /** Aba Para registrar da secretaria. */
    @Query(
        """SELECT i.id AS inscricaoId, u.id AS desbravadorId, u.nome AS desbravadorNome, u.classe AS classe,
           e.codigo AS codigo, e.nome AS especialidade, e.imagem AS imagem, a.enviadaEm AS quando,
           a.nota AS nota, ins.nome AS instrutorNome
           FROM inscricoes i JOIN usuarios u ON u.id = i.desbravadorId
           JOIN especialidades e ON e.codigo = i.especialidadeCodigo
           JOIN avaliacoes a ON a.id = (SELECT a2.id FROM avaliacoes a2 WHERE a2.inscricaoId = i.id AND a2.aprovado = 1 ORDER BY a2.data DESC LIMIT 1)
           JOIN usuarios ins ON ins.id = a.instrutorId
           WHERE i.etapasConcluidas = 3 AND u.clubeId = :clubeId
           AND NOT EXISTS (SELECT 1 FROM registros r WHERE r.inscricaoId = i.id)
           ORDER BY a.enviadaEm"""
    )
    fun paraRegistrar(clubeId: Long): Flow<List<ItemEquipe>>

    /** Insere a linha do passaporte. */
    @Insert
    suspend fun inserirRegistro(r: Registro): Long

    /** Registros do clube, filtrados pelo andamento do pedido e da investidura. */
    @Query(
        """SELECT i.id AS inscricaoId, u.id AS desbravadorId, u.nome AS desbravadorNome, u.classe AS classe,
           e.codigo AS codigo, e.nome AS especialidade, e.imagem AS imagem, r.data AS quando,
           r.nota AS nota, r.instrutorNome AS instrutorNome, r.id AS registroId
           FROM registros r JOIN inscricoes i ON i.id = r.inscricaoId
           JOIN usuarios u ON u.id = i.desbravadorId JOIN especialidades e ON e.codigo = i.especialidadeCodigo
           WHERE u.clubeId = :clubeId ORDER BY r.data DESC"""
    )
    fun registrados(clubeId: Long): Flow<List<ItemEquipe>>

    @Query(
        """SELECT i.id AS inscricaoId, u.id AS desbravadorId, u.nome AS desbravadorNome, u.classe AS classe,
           e.codigo AS codigo, e.nome AS especialidade, e.imagem AS imagem, r.data AS quando, r.id AS registroId
           FROM registros r JOIN inscricoes i ON i.id = r.inscricaoId
           JOIN usuarios u ON u.id = i.desbravadorId JOIN especialidades e ON e.codigo = i.especialidadeCodigo
           WHERE u.clubeId = :clubeId AND r.pedidoId IS NULL ORDER BY e.codigo, u.nome"""
    )
    fun semPedido(clubeId: Long): Flow<List<ItemEquipe>>

    @Query(
        """SELECT i.id AS inscricaoId, u.id AS desbravadorId, u.nome AS desbravadorNome, u.classe AS classe,
           e.codigo AS codigo, e.nome AS especialidade, e.imagem AS imagem, r.data AS quando, r.id AS registroId
           FROM registros r JOIN inscricoes i ON i.id = r.inscricaoId
           JOIN usuarios u ON u.id = i.desbravadorId JOIN especialidades e ON e.codigo = i.especialidadeCodigo
           JOIN pedidos_insignia p ON p.id = r.pedidoId
           WHERE u.clubeId = :clubeId AND p.recebido = 1 AND r.investiduraId IS NULL ORDER BY u.nome"""
    )
    fun prontosParaInvestidura(clubeId: Long): Flow<List<ItemEquipe>>

    @Query(
        """SELECT i.id AS inscricaoId, u.id AS desbravadorId, u.nome AS desbravadorNome, u.classe AS classe,
           e.codigo AS codigo, e.nome AS especialidade, e.imagem AS imagem, r.data AS quando, r.id AS registroId
           FROM registros r JOIN inscricoes i ON i.id = r.inscricaoId
           JOIN usuarios u ON u.id = i.desbravadorId JOIN especialidades e ON e.codigo = i.especialidadeCodigo
           WHERE r.investiduraId = :investiduraId ORDER BY u.nome"""
    )
    fun daInvestidura(investiduraId: Long): Flow<List<ItemEquipe>>

    /** Insere um pedido de insígnias. */
    @Insert
    suspend fun inserirPedido(p: PedidoInsignia): Long

    /** Quantidade de pedidos do clube, para numerar o próximo. */
    @Query("SELECT COUNT(*) FROM pedidos_insignia WHERE clubeId = :clubeId")
    suspend fun contarPedidos(clubeId: Long): Int

    /** Liga registros a um pedido. */
    @Query("UPDATE registros SET pedidoId = :pedidoId WHERE id IN (:registroIds)")
    suspend fun ligarAoPedido(registroIds: List<Long>, pedidoId: Long)

    @Query(
        """SELECT p.*, (SELECT COUNT(*) FROM registros r WHERE r.pedidoId = p.id) AS quantidade
           FROM pedidos_insignia p WHERE p.clubeId = :clubeId ORDER BY p.criadoEm DESC"""
    )
    /** Pedidos do clube com a quantidade de insígnias. */
    fun pedidos(clubeId: Long): Flow<List<PedidoItem>>

    /** Marca um pedido como recebido. */
    @Query("UPDATE pedidos_insignia SET recebido = 1 WHERE id = :pedidoId")
    suspend fun marcarRecebido(pedidoId: Long)

    /** Avança a etapa das inscrições de um pedido. */
    @Query("UPDATE inscricoes SET etapasConcluidas = :etapas WHERE id IN (SELECT inscricaoId FROM registros WHERE pedidoId = :pedidoId)")
    suspend fun avancarDoPedido(pedidoId: Long, etapas: Int)

    /** Insere uma investidura. */
    @Insert
    suspend fun inserirInvestidura(i: Investidura): Long

    /** Busca uma investidura pelo id. */
    @Query("SELECT * FROM investiduras WHERE id = :id")
    suspend fun investidura(id: Long): Investidura?

    /** Atualiza uma investidura. */
    @Update
    suspend fun atualizarInvestidura(i: Investidura)

    /** Liga registros a uma investidura. */
    @Query("UPDATE registros SET investiduraId = :investiduraId WHERE id IN (:registroIds)")
    suspend fun ligarAInvestidura(registroIds: List<Long>, investiduraId: Long)

    /** Conclui a sexta etapa das inscrições da investidura. */
    @Query("UPDATE inscricoes SET etapasConcluidas = 6 WHERE id IN (SELECT inscricaoId FROM registros WHERE investiduraId = :investiduraId)")
    suspend fun concluirDaInvestidura(investiduraId: Long)

    @Query(
        """SELECT inv.*, c.nome AS clubeNome,
           (SELECT COUNT(*) FROM registros r WHERE r.investiduraId = inv.id) AS insignias,
           (SELECT COUNT(DISTINCT i.desbravadorId) FROM registros r JOIN inscricoes i ON i.id = r.inscricaoId WHERE r.investiduraId = inv.id) AS pessoas
           FROM investiduras inv JOIN clubes c ON c.id = inv.clubeId
           WHERE (:clubeId IS NULL OR inv.clubeId = :clubeId) AND (:regiaoId IS NULL OR c.regiaoId = :regiaoId)
           ORDER BY inv.id DESC"""
    )
    /** Investiduras de um clube ou de uma região, com as quantidades. */
    fun investiduras(clubeId: Long?, regiaoId: Long?): Flow<List<InvestiduraItem>>

    /** Insere uma turma no calendário. */
    @Insert
    suspend fun inserirTurma(t: Turma): Long

    /** Troca o instrutor de uma turma. */
    @Query("UPDATE turmas SET instrutorId = :instrutorId WHERE id = :turmaId")
    suspend fun definirInstrutor(turmaId: Long, instrutorId: Long?)

    /** Turma mais recente do clube numa especialidade. */
    @Query("SELECT * FROM turmas WHERE clubeId = :clubeId AND especialidadeCodigo = :codigo ORDER BY id DESC LIMIT 1")
    suspend fun turmaDe(clubeId: Long, codigo: String): Turma?

    @Query(
        """SELECT t.*, e.nome AS especialidade, e.imagem AS imagem, e.classe AS classeExigida, u.nome AS instrutorNome,
           (SELECT COUNT(*) FROM inscricoes i WHERE i.turmaId = t.id) AS inscritos
           FROM turmas t JOIN especialidades e ON e.codigo = t.especialidadeCodigo
           LEFT JOIN usuarios u ON u.id = t.instrutorId
           WHERE t.clubeId = :clubeId ORDER BY t.id DESC"""
    )
    /** Calendário do clube com os dados de cada turma. */
    fun turmas(clubeId: Long): Flow<List<TurmaItem>>
}

/** Tentativas de treino e prova. */
@Dao
abstract class TentativaDao {
    /** Insere uma tentativa. */
    @Insert
    abstract suspend fun inserirTentativa(t: Tentativa): Long

    /** Insere as respostas de uma tentativa. */
    @Insert
    abstract suspend fun inserirRespostas(r: List<Resposta>)

    /** Grava a tentativa e as respostas juntas, ou nenhuma das duas. */
    @Transaction
    open suspend fun salvar(t: Tentativa, respostas: List<Resposta>): Long {
        val id = inserirTentativa(t)
        inserirRespostas(respostas.map { it.copy(tentativaId = id) })
        return id
    }

    @Query(
        """SELECT t.*, e.nome AS especialidade, e.imagem AS imagem
           FROM tentativas t JOIN especialidades e ON e.codigo = t.especialidadeCodigo WHERE t.id = :id"""
    )
    /** Busca uma tentativa com os dados da especialidade. */
    abstract suspend fun tentativa(id: Long): TentativaItem?

    @Query(
        """SELECT r.*, p.enunciado AS enunciado, p.opcoes AS opcoes, p.correta AS indiceCorreto, p.explicacao AS explicacao
           FROM respostas r JOIN perguntas p ON p.id = r.perguntaId WHERE r.tentativaId = :tentativaId ORDER BY r.id"""
    )
    /** Respostas de uma tentativa com as perguntas. */
    abstract suspend fun respostas(tentativaId: Long): List<RespostaDetalhe>
}

/** Cache do versículo do dia. */
@Dao
interface VersiculoDao {
    /** Insere ou substitui o versículo salvo. */
    @Upsert
    suspend fun salvar(v: Versiculo)

    /** Acompanha o versículo salvo. */
    @Query("SELECT * FROM versiculo WHERE id = 1")
    fun observar(): Flow<Versiculo?>

    /** Versículo salvo, lido uma vez. */
    @Query("SELECT * FROM versiculo WHERE id = 1")
    suspend fun ultimo(): Versiculo?
}
