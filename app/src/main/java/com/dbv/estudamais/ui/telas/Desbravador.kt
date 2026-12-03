package com.dbv.estudamais.ui.telas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.AccountBox
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.dbv.estudamais.data.AREAS_PASSAPORTE
import com.dbv.estudamais.data.CLASSES
import com.dbv.estudamais.data.ETAPAS
import com.dbv.estudamais.data.Matricula
import com.dbv.estudamais.data.Processo
import com.dbv.estudamais.data.Situacao
import com.dbv.estudamais.data.SituacaoInvestidura
import com.dbv.estudamais.data.Usuario
import com.dbv.estudamais.ui.comum.Aba
import com.dbv.estudamais.ui.comum.AbasDeTopo
import com.dbv.estudamais.ui.comum.Avatar
import com.dbv.estudamais.ui.comum.BarraEtapas
import com.dbv.estudamais.ui.comum.CaixaSuave
import com.dbv.estudamais.ui.comum.CampoBusca
import com.dbv.estudamais.ui.comum.Carregando
import com.dbv.estudamais.ui.comum.Cartao
import com.dbv.estudamais.ui.comum.Emblema
import com.dbv.estudamais.ui.comum.EstruturaComAbas
import com.dbv.estudamais.ui.comum.FaixaArea
import com.dbv.estudamais.ui.comum.Insignia
import com.dbv.estudamais.ui.comum.ItemLista
import com.dbv.estudamais.ui.comum.ListaVazia
import com.dbv.estudamais.ui.comum.Logo
import com.dbv.estudamais.ui.comum.Mensagem
import com.dbv.estudamais.ui.comum.Numero
import com.dbv.estudamais.ui.comum.TipoMensagem
import com.dbv.estudamais.ui.comum.data
import com.dbv.estudamais.ui.comum.iniciais
import com.dbv.estudamais.ui.comum.nota
import com.dbv.estudamais.ui.theme.Amarelo
import com.dbv.estudamais.ui.theme.AmareloTexto
import com.dbv.estudamais.ui.theme.Azul
import com.dbv.estudamais.ui.theme.AzulMedio
import com.dbv.estudamais.ui.theme.Cinza
import com.dbv.estudamais.ui.theme.CinzaClaro
import com.dbv.estudamais.ui.theme.FundoSuave
import com.dbv.estudamais.ui.theme.Link
import com.dbv.estudamais.ui.theme.Linha
import com.dbv.estudamais.ui.theme.TextoSuave
import com.dbv.estudamais.ui.theme.Verde
import com.dbv.estudamais.ui.theme.VerdeEscuro
import com.dbv.estudamais.ui.theme.Vermelho
import com.dbv.estudamais.ui.viewmodel.CatalogoViewModel
import com.dbv.estudamais.ui.viewmodel.ProcessosViewModel
import com.dbv.estudamais.ui.viewmodel.VersiculoViewModel
import com.dbv.estudamais.ui.viewmodel.normalizar
import com.dbv.estudamais.ui.viewmodel.viewModelDoApp

private val ABAS_DESBRAVADOR = listOf(
    Aba("inicio", "Início", Icons.Filled.Home),
    Aba("passaporte", "Passaporte", Icons.Filled.AccountBox),
    Aba("especialidades", "Estudar", Icons.AutoMirrored.Filled.List),
    Aba("mais", "Mais", Icons.Filled.Menu),
)

/** Ações que abrem telas fora da barra de abas. */
class AcoesDesbravador(
    val abrirEspecialidade: (String) -> Unit,
    val abrirAcompanhar: (Long) -> Unit,
    val abrirInvestidura: (Long) -> Unit,
    val abrirClasses: () -> Unit,
    val abrirConexao: () -> Unit,
    val sair: () -> Unit,
)

/** Área do desbravador com a barra de baixo: Início, Passaporte, Estudar e Mais. */
@Composable
fun TelaDesbravador(usuario: Usuario, acoes: AcoesDesbravador) {
    val abas = rememberNavController()
    val atual by abas.currentBackStackEntryAsState()
    val processosVm = viewModelDoApp("proc${usuario.id}") { ProcessosViewModel(it.estudo, it.contas, usuario) }

    EstruturaComAbas(
        abas = ABAS_DESBRAVADOR,
        selecionada = atual?.destination?.route,
        aoSelecionar = { aba -> abas.irParaAba(aba.rota) },
    ) {
        NavHost(abas, startDestination = "inicio") {
            composable("inicio") { TelaInicio(usuario, processosVm, acoes, irPara = { abas.irParaAba(it) }) }
            composable("passaporte") { TelaPassaporte(usuario, processosVm, acoes) }
            composable("especialidades") { TelaEspecialidades(usuario, acoes.abrirEspecialidade) }
            composable("mais") { TelaMais(usuario, processosVm, acoes) }
        }
    }
}

/**
 * Troca de aba guardando o estado de cada uma.
 * O cartão do passaporte e o ícone de perfil usam esta mesma função, senão a aba Início deixa de responder.
 */
private fun NavHostController.irParaAba(rota: String) {
    navigate(rota) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Texto curto da etapa atual de um processo. */
fun rotuloDaEtapa(p: Processo): Pair<String, Color> = when (p.inscricao.etapasConcluidas) {
    0, 1 -> "Etapa 2 · cumpra os requisitos" to AmareloTexto
    2 -> "Etapa 3 · avaliação do instrutor" to Link
    3 -> "Etapa 4 · registro na secretaria" to Link
    4 -> "Etapa 5 · pedido da insígnia" to Link
    5 -> (p.investiduraQuando?.let { "Registrada · investidura em $it" } ?: "Registrada · aguardando a investidura") to Link
    else -> (if (p.inscricao.faixaCosturada) "Investida" else "Investida · coloque a insígnia na faixa") to VerdeEscuro
}

/** Início com passaporte, versículo, especialidades em andamento e classes. */
@Composable
private fun TelaInicio(usuario: Usuario, processosVm: ProcessosViewModel, acoes: AcoesDesbravador, irPara: (String) -> Unit) {
    val processos by processosVm.processos.collectAsState()
    val regiao by processosVm.regiao.collectAsState()
    val clube by processosVm.clubeNome.collectAsState()
    val lista = processos ?: emptyList()
    // Investidas continuam aqui até a insígnia ser marcada como costurada na faixa
    val emAndamento = lista.filter { it.inscricao.etapasConcluidas < 6 || !it.inscricao.faixaCosturada }
    val investidas = lista.count { it.inscricao.etapasConcluidas >= 6 }
    val aguardando = lista.count { it.inscricao.etapasConcluidas in 4..5 }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 20.dp)) {
        item {
            Column(Modifier.fillMaxWidth().background(Azul).statusBarsPadding().padding(start = 20.dp, end = 12.dp, top = 8.dp, bottom = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Logo()
                    Spacer(Modifier.weight(1f))
                    IconButton({ irPara("mais") }) { Icon(Icons.Filled.AccountCircle, "Abrir perfil", tint = Color.White, modifier = Modifier.size(28.dp)) }
                }
                Column {
                    Text("Olá, ${usuario.nome.substringBefore(' ')}!", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(listOfNotNull(usuario.classe, clube.ifBlank { null }, regiao?.nome).joinToString(" · "), color = Color(0xFFC9D6EA), fontSize = 14.sp)
                }
                Cartao(Modifier.padding(end = 8.dp).clickable { irPara("passaporte") }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        Box(Modifier.size(46.dp).clip(RoundedCornerShape(10.dp)).background(Amarelo), contentAlignment = Alignment.Center) {
                            Icon(Icons.Filled.AccountBox, null, tint = Azul)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Meu Passaporte de Especialidades", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text("$investidas investidas · $aguardando aguardando investidura", color = Cinza, fontSize = 13.sp)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Azul)
                    }
                }
            }
        }
        if (usuario.situacao == Situacao.PENDENTE) item {
            Mensagem(
                "Seu cadastro espera a aprovação do instrutor. Você já pode estudar e treinar, a prova abre depois da aprovação.",
                TipoMensagem.Alerta, Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp),
            )
        }
        item { CartaoVersiculo(Modifier.padding(start = 20.dp, end = 20.dp, top = 16.dp)) }
        item { Titulo("Em andamento") }
        if (processos == null) item { Carregando() }
        else if (emAndamento.isEmpty()) item {
            CaixaSuave(Modifier.padding(horizontal = 20.dp).clickable { irPara("especialidades") }) {
                Text("Nenhuma especialidade em andamento.", fontWeight = FontWeight.Medium)
                Text("Escolha uma em Estudar e toque em Começar especialidade.", color = Cinza, fontSize = 13.sp)
            }
        }
        items(emAndamento, key = { it.inscricao.id }) { p ->
            val (rotulo, cor) = rotuloDaEtapa(p)
            val investida = p.inscricao.etapasConcluidas >= 6
            Cartao(Modifier.padding(horizontal = 20.dp, vertical = 5.dp).clickable {
                if (investida) acoes.abrirInvestidura(p.inscricao.id) else acoes.abrirAcompanhar(p.inscricao.id)
            }) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Insignia(p.imagem, 42.dp)
                    Column(Modifier.weight(1f)) {
                        Text(p.nome, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(rotulo, color = cor, fontSize = 13.sp)
                    }
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Cinza)
                }
                BarraEtapas(p.inscricao.etapasConcluidas)
            }
        }
        item {
            Row(Modifier.fillMaxWidth().padding(start = 20.dp, end = 8.dp, top = 18.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Classes", Modifier.weight(1f), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Azul)
                TextButton(acoes.abrirClasses) { Text("Ver todas", color = Link) }
            }
            Row(Modifier.padding(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                CLASSES.take(3).forEach { c ->
                    Cartao(Modifier.weight(1f).clickable(onClick = acoes.abrirClasses)) {
                        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Emblema(Color(c.cor))
                            Text(c.nome, fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
        item {
            CaixaSuave(Modifier.padding(start = 20.dp, end = 20.dp, top = 18.dp)) {
                Text("Da escolha à investidura", fontWeight = FontWeight.Bold, color = Azul, fontSize = 15.sp)
                ETAPAS.forEachIndexed { i, e ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Avatar("${i + 1}", if (i == 5) Amarelo else Azul, 24.dp, if (i == 5) Azul else Color.White)
                        Text(e, fontSize = 14.sp)
                    }
                }
            }
        }
    }
}

/** Título de seção do Início. */
@Composable
private fun Titulo(texto: String) {
    Text(texto, Modifier.padding(start = 20.dp, top = 20.dp, bottom = 6.dp), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Azul)
}

/** Card do versículo do dia, buscado com Ktor e guardado no Room. */
@Composable
fun CartaoVersiculo(modifier: Modifier = Modifier) {
    val vm = viewModelDoApp { VersiculoViewModel(it.versiculos) }
    val e by vm.estado.collectAsState()
    Cartao(modifier, fundo = FundoSuave, borda = FundoSuave) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("VERSÍCULO DO DIA", Modifier.weight(1f), color = Link, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
            IconButton(vm::outro, enabled = !e.buscando) { Icon(Icons.Filled.Refresh, "Outro versículo", tint = Azul) }
        }
        val v = e.versiculo
        when {
            v != null -> {
                Text("“${v.texto}”", fontSize = 15.sp, lineHeight = 22.sp, fontStyle = FontStyle.Italic, color = TextoSuave)
                Text("${v.referencia} · ${v.traducao}", fontSize = 12.sp, color = Cinza)
            }
            e.buscando -> Text("Buscando um versículo…", color = Cinza, fontSize = 14.sp)
            else -> Text("Nenhum versículo salvo ainda.", color = Cinza, fontSize = 14.sp)
        }
        e.erro?.let { Text(if (v != null) "$it Mostrando o último salvo." else it, color = Vermelho, fontSize = 12.sp) }
    }
}

/** Passaporte com identificação e as linhas de cada especialidade. */
@Composable
private fun TelaPassaporte(usuario: Usuario, processosVm: ProcessosViewModel, acoes: AcoesDesbravador) {
    val processos by processosVm.processos.collectAsState()
    val matriculas by processosVm.matriculas.collectAsState()
    val regiao by processosVm.regiao.collectAsState()
    val clube by processosVm.clubeNome.collectAsState()
    val catalogoVm = viewModelDoApp("cat${usuario.id}") { CatalogoViewModel(it.estudo, usuario) }
    val catalogo by catalogoVm.lista.collectAsState()
    var aba by rememberSaveable { mutableIntStateOf(1) }
    var todas by rememberSaveable { mutableStateOf(false) }
    var busca by rememberSaveable { mutableStateOf("") }
    var aberta by rememberSaveable { mutableStateOf<String?>(null) }
    var sobre by rememberSaveable { mutableStateOf(false) }
    val lista = processos ?: emptyList()
    val porCodigo = lista.associateBy { it.inscricao.especialidadeCodigo }

    if (sobre) SobrePassaporte { sobre = false }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 20.dp)) {
        item {
            Column(Modifier.fillMaxWidth().background(Azul).statusBarsPadding().padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.Top) {
                    Column(Modifier.weight(1f)) {
                        Text("Passaporte de Especialidades", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                        Text("Histórico oficial e vitalício", color = Color(0xFFC9D6EA), fontSize = 13.sp)
                    }
                    IconButton({ sobre = true }) { Icon(Icons.Filled.Info, "Sobre o passaporte", tint = Amarelo) }
                }
                Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(AzulMedio).padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Box(Modifier.size(52.dp).clip(RoundedCornerShape(10.dp)).background(Verde), contentAlignment = Alignment.Center) {
                        Text(iniciais(usuario.nome), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 19.sp)
                    }
                    Column {
                        Text(usuario.nome, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Text(listOfNotNull(usuario.classe, clube.ifBlank { null }).joinToString(" · "), color = Color(0xFFC9D6EA), fontSize = 12.sp)
                        Text("${regiao?.nome ?: ""} · Passaporte nº R${regiao?.numero ?: "0"}-%04d".format(usuario.id), color = Color(0xFFC9D6EA), fontSize = 12.sp)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Numero("${lista.count { it.inscricao.etapasConcluidas >= 6 }}", "investidas", true, Modifier.weight(1f))
                    Numero("${lista.count { it.inscricao.etapasConcluidas in 4..5 }}", "p/ investidura", false, Modifier.weight(1f))
                    Numero("${matriculas.size}", if (matriculas.size == 1) "ano de clube" else "anos de clube", false, Modifier.weight(1f))
                }
            }
        }
        item { AbasDeTopo(listOf("Identificação", "Especialidades"), aba) { aba = it } }
        if (aba == 0) item { Identificacao(usuario.nome, matriculas, clube, regiao?.nome ?: "") }
        else {
            item {
                Column(Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CampoBusca(busca, { busca = it }, "Buscar no passaporte")
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(false to "Minhas", true to "Todas do passaporte").forEach { (valor, rotulo) ->
                            FilterChip(todas == valor, { todas = valor }, { Text(rotulo) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Azul, selectedLabelColor = Color.White))
                        }
                    }
                }
            }
            // Linhas do passaporte: só as minhas, ou todas as especialidades do catálogo
            val termo = normalizar(busca)
            val linhas: List<Triple<String, String, Processo?>> =
                if (todas) (catalogo ?: emptyList()).map { Triple(it.especialidade.area, it.especialidade.nome, porCodigo[it.especialidade.codigo]) }
                else lista.map { Triple(it.area, it.nome, it) }
            val filtradas = linhas.filter { termo.isEmpty() || normalizar(it.second).contains(termo) }
            if (filtradas.isEmpty()) item {
                ListaVazia(if (lista.isEmpty() && !todas) "Seu passaporte ainda está em branco. Comece uma especialidade em Estudar." else "Nenhuma especialidade encontrada no passaporte.")
            }
            filtradas.groupBy { it.first }.toSortedMap(compareBy { AREAS_PASSAPORTE[it] ?: it }).forEach { (area, itens) ->
                item(key = "area$area") { Box(Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp)) { FaixaArea(AREAS_PASSAPORTE[area] ?: area) } }
                items(itens.sortedBy { it.second }, key = { "l${area}${it.second}" }) { (_, nome, p) ->
                    LinhaPassaporte(nome, p, aberta == nome, { aberta = if (aberta == nome) null else nome }, acoes)
                }
            }
        }
    }
}

/** Blocos de identificação, um por ano no clube. */
@Composable
private fun Identificacao(nome: String, matriculas: List<Matricula>, clube: String, regiao: String) {
    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FaixaArea("IDENTIFICAÇÃO")
        Row(Modifier.padding(vertical = 4.dp)) { Text("Nome: ", fontWeight = FontWeight.Bold); Text(nome) }
        HorizontalDivider(color = Color(0xFFC3CBD6))
        val feitas = matriculas.map { it.classe }.toSet()
        matriculas.forEach { m -> BlocoAno("${m.ano}", m.classe, clube, regiao, futuro = false) }
        CLASSES.filter { it.nome !in feitas && (matriculas.isEmpty() || it.idade > (CLASSES.firstOrNull { c -> c.nome == matriculas.last().classe }?.idade ?: 0)) }
            .forEach { BlocoAno("____", it.nome, "______________", "______________", futuro = true) }
        Text("O bloco de cada ano é preenchido pela secretaria do clube na matrícula.", color = Cinza, fontSize = 13.sp)
    }
}

/** Bloco de um ano: classe, clube e região. */
@Composable
private fun BlocoAno(ano: String, classe: String, clube: String, regiao: String, futuro: Boolean) {
    val cor = if (futuro) Color(0xFF7A8494) else Color(0xFF1A2433)
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(if (futuro) Color(0xFFFAFBFC) else Color.White)
            .border(1.dp, if (futuro) Color(0xFFC3CBD6) else Linha, RoundedCornerShape(10.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row {
            Text("Ano: ", fontWeight = FontWeight.Bold, color = cor, fontSize = 14.sp); Text(ano, Modifier.weight(1f), color = cor, fontSize = 14.sp)
            Text("Classe: ", fontWeight = FontWeight.Bold, color = cor, fontSize = 14.sp); Text(classe, Modifier.weight(1f), color = cor, fontSize = 14.sp)
        }
        Row { Text("Clube: ", fontWeight = FontWeight.Bold, color = cor, fontSize = 14.sp); Text(clube, color = cor, fontSize = 14.sp) }
        Row { Text("Região: ", fontWeight = FontWeight.Bold, color = cor, fontSize = 14.sp); Text(regiao, color = cor, fontSize = 14.sp) }
    }
}

/** Uma linha do passaporte com REGISTRO, Inst., Reg. e Ass./Missão. */
@Composable
private fun LinhaPassaporte(nome: String, p: Processo?, aberta: Boolean, aoTocar: () -> Unit, acoes: AcoesDesbravador) {
    val registrada = p?.registroData != null
    Column(Modifier.padding(horizontal = 20.dp)) {
        Column(Modifier.fillMaxWidth().clickable(onClick = aoTocar).padding(top = 10.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(nome, Modifier.weight(1f), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                Text(
                    "REGISTRO: ${if (registrada) data(p?.registroData) else "__/__/__"}",
                    color = if (registrada) VerdeEscuro else Cinza, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, fontStyle = FontStyle.Italic,
                )
            }
            CamposPassaporte(p?.registroInstrutor, p?.reg, p?.associacao)
        }
        if (aberta) HistoricoDaLinha(p, acoes)
        HorizontalDivider(color = Linha)
    }
}

/** Etapas de uma linha do passaporte, mostradas ao tocar nela. */
@Composable
private fun HistoricoDaLinha(p: Processo?, acoes: AcoesDesbravador) {
    val etapas = p?.inscricao?.etapasConcluidas ?: 0
    val passos = listOf(
        Triple("Planejamento", p?.instrutorDesignado?.let { "Instrutor $it" } ?: if (p != null) "Escolhida por você" else null, 1),
        Triple("Requisitos", "Teste teórico aprovado", 2),
        Triple("Avaliação · instrutor", p?.registroInstrutor?.let { "$it · nota ${nota(p.registroNota)}" } ?: "Prática aprovada", 3),
        Triple("Registro · secretaria (SGC)", p?.registroData?.let { data(it) }, 4),
        Triple("Insígnia e investidura", if (p?.investiduraSituacao == SituacaoInvestidura.REALIZADA) p.investiduraQuando else null, 6),
    )
    Column(
        Modifier.fillMaxWidth().padding(bottom = 10.dp).clip(RoundedCornerShape(10.dp)).background(FundoSuave).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        passos.forEach { (rotulo, valorFeito, precisa) ->
            val feito = etapas >= precisa
            val agora = !feito && etapas >= precisa - 1 && p != null
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.size(18.dp).clip(RoundedCornerShape(9.dp)).background(if (feito) Verde else if (agora) Amarelo else CinzaClaro), contentAlignment = Alignment.Center) {
                    if (feito) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(12.dp))
                }
                Text(rotulo, Modifier.weight(1f), fontSize = 13.sp, color = TextoSuave)
                Text(
                    when {
                        feito -> valorFeito ?: "Concluído"
                        agora -> "Em andamento"
                        else -> "Pendente"
                    },
                    fontSize = 13.sp, color = if (feito) VerdeEscuro else if (agora) AmareloTexto else Cinza,
                )
            }
        }
        when {
            p == null -> Text("Ver especialidades", color = Link, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            else -> Text("Acompanhar o processo", Modifier.clickable { acoes.abrirAcompanhar(p.inscricao.id) }, color = Link, fontWeight = FontWeight.Bold, fontSize = 13.sp)
        }
    }
}

/** Explicação do passaporte e dos campos de cada linha. */
@Composable
private fun SobrePassaporte(aoFechar: () -> Unit) {
    AlertDialog(
        onDismissRequest = aoFechar,
        confirmButton = { TextButton(aoFechar) { Text("Fechar") } },
        title = { Text("Sobre o passaporte") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("O Passaporte de Especialidades é o histórico oficial e vitalício de todas as especialidades e classes que o desbravador concluiu no clube.", fontSize = 14.sp)
                Text("Campos de cada especialidade", fontWeight = FontWeight.Bold)
                Text("REGISTRO: data em que a especialidade foi registrada.\nInst.: instrutor que aplicou o teste e aprovou.\nReg.: número da região.\nAss./Missão: sigla da Associação ou Missão.", fontSize = 14.sp)
                Text("Da escolha à investidura", fontWeight = FontWeight.Bold)
                ETAPAS.forEachIndexed { i, e -> Text("${i + 1}. $e", fontSize = 14.sp) }
                Text("No DBV Estuda+, a secretaria preenche a linha ao lançar a especialidade no SGC, e o desbravador vê tudo na hora.", fontSize = 14.sp, color = Link)
            }
        },
    )
}

/** Perfil, instrutores do clube e atalhos da conta. */
@Composable
private fun TelaMais(usuario: Usuario, processosVm: ProcessosViewModel, acoes: AcoesDesbravador) {
    val instrutores by processosVm.instrutores.collectAsState()
    val processos by processosVm.processos.collectAsState()
    val clube by processosVm.clubeNome.collectAsState()
    val regiao by processosVm.regiao.collectAsState()
    val emAndamento = processos?.count { it.inscricao.etapasConcluidas < 6 } ?: 0

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Mais", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Azul)
        Cartao {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Avatar(iniciais(usuario.nome), Verde, 56.dp)
                Column {
                    Text(usuario.nome, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Text(listOfNotNull("Desbravador", usuario.classe).joinToString(" · "), color = Cinza, fontSize = 13.sp)
                    Text(listOfNotNull(clube.ifBlank { null }, regiao?.nome).joinToString(" · "), color = Cinza, fontSize = 13.sp)
                }
            }
        }
        CaixaSuave {
            Text(if (instrutores.size > 1) "Instrutores do clube" else "Meu instrutor", color = Cinza, fontSize = 12.sp)
            Text(if (instrutores.isEmpty()) "O clube ainda não tem instrutor aprovado" else instrutores.joinToString(", ") { it.nome }, fontSize = 15.sp, fontWeight = FontWeight.Medium)
            Text("Libera as provas e dá a nota da prática.", color = Cinza, fontSize = 12.sp)
        }
        SecaoMais("ESTUDOS")
        LinhaMais(Icons.Filled.DateRange, "Acompanhar processos", if (emAndamento > 0) "$emAndamento em andamento" else null) { acoes.abrirAcompanhar(0L) }
        LinhaMais(Icons.Filled.Star, "Minhas classes", null, acoes.abrirClasses)
        SecaoMais("CONTA")
        LinhaMais(Icons.Filled.Refresh, "Testar conexão", "Busca o versículo do dia na internet", acoes.abrirConexao)
        LinhaMais(Icons.Filled.Info, "Sobre o DBV Estuda+", "Versão 2.0 · trabalho de Programação Mobile", null)
        ItemLista(Modifier.clickable(onClick = acoes.sair)) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, null, tint = Vermelho)
            Text("Sair", color = Vermelho, fontWeight = FontWeight.Medium, fontSize = 15.sp)
        }
    }
}

/** Título de seção da tela Mais. */
@Composable
private fun SecaoMais(texto: String) {
    Text(texto, color = Cinza, fontSize = 13.sp, letterSpacing = 0.8.sp, fontWeight = FontWeight.Bold)
}

/** Linha de atalho da tela Mais. */
@Composable
private fun LinhaMais(icone: ImageVector, texto: String, sub: String?, aoTocar: (() -> Unit)?) {
    ItemLista(if (aoTocar != null) Modifier.clickable(onClick = aoTocar) else Modifier) {
        Icon(icone, null, tint = Azul)
        Column(Modifier.weight(1f)) {
            Text(texto, fontSize = 15.sp)
            if (sub != null) Text(sub, color = Cinza, fontSize = 12.sp)
        }
        if (aoTocar != null) Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Cinza)
    }
}
