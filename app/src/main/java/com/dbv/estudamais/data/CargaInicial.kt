package com.dbv.estudamais.data

import android.content.Context
import androidx.room.withTransaction
import com.dbv.estudamais.BuildConfig
import org.json.JSONArray

/**
 * Copia o catálogo, as perguntas e o conteúdo dos arquivos em assets para o banco.
 * Roda só na primeira abertura, quando o banco ainda está vazio.
 */
class CargaInicial(private val context: Context, private val db: AppDatabase) {

    /** Carrega regiões, contas prontas e o catálogo, só o que ainda não estiver no banco. */
    suspend fun executarSeNecessario() {
        // Regiões têm carga própria, assim um banco que já tinha o catálogo também as recebe
        if (db.usuarios().contarRegioes() == 0) db.usuarios().inserirRegioes(lerRegioes())
        criarContasProntas()

        val conteudo = db.conteudo()
        if (conteudo.contarEspecialidades() > 0) return

        // Tudo numa transação: se algo falhar, o banco fica vazio e a carga roda de novo
        db.withTransaction {
            conteudo.inserirEspecialidades(lerEspecialidades())
            conteudo.inserirPerguntas(lerPerguntas())
            val (requisitos, licoes) = lerConteudo()
            conteudo.inserirRequisitos(requisitos)
            conteudo.inserirLicoes(licoes)
        }
    }

    /**
     * Contas prontas de cada cargo, geradas no build a partir do gradle.properties do usuário.
     * Só são criadas num banco sem nenhum usuário, então nunca substituem contas existentes.
     */
    private suspend fun criarContasProntas() {
        val usuarios = db.usuarios()
        if (BuildConfig.CONTAS_PRONTAS.isEmpty() || usuarios.contar() > 0) return
        db.withTransaction {
            // Região e clube onde ficam o regional e as contas de clube
            val regiao = usuarios.regiaoPor(BuildConfig.LUGAR_ASSOCIACAO, BuildConfig.LUGAR_REGIAO)
            val clubeId = if (regiao == null || BuildConfig.LUGAR_CLUBE.isEmpty()) null
            else usuarios.clubePorNome(regiao.id, BuildConfig.LUGAR_CLUBE)?.id
                ?: usuarios.inserirClube(Clube(nome = BuildConfig.LUGAR_CLUBE, regiaoId = regiao.id))
            val classe = BuildConfig.CLASSE_DESBRAVADOR.ifEmpty { "Amigo" }

            BuildConfig.CONTAS_PRONTAS.split(";").forEach { linha ->
                val (cargo, nome, sal, hash) = linha.split("|")
                val doClube = Cargo.doClube(cargo)
                // Conta de clube sem clube configurado não tem onde ficar
                if (doClube && clubeId == null) return@forEach
                if (cargo == Cargo.REGIONAL && regiao == null) return@forEach
                val id = usuarios.inserir(
                    Usuario(
                        nome = nome, senhaHash = hash, sal = sal, cargo = cargo, situacao = Situacao.APROVADO,
                        regiaoId = if (cargo == Cargo.DESENVOLVEDOR) null else regiao?.id,
                        clubeId = if (doClube) clubeId else null,
                        classe = if (cargo == Cargo.DESBRAVADOR) classe else null,
                    ),
                )
                // Desbravador aprovado tem o bloco do ano no passaporte
                if (cargo == Cargo.DESBRAVADOR && clubeId != null) {
                    usuarios.inserirMatricula(Matricula(usuarioId = id, ano = ContaRepositorio.anoAtual(), classe = classe, clubeId = clubeId))
                }
            }
        }
    }

    /** Lê um arquivo da pasta assets como texto. */
    private fun lerArquivo(nome: String) = context.assets.open(nome).bufferedReader().use { it.readText() }

    /** Regiões de Desbravadores das associações de São Paulo. */
    private fun lerRegioes(): List<Regiao> {
        val lista = JSONArray(lerArquivo("regioes.json"))
        return List(lista.length()) { i ->
            val o = lista.getJSONObject(i)
            Regiao(nome = o.getString("nome"), numero = o.getString("numero"), associacao = o.getString("associacao"))
        }
    }

    /** Monta as 572 especialidades a partir de especialidades.json. */
    private fun lerEspecialidades(): List<Especialidade> {
        val lista = JSONArray(lerArquivo("especialidades.json"))
        return List(lista.length()) { i ->
            val o = lista.getJSONObject(i)
            Especialidade(
                codigo = o.getString("codigo"),
                nome = o.getString("nome"),
                area = o.getString("area"),
                nivel = o.getInt("nivel"),
                ano = o.getInt("ano"),
                minutos = o.getInt("minutos"),
                praticas = o.getInt("praticas"),
                teoricas = o.getInt("teoricas"),
                avancada = o.getBoolean("avancada"),
                classe = if (o.isNull("classe")) null else o.getString("classe"),
                imagem = o.getString("imagem"),
            )
        }
    }

    /** Monta o banco de perguntas a partir de perguntas.json. */
    private fun lerPerguntas(): List<Pergunta> {
        val lista = JSONArray(lerArquivo("perguntas.json"))
        val perguntas = mutableListOf<Pergunta>()
        for (i in 0 until lista.length()) {
            val esp = lista.getJSONObject(i)
            val itens = esp.getJSONArray("perguntas")
            for (j in 0 until itens.length()) {
                val p = itens.getJSONObject(j)
                val opcoes = p.getJSONArray("opcoes")
                perguntas += Pergunta(
                    especialidadeCodigo = esp.getString("codigo"),
                    enunciado = p.getString("enunciado"),
                    opcoes = List(opcoes.length()) { opcoes.getString(it) },
                    correta = p.getInt("correta"),
                    explicacao = p.optString("explicacao"),
                )
            }
        }
        return perguntas
    }

    /** Monta requisitos e lições a partir de conteudo.json. */
    private fun lerConteudo(): Pair<List<Requisito>, List<Licao>> {
        val lista = JSONArray(lerArquivo("conteudo.json"))
        val requisitos = mutableListOf<Requisito>()
        val licoes = mutableListOf<Licao>()
        for (i in 0 until lista.length()) {
            val esp = lista.getJSONObject(i)
            val codigo = esp.getString("codigo")
            val reqs = esp.getJSONArray("requisitos")
            for (j in 0 until reqs.length()) {
                val r = reqs.getJSONObject(j)
                requisitos += Requisito(especialidadeCodigo = codigo, ordem = j, texto = r.getString("texto"), pratico = r.getBoolean("pratico"))
            }
            val lics = esp.getJSONArray("licoes")
            for (j in 0 until lics.length()) {
                val l = lics.getJSONObject(j)
                licoes += Licao(
                    especialidadeCodigo = codigo, ordem = j,
                    titulo = l.getString("titulo"), subtitulo = l.getString("subtitulo"), texto = l.getString("texto"),
                )
            }
        }
        return requisitos to licoes
    }
}
