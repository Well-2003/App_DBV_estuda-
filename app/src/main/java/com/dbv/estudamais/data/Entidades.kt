package com.dbv.estudamais.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import org.json.JSONArray

// region Constantes

/** Cargos em ordem de hierarquia, do mais alto para o mais baixo. */
object Cargo {
    const val DESENVOLVEDOR = "DESENVOLVEDOR"
    const val REGIONAL = "REGIONAL"
    const val DIRETOR = "DIRETOR"
    const val INSTRUTOR = "INSTRUTOR"
    const val SECRETARIA = "SECRETARIA"
    const val DESBRAVADOR = "DESBRAVADOR"

    /** Nome do cargo para mostrar na tela. */
    fun nome(cargo: String) = when (cargo) {
        DESENVOLVEDOR -> "Desenvolvedor"
        REGIONAL -> "Regional"
        DIRETOR -> "Diretor(a)"
        INSTRUTOR -> "Instrutor"
        SECRETARIA -> "Secretaria"
        else -> "Desbravador"
    }

    /** Cargos que dependem de um clube. */
    fun doClube(cargo: String) = cargo in listOf(DIRETOR, INSTRUTOR, SECRETARIA, DESBRAVADOR)
}

/** Situação do cadastro de um usuário. */
object Situacao {
    const val PENDENTE = "PENDENTE"
    const val APROVADO = "APROVADO"
    const val RECUSADO = "RECUSADO"
}

/** Tipo de tentativa: treino livre ou prova liberada. */
object Modo {
    const val TREINO = "TREINO"
    const val PROVA = "PROVA"
}

// endregion

// region Pessoas e lugares

/** Região de Desbravadores dentro de uma associação. */
@Entity(tableName = "regioes")
data class Regiao(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    /** Número que vai no campo Reg. do passaporte. */
    val numero: String,
    /** Sigla da Associação ou Missão, campo Ass./Missão do passaporte. */
    val associacao: String,
)

@Entity(
    tableName = "clubes",
    foreignKeys = [ForeignKey(entity = Regiao::class, parentColumns = ["id"], childColumns = ["regiaoId"])],
    indices = [Index("regiaoId")],
)
/** Clube de Desbravadores de uma região. */
data class Clube(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val regiaoId: Long,
)

/** Pessoa cadastrada no app, de qualquer cargo. */
@Entity(tableName = "usuarios", indices = [Index("clubeId"), Index("regiaoId")])
data class Usuario(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val nome: String,
    val senhaHash: String,
    val sal: String,
    val cargo: String,
    val situacao: String,
    /** Regional usa só a região, cargos de clube usam região e clube. */
    val regiaoId: Long? = null,
    val clubeId: Long? = null,
    val classe: String? = null,
    val aprovadoPorId: Long? = null,
    val criadoEm: Long = System.currentTimeMillis(),
)

/** Bloco de identificação do passaporte, um por ano no clube. */
@Entity(tableName = "matriculas", indices = [Index("usuarioId")])
data class Matricula(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val usuarioId: Long,
    val ano: Int,
    val classe: String,
    val clubeId: Long,
)

// endregion

// region Conteúdo de estudo

/** Especialidade do catálogo, com os dados da planilha de 2025. */
@Entity(tableName = "especialidades")
data class Especialidade(
    @PrimaryKey val codigo: String,
    val nome: String,
    val area: String,
    val nivel: Int,
    val ano: Int,
    val minutos: Int,
    val praticas: Int,
    val teoricas: Int,
    val avancada: Boolean,
    /** Classe que exige esta especialidade, ou null se não for obrigatória. */
    val classe: String?,
    val imagem: String,
)

/** Requisito teórico ou prático de uma especialidade. */
@Entity(tableName = "requisitos", indices = [Index("especialidadeCodigo")])
data class Requisito(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val especialidadeCodigo: String,
    val ordem: Int,
    val texto: String,
    val pratico: Boolean,
)

/** Lição de estudo de uma especialidade. */
@Entity(tableName = "licoes", indices = [Index("especialidadeCodigo")])
data class Licao(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val especialidadeCodigo: String,
    val ordem: Int,
    val titulo: String,
    val subtitulo: String,
    val texto: String,
)

/** Marca de lição lida por um usuário. */
@Entity(tableName = "licoes_lidas", primaryKeys = ["usuarioId", "licaoId"])
data class LicaoLida(val usuarioId: Long, val licaoId: Long)

/** Pergunta de múltipla escolha do banco de provas. */
@Entity(tableName = "perguntas", indices = [Index("especialidadeCodigo")])
data class Pergunta(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val especialidadeCodigo: String,
    val enunciado: String,
    val opcoes: List<String>,
    /** Posição da opção certa dentro de opcoes, começando em 0. */
    val correta: Int,
    val explicacao: String,
)

// endregion

// region Etapas da especialidade

/** Etapa 1: a diretoria põe a especialidade no calendário e escolhe o instrutor. */
@Entity(tableName = "turmas", indices = [Index("clubeId")])
data class Turma(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clubeId: Long,
    val especialidadeCodigo: String,
    val instrutorId: Long?,
    val periodo: String,
    val ano: Int,
)

/** Um desbravador fazendo uma especialidade, da escolha até a investidura. */
@Entity(tableName = "inscricoes", indices = [Index("desbravadorId"), Index("especialidadeCodigo")])
data class Inscricao(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val desbravadorId: Long,
    val especialidadeCodigo: String,
    val turmaId: Long?,
    /** Quantas das 6 etapas já foram concluídas. */
    val etapasConcluidas: Int,
    val criadaEm: Long = System.currentTimeMillis(),
    val faixaCosturada: Boolean = false,
)

/** Pedido do desbravador para fazer a prova, liberado pelo instrutor. */
@Entity(tableName = "liberacoes", indices = [Index("inscricaoId")])
data class Liberacao(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inscricaoId: Long,
    val pedidoEm: Long = System.currentTimeMillis(),
    val liberadoPorId: Long? = null,
    val liberadoEm: Long? = null,
    /** 0 quer dizer sem limite de tempo. */
    val tempoLimiteMin: Int = 0,
    /** Abrir a prova gasta a liberação, assim sair e voltar não sorteia perguntas novas. */
    val iniciadaEm: Long? = null,
    /** Verdadeiro depois que a prova foi entregue. */
    val usada: Boolean = false,
)

@Entity(
    tableName = "tentativas",
    foreignKeys = [ForeignKey(entity = Usuario::class, parentColumns = ["id"], childColumns = ["usuarioId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("usuarioId"), Index("inscricaoId")],
)
/** Resultado de um treino ou de uma prova. */
data class Tentativa(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val usuarioId: Long,
    val especialidadeCodigo: String,
    val inscricaoId: Long?,
    val modo: String,
    val inicio: Long,
    val fim: Long,
    val acertos: Int,
    val total: Int,
    /** Porcentagem de acertos, de 0 a 100. */
    val percentual: Int,
    val aprovado: Boolean,
)

@Entity(
    tableName = "respostas",
    foreignKeys = [ForeignKey(entity = Tentativa::class, parentColumns = ["id"], childColumns = ["tentativaId"], onDelete = ForeignKey.CASCADE)],
    indices = [Index("tentativaId")],
)
/** Resposta dada a uma pergunta numa tentativa. */
data class Resposta(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val tentativaId: Long,
    val perguntaId: Long,
    /** Opção escolhida na ordem original da pergunta, -1 se ficou em branco. */
    val escolhida: Int,
    val correta: Boolean,
)

/** Etapa 3: o instrutor avalia a prática e dá a nota final. */
@Entity(tableName = "avaliacoes", indices = [Index("inscricaoId")])
data class Avaliacao(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inscricaoId: Long,
    val instrutorId: Long,
    val nota: Double,
    val observacao: String,
    val aprovado: Boolean,
    val data: Long = System.currentTimeMillis(),
    /** Quando o instrutor mandou a lista de aprovados à secretaria. */
    val enviadaEm: Long? = null,
)

/** Etapa 4: a secretaria lança no SGC e preenche a linha do passaporte. */
@Entity(tableName = "registros", indices = [Index(value = ["inscricaoId"], unique = true)])
data class Registro(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val inscricaoId: Long,
    val secretariaId: Long,
    val data: Long = System.currentTimeMillis(),
    /** Texto copiado na hora do registro, como no passaporte de papel. */
    val instrutorNome: String,
    val nota: Double,
    val regiaoNumero: String,
    val associacao: String,
    val pedidoId: Long? = null,
    val investiduraId: Long? = null,
)

/** Etapa 5: o clube compra as insígnias na Associação ou Missão. */
@Entity(tableName = "pedidos_insignia", indices = [Index("clubeId")])
data class PedidoInsignia(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clubeId: Long,
    val codigo: String,
    val recebido: Boolean = false,
    val criadoEm: Long = System.currentTimeMillis(),
)

/** Andamento da investidura: convite, presença confirmada ou realizada. */
object SituacaoInvestidura {
    const val CONVITE = "CONVITE"
    const val CONFIRMADA = "CONFIRMADA"
    const val REALIZADA = "REALIZADA"
}

/** Etapa 6: cerimônia com o regional, onde as insígnias são entregues. */
@Entity(tableName = "investiduras", indices = [Index("clubeId")])
data class Investidura(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val clubeId: Long,
    val quando: String,
    val local: String,
    val situacao: String = SituacaoInvestidura.CONVITE,
    val regionalId: Long? = null,
    val realizadaEm: Long? = null,
)

// endregion

// region Cache e conversores

/** Cache do último versículo baixado, sempre com id 1. */
@Entity(tableName = "versiculo")
data class Versiculo(
    @PrimaryKey val id: Int = 1,
    val referencia: String,
    val texto: String,
    val traducao: String,
    val buscadoEm: Long,
)

/** Converte a lista de opções em texto para o Room guardar. */
class Conversores {
    /** Lista de opções para texto JSON. */
    @TypeConverter
    fun deLista(lista: List<String>): String = JSONArray(lista).toString()

    /** Texto JSON para lista de opções. */
    @TypeConverter
    fun paraLista(texto: String): List<String> {
        val arr = JSONArray(texto)
        return List(arr.length()) { arr.getString(it) }
    }
}

// endregion
