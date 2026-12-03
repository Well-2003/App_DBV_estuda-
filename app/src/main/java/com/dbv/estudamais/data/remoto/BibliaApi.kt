package com.dbv.estudamais.data.remoto

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * Serviço da bible-api.com, gratuito e sem chave.
 * Só conhece HTTP e JSON, quem decide quando chamar e onde salvar é o VersiculoRepositorio.
 */
class BibliaApi(private val client: HttpClient) {

    /** GET https://bible-api.com/data/arc1911/random/NT devolve um versículo do Novo Testamento. */
    suspend fun versiculoAleatorio(): RespostaAleatoriaDto =
        client.get("data/$TRADUCAO/random/NT").body()

    companion object {
        const val URL_BASE = "https://bible-api.com/"

        /** Almeida Revista e Corrigida de 1911, em domínio público. */
        const val TRADUCAO = "arc1911"
    }
}

// DTOs com o formato do JSON da API, nomes em inglês ligados por @SerialName

/** Resposta da rota de versículo aleatório. */
@Serializable
data class RespostaAleatoriaDto(
    val translation: TraducaoDto,
    @SerialName("random_verse") val versiculo: VersiculoDto,
)

/** Tradução da Bíblia usada na resposta. */
@Serializable
data class TraducaoDto(
    val identifier: String,
    val name: String,
)

/** Versículo com livro, capítulo, número e texto. */
@Serializable
data class VersiculoDto(
    @SerialName("book_id") val livroId: String,
    @SerialName("book") val livro: String,
    @SerialName("chapter") val capitulo: Int,
    @SerialName("verse") val numero: Int,
    @SerialName("text") val texto: String,
)
