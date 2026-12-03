package com.dbv.estudamais.ui.telas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dbv.estudamais.data.ASSOCIACOES
import com.dbv.estudamais.data.Cargo
import com.dbv.estudamais.data.InvestiduraItem
import com.dbv.estudamais.data.Pessoa
import com.dbv.estudamais.data.SituacaoInvestidura
import com.dbv.estudamais.data.Usuario
import com.dbv.estudamais.ui.comum.AbasDeTopo
import com.dbv.estudamais.ui.comum.Avatar
import com.dbv.estudamais.ui.comum.Botao
import com.dbv.estudamais.ui.comum.CabecalhoEquipe
import com.dbv.estudamais.ui.comum.CampoTexto
import com.dbv.estudamais.ui.comum.Cartao
import com.dbv.estudamais.ui.comum.Centralizado
import com.dbv.estudamais.ui.comum.EstiloBotao
import com.dbv.estudamais.ui.comum.ItemLista
import com.dbv.estudamais.ui.comum.ListaVazia
import com.dbv.estudamais.ui.comum.Mensagem
import com.dbv.estudamais.ui.comum.Selecao
import com.dbv.estudamais.ui.comum.Selo
import com.dbv.estudamais.ui.comum.TipoMensagem
import com.dbv.estudamais.ui.comum.Tom
import com.dbv.estudamais.ui.comum.data
import com.dbv.estudamais.ui.comum.iniciais
import com.dbv.estudamais.ui.theme.Amarelo
import com.dbv.estudamais.ui.theme.Azul
import com.dbv.estudamais.ui.theme.Cinza
import com.dbv.estudamais.ui.theme.Link
import com.dbv.estudamais.ui.theme.Roxo
import com.dbv.estudamais.ui.theme.Verde
import com.dbv.estudamais.ui.viewmodel.AcoesViewModel
import com.dbv.estudamais.ui.viewmodel.AprovacoesViewModel
import com.dbv.estudamais.ui.viewmodel.DesenvolvedorViewModel
import com.dbv.estudamais.ui.viewmodel.RegionalViewModel
import com.dbv.estudamais.ui.viewmodel.viewModelDoApp

/** Estrutura comum das telas da equipe: cabeçalho, abas e uma lista rolável. */
@Composable
fun TelaDeEquipe(
    cabecalho: @Composable () -> Unit,
    abas: List<String>,
    abaAtual: Int,
    aoTrocarAba: (Int) -> Unit,
    acoes: AcoesViewModel,
    conteudo: LazyListScope.() -> Unit,
) {
    val aviso by acoes.aviso.collectAsState()
    Centralizado {
        LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 24.dp)) {
            item { cabecalho() }
            item { AbasDeTopo(abas, abaAtual, aoTrocarAba) }
            aviso?.let { a ->
                item {
                    Mensagem(
                        a.texto, if (a.erro) TipoMensagem.Erro else TipoMensagem.Ok,
                        Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp).clickable { acoes.limparAviso() },
                    )
                }
            }
            conteudo()
        }
    }
}

/** Texto de explicação no topo de cada aba. */
fun LazyListScope.explicacao(texto: String) {
    item { Text(texto, color = Cinza, fontSize = 13.sp, modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 12.dp, bottom = 4.dp)) }
}

/** Lista de cadastros pendentes com os botões Aprovar e Recusar. */
fun LazyListScope.listaDeAprovacoes(pendentes: List<Pessoa>, vm: AprovacoesViewModel, explicacaoTexto: String) {
    explicacao(explicacaoTexto)
    if (pendentes.isEmpty()) item { ListaVazia("Nenhum cadastro esperando aprovação.") }
    items(pendentes, key = { "p${it.id}" }) { p ->
        Cartao(Modifier.padding(horizontal = 20.dp, vertical = 6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Avatar(iniciais(p.nome), Link)
                Column(Modifier.weight(1f)) {
                    Text(p.nome, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        listOfNotNull(Cargo.nome(p.cargo), p.classe, p.clubeNome ?: p.regiaoNome).joinToString(" · "),
                        color = Cinza, fontSize = 13.sp,
                    )
                    Text("Pediu em ${data(p.criadoEm)}", color = Cinza, fontSize = 12.sp)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Botao("Recusar", { vm.recusar(p) }, Modifier.weight(1f), estilo = EstiloBotao.Perigo, menor = true)
                Botao("Aprovar", { vm.aprovar(p) }, Modifier.weight(1f), estilo = EstiloBotao.Ok, menor = true)
            }
        }
    }
}

/** Painel do desenvolvedor: aprovações, regiões e regionais. */
@Composable
fun TelaDesenvolvedor(usuario: Usuario, aoSair: () -> Unit) {
    val vm = viewModelDoApp("dev${usuario.id}") { DesenvolvedorViewModel(it.contas, usuario) }
    val aprovacoes = viewModelDoApp("aprov${usuario.id}") { AprovacoesViewModel(it.contas, usuario) }
    val regioes by vm.regioes.collectAsState()
    val clubes by vm.clubes.collectAsState()
    val regionais by vm.regionais.collectAsState()
    val pendentes by aprovacoes.pendentes.collectAsState()
    var aba by rememberSaveable { mutableIntStateOf(0) }
    var nome by rememberSaveable { mutableStateOf("") }
    var numero by rememberSaveable { mutableStateOf("") }
    var associacao by rememberSaveable { mutableStateOf("") }

    TelaDeEquipe(
        cabecalho = {
            CabecalhoEquipe(
                "DESENVOLVEDOR", Color(0xFF455A64), "Olá, ${usuario.nome.substringBefore(' ')}!", "Equipe do app",
                listOf(Triple("${pendentes.size}", "para aprovar", true), Triple("${regioes.size}", "regiões", false), Triple("${clubes.size}", "clubes", false)),
                aoSair,
            )
        },
        abas = listOf("Aprovações (${pendentes.size})", "Regiões", "Regionais"),
        abaAtual = aba, aoTrocarAba = { aba = it },
        acoes = if (aba == 0) aprovacoes else vm,
    ) {
        when (aba) {
            0 -> listaDeAprovacoes(pendentes, aprovacoes, "Você aprova os regionais. Se uma região ainda não tem regional, também pode aprovar diretores.")
            1 -> {
                explicacao("As regiões das 8 associações de São Paulo já vêm no app. Cada uma tem um número e a sigla da associação, que vão nos campos Reg. e Ass./Missão do passaporte.")
                item {
                    Cartao(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                        Text("Nova região", fontWeight = FontWeight.Bold, color = Azul)
                        CampoTexto("Nome", nome, { nome = it }, dica = "Ex.: Região 3 – Sul")
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            CampoTexto("Número", numero, { numero = it }, Modifier.width(110.dp), dica = "3")
                            Selecao("Associação", ASSOCIACOES.keys.map { it to it }, associacao.ifBlank { null }, { associacao = it }, Modifier.weight(1f))
                        }
                        Botao("Criar região", { vm.criarRegiao(nome, numero, associacao) { nome = ""; numero = ""; associacao = "" } }, menor = true)
                    }
                }
                if (regioes.isEmpty()) item { ListaVazia("Nenhuma região cadastrada ainda.") }
                items(regioes, key = { "r${it.id}" }) { r ->
                    val qtd = clubes.count { it.clube.regiaoId == r.id }
                    ItemLista(Modifier.padding(horizontal = 20.dp)) {
                        Avatar(r.numero, Azul, 36.dp)
                        Column(Modifier.weight(1f)) {
                            Text(r.nome, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                            Text("${r.associacao} · $qtd ${if (qtd == 1) "clube" else "clubes"}", color = Cinza, fontSize = 13.sp)
                        }
                    }
                }
            }
            else -> {
                explicacao("Regionais aprovados em todas as regiões.")
                if (regionais.isEmpty()) item { ListaVazia("Nenhum regional aprovado ainda.") }
                items(regionais, key = { "g${it.id}" }) { p ->
                    ItemLista(Modifier.padding(horizontal = 20.dp)) {
                        Avatar(iniciais(p.nome), Color(0xFFD63B3B), 36.dp)
                        Column(Modifier.weight(1f)) {
                            Text(p.nome, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                            Text(p.regiaoNome ?: "", color = Cinza, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

/** Selo de cada situação da investidura. */
fun seloInvestidura(situacao: String): Pair<String, Tom> = when (situacao) {
    SituacaoInvestidura.CONVITE -> "Convite enviado" to Tom.Amarelo
    SituacaoInvestidura.CONFIRMADA -> "Presença confirmada" to Tom.Azul
    else -> "Realizada" to Tom.Verde
}

/** Cartão de uma investidura com o selo da situação. */
@Composable
fun CartaoInvestidura(item: InvestiduraItem, mostrarClube: Boolean, acao: (@Composable () -> Unit)? = null) {
    val (rotulo, tom) = seloInvestidura(item.investidura.situacao)
    Cartao(Modifier.padding(horizontal = 20.dp, vertical = 6.dp), borda = if (item.investidura.situacao == SituacaoInvestidura.CONVITE) Amarelo else Color(0xFFE5E9EF)) {
        Row(verticalAlignment = Alignment.Top) {
            Column(Modifier.weight(1f)) {
                if (mostrarClube) Text(item.clubeNome, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                Text(item.investidura.quando, fontSize = 14.sp, fontWeight = if (mostrarClube) FontWeight.Normal else FontWeight.Bold)
                Text(item.investidura.local, color = Cinza, fontSize = 12.sp)
            }
            Selo(rotulo, tom, grande = true)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Selo("${item.insignias} insígnias", Tom.Cinza)
            Selo("${item.pessoas} desbravadores", Tom.Cinza)
            Selo("Registradas no SGC", Tom.Verde)
        }
        acao?.invoke()
    }
}

/** Painel do regional: investiduras, clubes e diretores. */
@Composable
fun TelaRegional(usuario: Usuario, aoSair: () -> Unit) {
    val vm = viewModelDoApp("reg${usuario.id}") { RegionalViewModel(it.contas, it.equipe, usuario) }
    val aprovacoes = viewModelDoApp("aprov${usuario.id}") { AprovacoesViewModel(it.contas, usuario) }
    val clubes by vm.clubes.collectAsState()
    val investiduras by vm.investiduras.collectAsState()
    val regiao by vm.regiao.collectAsState()
    val pendentes by aprovacoes.pendentes.collectAsState()
    var aba by rememberSaveable { mutableIntStateOf(0) }
    var novoClube by rememberSaveable { mutableStateOf("") }
    val agendadas = investiduras.count { it.investidura.situacao != SituacaoInvestidura.REALIZADA }
    val entregues = investiduras.filter { it.investidura.situacao == SituacaoInvestidura.REALIZADA }.sumOf { it.insignias }

    TelaDeEquipe(
        cabecalho = {
            CabecalhoEquipe(
                "REGIONAL", Color(0xFFD63B3B), "Olá, ${usuario.nome.substringBefore(' ')}!",
                listOfNotNull("Regional", regiao?.nome, regiao?.associacao).joinToString(" · "),
                listOf(Triple("$agendadas", "investiduras agendadas", true), Triple("${clubes.size}", "clubes na região", false), Triple("$entregues", "insígnias entregues", false)),
                aoSair,
            )
        },
        abas = listOf("Investiduras", "Clubes", "Diretores (${pendentes.size})"),
        abaAtual = aba, aoTrocarAba = { aba = it },
        acoes = if (aba == 2) aprovacoes else vm,
    ) {
        when (aba) {
            0 -> {
                explicacao("As insígnias só são entregues em cerimônia oficial, com a presença do Regional ou de um Líder investido.")
                if (investiduras.isEmpty()) item { ListaVazia("Nenhuma investidura agendada na região.") }
                items(investiduras, key = { "i${it.investidura.id}" }) { inv ->
                    CartaoInvestidura(inv, mostrarClube = true) {
                        if (inv.investidura.situacao == SituacaoInvestidura.CONVITE) Botao("Confirmar presença", { vm.confirmarPresenca(inv) }, menor = true)
                    }
                }
            }
            1 -> {
                explicacao("Cadastre os clubes da sua região. Depois disso o diretor de cada clube pode se cadastrar.")
                item {
                    Cartao(Modifier.padding(horizontal = 20.dp, vertical = 8.dp)) {
                        CampoTexto("Nome do clube", novoClube, { novoClube = it }, dica = "Ex.: Águias do Vale")
                        Botao("Cadastrar clube", { vm.criarClube(novoClube) { novoClube = "" } }, menor = true)
                    }
                }
                if (clubes.isEmpty()) item { ListaVazia("Nenhum clube cadastrado na região.") }
                items(clubes, key = { "c${it.clube.id}" }) { c ->
                    ItemLista(Modifier.padding(horizontal = 20.dp)) {
                        Avatar(iniciais(c.clube.nome), Verde, 36.dp)
                        Column(Modifier.weight(1f)) {
                            Text(c.clube.nome, fontWeight = FontWeight.Medium, fontSize = 15.sp)
                            Text("${c.membros} membros aprovados", color = Cinza, fontSize = 13.sp)
                        }
                    }
                }
            }
            else -> listaDeAprovacoes(pendentes, aprovacoes, "Você aprova os diretores dos clubes da sua região.")
        }
    }
}

/** Cores do selo de cargo no cabeçalho. */
val CorDiretoria = Roxo
val CorInstrutor = Amarelo
val CorSecretaria = Verde

/** Parágrafo de texto cinza. */
@Composable
fun Paragrafo(texto: String) {
    Text(texto, Modifier.fillMaxWidth(), color = Cinza, fontSize = 13.sp)
}
