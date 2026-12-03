package com.dbv.estudamais.ui.telas

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dbv.estudamais.data.Modo
import com.dbv.estudamais.data.PERCENTUAL_MINIMO
import com.dbv.estudamais.data.PERGUNTAS_POR_PROVA
import com.dbv.estudamais.data.Usuario
import com.dbv.estudamais.data.nomeArea
import com.dbv.estudamais.ui.comum.AbasDeTopo
import com.dbv.estudamais.ui.comum.Avatar
import com.dbv.estudamais.ui.comum.BarraEtapas
import com.dbv.estudamais.ui.comum.BarraTopo
import com.dbv.estudamais.ui.comum.Botao
import com.dbv.estudamais.ui.comum.CaixaSuave
import com.dbv.estudamais.ui.comum.CampoBusca
import com.dbv.estudamais.ui.comum.Carregando
import com.dbv.estudamais.ui.comum.Cartao
import com.dbv.estudamais.ui.comum.Centralizado
import com.dbv.estudamais.ui.comum.EstiloBotao
import com.dbv.estudamais.ui.comum.Insignia
import com.dbv.estudamais.ui.comum.ItemLista
import com.dbv.estudamais.ui.comum.ListaVazia
import com.dbv.estudamais.ui.comum.Mensagem
import com.dbv.estudamais.ui.comum.Selo
import com.dbv.estudamais.ui.comum.TipoMensagem
import com.dbv.estudamais.ui.comum.Tom
import com.dbv.estudamais.ui.comum.situacaoDasEtapas
import com.dbv.estudamais.ui.comum.tempo
import com.dbv.estudamais.ui.theme.Amarelo
import com.dbv.estudamais.ui.theme.Azul
import com.dbv.estudamais.ui.theme.AzulClaro
import com.dbv.estudamais.ui.theme.Cinza
import com.dbv.estudamais.ui.theme.FundoSuave
import com.dbv.estudamais.ui.theme.Link
import com.dbv.estudamais.ui.theme.Linha
import com.dbv.estudamais.ui.theme.TextoSuave
import com.dbv.estudamais.ui.theme.Verde
import com.dbv.estudamais.ui.theme.VerdeClaro
import com.dbv.estudamais.ui.theme.Vermelho
import com.dbv.estudamais.ui.theme.VermelhoClaro
import com.dbv.estudamais.ui.viewmodel.CatalogoViewModel
import com.dbv.estudamais.ui.viewmodel.DetalheViewModel
import com.dbv.estudamais.ui.viewmodel.LicaoViewModel
import com.dbv.estudamais.ui.viewmodel.QuizViewModel
import com.dbv.estudamais.ui.viewmodel.ResultadoViewModel
import com.dbv.estudamais.ui.viewmodel.viewModelDoApp

private val coresChip @Composable get() = FilterChipDefaults.filterChipColors(selectedContainerColor = Azul, selectedLabelColor = Color.White)

/** Catálogo com filtro de área, busca e "Obrigatórias de classe". */
@Composable
fun TelaEspecialidades(usuario: Usuario, abrir: (String) -> Unit) {
    val vm = viewModelDoApp("cat${usuario.id}") { CatalogoViewModel(it.estudo, usuario) }
    val lista by vm.lista.collectAsState()
    val filtro by vm.filtro.collectAsState()
    val total by vm.total.collectAsState()

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.statusBarsPadding().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Column {
                Text("Especialidades", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Azul)
                Text("$total especialidades em ${vm.areas.size} áreas", color = Cinza, fontSize = 14.sp)
            }
            CampoBusca(filtro.busca, vm::buscar, "Buscar por nome ou código")
        }
        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            item { FilterChip(filtro.area == null, { vm.escolherArea(null) }, { Text("Todas") }, colors = coresChip) }
            items(vm.areas, key = { it.key }) { (codigo, nome) ->
                FilterChip(filtro.area == codigo, { vm.escolherArea(codigo) }, { Text(nome) }, colors = coresChip)
            }
        }
        Row(Modifier.fillMaxWidth().padding(horizontal = 20.dp), verticalAlignment = Alignment.CenterVertically) {
            val n = lista?.size ?: 0
            Text(if (n == 1) "1 resultado" else "$n resultados", Modifier.weight(1f), color = Cinza, fontSize = 14.sp)
            Text("Obrigatórias de classe", fontSize = 14.sp, fontWeight = FontWeight.Medium)
            Switch(filtro.obrigatorias, { vm.alternarObrigatorias() }, Modifier.padding(start = 8.dp), colors = SwitchDefaults.colors(checkedTrackColor = Azul))
        }
        HorizontalDivider(color = Linha)
        val itens = lista
        when {
            itens == null -> Carregando()
            itens.isEmpty() -> Column(Modifier.fillMaxWidth().padding(40.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(Icons.Filled.Search, null, tint = Cinza, modifier = Modifier.size(44.dp))
                Text("Nenhuma especialidade encontrada", fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Text("Confira a grafia ou tente outra área.", color = Cinza)
                Botao("Limpar filtros", vm::limpar, menor = true)
            }
            else -> LazyColumn(contentPadding = PaddingValues(horizontal = 20.dp, vertical = 4.dp)) {
                items(itens, key = { it.especialidade.codigo }) { item ->
                    val e = item.especialidade
                    ItemLista(Modifier.clickable { abrir(e.codigo) }) {
                        Insignia(e.imagem)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(e.nome, fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            Text("${e.codigo} · ${nomeArea(e.area)} · ${tempo(e.minutos)}", color = Cinza, fontSize = 13.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                e.classe?.let { Selo("Obrigatória · $it", Tom.Amarelo) }
                                if (e.ano == 2025) Selo("Novo 2025", Tom.Verde)
                                if (item.qtdPerguntas > 0) Selo("Prova no app", Tom.Azul)
                            }
                        }
                        situacaoDasEtapas(item.etapas)?.let { (texto, tom) -> Selo(texto, tom) }
                    }
                }
            }
        }
    }
}

/** Requisitos, estudo e teste teórico de uma especialidade. */
@Composable
fun TelaDetalhe(
    usuario: Usuario,
    codigo: String,
    aoVoltar: () -> Unit,
    abrirLicao: (Long) -> Unit,
    treinar: () -> Unit,
    fazerProva: (Long) -> Unit,
    acompanhar: (Long) -> Unit,
) {
    val vm = viewModelDoApp("det$codigo") { DetalheViewModel(it.estudo, usuario, codigo) }
    val esp by vm.especialidade.collectAsState()
    val requisitos by vm.requisitos.collectAsState()
    val licoes by vm.licoes.collectAsState()
    val perguntas by vm.perguntas.collectAsState()
    val inscricao by vm.inscricao.collectAsState()
    val liberacao by vm.liberacao.collectAsState()
    val instrutor by vm.instrutorDesignado.collectAsState()
    val aviso by vm.aviso.collectAsState()
    val ocupado by vm.ocupado.collectAsState()
    var aba by rememberSaveable { mutableIntStateOf(0) }
    val e = esp ?: return Carregando()
    val etapas = inscricao?.etapasConcluidas ?: 0

    Centralizado {
        BarraTopo("", aoVoltar, comLinha = false)
        Column(Modifier.padding(horizontal = 20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Insignia(e.imagem, 56.dp)
                Column {
                    Text(e.nome, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Azul)
                    Text("${e.codigo} · ${nomeArea(e.area)} · Nível ${e.nivel}", color = Cinza, fontSize = 13.sp)
                    instrutor?.let { Text("Instrutor designado: $it", color = Link, fontSize = 13.sp) }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                BarraEtapas(etapas)
                Text(if (inscricao == null) "Ainda não começou" else "Etapa ${(etapas + 1).coerceAtMost(6)} de 6", color = Cinza, fontSize = 13.sp)
            }
        }
        AbasDeTopo(listOf("Requisitos", "Estudo", "Teste teórico"), aba) { aba = it }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            aviso?.let { Mensagem(it.texto, if (it.erro) TipoMensagem.Erro else TipoMensagem.Ok, Modifier.clickable { vm.limparAviso() }) }
            when (aba) {
                0 -> AbaRequisitos(e.teoricas, e.praticas, e.minutos, requisitos.map { it.texto to it.pratico })
                1 -> AbaEstudo(licoes.map { Triple(it.licao.id, it.licao.titulo to it.licao.subtitulo, it.lida) }, perguntas.map { it.enunciado to (it.opcoes[it.correta] to it.explicacao) }, abrirLicao)
                else -> AbaTeste(
                    temPerguntas = perguntas.isNotEmpty(), comecou = inscricao != null, etapas = etapas,
                    pedida = liberacao?.let { it.liberadoEm == null } ?: false,
                    liberada = liberacao?.let { it.liberadoEm != null && it.iniciadaEm == null } ?: false,
                    tempoMin = liberacao?.tempoLimiteMin ?: 0,
                    usadaSemPassar = liberacao?.iniciadaEm != null && etapas <= 1,
                    pendente = vm.pendente, ocupado = ocupado,
                    comecar = vm::comecar, pedir = vm::pedirLiberacao,
                    fazer = { liberacao?.let { fazerProva(it.id) } },
                    acompanhar = { inscricao?.let { acompanhar(it.id) } },
                )
            }
        }
        Column(Modifier.padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HorizontalDivider(color = Linha)
            if (inscricao == null) Botao("Começar especialidade", vm::comecar, carregando = ocupado)
            if (perguntas.isNotEmpty()) Botao("Treinar com perguntas", treinar, estilo = EstiloBotao.Secundario, menor = true)
        }
    }
}

/** Aba Requisitos com as quantidades da planilha e a lista, quando existe. */
@Composable
private fun AbaRequisitos(teoricas: Int, praticas: Int, minutos: Int, lista: List<Pair<String, Boolean>>) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Dado("$teoricas", "teóricos · teste no app", Modifier.weight(1f))
        Dado("$praticas", "práticos · avaliados pelo instrutor", Modifier.weight(1f))
    }
    Text("Tempo estimado: ${tempo(minutos)}", color = Cinza, fontSize = 13.sp)
    if (lista.isEmpty()) {
        Mensagem("O texto oficial dos requisitos está no manual de especialidades. O instrutor confere a parte prática com você.", TipoMensagem.Info)
    } else lista.forEachIndexed { i, (texto, pratico) ->
        Row(Modifier.padding(vertical = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Avatar("${i + 1}", AzulClaro, 24.dp, Azul)
            Column {
                Text(texto, fontSize = 14.sp, lineHeight = 20.sp)
                if (pratico) Selo("Prática", Tom.Amarelo)
            }
        }
        HorizontalDivider(color = Color(0xFFEEF1F5))
    }
}

/** Caixa com um número e um rótulo. */
@Composable
private fun Dado(valor: String, rotulo: String, modifier: Modifier) {
    Surface(modifier, shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, Linha)) {
        Column(Modifier.padding(12.dp)) {
            Text(valor, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Azul)
            Text(rotulo, color = Cinza, fontSize = 13.sp)
        }
    }
}

/** Lições quando existem, senão a revisão montada com as explicações do banco de perguntas. */
@Composable
private fun AbaEstudo(licoes: List<Triple<Long, Pair<String, String>, Boolean>>, revisao: List<Pair<String, Pair<String, String>>>, abrirLicao: (Long) -> Unit) {
    if (licoes.isNotEmpty()) {
        licoes.forEachIndexed { i, (id, titulos, lida) ->
            ItemLista(Modifier.clickable { abrirLicao(id) }) {
                Avatar("${i + 1}", if (lida) Azul else Color.White, 28.dp, if (lida) Color.White else Azul)
                Column(Modifier.weight(1f)) {
                    Text(titulos.first, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                    Text(titulos.second, fontSize = 12.sp, color = Cinza)
                }
                if (lida) Selo("Lida", Tom.Verde)
            }
        }
    } else if (revisao.isNotEmpty()) {
        Text("Revisão", fontWeight = FontWeight.Bold, color = Azul)
        Text("Pontos importantes desta especialidade, tirados do banco de perguntas.", color = Cinza, fontSize = 13.sp)
        revisao.forEach { (pergunta, resposta) ->
            CaixaSuave {
                Text(pergunta, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                Text("Resposta: ${resposta.first}", color = Verde, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                if (resposta.second.isNotBlank()) Text(resposta.second, color = TextoSuave, fontSize = 13.sp)
            }
        }
    } else {
        Mensagem("Esta especialidade ainda não tem conteúdo de estudo no app. Use o manual de especialidades com o seu instrutor.", TipoMensagem.Info)
    }
}

/** Aba Teste teórico com o estado da liberação e as regras da prova. */
@Composable
private fun AbaTeste(
    temPerguntas: Boolean, comecou: Boolean, etapas: Int, pedida: Boolean, liberada: Boolean, tempoMin: Int,
    usadaSemPassar: Boolean, pendente: Boolean, ocupado: Boolean,
    comecar: () -> Unit, pedir: () -> Unit, fazer: () -> Unit, acompanhar: () -> Unit,
) {
    val (titulo, texto) = when {
        !temPerguntas -> "Sem prova no app" to "Esta especialidade ainda não tem perguntas cadastradas. A avaliação é feita direto com o instrutor."
        !comecou -> "Comece a especialidade" to "Ao começar, ela entra no seu passaporte e você pode pedir a prova ao instrutor."
        etapas >= 2 -> "Teste teórico concluído" to "Você passou no teste. Agora o instrutor avalia a prática e dá a nota final."
        liberada -> "Teste liberado!" to "Seu instrutor liberou o teste. ${if (tempoMin > 0) "Você terá $tempoMin minutos." else "Sem limite de tempo."}"
        pedida -> "Aguardando liberação" to "Seu instrutor recebeu o pedido. A prova abre aqui quando ele liberar."
        usadaSemPassar -> "Nova tentativa" to "A última prova não chegou a $PERCENTUAL_MINIMO%. Revise o conteúdo e peça uma nova liberação."
        else -> "Teste bloqueado" to "Estude os requisitos e peça ao seu instrutor para liberar o teste teórico."
    }
    val aberto = liberada || etapas >= 2
    Cartao {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Box(Modifier.size(64.dp).clip(RoundedCornerShape(32.dp)).background(if (aberto) Verde else FundoSuave), contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.Lock, null, tint = if (aberto) Color.White else Azul, modifier = Modifier.size(30.dp))
            }
            Text(titulo, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Azul)
            Text(texto, fontSize = 14.sp, textAlign = TextAlign.Center, color = TextoSuave)
            when {
                !temPerguntas -> Unit
                !comecou -> Botao("Começar especialidade", comecar, carregando = ocupado)
                etapas >= 2 -> Botao("Acompanhar o processo", acompanhar)
                liberada -> Botao("Começar teste teórico", fazer, estilo = EstiloBotao.Ok)
                pedida -> Selo("Pedido enviado ao instrutor", Tom.Azul, grande = true)
                pendente -> Mensagem("A prova abre depois que o instrutor aprovar o seu cadastro. Enquanto isso, use o treino.", TipoMensagem.Alerta)
                else -> Botao("Pedir liberação ao instrutor", pedir, carregando = ocupado)
            }
        }
    }
    CaixaSuave {
        Text("Regras do teste", fontWeight = FontWeight.Bold, color = Azul)
        Text("• Só abre depois que o instrutor libera.", fontSize = 13.sp)
        Text("• Até $PERGUNTAS_POR_PROVA perguntas sorteadas · nota mínima $PERCENTUAL_MINIMO%.", fontSize = 13.sp)
        Text("• Ao abrir a prova a liberação é usada. Se sair, a prova é entregue como está.", fontSize = 13.sp)
        Text("• A parte prática é avaliada pelo instrutor, que dá a nota final.", fontSize = 13.sp)
        Text("• O treino é livre e não conta nota.", fontSize = 13.sp)
    }
}

/** Leitura de uma lição com o botão de concluir. */
@Composable
fun TelaLicao(usuario: Usuario, licaoId: Long, aoVoltar: () -> Unit) {
    val vm = viewModelDoApp("lic$licaoId") { LicaoViewModel(it.estudo, usuario, licaoId) }
    val licao by vm.licao.collectAsState()
    val concluida by vm.concluida.collectAsState()
    val erro by vm.erro.collectAsState()
    val l = licao
    Centralizado {
        BarraTopo(l?.titulo ?: "Lição", aoVoltar)
        if (l == null) {
            erro?.let { Mensagem(it, TipoMensagem.Erro, Modifier.padding(20.dp)) } ?: Carregando()
            return@Centralizado
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("LIÇÃO ${l.ordem + 1}", color = Link, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
            Text(l.titulo, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = Azul)
            l.texto.split("\n\n").forEach { paragrafo ->
                val alerta = paragrafo.startsWith("Atenção")
                if (alerta) Mensagem(paragrafo, TipoMensagem.Erro)
                else Text(paragrafo, fontSize = 16.sp, lineHeight = 24.sp, color = TextoSuave)
            }
            if (concluida) Mensagem("Lição concluída!", TipoMensagem.Ok)
        }
        Column(Modifier.padding(horizontal = 20.dp, vertical = 10.dp)) {
            if (concluida) Botao("Voltar para a especialidade", aoVoltar) else Botao("Concluir lição", vm::concluir)
        }
    }
}

/** Treino ou prova, uma pergunta por vez. */
@Composable
fun TelaQuiz(usuario: Usuario, codigo: String, modo: String, liberacaoId: Long?, aoSair: () -> Unit, aoTerminar: (Long) -> Unit) {
    val vm = viewModelDoApp("quiz$codigo$modo$liberacaoId") { QuizViewModel(it.estudo, usuario, codigo, modo, liberacaoId) }
    val e by vm.estado.collectAsState()
    val esp by vm.especialidade.collectAsState()
    var confirmarSaida by rememberSaveable { mutableStateOf(false) }
    val prova = modo == Modo.PROVA

    LaunchedEffect(e.tentativaId) { e.tentativaId?.let(aoTerminar) }

    // Na prova, sair entrega o que já foi respondido
    BackHandler(enabled = prova && !e.carregando && e.questoes.isNotEmpty()) { confirmarSaida = true }
    if (confirmarSaida) AlertDialog(
        onDismissRequest = { confirmarSaida = false },
        title = { Text("Sair da prova?") },
        text = { Text("A prova será entregue com as respostas marcadas até agora. Perguntas em branco contam como erradas.") },
        confirmButton = { TextButton({ confirmarSaida = false; vm.entregar() }) { Text("Entregar e sair") } },
        dismissButton = { TextButton({ confirmarSaida = false }) { Text("Continuar a prova") } },
    )

    Centralizado {
        Column(Modifier.statusBarsPadding().padding(start = 6.dp, end = 6.dp, bottom = 12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.height(48.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton({ if (prova && e.questoes.isNotEmpty()) confirmarSaida = true else aoSair() }) { Icon(Icons.Filled.Close, "Sair", tint = Azul) }
                Text(if (prova) "Teste teórico" else "Treino", Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.Bold, color = Azul, fontSize = 17.sp)
                Text(if (e.questoes.isEmpty()) "" else "${e.indice + 1}/${e.questoes.size}", Modifier.padding(end = 14.dp), color = Cinza)
            }
            val progresso = if (e.questoes.isEmpty()) 0f else (e.indice + if (e.conferida) 1 else 0).toFloat() / e.questoes.size
            LinearProgressIndicator({ progresso }, Modifier.fillMaxWidth().padding(horizontal = 14.dp).height(6.dp).clip(RoundedCornerShape(3.dp)), color = Azul, trackColor = Linha)
            e.segundosRestantes?.let { s ->
                Text(
                    "Tempo restante %d:%02d".format(s / 60, s % 60), Modifier.fillMaxWidth(), textAlign = TextAlign.Center,
                    color = if (s < 60) Vermelho else Azul, fontWeight = FontWeight.Bold,
                )
            }
        }
        HorizontalDivider(color = Linha)
        val q = e.atual
        if (e.carregando) { Carregando(); return@Centralizado }
        if (q == null) {
            Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Mensagem(e.erro ?: "Não há perguntas.", TipoMensagem.Erro)
                Botao("Voltar", aoSair)
            }
            return@Centralizado
        }
        val escolha = e.escolhas.getOrNull(e.indice)
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("${(esp?.nome ?: codigo).uppercase()} · PERGUNTA ${e.indice + 1}", color = Link, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp)
            Text(q.pergunta.enunciado, fontSize = 21.sp, lineHeight = 28.sp, fontWeight = FontWeight.Bold, color = Azul)
            q.opcoes.forEachIndexed { i, texto ->
                val tipo = when {
                    e.conferida && i == q.certaNaTela -> Triple(VerdeClaro, Verde, Verde)
                    e.conferida && i == escolha -> Triple(VermelhoClaro, Vermelho, Vermelho)
                    i == escolha -> Triple(AzulClaro, Azul, Azul)
                    else -> Triple(Color.White, Color(0xFFD5DBE3), FundoSuave)
                }
                Surface(
                    Modifier.fillMaxWidth().heightIn(min = 54.dp).clickable(enabled = !e.conferida && !e.entregando) { vm.escolher(i) },
                    shape = RoundedCornerShape(10.dp), color = tipo.first, border = BorderStroke(1.5.dp, tipo.second),
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        val destacada = tipo.third != FundoSuave
                        Avatar("ABCD"[i].toString(), tipo.third, 28.dp, if (destacada) Color.White else Azul)
                        Text(texto, fontSize = 15.sp)
                    }
                }
            }
            if (e.conferida) {
                val certo = escolha == q.certaNaTela
                Mensagem(
                    (if (certo) "Resposta certa! " else "Não foi dessa vez. ") + q.pergunta.explicacao,
                    if (certo) TipoMensagem.Ok else TipoMensagem.Erro,
                )
            }
            e.erro?.let { Mensagem(it, TipoMensagem.Erro) }
        }
        Column(Modifier.padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            when {
                e.erro != null && e.entregando -> Botao("Tentar entregar de novo", vm::entregar)
                else -> Botao(
                    when {
                        !prova && !e.conferida -> "Confirmar resposta"
                        e.ultima -> if (prova) "Entregar prova" else "Ver resultado"
                        else -> "Próxima pergunta"
                    },
                    vm::avancar, habilitado = escolha != null, carregando = e.entregando && e.erro == null,
                )
            }
            if (prova && e.indice > 0 && !e.entregando) Botao("Pergunta anterior", vm::voltar, estilo = EstiloBotao.Secundario, menor = true)
        }
    }
}

/** Anel de porcentagem do resultado. */
@Composable
private fun Anel(percentual: Int, cor: Color, centro: @Composable () -> Unit) {
    Box(Modifier.size(160.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(160.dp)) {
            val traco = 14.dp.toPx()
            val canto = Offset(traco / 2, traco / 2)
            val tamanho = Size(size.width - traco, size.height - traco)
            drawArc(Linha, 0f, 360f, false, canto, tamanho, style = Stroke(traco))
            drawArc(cor, -90f, 360f * percentual / 100f, false, canto, tamanho, style = Stroke(traco, cap = StrokeCap.Round))
        }
        centro()
    }
}

/** Resultado de um treino ou prova com o anel de porcentagem. */
@Composable
fun TelaResultado(tentativaId: Long, aoVoltar: () -> Unit, treinarDeNovo: (String) -> Unit, acompanhar: (Long) -> Unit) {
    val vm = viewModelDoApp("res$tentativaId") { ResultadoViewModel(it.estudo, tentativaId) }
    val t by vm.tentativa.collectAsState()
    val respostas by vm.respostas.collectAsState()
    val erro by vm.erro.collectAsState()
    var verRespostas by rememberSaveable { mutableStateOf(false) }
    val item = t
    Centralizado {
        BarraTopo("Resultado", aoVoltar)
        if (item == null) {
            erro?.let { Mensagem(it, TipoMensagem.Erro, Modifier.padding(20.dp)) } ?: Carregando()
            return@Centralizado
        }
        val r = item.tentativa
        val prova = r.modo == Modo.PROVA
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Anel(r.percentual, if (r.aprovado) Verde else Amarelo) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${r.percentual}%", fontSize = 38.sp, fontWeight = FontWeight.Bold)
                    Text("${r.acertos} de ${r.total} certas", color = Cinza, fontSize = 13.sp)
                }
            }
            Text(
                when {
                    prova && r.aprovado -> "Teste teórico concluído!"
                    r.aprovado -> "Mandou bem no treino!"
                    else -> "Quase lá!"
                },
                fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Azul,
            )
            Text(
                when {
                    prova && r.aprovado -> "Seu instrutor vai avaliar a parte prática com você e dar a nota final."
                    prova -> "Você precisa de $PERCENTUAL_MINIMO%. Revise o conteúdo e peça ao instrutor uma nova liberação."
                    else -> "O treino não conta nota. Repita quantas vezes quiser antes de pedir a prova."
                },
                fontSize = 15.sp, textAlign = TextAlign.Center, color = TextoSuave,
            )
            if (prova && r.aprovado) Cartao {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Insignia(item.imagem)
                    Text("Teste de ${item.especialidade} enviado ao instrutor. Agora faltam a avaliação prática e a nota.", fontSize = 14.sp)
                }
            }
            TextButton({ verRespostas = !verRespostas }) { Text(if (verRespostas) "Ocultar respostas" else "Ver respostas", color = Link) }
            if (verRespostas) respostas.forEach { d ->
                CaixaSuave {
                    Text(d.enunciado, fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    Text("Sua resposta: ${d.opcoes.getOrNull(d.resposta.escolhida) ?: "em branco"}", color = if (d.resposta.correta) Verde else Vermelho, fontSize = 13.sp)
                    if (!d.resposta.correta) Text("Certa: ${d.opcoes[d.indiceCorreto]}", color = Verde, fontSize = 13.sp)
                    if (d.explicacao.isNotBlank()) Text(d.explicacao, color = TextoSuave, fontSize = 13.sp)
                }
            }
        }
        Column(Modifier.padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (prova && r.aprovado && r.inscricaoId != null) Botao("Acompanhar o processo", { acompanhar(r.inscricaoId) })
            if (!prova) Botao("Treinar de novo", { treinarDeNovo(r.especialidadeCodigo) })
            Botao("Voltar para a especialidade", aoVoltar, estilo = EstiloBotao.Secundario, menor = true)
        }
    }
}
