package com.dbv.estudamais.ui.telas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedIconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dbv.estudamais.data.CLASSES
import com.dbv.estudamais.data.Cargo
import com.dbv.estudamais.data.ItemEquipe
import com.dbv.estudamais.data.NOTA_MINIMA_AVALIACAO
import com.dbv.estudamais.data.SituacaoInvestidura
import com.dbv.estudamais.data.TEMPOS_DE_PROVA
import com.dbv.estudamais.data.Usuario
import com.dbv.estudamais.ui.comum.Avatar
import com.dbv.estudamais.ui.comum.BarraTopo
import com.dbv.estudamais.ui.comum.Botao
import com.dbv.estudamais.ui.comum.CabecalhoEquipe
import com.dbv.estudamais.ui.comum.CaixaMarcar
import com.dbv.estudamais.ui.comum.CaixaSuave
import com.dbv.estudamais.ui.comum.CampoTexto
import com.dbv.estudamais.ui.comum.Carregando
import com.dbv.estudamais.ui.comum.Cartao
import com.dbv.estudamais.ui.comum.Centralizado
import com.dbv.estudamais.ui.comum.EstiloBotao
import com.dbv.estudamais.ui.comum.Insignia
import com.dbv.estudamais.ui.comum.ItemLista
import com.dbv.estudamais.ui.comum.ListaVazia
import com.dbv.estudamais.ui.comum.Mensagem
import com.dbv.estudamais.ui.comum.Selecao
import com.dbv.estudamais.ui.comum.Selo
import com.dbv.estudamais.ui.comum.TipoMensagem
import com.dbv.estudamais.ui.comum.Tom
import com.dbv.estudamais.ui.comum.data
import com.dbv.estudamais.ui.comum.iniciais
import com.dbv.estudamais.ui.comum.nota
import com.dbv.estudamais.ui.theme.Amarelo
import com.dbv.estudamais.ui.theme.AmareloClaro
import com.dbv.estudamais.ui.theme.AmareloTexto
import com.dbv.estudamais.ui.theme.Azul
import com.dbv.estudamais.ui.theme.Cinza
import com.dbv.estudamais.ui.theme.Link
import com.dbv.estudamais.ui.theme.Linha
import com.dbv.estudamais.ui.theme.Verde
import com.dbv.estudamais.ui.theme.VerdeEscuro
import com.dbv.estudamais.ui.theme.Vermelho
import com.dbv.estudamais.ui.viewmodel.AprovacoesViewModel
import com.dbv.estudamais.ui.viewmodel.AvaliacaoViewModel
import com.dbv.estudamais.ui.viewmodel.DiretoriaViewModel
import com.dbv.estudamais.ui.viewmodel.InstrutorViewModel
import com.dbv.estudamais.ui.viewmodel.SecretariaViewModel
import com.dbv.estudamais.ui.viewmodel.viewModelDoApp

/** Linha com insígnia, nome do desbravador e especialidade. */
@Composable
private fun LinhaDesbravador(item: ItemEquipe, sub: String? = null, direita: @Composable () -> Unit = {}) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Insignia(item.imagem, 40.dp)
        Column(Modifier.weight(1f)) {
            Text(item.desbravadorNome, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            Text(item.especialidade, fontSize = 13.sp)
            if (sub != null) Text(sub, color = Cinza, fontSize = 12.sp)
        }
        direita()
    }
}

/** Texto do chip de tempo da prova. */
private fun textoTempo(min: Int) = if (min == 0) "Sem limite" else "$min min"

/** Painel do instrutor: liberar, avaliar, aprovados e cadastros. */
@Composable
fun TelaInstrutor(usuario: Usuario, aoSair: () -> Unit, abrirAvaliacao: (ItemEquipe) -> Unit) {
    val vm = viewModelDoApp("inst${usuario.id}") { InstrutorViewModel(it.equipe, it.estudo, usuario) }
    val aprovacoes = viewModelDoApp("aprov${usuario.id}") { AprovacoesViewModel(it.contas, usuario) }
    val pedidos by vm.pedidos.collectAsState()
    val paraAvaliar by vm.paraAvaliar.collectAsState()
    val aprovados by vm.aprovados.collectAsState()
    val pendentes by aprovacoes.pendentes.collectAsState()
    var aba by rememberSaveable { mutableIntStateOf(0) }
    // Tempo escolhido para cada pedido antes de liberar
    val tempos = remember { mutableStateMapOf<Long, Int>() }

    TelaDeEquipe(
        cabecalho = {
            CabecalhoEquipe(
                "INSTRUTOR", CorInstrutor, "Olá, ${usuario.nome.substringBefore(' ')}!", "Instrutor do clube",
                listOf(Triple("${pedidos.size}", "para liberar", true), Triple("${paraAvaliar.size}", "para avaliar", true), Triple("${aprovados.size}", "aprovados", false)),
                aoSair, corTextoCargo = Azul,
            )
        },
        abas = listOf("Liberar (${pedidos.size})", "Avaliar (${paraAvaliar.size})", "Aprovados", "Cadastros (${pendentes.size})"),
        abaAtual = aba, aoTrocarAba = { aba = it },
        acoes = if (aba == 3) aprovacoes else vm,
    ) {
        when (aba) {
            0 -> {
                explicacao("Só você libera o teste teórico. Libere quando o desbravador tiver estudado os requisitos.")
                if (pedidos.isEmpty()) item { ListaVazia("Nenhum pedido de liberação.") }
                items(pedidos, key = { "l${it.liberacaoId}" }) { p ->
                    val escolhido = tempos[p.liberacaoId ?: 0L] ?: 0
                    Cartao(Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                        LinhaDesbravador(p, "Pediu em ${data(p.quando)}")
                        Text("Tempo da prova", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                        // Rolagem lateral para os chips não quebrarem o texto em telas estreitas
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            TEMPOS_DE_PROVA.forEach { t ->
                                FilterChip(
                                    selected = t == escolhido, onClick = { tempos[p.liberacaoId ?: 0L] = t },
                                    label = { Text(textoTempo(t), maxLines = 1, softWrap = false) },
                                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Azul, selectedLabelColor = Color.White),
                                )
                            }
                        }
                        Botao("Liberar", { vm.liberar(p, escolhido) }, menor = true)
                    }
                }
            }
            1 -> {
                explicacao("Testes teóricos aprovados. Avalie a prática e dê a nota final.")
                if (paraAvaliar.isEmpty()) item { ListaVazia("Ninguém esperando avaliação.") }
                items(paraAvaliar, key = { "a${it.inscricaoId}" }) { p ->
                    ItemLista(Modifier.padding(horizontal = 20.dp).clickable { abrirAvaliacao(p) }) {
                        Insignia(p.imagem, 40.dp)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(p.desbravadorNome, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                            Text(p.especialidade, fontSize = 13.sp)
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Selo("Teórico ${p.percentual}%", Tom.Verde)
                                Selo("Prática pendente", Tom.Amarelo)
                            }
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Cinza)
                    }
                }
            }
            2 -> {
                explicacao("Quem atingiu a nota mínima e entregou a prática. Envie a lista para a secretaria registrar.")
                if (aprovados.isEmpty()) item { ListaVazia("Nenhum aprovado esperando envio.") }
                items(aprovados, key = { "v${it.avaliacaoId}" }) { p ->
                    ItemLista(Modifier.padding(horizontal = 20.dp)) {
                        Insignia(p.imagem, 36.dp)
                        Column(Modifier.weight(1f)) {
                            Text(p.desbravadorNome, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(p.especialidade, fontSize = 13.sp)
                        }
                        Text(nota(p.nota), color = VerdeEscuro, fontWeight = FontWeight.Bold)
                    }
                }
                if (aprovados.isNotEmpty()) item {
                    Botao("Enviar lista à secretaria", { vm.enviarASecretaria(aprovados) }, Modifier.padding(20.dp))
                }
            }
            else -> listaDeAprovacoes(pendentes, aprovacoes, "Desbravadores do clube esperando aprovação. Antes disso eles podem estudar, mas não fazer a prova.")
        }
    }
}

/** Avaliação prática e nota final de um desbravador. */
@Composable
fun TelaAvaliacao(usuario: Usuario, inscricaoId: Long, tentativaId: Long, nome: String, aoVoltar: () -> Unit) {
    val vm = viewModelDoApp("aval$inscricaoId") { AvaliacaoViewModel(it.equipe, it.estudo, usuario, inscricaoId, tentativaId, nome) }
    val dados by vm.dados.collectAsState()
    val marcados by vm.marcados.collectAsState()
    val notaAtual by vm.nota.collectAsState()
    val obs by vm.observacao.collectAsState()
    val decisao by vm.decisao.collectAsState()
    val aviso by vm.aviso.collectAsState()
    val ocupado by vm.ocupado.collectAsState()
    var verRespostas by rememberSaveable { mutableStateOf(false) }

    Centralizado {
        if (decisao != null) {
            ResultadoAvaliacao(decisao == true, nome, notaAtual, aoVoltar)
            return@Centralizado
        }
        BarraTopo("Avaliação prática e nota", aoVoltar)
        val d = dados
        if (d == null) {
            aviso?.let { Mensagem(it.texto, TipoMensagem.Erro, Modifier.padding(20.dp)) } ?: Carregando()
            return@Centralizado
        }
        val tudoMarcado = d.itensPraticos.indices.all { it in marcados }
        val passa = notaAtual >= NOTA_MINIMA_AVALIACAO
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Cartao {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Insignia(d.tentativa.imagem, 46.dp)
                    Column {
                        Text(nome, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                        Text(d.tentativa.especialidade, fontSize = 13.sp)
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("1. Teste teórico (feito no app)", fontWeight = FontWeight.Bold, color = Azul)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CheckCircle, null, tint = Verde)
                    Text("Resultado", Modifier.weight(1f).padding(start = 8.dp), fontSize = 14.sp)
                    Text("${d.tentativa.tentativa.percentual}% · ${d.tentativa.tentativa.acertos} de ${d.tentativa.tentativa.total}", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                TextButton({ verRespostas = !verRespostas }) { Text(if (verRespostas) "Ocultar respostas" else "Ver respostas do teste", color = Link) }
                if (verRespostas) CaixaSuave {
                    d.respostas.forEach { r ->
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Avatar(if (r.resposta.correta) "✓" else "✕", if (r.resposta.correta) Verde else Vermelho, 20.dp)
                            Column {
                                Text(r.enunciado, fontSize = 13.sp)
                                Text("Respondeu: ${r.opcoes.getOrNull(r.resposta.escolhida) ?: "em branco"}", color = Cinza, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("2. Teste prático (presencial)", fontWeight = FontWeight.Bold, color = Azul)
                Text("Marque o que o desbravador demonstrou na sua frente.", color = Cinza, fontSize = 13.sp)
                d.itensPraticos.forEachIndexed { i, texto -> CaixaMarcar(i in marcados, { vm.alternar(i) }, texto) }
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("3. Nota final", fontWeight = FontWeight.Bold, color = Azul)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    OutlinedIconButton({ vm.mudarNota(-0.5) }, Modifier.size(48.dp)) { Text("−", fontSize = 24.sp, color = Azul) }
                    Text(nota(notaAtual), Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 40.sp, fontWeight = FontWeight.Bold, color = if (passa) VerdeEscuro else Vermelho)
                    OutlinedIconButton({ vm.mudarNota(0.5) }, Modifier.size(48.dp)) { Text("+", fontSize = 24.sp, color = Azul) }
                }
                Text("Nota mínima 7,0 · só o instrutor ou o diretor podem dar a nota", Modifier.fillMaxWidth(), color = Cinza, fontSize = 12.sp, textAlign = TextAlign.Center)
            }
            CampoTexto("Observação (opcional)", obs, { vm.observacao.value = it }, dica = "Ex.: Ótima demonstração dos sinais vitais.", linhas = 2)
            if (!tudoMarcado) Mensagem("Marque todos os itens do teste prático para aprovar.", TipoMensagem.Alerta)
            else if (!passa) Mensagem("A nota está abaixo de 7,0. Para aprovar, a nota precisa ser 7,0 ou mais.", TipoMensagem.Alerta)
            aviso?.let { Mensagem(it.texto, TipoMensagem.Erro) }
        }
        Column(Modifier.padding(horizontal = 20.dp, vertical = 12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Botao("Aprovar e incluir na lista de aprovados", vm::aprovar, estilo = EstiloBotao.Ok, habilitado = tudoMarcado && passa, carregando = ocupado)
            Botao("Reprovar e pedir nova tentativa", vm::reprovar, estilo = EstiloBotao.Perigo, menor = true, habilitado = !ocupado)
        }
    }
}

/** Tela final da avaliação, aprovada ou com nova tentativa. */
@Composable
private fun ResultadoAvaliacao(aprovado: Boolean, nome: String, notaFinal: Double, aoVoltar: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)) {
        if (aprovado) Icon(Icons.Filled.CheckCircle, null, tint = Verde, modifier = Modifier.size(92.dp))
        else Avatar("↺", AmareloClaro, 92.dp, AmareloTexto)
        Text(if (aprovado) "Aprovado com nota ${nota(notaFinal)}" else "Nova tentativa pedida", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Azul, textAlign = TextAlign.Center)
        Text(
            if (aprovado) "$nome entrou na lista de aprovados. Na aba Aprovados, envie a lista à secretaria para o registro no SGC e no passaporte."
            else "$nome recebe o aviso no app. Quando estiver pronto, ele pede a liberação de novo.",
            fontSize = 15.sp, textAlign = TextAlign.Center, color = Cinza,
        )
        Botao("Voltar ao painel", aoVoltar)
    }
}

/** Painel da secretaria: registrar, registrados e membros. */
@Composable
fun TelaSecretaria(usuario: Usuario, aoSair: () -> Unit) {
    val vm = viewModelDoApp("sec${usuario.id}") { SecretariaViewModel(it.equipe, it.contas, usuario) }
    val paraRegistrar by vm.paraRegistrar.collectAsState()
    val registrados by vm.registrados.collectAsState()
    val membros by vm.membros.collectAsState()
    val sgc by vm.lancadosNoSgc.collectAsState()
    val regiao by vm.regiao.collectAsState()
    var aba by rememberSaveable { mutableIntStateOf(0) }

    TelaDeEquipe(
        cabecalho = {
            CabecalhoEquipe(
                "SECRETARIA", CorSecretaria, "Olá, ${usuario.nome.substringBefore(' ')}!",
                listOfNotNull("Secretaria", regiao?.let { "Região ${it.numero}" }, regiao?.associacao).joinToString(" · "),
                listOf(Triple("${paraRegistrar.size}", "aprovados para registrar", true), Triple("${registrados.size}", "registrados", false)),
                aoSair,
            )
        },
        abas = listOf("Para registrar (${paraRegistrar.size})", "Registrados", "Membros"),
        abaAtual = aba, aoTrocarAba = { aba = it }, acoes = vm,
    ) {
        when (aba) {
            0 -> {
                explicacao("Lista de aprovados enviada pelos instrutores. Para cada um, lance no SGC e registre no passaporte.")
                if (paraRegistrar.isEmpty()) item { ListaVazia("Nada esperando registro.") }
                items(paraRegistrar, key = { "s${it.inscricaoId}" }) { p ->
                    val lancado = p.inscricaoId in sgc
                    Cartao(Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                        LinhaDesbravador(p, "nota ${nota(p.nota)}")
                        CaixaMarcar(lancado, { vm.alternarSgc(p.inscricaoId) }, "1. Lançado no SGC", "Membro, especialidade, instrutor e data. Libera a compra da insígnia.")
                        Text("2. Linha do passaporte", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        CaixaSuave {
                            Row {
                                Text(p.especialidade, Modifier.weight(1f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                                Text("REGISTRO: ${data(System.currentTimeMillis())}", color = VerdeEscuro, fontSize = 11.sp, fontWeight = FontWeight.ExtraBold)
                            }
                            CamposPassaporte(p.instrutorNome ?: "", regiao?.numero ?: "", regiao?.associacao ?: "")
                        }
                        Botao("Registrar no passaporte", { vm.registrar(p) }, habilitado = lancado, menor = true)
                    }
                }
            }
            1 -> {
                if (registrados.isEmpty()) item { ListaVazia("Nenhuma especialidade registrada ainda.") }
                items(registrados, key = { "g${it.registroId}" }) { p ->
                    ItemLista(Modifier.padding(horizontal = 20.dp)) {
                        Insignia(p.imagem, 36.dp)
                        Column(Modifier.weight(1f)) {
                            Text(p.desbravadorNome, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(p.especialidade, fontSize = 13.sp)
                        }
                        Text("SGC ✓\n${data(p.quando)}", color = VerdeEscuro, fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                }
            }
            else -> {
                explicacao("Classe de cada desbravador neste ano. Ela preenche o bloco de identificação do passaporte.")
                if (membros.isEmpty()) item { ListaVazia("Nenhum desbravador aprovado no clube.") }
                items(membros, key = { "m${it.id}" }) { m ->
                    Row(Modifier.padding(horizontal = 20.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Avatar(iniciais(m.nome), Verde, 36.dp)
                        Text(m.nome, Modifier.weight(1f), fontWeight = FontWeight.Medium)
                        Selecao("", CLASSES.map { it.nome to it.nome }, m.classe, { vm.mudarClasse(m, it) }, Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

/** Campos Inst., Reg. e Ass./Missão de uma linha do passaporte. */
@Composable
fun CamposPassaporte(instrutor: String?, reg: String?, associacao: String?) {
    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        CampoLinha("Inst.", instrutor, Modifier.weight(1.25f))
        CampoLinha("Reg.", reg, Modifier.weight(0.6f))
        CampoLinha("Ass./Missão", associacao, Modifier.weight(1f), destaque = true)
    }
}

/** Um campo sublinhado da linha do passaporte. */
@Composable
private fun CampoLinha(rotulo: String, valor: String?, modifier: Modifier, destaque: Boolean = false) {
    Column(modifier) {
        Row {
            Text("$rotulo ", color = Cinza, fontSize = 11.sp)
            Text(
                if (valor.isNullOrBlank()) "______" else valor,
                color = when {
                    valor.isNullOrBlank() -> Color(0xFFAEB7C4)
                    destaque -> Link
                    else -> Color(0xFF1A2433)
                },
                fontSize = 11.sp, fontWeight = if (destaque) FontWeight.Bold else FontWeight.Medium, maxLines = 1,
            )
        }
        androidx.compose.material3.HorizontalDivider(color = Color(0xFFC3CBD6))
    }
}

/** Painel da diretoria: planejamento, insígnias, investidura e equipe. */
@Composable
fun TelaDiretoria(usuario: Usuario, aoSair: () -> Unit) {
    val vm = viewModelDoApp("dir${usuario.id}") { DiretoriaViewModel(it.equipe, it.contas, it.estudo, usuario) }
    val aprovacoes = viewModelDoApp("aprov${usuario.id}") { AprovacoesViewModel(it.contas, usuario) }
    val turmas by vm.turmas.collectAsState()
    val instrutores by vm.instrutores.collectAsState()
    val obrigatorias by vm.obrigatorias.collectAsState()
    val semPedido by vm.semPedido.collectAsState()
    val pedidos by vm.pedidos.collectAsState()
    val prontos by vm.prontos.collectAsState()
    val investiduras by vm.investiduras.collectAsState()
    val membros by vm.membros.collectAsState()
    val regiao by vm.regiao.collectAsState()
    val pendentes by aprovacoes.pendentes.collectAsState()
    var aba by rememberSaveable { mutableIntStateOf(0) }
    var codigo by rememberSaveable { mutableStateOf<String?>(null) }
    var periodo by rememberSaveable { mutableStateOf("") }
    var instrutorId by rememberSaveable { mutableStateOf<Long?>(null) }
    var quando by rememberSaveable { mutableStateOf("") }
    var local by rememberSaveable { mutableStateOf("") }
    val opcoesInstrutor = instrutores.map { it.id to it.nome }

    TelaDeEquipe(
        cabecalho = {
            CabecalhoEquipe(
                "DIRETORIA", CorDiretoria, "Olá, ${usuario.nome.substringBefore(' ')}!",
                listOfNotNull("Diretoria do clube", regiao?.let { "Região ${it.numero}" }, regiao?.associacao).joinToString(" · "),
                emptyList(), aoSair,
            )
        },
        abas = listOf("Planejamento", "Insígnias", "Investidura", "Equipe (${pendentes.size})"),
        abaAtual = aba, aoTrocarAba = { aba = it },
        acoes = if (aba == 3) aprovacoes else vm,
    ) {
        when (aba) {
            0 -> {
                explicacao("Calendário de especialidades do clube. Escolha a especialidade, o período e o instrutor.")
                item {
                    Cartao(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Text("Nova especialidade no calendário", fontWeight = FontWeight.Bold, color = Azul)
                        Selecao("Especialidade", obrigatorias.map { it.codigo to "${it.nome} · ${it.classe}" }, codigo, { codigo = it })
                        CampoTexto("Período", periodo, { periodo = it }, dica = "Ex.: Ago a Out")
                        Selecao("Instrutor", opcoesInstrutor, instrutorId, { instrutorId = it }, vazio = "Escolher instrutor")
                        Botao("Adicionar ao calendário", {
                            codigo?.let { c -> vm.planejar(c, periodo, instrutorId) { codigo = null; periodo = ""; instrutorId = null } }
                        }, habilitado = codigo != null, menor = true)
                        Text("A lista mostra as obrigatórias de classe. Os desbravadores também podem escolher outras por conta própria.", color = Cinza, fontSize = 12.sp)
                    }
                }
                if (turmas.isEmpty()) item { ListaVazia("Nenhuma especialidade no calendário ainda.") }
                items(turmas, key = { "t${it.turma.id}" }) { t ->
                    Cartao(Modifier.padding(horizontal = 20.dp, vertical = 6.dp), borda = if (t.turma.instrutorId == null) Amarelo else Linha) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Insignia(t.imagem, 38.dp)
                            Column(Modifier.weight(1f)) {
                                Text(t.especialidade, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                Text("${t.turma.periodo} · ${t.inscritos} desbravadores", color = Cinza, fontSize = 12.sp)
                            }
                            t.classeExigida?.let { Selo("Obrigatória · $it", Tom.Amarelo) }
                        }
                        Selecao("Instrutor", opcoesInstrutor, t.turma.instrutorId, { vm.designar(t.turma.id, it) }, vazio = "Escolher instrutor")
                    }
                }
            }
            1 -> {
                explicacao("Especialidades já lançadas no SGC pela secretaria. Com elas, o clube pode comprar as insígnias na Associação ou Missão.")
                if (semPedido.isEmpty()) item { ListaVazia("Nenhuma insígnia nova para pedir.") }
                val agrupado = semPedido.groupBy { it.codigo }
                items(agrupado.entries.toList(), key = { "q${it.key}" }) { (_, lista) ->
                    ItemLista(Modifier.padding(horizontal = 20.dp)) {
                        Insignia(lista.first().imagem, 36.dp)
                        Column(Modifier.weight(1f)) {
                            Text(lista.first().especialidade, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                            Text(lista.joinToString(", ") { it.desbravadorNome }, color = Cinza, fontSize = 12.sp)
                        }
                        Text("× ${lista.size}", fontWeight = FontWeight.Bold)
                    }
                }
                if (semPedido.isNotEmpty()) item {
                    Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row { Text("Total de insígnias", Modifier.weight(1f)); Text("${semPedido.size}", fontWeight = FontWeight.Bold) }
                        Botao("Fazer pedido à Associação (${regiao?.associacao ?: ""})", vm::fazerPedido)
                    }
                }
                if (pedidos.isNotEmpty()) item { Text("Pedidos", Modifier.padding(start = 20.dp, top = 16.dp), fontWeight = FontWeight.Bold, color = Azul) }
                items(pedidos, key = { "p${it.pedido.id}" }) { p ->
                    Cartao(Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Pedido ${p.pedido.codigo}", fontWeight = FontWeight.Bold)
                                Text("${p.quantidade} insígnias · ${data(p.pedido.criadoEm)}", color = Cinza, fontSize = 12.sp)
                            }
                            if (p.pedido.recebido) Selo("Recebido", Tom.Verde, true) else Selo("Aguardando entrega", Tom.Azul, true)
                        }
                        if (!p.pedido.recebido) Botao("Marcar insígnias como recebidas", { vm.marcarRecebido(p) }, estilo = EstiloBotao.Secundario, menor = true)
                    }
                }
            }
            2 -> {
                explicacao("Agende a investidura com as insígnias já recebidas. O regional recebe o convite e confirma a presença.")
                if (prontos.isNotEmpty()) item {
                    Cartao(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Text("Quem recebe insígnia", fontWeight = FontWeight.Bold, color = Azul)
                        prontos.forEach { p ->
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Insignia(p.imagem, 32.dp)
                                Text("${p.desbravadorNome} · ${p.especialidade}", fontSize = 14.sp)
                            }
                        }
                        CampoTexto("Data e hora", quando, { quando = it }, dica = "Ex.: 13/12/2026 · 19h")
                        CampoTexto("Local", local, { local = it }, dica = "Ex.: Igreja do clube")
                        Botao("Agendar e convidar o regional", { vm.agendar(quando, local) { quando = ""; local = "" } }, menor = true)
                    }
                }
                if (prontos.isEmpty() && investiduras.isEmpty()) item { ListaVazia("Marque as insígnias como recebidas na aba Insígnias para agendar a investidura.") }
                items(investiduras, key = { "i${it.investidura.id}" }) { inv ->
                    CartaoInvestidura(inv, mostrarClube = false) {
                        when (inv.investidura.situacao) {
                            SituacaoInvestidura.CONFIRMADA -> Botao("Concluir investidura", { vm.concluir(inv) }, estilo = EstiloBotao.Ok, menor = true)
                            SituacaoInvestidura.CONVITE -> Text("Esperando o regional confirmar a presença.", color = AmareloTexto, fontSize = 13.sp)
                            else -> Text("Os desbravadores já podem costurar as insígnias na faixa.", color = VerdeEscuro, fontSize = 13.sp)
                        }
                    }
                }
            }
            else -> {
                listaDeAprovacoes(pendentes, aprovacoes, "Você aprova instrutores e secretaria do clube. Também pode aprovar desbravadores.")
                if (membros.isNotEmpty()) item { Text("Membros aprovados", Modifier.padding(start = 20.dp, top = 16.dp), fontWeight = FontWeight.Bold, color = Azul) }
                items(membros, key = { "m${it.id}" }) { m ->
                    ItemLista(Modifier.padding(horizontal = 20.dp)) {
                        Avatar(iniciais(m.nome), if (m.cargo == Cargo.DESBRAVADOR) Verde else Link, 32.dp)
                        Text(m.nome, Modifier.weight(1f), fontSize = 14.sp)
                        Text(Cargo.nome(m.cargo) + (m.classe?.let { " · $it" } ?: ""), color = Cinza, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
