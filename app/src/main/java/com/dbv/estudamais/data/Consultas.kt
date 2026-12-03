package com.dbv.estudamais.data

import androidx.room.Embedded

// Resultados de consultas que juntam mais de uma tabela

/** Usuário com o nome do clube e da região, para as listas de aprovação. */
data class Pessoa(
    val id: Long,
    val nome: String,
    val cargo: String,
    val situacao: String,
    val classe: String?,
    val criadoEm: Long,
    val clubeNome: String?,
    val regiaoNome: String?,
)

/** Clube com os dados da região e a quantidade de membros aprovados. */
data class ClubeComRegiao(
    @Embedded val clube: Clube,
    val regiaoNome: String,
    val regiaoNumero: String,
    val associacao: String,
    val membros: Int,
)

/** Linha do catálogo com a quantidade de perguntas e o andamento do usuário. */
data class EspecialidadeItem(
    @Embedded val especialidade: Especialidade,
    val qtdPerguntas: Int,
    /** Etapas concluídas pelo usuário, null se ele ainda não começou. */
    val etapas: Int?,
)

/** Lição com a marca de lida pelo usuário. */
data class LicaoItem(
    @Embedded val licao: Licao,
    val lida: Boolean,
)

/** Uma especialidade do desbravador com tudo o que aparece no passaporte. */
data class Processo(
    @Embedded val inscricao: Inscricao,
    val nome: String,
    val area: String,
    val imagem: String,
    val instrutorDesignado: String?,
    val registroData: Long?,
    val registroInstrutor: String?,
    val registroNota: Double?,
    val reg: String?,
    val associacao: String?,
    val investiduraQuando: String?,
    val investiduraSituacao: String?,
)

/** Linha das listas da equipe: um desbravador em uma especialidade. */
data class ItemEquipe(
    val inscricaoId: Long,
    val desbravadorId: Long,
    val desbravadorNome: String,
    val classe: String?,
    val codigo: String,
    val especialidade: String,
    val imagem: String,
    val quando: Long,
    /** Campos usados só por algumas listas. */
    val liberacaoId: Long? = null,
    val percentual: Int? = null,
    val tentativaId: Long? = null,
    val avaliacaoId: Long? = null,
    val nota: Double? = null,
    val instrutorNome: String? = null,
    val registroId: Long? = null,
)

/** Turma do calendário com a especialidade, o instrutor e os inscritos. */
data class TurmaItem(
    @Embedded val turma: Turma,
    val especialidade: String,
    val imagem: String,
    val classeExigida: String?,
    val instrutorNome: String?,
    val inscritos: Int,
)

/** Pedido de insígnias com a quantidade pedida. */
data class PedidoItem(
    @Embedded val pedido: PedidoInsignia,
    val quantidade: Int,
)

/** Investidura com o clube e a quantidade de insígnias e desbravadores. */
data class InvestiduraItem(
    @Embedded val investidura: Investidura,
    val clubeNome: String,
    val insignias: Int,
    val pessoas: Int,
)

/** Tentativa com o nome e a insígnia da especialidade. */
data class TentativaItem(
    @Embedded val tentativa: Tentativa,
    val especialidade: String,
    val imagem: String,
)

/** Resposta com o enunciado, as opções e a explicação da pergunta. */
data class RespostaDetalhe(
    @Embedded val resposta: Resposta,
    val enunciado: String,
    val opcoes: List<String>,
    val indiceCorreto: Int,
    val explicacao: String,
)
