package com.dbv.estudamais.ui.comum

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.dbv.estudamais.ui.theme.Azul
import com.dbv.estudamais.ui.theme.AzulClaro
import com.dbv.estudamais.ui.theme.Cinza
import com.dbv.estudamais.ui.theme.Linha
import com.dbv.estudamais.ui.theme.Link

/** Aba da navegação principal. */
data class Aba(val rota: String, val titulo: String, val icone: ImageVector)

/** 600 dp é onde o Material 3 separa celular em pé de tablet ou celular deitado. */
private const val LARGURA_MEDIA_DP = 600

/** Em tablet o conteúdo não estica de ponta a ponta. */
private val LARGURA_MAXIMA = 840.dp

/** Verdadeiro quando a tela tem 600 dp ou mais de largura. */
@Composable
fun telaLarga(): Boolean = LocalConfiguration.current.screenWidthDp >= LARGURA_MEDIA_DP

/** Tela estreita usa NavigationBar embaixo, tela larga usa NavigationRail na lateral. */
@Composable
fun EstruturaComAbas(
    abas: List<Aba>,
    selecionada: String?,
    aoSelecionar: (Aba) -> Unit,
    conteudo: @Composable () -> Unit,
) {
    val larga = telaLarga()
    // O topo fica por conta de cada tela, para o cabeçalho azul ocupar também a barra de status
    Scaffold(
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (!larga) Column {
                HorizontalDivider(color = Linha)
                NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
                    abas.forEach { aba ->
                        NavigationBarItem(
                            selected = aba.rota == selecionada,
                            onClick = { aoSelecionar(aba) },
                            icon = { Icon(aba.icone, null) },
                            label = { Text(aba.titulo, fontWeight = if (aba.rota == selecionada) FontWeight.Bold else FontWeight.Medium) },
                            colors = NavigationBarItemDefaults.colors(indicatorColor = AzulClaro, unselectedIconColor = Cinza, unselectedTextColor = Cinza),
                        )
                    }
                }
            }
        },
    ) { pad ->
        Row(Modifier.padding(pad).fillMaxSize()) {
            if (larga) NavigationRail(containerColor = Color.White) {
                abas.forEach { aba ->
                    NavigationRailItem(aba.rota == selecionada, { aoSelecionar(aba) }, { Icon(aba.icone, null) }, label = { Text(aba.titulo) })
                }
            }
            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.TopCenter) {
                Column(Modifier.widthIn(max = LARGURA_MAXIMA).fillMaxSize()) { conteudo() }
                FaixaDeStatus()
            }
        }
    }
}

/** Conteúdo centralizado com largura máxima, para as telas sem barra de abas. */
@Composable
fun Centralizado(conteudo: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = LARGURA_MAXIMA).fillMaxSize().navigationBarsPadding(), content = conteudo)
        FaixaDeStatus()
    }
}

/**
 * Faixa azul fixa atrás da barra de status.
 * Sem ela, o conteúdo que rola passa por baixo dos ícones do sistema e os ícones brancos somem em telas claras.
 */
@Composable
private fun FaixaDeStatus() {
    Box(Modifier.fillMaxWidth().windowInsetsTopHeight(WindowInsets.statusBars).background(Azul))
}

/** Abas sublinhadas das telas da equipe. */
@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun AbasDeTopo(titulos: List<String>, selecionada: Int, aoSelecionar: (Int) -> Unit) {
    PrimaryScrollableTabRow(
        selectedTabIndex = selecionada,
        containerColor = Color.White,
        contentColor = Link,
        edgePadding = 12.dp,
        divider = { HorizontalDivider(color = Linha) },
    ) {
        titulos.forEachIndexed { i, titulo ->
            Tab(
                selected = i == selecionada,
                onClick = { aoSelecionar(i) },
                text = { Text(titulo, fontWeight = if (i == selecionada) FontWeight.Bold else FontWeight.Medium) },
                unselectedContentColor = Cinza,
            )
        }
    }
}
