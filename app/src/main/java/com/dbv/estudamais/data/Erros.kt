package com.dbv.estudamais.data

import android.database.sqlite.SQLiteException
import kotlinx.coroutines.CancellationException
import org.json.JSONException

/** Erro de regra do app, com a mensagem pronta para a tela. */
class ErroDeRegra(mensagem: String) : Exception(mensagem)

/** Falha de rede já traduzida para uma mensagem que pode ir para a tela. */
class ErroDeRede(mensagem: String, causa: Throwable) : Exception(mensagem, causa)

/** Lança ErroDeRegra quando a condição não vale. */
fun exigir(condicao: Boolean, mensagem: () -> String) {
    if (!condicao) throw ErroDeRegra(mensagem())
}

/**
 * Executa o bloco e devolve sucesso ou falha sem derrubar o app.
 * O cancelamento da corrotina não é erro e continua subindo.
 */
suspend fun <T> capturar(bloco: suspend () -> T): Result<T> =
    try {
        Result.success(bloco())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }

/** Converte uma exceção em uma frase para o usuário. */
fun mensagemAmigavel(e: Throwable, padrao: String = "Algo deu errado. Tente de novo."): String = when (e) {
    is ErroDeRegra -> e.message ?: padrao
    is ErroDeRede -> e.message ?: padrao
    is JSONException -> "Os dados do app estão com formato inválido."
    is SQLiteException -> "Não foi possível acessar os dados salvos no aparelho."
    else -> padrao
}
