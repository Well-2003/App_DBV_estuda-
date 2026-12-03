package com.dbv.estudamais.ui.telas

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dbv.estudamais.data.ASSOCIACOES
import com.dbv.estudamais.data.CLASSES
import com.dbv.estudamais.data.Clube
import com.dbv.estudamais.data.Regiao
import com.dbv.estudamais.ui.viewmodel.Lugar
import com.dbv.estudamais.data.Cargo
import com.dbv.estudamais.data.Situacao
import com.dbv.estudamais.data.Usuario
import com.dbv.estudamais.ui.comum.Botao
import com.dbv.estudamais.ui.comum.CampoSenha
import com.dbv.estudamais.ui.comum.CampoTexto
import com.dbv.estudamais.ui.comum.Carregando
import com.dbv.estudamais.ui.comum.EstiloBotao
import com.dbv.estudamais.ui.comum.Logo
import com.dbv.estudamais.ui.comum.Marca
import com.dbv.estudamais.ui.comum.Mensagem
import com.dbv.estudamais.ui.comum.Selecao
import com.dbv.estudamais.ui.comum.TipoMensagem
import com.dbv.estudamais.ui.theme.Amarelo
import com.dbv.estudamais.ui.theme.Azul
import com.dbv.estudamais.ui.theme.Cinza
import com.dbv.estudamais.ui.theme.Verde
import com.dbv.estudamais.ui.viewmodel.AberturaViewModel
import com.dbv.estudamais.ui.viewmodel.CadastroViewModel
import com.dbv.estudamais.ui.viewmodel.DIRETORIA_REGIONAL
import com.dbv.estudamais.ui.viewmodel.EQUIPE_DO_APP
import com.dbv.estudamais.ui.viewmodel.LoginViewModel
import com.dbv.estudamais.ui.viewmodel.PrimeiroAcessoViewModel
import com.dbv.estudamais.ui.viewmodel.viewModelDoApp

private val ClaroNoAzul = Color(0xFFC9D6EA)

/** Primeira tela: espera a carga e decide entre criar a conta de desenvolvedor ou seguir. */
@Composable
fun TelaAbertura(sessaoCarregada: Boolean, semUsuarios: () -> Unit, comUsuarios: () -> Unit) {
    val vm = viewModelDoApp { AberturaViewModel(it.contas) }
    val existe by vm.existeUsuario.collectAsState()
    val erro by vm.erro.collectAsState()
    // Só decide quando souber se há usuários e quem está logado
    androidx.compose.runtime.LaunchedEffect(existe, sessaoCarregada) {
        if (existe == false) semUsuarios()
        if (existe == true && sessaoCarregada) comUsuarios()
    }
    Column(Modifier.fillMaxSize().background(Azul).padding(28.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        Logo(36)
        Spacer(Modifier.height(24.dp))
        if (erro != null) {
            Mensagem(erro!!, TipoMensagem.Erro)
            Spacer(Modifier.height(12.dp))
            Botao("Tentar de novo", vm::verificar, estilo = EstiloBotao.Amarelo)
        } else {
            androidx.compose.material3.CircularProgressIndicator(color = Amarelo)
        }
    }
}

/** Desenho de montanhas da tela de boas-vindas. */
@Composable
private fun Ilustracao(modifier: Modifier) {
    Canvas(modifier) {
        val sx = size.width / 390f
        val sy = size.height / 300f
        // Monta um polígono a partir dos pontos do desenho original
        fun caminho(vararg pontos: Float) = Path().apply {
            moveTo(pontos[0] * sx, pontos[1] * sy)
            for (i in 2 until pontos.size step 2) lineTo(pontos[i] * sx, pontos[i + 1] * sy)
            close()
        }
        drawRect(Color(0xFF14365A))
        drawCircle(Color(0xFF1D4670), 78 * sx, Offset(262 * sx, 140 * sy))
        drawCircle(Amarelo, 44 * sx, Offset(262 * sx, 140 * sy))
        drawPath(caminho(0f, 210f, 70f, 130f, 120f, 180f, 190f, 90f, 250f, 160f, 300f, 110f, 390f, 200f, 390f, 300f, 0f, 300f), Color(0xFF1B3D63))
        drawPath(caminho(0f, 250f, 60f, 195f, 110f, 230f, 170f, 165f, 235f, 235f, 290f, 190f, 390f, 255f, 390f, 300f, 0f, 300f), Color(0xFF12304F))
        drawLine(Color.White, Offset(190 * sx, 90 * sy), Offset(190 * sx, 48 * sy), 2.5f * sx)
        drawPath(caminho(190f, 48f, 222f, 56f, 190f, 66f), Color(0xFFD32F2F))
        drawPath(caminho(28f, 300f, 44f, 238f, 60f, 300f), Color(0xFF0B2238))
        drawPath(caminho(50f, 300f, 68f, 222f, 86f, 300f), Color(0xFF0B2238))
        drawPath(caminho(320f, 300f, 338f, 228f, 356f, 300f), Color(0xFF0B2238))
        drawPath(caminho(346f, 300f, 362f, 246f, 378f, 300f), Color(0xFF0B2238))
    }
}

/** Um dos três passos da tela de boas-vindas. */
private data class Passo(val icone: ImageVector, val fundo: Color, val cor: Color, val titulo: String, val texto: String)

private val PASSOS = listOf(
    Passo(Icons.Filled.AccountBox, Amarelo, Azul, "Seu passaporte, agora digital", "Identificação, classes e todas as especialidades do Passaporte de Especialidades, sempre com você."),
    Passo(Icons.Filled.CheckCircle, Verde, Color.White, "Cumpra os requisitos", "Estude a teoria e faça o teste quando o seu instrutor liberar. A prática é avaliada por ele."),
    Passo(Icons.Filled.Star, Color(0xFFD32F2F), Color.White, "Do registro à investidura", "A secretaria registra, o clube pede a insígnia e você a recebe na investidura, pronta para a faixa."),
)

/** Boas-vindas com três passos sobre o app. */
@Composable
fun TelaBoasVindas(aoEntrar: () -> Unit) {
    var passo by rememberSaveable { mutableIntStateOf(0) }
    val p = PASSOS[passo]
    Column(Modifier.fillMaxSize().background(Azul).verticalScroll(rememberScrollState())) {
        Box(Modifier.fillMaxWidth().height(260.dp)) {
            Ilustracao(Modifier.fillMaxSize())
            TextButton(aoEntrar, Modifier.align(Alignment.TopEnd).statusBarsPadding().padding(8.dp)) { Text("Pular", color = Color.White) }
        }
        Column(
            Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Logo(38)
            Text("CONHECIMENTO QUE PREPARA\nPARA HOJE E PARA SEMPRE", color = ClaroNoAzul, fontSize = 12.sp, letterSpacing = 1.6.sp, textAlign = TextAlign.Center, lineHeight = 19.sp)
            Column(Modifier.heightIn(min = 170.dp).widthIn(max = 320.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterVertically)) {
                Box(Modifier.size(56.dp).clip(CircleShape).background(p.fundo), contentAlignment = Alignment.Center) { Icon(p.icone, null, tint = p.cor) }
                Text(p.titulo, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, lineHeight = 28.sp)
                Text(p.texto, color = ClaroNoAzul, fontSize = 16.sp, textAlign = TextAlign.Center, lineHeight = 23.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                PASSOS.indices.forEach { i ->
                    Box(Modifier.size(width = if (i == passo) 22.dp else 8.dp, height = 8.dp).clip(CircleShape).background(if (i == passo) Amarelo else Color(0xFF3A5680)))
                }
            }
            if (passo == PASSOS.lastIndex) Botao("Começar", aoEntrar, estilo = EstiloBotao.Amarelo)
            else Botao("Próximo", { passo++ }, estilo = EstiloBotao.Amarelo)
            TextButton(aoEntrar) {
                Text("Já tenho conta · ", color = ClaroNoAzul)
                Text("Entrar", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    }
}

/** Cabeçalho azul com o logo, usado no login e no cadastro. */
@Composable
private fun CabecalhoAcesso(aoVoltar: (() -> Unit)?) {
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)).background(Azul).statusBarsPadding().padding(bottom = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(Modifier.fillMaxWidth().height(48.dp)) {
            if (aoVoltar != null) IconButton(aoVoltar, Modifier.padding(start = 4.dp)) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = Color.White) }
        }
        Logo(30)
    }
}

/** Coluna rolável dos formulários de acesso. */
@Composable
private fun Formulario(conteudo: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().navigationBarsPadding().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) { conteudo() }
}

/** Primeira abertura sem nenhum usuário: cria a conta dos desenvolvedores. */
@Composable
fun TelaPrimeiroAcesso(aoCriar: (Usuario) -> Unit) {
    val vm = viewModelDoApp { PrimeiroAcessoViewModel(it.contas) }
    val f by vm.form.collectAsState()
    Column(Modifier.fillMaxSize()) {
        CabecalhoAcesso(null)
        Formulario {
            Text("Primeiro acesso", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Azul)
            Text("Ainda não há contas neste aparelho. Crie a conta dos desenvolvedores. É ela que cadastra as regiões e aprova os regionais.", color = Cinza, fontSize = 14.sp)
            CampoTexto("Nome", f.nome, { vm.mudar(nome = it) }, dica = "Nome da conta de desenvolvedor")
            CampoSenha("Senha", f.senha, { vm.mudar(senha = it) })
            CampoSenha("Confirmar senha", f.confirmar, { vm.mudar(confirmar = it) })
            f.erro?.let { Mensagem(it, TipoMensagem.Erro) }
            Botao("Criar conta de desenvolvedor", { vm.criar(aoCriar) }, habilitado = f.nome.isNotBlank() && f.senha.isNotEmpty(), carregando = f.carregando)
            Mensagem("Guarde essa senha. Ela não fica escrita em nenhum lugar do app.", TipoMensagem.Info)
        }
    }
}

/** Opções do campo Associação, com a equipe do app no fim só no login. */
private fun opcoesDeAssociacao(comEquipe: Boolean): List<Pair<String, String>> =
    ASSOCIACOES.map { (sigla, nome) -> sigla to "$nome ($sigla)" } +
        if (comEquipe) listOf(EQUIPE_DO_APP to "Equipe do app (desenvolvedores)") else emptyList()

/** Campos Associação, Região e Clube, iguais no login e no cadastro. */
@Composable
private fun CamposDeLugar(
    lugar: Lugar,
    regioes: List<Regiao>,
    clubes: List<Clube>,
    comEquipe: Boolean,
    comClube: Boolean,
    clubesExtras: List<Pair<Long, String>>,
    escolherAssociacao: (String) -> Unit,
    escolherRegiao: (Long) -> Unit,
    escolherClube: (Long) -> Unit,
) {
    Selecao("Associação", opcoesDeAssociacao(comEquipe), lugar.associacao, escolherAssociacao)
    if (lugar.associacao == EQUIPE_DO_APP) return
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Selecao(
            "Região", regioes.map { it.id to it.nome }, lugar.regiaoId, escolherRegiao, Modifier.weight(1f),
            habilitado = lugar.associacao != null, vazio = if (lugar.associacao == null) "Escolha a associação" else "Escolha",
        )
        if (comClube) Selecao(
            "Clube", clubes.map { it.id to it.nome } + clubesExtras, lugar.clubeId, escolherClube, Modifier.weight(1f),
            habilitado = lugar.regiaoId != null, vazio = if (lugar.regiaoId == null) "Escolha a região" else "Escolha",
        )
    }
}

/** Login com nome, senha, associação, região e clube. */
@Composable
fun TelaLogin(aoVoltar: () -> Unit, aoEntrar: (Usuario) -> Unit, aoCadastrar: () -> Unit) {
    val vm = viewModelDoApp { LoginViewModel(it.contas) }
    val f by vm.form.collectAsState()
    val lugar by vm.lugar.collectAsState()
    val regioes by vm.regioes.collectAsState()
    val clubes by vm.clubes.collectAsState()
    val faltam = vm.faltando(f, lugar)
    val totalDeRegioes by vm.totalDeRegioes.collectAsState()

    Column(Modifier.fillMaxSize()) {
        CabecalhoAcesso(aoVoltar)
        Formulario {
            Column {
                Text("Entrar", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Azul)
                Text("Use os dados do seu cadastro.", color = Cinza, fontSize = 14.sp)
            }
            CampoTexto("Nome", f.nome, { vm.mudar(nome = it) }, dica = "Seu nome completo")
            CampoSenha("Senha", f.senha, { vm.mudar(senha = it) })
            CamposDeLugar(
                lugar, regioes, clubes, comEquipe = true, comClube = true,
                clubesExtras = listOf(DIRETORIA_REGIONAL to "Diretoria regional"),
                escolherAssociacao = vm::escolherAssociacao, escolherRegiao = vm::escolherRegiao, escolherClube = vm::escolherClube,
            )
            f.erro?.let { Mensagem(it, TipoMensagem.Erro) }
            if (faltam.isNotEmpty() && (f.nome.isNotEmpty() || f.senha.isNotEmpty())) {
                Mensagem("Preencha: ${faltam.joinToString(", ")}.", TipoMensagem.Alerta)
            }
            Botao("Entrar", { vm.entrar(aoEntrar) }, habilitado = faltam.isEmpty(), carregando = f.carregando)
            Botao("Criar cadastro", aoCadastrar, estilo = EstiloBotao.Secundario)
            if (totalDeRegioes == 0) Mensagem("Ainda não há regiões cadastradas. Entre com a conta de desenvolvedor para criar a primeira.", TipoMensagem.Info)
        }
    }
}

private val CARGOS_DO_CADASTRO = listOf(
    Cargo.DESBRAVADOR to "Desbravador",
    Cargo.INSTRUTOR to "Instrutor",
    Cargo.SECRETARIA to "Secretaria",
    Cargo.DIRETOR to "Diretor(a) do clube",
    Cargo.REGIONAL to "Regional",
)

/** Cadastro com cargo, local e classe. Todo cadastro começa pendente. */
@Composable
fun TelaCadastro(aoVoltar: () -> Unit, aoCadastrar: (Usuario) -> Unit) {
    val vm = viewModelDoApp { CadastroViewModel(it.contas) }
    val f by vm.form.collectAsState()
    val lugar by vm.lugar.collectAsState()
    val regioes by vm.regioes.collectAsState()
    val clubes by vm.clubes.collectAsState()
    val cargo by vm.cargo.collectAsState()
    val classe by vm.classe.collectAsState()
    val totalDeRegioes by vm.totalDeRegioes.collectAsState()

    Column(Modifier.fillMaxSize()) {
        CabecalhoAcesso(aoVoltar)
        Formulario {
            Column {
                Text("Criar cadastro", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Azul)
                Text("Seu cadastro fica pendente até alguém acima de você aprovar.", color = Cinza, fontSize = 14.sp)
            }
            CampoTexto("Nome", f.nome, { vm.mudar(nome = it) }, dica = "Seu nome completo")
            CampoSenha("Senha", f.senha, { vm.mudar(senha = it) })
            CampoSenha("Confirmar senha", f.confirmar, { vm.mudar(confirmar = it) })
            Selecao("Cargo", CARGOS_DO_CADASTRO, cargo, vm::escolherCargo)
            Text(quemAprova(cargo), color = Cinza, fontSize = 13.sp)
            CamposDeLugar(
                lugar, regioes, clubes, comEquipe = false, comClube = cargo != Cargo.REGIONAL, clubesExtras = emptyList(),
                escolherAssociacao = vm::escolherAssociacao, escolherRegiao = vm::escolherRegiao, escolherClube = vm::escolherClube,
            )
            if (cargo == Cargo.DESBRAVADOR) Selecao("Classe", CLASSES.map { it.nome to "${it.nome} (${it.idade} anos)" }, classe, { vm.classe.value = it })
            if (totalDeRegioes == 0) {
                Mensagem("Ainda não há regiões cadastradas. A conta de desenvolvedor cria a região na aba Regiões, e depois o regional cadastra o clube.", TipoMensagem.Alerta)
            }
            if (lugar.regiaoId != null && cargo != Cargo.REGIONAL && clubes.isEmpty()) {
                Mensagem("Esta região ainda não tem clubes. O regional precisa cadastrar o clube primeiro.", TipoMensagem.Alerta)
            }
            f.erro?.let { Mensagem(it, TipoMensagem.Erro) }
            Botao("Enviar cadastro", { vm.cadastrar(aoCadastrar) }, habilitado = f.nome.isNotBlank() && f.senha.isNotEmpty(), carregando = f.carregando)
        }
    }
}

/** Explica quem aprova cada cargo. */
private fun quemAprova(cargo: String) = when (cargo) {
    Cargo.REGIONAL -> "Quem aprova: a equipe de desenvolvedores."
    Cargo.DIRETOR -> "Quem aprova: o regional da sua região."
    Cargo.INSTRUTOR, Cargo.SECRETARIA -> "Quem aprova: o diretor(a) do clube."
    else -> "Quem aprova: o instrutor do clube. Até lá você já pode estudar e treinar, mas a prova fica bloqueada."
}

/** Tela da equipe enquanto o cadastro espera aprovação. */
@Composable
fun TelaAguardando(usuario: Usuario, aoSair: () -> Unit, aoContinuar: () -> Unit) {
    val recusado = usuario.situacao == Situacao.RECUSADO
    val aprovado = usuario.situacao == Situacao.APROVADO
    Column(
        Modifier.fillMaxSize().background(Azul).padding(28.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Marca(64.dp)
        Text(
            when {
                aprovado -> "Cadastro aprovado!"
                recusado -> "Cadastro recusado"
                else -> "Aguardando aprovação"
            },
            color = Color.White, fontSize = 26.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center,
        )
        Text(
            when {
                aprovado -> "Você já pode usar o app como ${Cargo.nome(usuario.cargo).lowercase()}."
                recusado -> "Fale com a liderança do clube para entender o motivo."
                else -> "Olá, ${usuario.nome.substringBefore(' ')}! Seu cadastro de ${Cargo.nome(usuario.cargo).lowercase()} foi enviado. ${quemAprova(usuario.cargo)}"
            },
            color = ClaroNoAzul, fontSize = 16.sp, textAlign = TextAlign.Center, lineHeight = 23.sp,
        )
        if (aprovado) Botao("Continuar", aoContinuar, estilo = EstiloBotao.Amarelo)
        Botao("Sair", aoSair, estilo = EstiloBotao.Secundario, modifier = Modifier.background(Color.White, RoundedCornerShape(10.dp)))
    }
}

/** Tela de espera enquanto o usuário é lido do banco. */
@Composable
fun TelaCarregandoUsuario() = Carregando()
