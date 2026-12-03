package com.dbv.estudamais.data.remoto

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/** Cliente HTTP único do app, criado uma vez no AppContainer. */
fun criarClienteHttp(): HttpClient = HttpClient(OkHttp) {
    // Respostas 4xx e 5xx viram exceção em vez de passarem como sucesso
    expectSuccess = true

    // Sem limite de tempo, uma rede ruim deixaria a tela carregando para sempre
    install(HttpTimeout) {
        connectTimeoutMillis = 10_000
        requestTimeoutMillis = 15_000
    }

    // Converte o JSON direto para as classes @Serializable
    // ignoreUnknownKeys evita quebrar se a API ganhar campos novos
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }

    defaultRequest { url(BibliaApi.URL_BASE) }
}
