package com.dbv.estudamais.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import android.net.Uri
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.navArgument
import com.dbv.estudamais.data.Modo
import com.dbv.estudamais.ui.telas.AcoesDesbravador
import com.dbv.estudamais.ui.telas.TelaAcompanhar
import com.dbv.estudamais.ui.telas.TelaAvaliacao
import com.dbv.estudamais.ui.telas.TelaClasses
import com.dbv.estudamais.ui.telas.TelaConexao
import com.dbv.estudamais.ui.telas.TelaDesbravador
import com.dbv.estudamais.ui.telas.TelaDetalhe
import com.dbv.estudamais.ui.telas.TelaInvestidura
import com.dbv.estudamais.ui.telas.TelaLicao
import com.dbv.estudamais.ui.telas.TelaQuiz
import com.dbv.estudamais.ui.telas.TelaResultado
import com.dbv.estudamais.ui.telas.TelaDesenvolvedor
import com.dbv.estudamais.ui.telas.TelaDiretoria
import com.dbv.estudamais.ui.telas.TelaInstrutor
import com.dbv.estudamais.ui.telas.TelaRegional
import com.dbv.estudamais.ui.telas.TelaSecretaria
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.dbv.estudamais.data.Cargo
import com.dbv.estudamais.data.Situacao
import com.dbv.estudamais.data.Usuario
import com.dbv.estudamais.ui.comum.Carregando
import com.dbv.estudamais.ui.telas.TelaAbertura
import com.dbv.estudamais.ui.telas.TelaAguardando
import com.dbv.estudamais.ui.telas.TelaBoasVindas
import com.dbv.estudamais.ui.telas.TelaCadastro
import com.dbv.estudamais.ui.telas.TelaLogin
import com.dbv.estudamais.ui.telas.TelaPrimeiroAcesso
import com.dbv.estudamais.ui.viewmodel.EstadoSessao
import com.dbv.estudamais.ui.viewmodel.SessaoViewModel
import com.dbv.estudamais.ui.viewmodel.viewModelDoApp

/**
 * Tela inicial de cada cargo.
 * A equipe pendente fica na espera, o desbravador pendente entra com acesso limitado.
 */
fun rotaInicial(u: Usuario): String = when {
    u.cargo == Cargo.DESBRAVADOR -> "desbravador"
    u.situacao != Situacao.APROVADO -> "aguardando"
    u.cargo == Cargo.DESENVOLVEDOR -> "desenvolvedor"
    u.cargo == Cargo.REGIONAL -> "regional"
    u.cargo == Cargo.DIRETOR -> "diretoria"
    u.cargo == Cargo.INSTRUTOR -> "instrutor"
    else -> "secretaria"
}

/** Vai para a tela inicial do cargo e limpa a pilha, para o voltar não retornar ao login. */
fun NavHostController.irPara(rota: String) {
    navigate(rota) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

/** NavHost principal com todas as rotas do app. */
@Composable
fun Navegacao() {
    val nav = rememberNavController()
    val sessaoVm = viewModelDoApp { SessaoViewModel(it.sessao, it.contas) }
    val estado by sessaoVm.estado.collectAsState()
    val usuario = (estado as? EstadoSessao.Logado)?.usuario

    // Se a sessão acabar em qualquer tela, volta para o login
    LaunchedEffect(estado) {
        val rotaAtual = nav.currentDestination?.route
        if (estado == EstadoSessao.Deslogado && rotaAtual != null && rotaAtual !in ROTAS_SEM_LOGIN) nav.irPara("login")
    }

    val sair = { sessaoVm.sair() }

    NavHost(nav, startDestination = "abertura") {
        composable("abertura") {
            TelaAbertura(
                sessaoCarregada = estado != EstadoSessao.Carregando,
                semUsuarios = { nav.irPara("primeiroAcesso") },
                comUsuarios = {
                    when (val e = sessaoVm.estado.value) {
                        is EstadoSessao.Logado -> nav.irPara(rotaInicial(e.usuario))
                        else -> nav.irPara("boasVindas")
                    }
                },
            )
        }
        composable("primeiroAcesso") { TelaPrimeiroAcesso(aoCriar = { nav.irPara(rotaInicial(it)) }) }
        composable("boasVindas") { TelaBoasVindas(aoEntrar = { nav.navigate("login") }) }
        composable("login") {
            TelaLogin(
                aoVoltar = { if (!nav.popBackStack()) nav.irPara("boasVindas") },
                aoEntrar = { nav.irPara(rotaInicial(it)) },
                aoCadastrar = { nav.navigate("cadastro") },
            )
        }
        composable("cadastro") { TelaCadastro(aoVoltar = { nav.popBackStack() }, aoCadastrar = { nav.irPara(rotaInicial(it)) }) }
        composable("aguardando") {
            val u = usuario ?: return@composable Carregando()
            TelaAguardando(u, aoSair = sair, aoContinuar = { nav.irPara(rotaInicial(u)) })
        }
        composable("desenvolvedor") { comUsuario(usuario) { TelaDesenvolvedor(it, sair) } }
        composable("regional") { comUsuario(usuario) { TelaRegional(it, sair) } }
        composable("diretoria") { comUsuario(usuario) { TelaDiretoria(it, sair) } }
        composable("secretaria") { comUsuario(usuario) { TelaSecretaria(it, sair) } }
        composable("instrutor") {
            comUsuario(usuario) { u ->
                TelaInstrutor(u, sair, abrirAvaliacao = { item ->
                    nav.navigate("avaliacao/${item.inscricaoId}/${item.tentativaId}/${Uri.encode(item.desbravadorNome)}")
                })
            }
        }
        composable(
            "avaliacao/{inscricao}/{tentativa}/{nome}",
            arguments = listOf(
                navArgument("inscricao") { type = NavType.LongType },
                navArgument("tentativa") { type = NavType.LongType },
                navArgument("nome") { type = NavType.StringType },
            ),
        ) { e ->
            val a = e.arguments ?: return@composable
            comUsuario(usuario) { u ->
                TelaAvaliacao(u, a.getLong("inscricao"), a.getLong("tentativa"), a.getString("nome") ?: "", aoVoltar = { nav.popBackStack() })
            }
        }
        composable("desbravador") {
            comUsuario(usuario) { u ->
                TelaDesbravador(
                    u,
                    AcoesDesbravador(
                        abrirEspecialidade = { nav.navigate("detalhe/$it") },
                        abrirAcompanhar = { nav.navigate("acompanhar/$it") },
                        abrirInvestidura = { nav.navigate("investidura/$it") },
                        abrirClasses = { nav.navigate("classes") },
                        abrirConexao = { nav.navigate("conexao") },
                        sair = sair,
                    ),
                )
            }
        }
        composable("detalhe/{codigo}") { e ->
            val codigo = e.arguments?.getString("codigo") ?: return@composable
            comUsuario(usuario) { u ->
                TelaDetalhe(
                    u, codigo,
                    aoVoltar = { nav.popBackStack() },
                    abrirLicao = { nav.navigate("licao/$it") },
                    treinar = { nav.navigate("quiz/$codigo/${Modo.TREINO}") },
                    fazerProva = { nav.navigate("quiz/$codigo/${Modo.PROVA}?liberacao=$it") },
                    acompanhar = { nav.navigate("acompanhar/$it") },
                )
            }
        }
        composable("licao/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
            comUsuario(usuario) { u -> TelaLicao(u, e.arguments?.getLong("id") ?: 0L, aoVoltar = { nav.popBackStack() }) }
        }
        composable(
            "quiz/{codigo}/{modo}?liberacao={liberacao}",
            arguments = listOf(navArgument("liberacao") { type = NavType.LongType; defaultValue = 0L }),
        ) { e ->
            val a = e.arguments ?: return@composable
            val codigo = a.getString("codigo") ?: return@composable
            comUsuario(usuario) { u ->
                TelaQuiz(
                    u, codigo, a.getString("modo") ?: Modo.TREINO, a.getLong("liberacao").takeIf { it > 0 },
                    aoSair = { nav.popBackStack() },
                    // O resultado substitui o quiz, assim voltar não reabre a prova
                    aoTerminar = { id -> nav.navigate("resultado/$id") { popUpTo(e.destination.id) { inclusive = true } } },
                )
            }
        }
        composable("resultado/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
            TelaResultado(
                e.arguments?.getLong("id") ?: 0L,
                aoVoltar = { nav.popBackStack() },
                treinarDeNovo = { codigo -> nav.navigate("quiz/$codigo/${Modo.TREINO}") { popUpTo(e.destination.id) { inclusive = true } } },
                acompanhar = { nav.navigate("acompanhar/$it") { popUpTo(e.destination.id) { inclusive = true } } },
            )
        }
        composable("acompanhar/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
            comUsuario(usuario) { u ->
                TelaAcompanhar(
                    u, e.arguments?.getLong("id") ?: 0L,
                    aoVoltar = { nav.popBackStack() },
                    abrirOutro = { nav.navigate("acompanhar/$it") },
                    verInvestidura = { nav.navigate("investidura/$it") },
                    verPassaporte = { nav.irPara("desbravador") },
                    abrirEspecialidade = { nav.navigate("detalhe/$it") },
                )
            }
        }
        composable("investidura/{id}", arguments = listOf(navArgument("id") { type = NavType.LongType })) { e ->
            comUsuario(usuario) { u ->
                TelaInvestidura(u, e.arguments?.getLong("id") ?: 0L, aoFechar = { nav.popBackStack() }, verPassaporte = { nav.irPara("desbravador") })
            }
        }
        composable("classes") {
            comUsuario(usuario) { u -> TelaClasses(u, aoVoltar = { nav.popBackStack() }, abrirEspecialidade = { nav.navigate("detalhe/$it") }) }
        }
        composable("conexao") { TelaConexao(aoVoltar = { nav.popBackStack() }, continuar = { nav.popBackStack() }) }
    }
}

/** Mostra a tela só quando o usuário logado já foi lido do banco. */
@Composable
private fun comUsuario(usuario: Usuario?, tela: @Composable (Usuario) -> Unit) {
    if (usuario == null) Carregando() else tela(usuario)
}

private val ROTAS_SEM_LOGIN = setOf("abertura", "primeiroAcesso", "boasVindas", "login", "cadastro")
