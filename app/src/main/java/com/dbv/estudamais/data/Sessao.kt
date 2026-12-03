package com.dbv.estudamais.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Guarda só o id de quem entrou, os dados completos vêm sempre do banco. */
class Sessao(context: Context) {
    private val prefs = context.getSharedPreferences("sessao", Context.MODE_PRIVATE)
    private val _usuarioId = MutableStateFlow(prefs.getLong("id", -1L).takeIf { it > 0 })
    val usuarioId: StateFlow<Long?> = _usuarioId

    /** Guarda o id de quem entrou. */
    fun entrar(id: Long) {
        prefs.edit().putLong("id", id).apply()
        _usuarioId.value = id
    }

    /** Apaga a sessão salva. */
    fun sair() {
        prefs.edit().clear().apply()
        _usuarioId.value = null
    }
}
