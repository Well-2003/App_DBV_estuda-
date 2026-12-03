package com.dbv.estudamais.ui.comum

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.selection.toggleable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dbv.estudamais.AppContainer
import com.dbv.estudamais.DbvApp
import com.dbv.estudamais.ui.theme.Amarelo
import com.dbv.estudamais.ui.theme.AmareloClaro
import com.dbv.estudamais.ui.theme.AmareloTexto
import com.dbv.estudamais.ui.theme.Azul
import com.dbv.estudamais.ui.theme.AzulClaro
import com.dbv.estudamais.ui.theme.AzulMedio
import com.dbv.estudamais.ui.theme.Cinza
import com.dbv.estudamais.ui.theme.FundoSuave
import com.dbv.estudamais.ui.theme.Linha
import com.dbv.estudamais.ui.theme.Link
import com.dbv.estudamais.ui.theme.Verde
import com.dbv.estudamais.ui.theme.VerdeClaro
import com.dbv.estudamais.ui.theme.VerdeEscuro
import com.dbv.estudamais.ui.theme.Vermelho
import com.dbv.estudamais.ui.theme.VermelhoClaro
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// region Acesso e formatação

/** Acesso ao AppContainer a partir de uma tela. */
@Composable
fun container(): AppContainer = (LocalContext.current.applicationContext as DbvApp).container

private val LOCAL_BR = Locale("pt", "BR")

/** Data no formato dd/MM/aaaa, ou traços quando não existe. */
fun data(ms: Long?): String = if (ms == null) "__/__/__" else SimpleDateFormat("dd/MM/yyyy", LOCAL_BR).format(Date(ms))

/** Nota com uma casa decimal e vírgula. */
fun nota(n: Double?): String = if (n == null) "–" else String.format(LOCAL_BR, "%.1f", n)

/** Duas primeiras iniciais do nome, para o avatar. */
fun iniciais(nome: String): String =
    nome.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }

/** Formata minutos como texto curto, por exemplo ~1h30. */
fun tempo(min: Int): String = when {
    min <= 0 -> "tempo livre"
    min < 60 -> "~$min min"
    min % 60 == 0 -> "~${min / 60}h"
    else -> "~${min / 60}h%02d".format(min % 60)
}

// endregion

// region Imagens do protótipo

/** Guarda as insígnias já abertas para a lista rolar sem reler o arquivo. */
private object CacheDeInsignias {
    val imagens = LruCache<String, ImageBitmap>(120)

    /** Lê a imagem da insígnia e guarda no cache. */
    fun carregar(context: Context, arquivo: String): ImageBitmap? =
        imagens.get(arquivo) ?: runCatching {
            context.assets.open("insignias/$arquivo").use { BitmapFactory.decodeStream(it) }?.asImageBitmap()
        }.getOrNull()?.also { imagens.put(arquivo, it) }
}

/** Imagem da insígnia, lida da pasta assets fora da thread principal. */
@Composable
fun Insignia(arquivo: String, tamanho: Dp = 44.dp) {
    val context = LocalContext.current
    val imagem by produceState(CacheDeInsignias.imagens.get(arquivo), arquivo) {
        if (value == null) value = withContext(Dispatchers.IO) { CacheDeInsignias.carregar(context, arquivo) }
    }
    Box(Modifier.size(tamanho), contentAlignment = Alignment.Center) {
        val atual = imagem
        if (atual != null) Image(atual, contentDescription = null, modifier = Modifier.size(tamanho))
        else Box(Modifier.size(tamanho * 0.8f).clip(CircleShape).background(FundoSuave))
    }
}

/** Montanha do logo. */
@Composable
fun Marca(largura: Dp = 32.dp) {
    Canvas(Modifier.size(largura, largura * 0.82f)) {
        val sx = size.width / 34f
        val sy = size.height / 28f
        val montanha = Path().apply {
            moveTo(1 * sx, 27 * sy); lineTo(12 * sx, 8 * sy); lineTo(18 * sx, 17 * sy)
            lineTo(22 * sx, 12 * sy); lineTo(33 * sx, 27 * sy); close()
        }
        drawPath(montanha, Amarelo)
        val neve = Path().apply { moveTo(9 * sx, 13 * sy); lineTo(12 * sx, 8 * sy); lineTo(15 * sx, 12.5f * sy) }
        drawPath(neve, Color.White, style = Stroke(width = 2 * sx))
        drawCircle(Amarelo, radius = 4 * sx, center = Offset(26 * sx, 6 * sy), style = Stroke(width = 2 * sx))
    }
}

/** Logo DBV Estuda+ com a montanha. */
@Composable
fun Logo(tamanhoFonte: Int = 24) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Marca((tamanhoFonte * 1.3).dp)
        Text(
            buildAnnotatedString {
                append("DBV ")
                withStyle(SpanStyle(color = Amarelo)) { append("Estuda") }
                withStyle(SpanStyle(color = Color(0xFF3FB86A))) { append("+") }
            },
            color = Color.White, fontSize = tamanhoFonte.sp, fontWeight = FontWeight.ExtraBold,
        )
    }
}

/** Triângulo de cada classe. */
@Composable
fun Emblema(cor: Color, largura: Dp = 48.dp) {
    Canvas(Modifier.size(largura, largura * 0.91f)) {
        val sx = size.width / 44f
        val sy = size.height / 40f
        val fora = Path().apply { moveTo(2 * sx, 2 * sy); lineTo(42 * sx, 2 * sy); lineTo(22 * sx, 38 * sy); close() }
        drawPath(fora, Amarelo)
        drawPath(fora, Azul, style = Stroke(width = 1.5f * sx))
        drawPath(Path().apply { moveTo(9 * sx, 6.5f * sy); lineTo(35 * sx, 6.5f * sy); lineTo(22 * sx, 31 * sy); close() }, cor)
        drawPath(Path().apply { moveTo(17 * sx, 10 * sy); lineTo(27 * sx, 10 * sy); lineTo(22 * sx, 19 * sy); close() }, Color.White)
    }
}

/** Barrinha das seis etapas: verde concluída, amarela a atual. */
@Composable
fun BarraEtapas(feitas: Int, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        repeat(6) { i ->
            val cor = when {
                i < feitas -> Verde
                i == feitas -> Amarelo
                else -> Linha
            }
            Box(Modifier.weight(1f).height(5.dp).clip(RoundedCornerShape(3.dp)).background(cor))
        }
    }
}

// endregion

// region Selos, cartões e mensagens

/** Cores dos selos, cada tom tem fundo claro e texto escuro. */
enum class Tom(val fundo: Color, val texto: Color) {
    Amarelo(AmareloClaro, AmareloTexto),
    Verde(VerdeClaro, VerdeEscuro),
    Azul(AzulClaro, Link),
    Cinza(FundoSuave, CINZA_TEXTO),
    Vermelho(VermelhoClaro, VERMELHO_TEXTO),
}

private val CINZA_TEXTO = Color(0xFF5E6A7A)
private val VERMELHO_TEXTO = Color(0xFFB42318)

/** Etiqueta pequena colorida. */
@Composable
fun Selo(texto: String, tom: Tom, grande: Boolean = false) {
    Text(
        texto,
        color = tom.texto,
        fontSize = if (grande) 12.sp else 11.sp,
        fontWeight = if (grande) FontWeight.Bold else FontWeight.Medium,
        maxLines = 1,
        modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(tom.fundo)
            .padding(horizontal = if (grande) 10.dp else 8.dp, vertical = if (grande) 4.dp else 2.dp),
    )
}

/** Situação de uma especialidade a partir das etapas concluídas. */
fun situacaoDasEtapas(etapas: Int?): Pair<String, Tom>? = when {
    etapas == null -> null
    etapas >= 6 -> "Concluída" to Tom.Verde
    etapas >= 4 -> "Aguardando investidura" to Tom.Azul
    etapas >= 2 -> "Em avaliação" to Tom.Azul
    else -> "Estudando" to Tom.Amarelo
}

/** Círculo colorido com iniciais ou número. */
@Composable
fun Avatar(texto: String, cor: Color, tamanho: Dp = 40.dp, corTexto: Color = Color.White) {
    Box(Modifier.size(tamanho).clip(CircleShape).background(cor), contentAlignment = Alignment.Center) {
        Text(texto, color = corTexto, fontWeight = FontWeight.Bold, fontSize = (tamanho.value * 0.36f).sp)
    }
}

/** Cartão branco com borda fina, como no protótipo. */
@Composable
fun Cartao(
    modifier: Modifier = Modifier,
    borda: Color = Linha,
    fundo: Color = Color.White,
    conteudo: @Composable ColumnScope.() -> Unit,
) {
    Surface(modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = fundo, border = BorderStroke(1.dp, borda), shadowElevation = 1.dp) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp), content = conteudo)
    }
}

/** Caixa de fundo cinza claro. */
@Composable
fun CaixaSuave(modifier: Modifier = Modifier, conteudo: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(FundoSuave).padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        content = conteudo,
    )
}

/** Cores das faixas de mensagem. */
enum class TipoMensagem(val fundo: Color, val texto: Color) {
    Ok(VerdeClaro, VerdeEscuro),
    Info(AzulClaro, Color(0xFF13315C)),
    Alerta(AmareloClaro, AmareloTexto),
    Erro(VermelhoClaro, Vermelho),
}

/** Faixa de aviso, erro ou sucesso. */
@Composable
fun Mensagem(texto: String, tipo: TipoMensagem, modifier: Modifier = Modifier) {
    Text(
        texto, color = tipo.texto, fontSize = 14.sp, lineHeight = 20.sp,
        modifier = modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).background(tipo.fundo).padding(horizontal = 14.dp, vertical = 12.dp),
    )
}

// endregion

// region Botões

/** Estilos de botão do protótipo. */
enum class EstiloBotao { Principal, Secundario, Ok, Amarelo, Perigo }

/** Botão largo do protótipo, com altura fixa de 50 dp. */
@Composable
fun Botao(
    texto: String,
    aoClicar: () -> Unit,
    modifier: Modifier = Modifier,
    estilo: EstiloBotao = EstiloBotao.Principal,
    habilitado: Boolean = true,
    carregando: Boolean = false,
    menor: Boolean = false,
) {
    val altura = if (menor) 44.dp else 50.dp
    val forma = RoundedCornerShape(10.dp)
    val mod = modifier.fillMaxWidth().height(altura)
    val conteudo: @Composable RowScope.() -> Unit = {
        if (carregando) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp, color = LocalCorConteudo())
        else Text(texto, fontWeight = FontWeight.Bold, fontSize = if (menor) 14.sp else 15.sp)
    }
    when (estilo) {
        EstiloBotao.Secundario, EstiloBotao.Perigo -> {
            val cor = if (estilo == EstiloBotao.Perigo) Vermelho else Azul
            OutlinedButton(
                aoClicar, mod, enabled = habilitado && !carregando, shape = forma,
                border = BorderStroke(1.5.dp, if (habilitado) cor else Linha),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = cor), content = conteudo,
            )
        }
        else -> {
            val (fundo, frente) = when (estilo) {
                EstiloBotao.Ok -> Verde to Color.White
                EstiloBotao.Amarelo -> Amarelo to Azul
                else -> Azul to Color.White
            }
            Button(
                aoClicar, mod, enabled = habilitado && !carregando, shape = forma,
                colors = ButtonDefaults.buttonColors(
                    containerColor = fundo, contentColor = frente,
                    disabledContainerColor = Color(0xFFD5DBE3), disabledContentColor = Cinza,
                ),
                content = conteudo,
            )
        }
    }
}

/** Cor do texto atual, usada no indicador de carregamento do botão. */
@Composable
private fun LocalCorConteudo(): Color = androidx.compose.material3.LocalContentColor.current

// endregion

// region Cabeçalhos e listas

/** Barra do topo com voltar e título centralizado. */
@Composable
fun BarraTopo(titulo: String, aoVoltar: () -> Unit, comLinha: Boolean = true, acao: @Composable () -> Unit = { Spacer(Modifier.width(48.dp)) }) {
    Column(Modifier.statusBarsPadding()) {
        Row(Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(aoVoltar) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Voltar", tint = Azul) }
            Text(titulo, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, color = Azul, fontWeight = FontWeight.Bold, textAlign = androidx.compose.ui.text.style.TextAlign.Center, maxLines = 1)
            acao()
        }
        if (comLinha) HorizontalDivider(color = Linha)
    }
}

/** Cabeçalho azul das telas da equipe, com cargo, saudação, números e botão de sair. */
@Composable
fun CabecalhoEquipe(
    cargo: String,
    corCargo: Color,
    ola: String,
    sub: String,
    numeros: List<Triple<String, String, Boolean>>,
    aoSair: () -> Unit,
    corTextoCargo: Color = Color.White,
) {
    Column(
        Modifier.fillMaxWidth().background(Azul).statusBarsPadding().padding(start = 20.dp, end = 10.dp, top = 8.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Logo()
            Spacer(Modifier.weight(1f))
            Text(
                cargo, color = corTextoCargo, fontSize = 12.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier.clip(RoundedCornerShape(10.dp)).background(corCargo).padding(horizontal = 10.dp, vertical = 4.dp),
            )
            IconButton(aoSair) { Icon(Icons.AutoMirrored.Filled.ExitToApp, "Sair", tint = Color.White) }
        }
        Column(Modifier.padding(end = 10.dp)) {
            Text(ola, color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Text(sub, color = Color(0xFFC9D6EA), fontSize = 14.sp)
        }
        if (numeros.isNotEmpty()) Row(Modifier.padding(end = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            numeros.forEach { (valor, rotulo, destaque) -> Numero(valor, rotulo, destaque, Modifier.weight(1f)) }
        }
    }
}

/** Bloco de número do cabeçalho azul. */
@Composable
fun Numero(valor: String, rotulo: String, destaque: Boolean = false, modifier: Modifier = Modifier) {
    Column(modifier.clip(RoundedCornerShape(10.dp)).background(AzulMedio).padding(10.dp)) {
        Text(valor, color = if (destaque) Amarelo else Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
        Text(rotulo, color = Color(0xFFC9D6EA), fontSize = 12.sp, lineHeight = 15.sp)
    }
}

/** Faixa azul com o nome da área, como no passaporte de papel. */
@Composable
fun FaixaArea(texto: String) {
    Text(
        texto, color = Color.White, fontStyle = FontStyle.Italic, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp,
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomStart = 6.dp, bottomEnd = 6.dp))
            .background(Azul).padding(horizontal = 12.dp, vertical = 7.dp),
    )
}

/** Indicador de carregamento no centro da tela. */
@Composable
fun Carregando() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
}

/** Texto mostrado quando uma lista não tem itens. */
@Composable
fun ListaVazia(texto: String) {
    Text(
        texto, color = Cinza, fontSize = 14.sp, textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(vertical = 28.dp, horizontal = 8.dp),
    )
}

/** Linha de lista com divisória embaixo. */
@Composable
fun ItemLista(modifier: Modifier = Modifier, conteudo: @Composable RowScope.() -> Unit) {
    Column(modifier) {
        Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp), content = conteudo)
        HorizontalDivider(color = Color(0xFFEEF1F5))
    }
}

/** Caixa de marcar com texto, usada em listas de conferência. */
@Composable
fun CaixaMarcar(marcado: Boolean, aoMudar: (Boolean) -> Unit, titulo: String, sub: String? = null) {
    Row(
        // A linha inteira marca e desmarca, não só o quadradinho
        Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp)).border(1.5.dp, if (marcado) Azul else Color(0xFFD5DBE3), RoundedCornerShape(10.dp))
            .toggleable(value = marcado, role = Role.Checkbox, onValueChange = aoMudar),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        androidx.compose.material3.Checkbox(marcado, onCheckedChange = null, modifier = Modifier.padding(12.dp))
        Column(Modifier.weight(1f).padding(vertical = 10.dp, horizontal = 2.dp)) {
            Text(titulo, fontSize = 14.sp, fontWeight = FontWeight.Medium)
            if (sub != null) Text(sub, fontSize = 12.sp, color = Cinza)
        }
    }
}

// endregion
