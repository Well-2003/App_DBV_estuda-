package com.dbv.estudamais.ui.telas

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dbv.estudamais.data.CLASSES
import com.dbv.estudamais.data.SECOES_CLASSE
import com.dbv.estudamais.data.Processo
import com.dbv.estudamais.data.SituacaoInvestidura
import com.dbv.estudamais.data.Usuario
import com.dbv.estudamais.ui.comum.BarraEtapas
import com.dbv.estudamais.ui.comum.BarraTopo
import com.dbv.estudamais.ui.comum.Botao
import com.dbv.estudamais.ui.comum.CaixaSuave
import com.dbv.estudamais.ui.comum.Carregando
import com.dbv.estudamais.ui.comum.Cartao
import com.dbv.estudamais.ui.comum.Centralizado
import com.dbv.estudamais.ui.comum.Emblema
import com.dbv.estudamais.ui.comum.EstiloBotao
import com.dbv.estudamais.ui.comum.Insignia
import com.dbv.estudamais.ui.comum.ItemLista
import com.dbv.estudamais.ui.comum.ListaVazia
import com.dbv.estudamais.ui.comum.Mensagem
import com.dbv.estudamais.ui.comum.Selo
import com.dbv.estudamais.ui.comum.TipoMensagem
import com.dbv.estudamais.ui.comum.Tom
import com.dbv.estudamais.ui.comum.data
import com.dbv.estudamais.ui.comum.nota
import com.dbv.estudamais.ui.comum.situacaoDasEtapas
import com.dbv.estudamais.ui.theme.Amarelo
import com.dbv.estudamais.ui.theme.AmareloTexto
import com.dbv.estudamais.ui.theme.Azul
import com.dbv.estudamais.ui.theme.AzulMedio
import com.dbv.estudamais.ui.theme.Cinza
import com.dbv.estudamais.ui.theme.Linha
import com.dbv.estudamais.ui.theme.Texto
import com.dbv.estudamais.ui.theme.Verde
import com.dbv.estudamais.ui.theme.VerdeEscuro
import com.dbv.estudamais.ui.viewmodel.ClassesViewModel
import com.dbv.estudamais.ui.viewmodel.ConexaoViewModel
import com.dbv.estudamais.ui.viewmodel.FaixaViewModel
import com.dbv.estudamais.ui.viewmodel.ProcessosViewModel
import com.dbv.estudamais.ui.viewmodel.SituacaoConexao
import com.dbv.estudamais.ui.viewmodel.viewModelDoApp

/** Textos de uma etapa na linha do tempo. */
private data class PassoProcesso(val titulo: String, val quem: String, val feito: String, val agora: String)

/** Texto de cada etapa a partir do que já está gravado no processo. */
private fun passosDo(p: Processo): List<PassoProcesso> = listOf(
    PassoProcesso("Planejamento", p.instrutorDesignado?.let { "Instrutor designado: $it" } ?: "Escolhida por você", "No passaporte desde ${data(p.inscricao.criadaEm)}", "Aguardando"),
    PassoProcesso("Requisitos", "Você", "Teoria estudada e teste teórico aprovado", "Estude e peça a prova ao instrutor"),
    PassoProcesso("Avaliação", "Instrutor", "Prática aprovada · na lista de aprovados", "Instrutor avalia a prática e dá a nota"),
    PassoProcesso("Registro oficial", "Secretaria", "Lançada no SGC e no passaporte em ${data(p.registroData)}", "Aguardando a secretaria registrar"),
    PassoProcesso("Insígnia", "Diretoria", "Insígnia recebida pelo clube", "Pedido à Associação ou Missão"),
    PassoProcesso(
        "Investidura", "Cerimônia com o Regional", "Insígnia entregue em ${p.investiduraQuando ?: ""}",
        p.investiduraQuando?.let { "Agendada para $it" } ?: "Aguardando o agendamento",
    ),
)

/** Linha do tempo das seis etapas, ou a lista de processos quando nenhum foi escolhido. */
@Composable
fun TelaAcompanhar(
    usuario: Usuario,
    inscricaoId: Long,
    aoVoltar: () -> Unit,
    abrirOutro: (Long) -> Unit,
    verInvestidura: (Long) -> Unit,
    verPassaporte: () -> Unit,
    abrirEspecialidade: (String) -> Unit,
) {
    val vm = viewModelDoApp("proc${usuario.id}") { ProcessosViewModel(it.estudo, it.contas, usuario) }
    val processos by vm.processos.collectAsState()
    val lista = processos ?: return Carregando()
    val p = lista.firstOrNull { it.inscricao.id == inscricaoId }

    Centralizado {
        BarraTopo("Acompanhar o processo", aoVoltar)
        if (p == null) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp)) {
                if (lista.isEmpty()) ListaVazia("Você ainda não começou nenhuma especialidade.")
                lista.forEach { item ->
                    ItemLista(Modifier.clickable { abrirOutro(item.inscricao.id) }) {
                        Insignia(item.imagem, 40.dp)
                        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(item.nome, fontWeight = FontWeight.Medium)
                            BarraEtapas(item.inscricao.etapasConcluidas)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null, tint = Cinza)
                    }
                }
            }
            return@Centralizado
        }
        val feitas = p.inscricao.etapasConcluidas
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Insignia(p.imagem, 60.dp)
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(p.nome, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Azul)
                    if (feitas >= 6) Selo("Investida", Tom.Verde, grande = true)
                    else Selo("Etapa ${feitas + 1} de 6", Tom.Azul, grande = true)
                }
            }
            Column {
                passosDo(p).forEachIndexed { i, passo ->
                    val pronto = i < feitas
                    val agora = i == feitas
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Column(Modifier.width(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                Modifier.size(28.dp).clip(CircleShape)
                                    .background(if (pronto) Verde else if (agora) Amarelo else Color.White)
                                    .border(2.dp, if (pronto) Verde else if (agora) Amarelo else Color(0xFFC3CBD6), CircleShape),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (pronto) Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                else Text("${i + 1}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (agora) Azul else Cinza)
                            }
                            if (i < 5) Box(Modifier.width(2.dp).heightIn(min = 34.dp).background(if (pronto) Verde else Linha))
                        }
                        Column(Modifier.padding(bottom = 12.dp)) {
                            Text(passo.titulo, fontSize = 15.sp, fontWeight = FontWeight.Medium, color = if (pronto || agora) Texto else Cinza)
                            Text(passo.quem, color = Cinza, fontSize = 13.sp)
                            Text(
                                if (pronto) passo.feito else if (agora) passo.agora else "Pendente",
                                fontSize = 13.sp, color = if (pronto) VerdeEscuro else if (agora) AmareloTexto else Cinza,
                            )
                        }
                    }
                }
            }
        }
        Column(Modifier.padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (feitas >= 6) Botao("Ver o dia da investidura", { verInvestidura(p.inscricao.id) }, estilo = EstiloBotao.Amarelo)
            if (feitas <= 1) Botao("Estudar e pedir a prova", { abrirEspecialidade(p.inscricao.especialidadeCodigo) })
            Botao("Ver meu Passaporte", verPassaporte, estilo = EstiloBotao.Secundario)
        }
    }
}

/** Dia da investidura com a linha do passaporte e a marca da faixa. */
@Composable
fun TelaInvestidura(usuario: Usuario, inscricaoId: Long, aoFechar: () -> Unit, verPassaporte: () -> Unit) {
    val vm = viewModelDoApp("proc${usuario.id}") { ProcessosViewModel(it.estudo, it.contas, usuario) }
    val faixa = viewModelDoApp { FaixaViewModel(it.estudo) }
    val processos by vm.processos.collectAsState()
    val p = processos?.firstOrNull { it.inscricao.id == inscricaoId } ?: return Carregando()
    val realizada = p.investiduraSituacao == SituacaoInvestidura.REALIZADA
    val claro = Color(0xFFC9D6EA)

    Column(Modifier.fillMaxSize().background(Azul).statusBarsPadding()) {
        IconButton(aoFechar, Modifier.padding(4.dp)) { Icon(Icons.Filled.Close, "Fechar", tint = Color.White) }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(Modifier.size(156.dp).clip(CircleShape).background(AzulMedio), contentAlignment = Alignment.Center) {
                Box(Modifier.size(126.dp).clip(CircleShape).background(Color.White).border(6.dp, Amarelo, CircleShape), contentAlignment = Alignment.Center) {
                    Insignia(p.imagem, 94.dp)
                }
            }
            Text("INVESTIDURA · ${p.investiduraQuando ?: ""}", color = Amarelo, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.4.sp)
            Text(if (realizada) "Parabéns, ${usuario.nome.substringBefore(' ')}!" else "Quase lá!", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
            Text(
                if (realizada) "Você recebeu a insígnia de ${p.nome} e o seu passaporte atualizado."
                else "A insígnia de ${p.nome} será entregue na investidura do clube.",
                color = Color(0xFFE4EBF5), fontSize = 15.sp, textAlign = TextAlign.Center,
            )
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(AzulMedio).padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("LINHA DO PASSAPORTE", color = Amarelo, fontSize = 11.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.8.sp)
                listOf(
                    "REGISTRO" to data(p.registroData),
                    "Inst." to "${p.registroInstrutor ?: ""} · nota ${nota(p.registroNota)}",
                    "Reg." to (p.reg ?: ""),
                    "Ass. ou Missão" to (p.associacao ?: ""),
                    "Investidura" to "com o Regional",
                ).forEach { (rotulo, valor) ->
                    Row { Text(rotulo, Modifier.weight(1f), color = claro, fontSize = 13.sp); Text(valor, color = Color.White, fontSize = 13.sp) }
                }
            }
            if (realizada) Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).border(1.5.dp, Color(0xFF3A5680), RoundedCornerShape(10.dp))
                    .clickable { faixa.costurar(p.inscricao.id, !p.inscricao.faixaCosturada) }.padding(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(p.inscricao.faixaCosturada, { faixa.costurar(p.inscricao.id, it) }, colors = CheckboxDefaults.colors(checkedColor = Amarelo, uncheckedColor = claro, checkmarkColor = Azul))
                Column {
                    Text(if (p.inscricao.faixaCosturada) "Insígnia costurada na faixa!" else "Último passo: insígnia na faixa", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                    Text(
                        if (p.inscricao.faixaCosturada) "Etapa 6 de 6 concluída." else "Agora você pode costurar a insígnia na faixa do uniforme de gala. Marque quando fizer.",
                        color = claro, fontSize = 13.sp,
                    )
                }
            }
        }
        Botao("Ver no meu Passaporte", verPassaporte, Modifier.navigationBarsPadding().padding(20.dp), estilo = EstiloBotao.Amarelo)
    }
}

/** Classes regulares com as obrigatórias e as seções de requisitos. */
@Composable
fun TelaClasses(usuario: Usuario, aoVoltar: () -> Unit, abrirEspecialidade: (String) -> Unit) {
    val vm = viewModelDoApp("cls${usuario.id}") { ClassesViewModel(it.estudo, usuario) }
    val obrigatorias by vm.obrigatorias.collectAsState()
    val processos by vm.processos.collectAsState()
    val indiceAtual = CLASSES.indexOfFirst { it.nome == usuario.classe }.coerceAtLeast(0)
    var sel by rememberSaveable { mutableIntStateOf(indiceAtual) }
    val c = CLASSES[sel]
    val etapasPorCodigo = processos.associate { it.inscricao.especialidadeCodigo to it.inscricao.etapasConcluidas }
    val daClasse = obrigatorias.filter { it.classe == c.nome }
    val concluidas = daClasse.count { (etapasPorCodigo[it.codigo] ?: 0) >= 6 }

    Centralizado {
        BarraTopo("Classes", aoVoltar, comLinha = false)
        LazyRow(contentPadding = PaddingValues(horizontal = 20.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            itemsIndexed(CLASSES) { i, k ->
                FilterChip(
                    i == sel, { sel = i }, { Text(k.nome) },
                    leadingIcon = { Emblema(Color(k.cor), 18.dp) },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Azul, selectedLabelColor = Color.White),
                )
            }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Cartao {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                    Emblema(Color(c.cor), 60.dp)
                    Column(Modifier.weight(1f)) {
                        Text(c.nome, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Azul)
                        Text("Classe regular · ${c.idade} anos", color = Cinza, fontSize = 14.sp)
                    }
                    when {
                        sel == indiceAtual -> Selo("Atual", Tom.Amarelo, true)
                        sel < indiceAtual -> Selo("Anterior", Tom.Verde, true)
                        else -> Selo("Futura", Tom.Cinza, true)
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LinearProgressIndicator(
                        { if (daClasse.isEmpty()) 0f else concluidas.toFloat() / daClasse.size },
                        Modifier.weight(1f).clip(RoundedCornerShape(4.dp)), color = Color(c.cor), trackColor = Linha,
                    )
                    Text("$concluidas/${daClasse.size} obrigatórias", fontSize = 13.sp)
                }
                if (sel > indiceAtual) CaixaSuave { Text("Você já pode estudar o conteúdo. A classe é investida a partir dos ${c.idade} anos.", fontSize = 13.sp) }
            }
            Column {
                Text("Especialidades obrigatórias", fontWeight = FontWeight.Bold, color = Azul, fontSize = 16.sp)
                Text("${daClasse.size} especialidades exigidas para a classe ${c.nome}", color = Cinza, fontSize = 13.sp)
                daClasse.forEach { e ->
                    ItemLista(Modifier.clickable { abrirEspecialidade(e.codigo) }) {
                        Insignia(e.imagem, 38.dp)
                        Column(Modifier.weight(1f)) {
                            Text(e.nome, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Text(e.codigo, color = Cinza, fontSize = 12.sp)
                        }
                        val situacao = situacaoDasEtapas(etapasPorCodigo[e.codigo]) ?: ("Não iniciada" to Tom.Cinza)
                        Selo(situacao.first, situacao.second)
                    }
                }
            }
            Column {
                Text("Seções de requisitos", fontWeight = FontWeight.Bold, color = Azul, fontSize = 16.sp)
                Text("Os requisitos de cada seção são acompanhados pelo conselheiro da unidade.", color = Cinza, fontSize = 13.sp)
                SECOES_CLASSE.forEach { s -> ItemLista { Text(s, fontSize = 14.sp) } }
            }
        }
    }
}

/** Testa a internet buscando o versículo do dia e explica o motivo quando falha. */
@Composable
fun TelaConexao(aoVoltar: () -> Unit, continuar: () -> Unit) {
    val vm = viewModelDoApp { ConexaoViewModel(it.versiculos) }
    val situacao by vm.situacao.collectAsState()
    val mensagem by vm.mensagem.collectAsState()
    val tentativas by vm.tentativas.collectAsState()

    Centralizado {
        BarraTopo("Testar conexão", aoVoltar)
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            when (situacao) {
                SituacaoConexao.Testando, SituacaoConexao.Parado -> {
                    CircularProgressIndicator(Modifier.size(72.dp), color = Amarelo)
                    Text("Tentando conectar", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Azul)
                }
                SituacaoConexao.Ok -> {
                    Icon(Icons.Filled.CheckCircle, null, tint = Verde, modifier = Modifier.size(110.dp))
                    Text("Conectado!", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Azul)
                    Text("O versículo do dia foi atualizado. Veja no Início.", fontSize = 15.sp, textAlign = TextAlign.Center)
                }
                SituacaoConexao.Falhou -> {
                    Icon(Icons.Filled.Refresh, null, tint = Azul, modifier = Modifier.size(90.dp))
                    Text("Não deu para conectar", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Azul)
                    Text(mensagem ?: "", fontSize = 15.sp, textAlign = TextAlign.Center)
                    Selo("Ainda sem conexão ($tentativas ${if (tentativas == 1) "tentativa" else "tentativas"})", Tom.Vermelho, grande = true)
                }
            }
            Cartao {
                Text("Funciona sem internet", fontWeight = FontWeight.Bold, color = Azul, fontSize = 14.sp)
                listOf(
                    true to "Catálogo, lições e treino",
                    true to "Prova, avaliação e passaporte (tudo fica no banco do aparelho)",
                    false to "Versículo do dia novo (sem internet, mostra o último salvo)",
                ).forEach { (ok, texto) ->
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Icon(if (ok) Icons.Filled.Check else Icons.Filled.Close, null, tint = if (ok) Verde else Cinza, modifier = Modifier.size(18.dp))
                        Text(texto, fontSize = 14.sp, color = if (ok) Texto else Cinza)
                    }
                }
            }
        }
        Column(Modifier.padding(horizontal = 20.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (situacao != SituacaoConexao.Ok) Botao("Tentar novamente", vm::testar, habilitado = situacao != SituacaoConexao.Testando)
            Botao(if (situacao == SituacaoConexao.Ok) "Voltar a estudar" else "Continuar estudando offline", continuar, estilo = EstiloBotao.Secundario)
        }
    }
}
