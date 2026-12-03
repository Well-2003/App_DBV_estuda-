package com.dbv.estudamais

import android.app.Application
import android.util.Log
import com.dbv.estudamais.data.AppDatabase
import com.dbv.estudamais.data.CargaInicial
import com.dbv.estudamais.data.ContaRepositorio
import com.dbv.estudamais.data.EquipeRepositorio
import com.dbv.estudamais.data.EstudoRepositorio
import com.dbv.estudamais.data.Sessao
import com.dbv.estudamais.data.VersiculoRepositorio
import com.dbv.estudamais.data.remoto.BibliaApi
import com.dbv.estudamais.data.remoto.criarClienteHttp
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Dependências compartilhadas pelo app inteiro, criadas uma vez só. */
class AppContainer(app: Application) {
    val db = AppDatabase.obter(app)
    val sessao = Sessao(app)

    /** Completa quando a carga inicial termina, quem precisa do banco espera por ela. */
    val cargaPronta = CompletableDeferred<Unit>()

    val contas = ContaRepositorio(db, sessao, cargaPronta)
    val estudo = EstudoRepositorio(db)
    val equipe = EquipeRepositorio(db)
    val versiculos = VersiculoRepositorio(BibliaApi(criarClienteHttp()), db.versiculos())
    val cargaInicial = CargaInicial(app, db)
}

/** Classe do aplicativo. Cria o AppContainer e dispara a carga inicial. */
class DbvApp : Application() {
    lateinit var container: AppContainer
        private set

    private val escopo = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /** Cria as dependências e roda a carga inicial fora da thread principal. */
    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        escopo.launch {
            try {
                container.cargaInicial.executarSeNecessario()
                container.cargaPronta.complete(Unit)
            } catch (e: Exception) {
                // Quem estiver esperando recebe o erro e mostra a mensagem, sem fechar o app
                Log.e("DbvApp", "Falha na carga inicial", e)
                container.cargaPronta.completeExceptionally(e)
            }
        }
    }
}
