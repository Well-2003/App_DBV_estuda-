package com.dbv.estudamais.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

/** Cores do protótipo. */
val Azul = Color(0xFF0E2A47)
val AzulMedio = Color(0xFF1D4670)
val AzulClaro = Color(0xFFE8EFF8)
val Link = Color(0xFF1F5FAD)
val Amarelo = Color(0xFFF5B700)
val AmareloClaro = Color(0xFFFFF4CC)
val AmareloTexto = Color(0xFF8A5A00)
val Verde = Color(0xFF2E9E55)
val VerdeEscuro = Color(0xFF1E7A3E)
val VerdeClaro = Color(0xFFE6F4EA)
val Vermelho = Color(0xFFB42318)
val VermelhoClaro = Color(0xFFFDECEA)
val Roxo = Color(0xFF7B3FA0)
val Texto = Color(0xFF1A2433)
val TextoSuave = Color(0xFF2A3547)
val Cinza = Color(0xFF5E6A7A)
val CinzaClaro = Color(0xFFAEB7C4)
val Linha = Color(0xFFE5E9EF)
val FundoSuave = Color(0xFFF0F3F7)

private val esquema = lightColorScheme(
    primary = Azul,
    onPrimary = Color.White,
    primaryContainer = AzulClaro,
    onPrimaryContainer = Azul,
    secondary = Amarelo,
    onSecondary = Azul,
    secondaryContainer = AmareloClaro,
    onSecondaryContainer = AmareloTexto,
    tertiary = Verde,
    error = Vermelho,
    errorContainer = VermelhoClaro,
    background = Color.White,
    surface = Color.White,
    onSurface = Texto,
    surfaceVariant = FundoSuave,
    onSurfaceVariant = Cinza,
    surfaceContainer = Color.White,
    surfaceContainerLow = Color.White,
    outline = Color(0xFFD5DBE3),
    outlineVariant = Linha,
)

/** Títulos em peso extra, como a fonte Baloo 2 do protótipo. */
private val tipografia = Typography().run {
    copy(
        headlineMedium = headlineMedium.copy(fontWeight = FontWeight.ExtraBold, color = Azul),
        headlineSmall = headlineSmall.copy(fontWeight = FontWeight.ExtraBold, color = Azul, fontSize = 22.sp),
        titleLarge = titleLarge.copy(fontWeight = FontWeight.Bold, color = Azul),
        titleMedium = titleMedium.copy(fontWeight = FontWeight.SemiBold),
        titleSmall = titleSmall.copy(fontWeight = FontWeight.SemiBold),
        labelSmall = labelSmall.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.6.sp),
    )
}

/** Tema Material 3 com as cores do protótipo. */
@Composable
fun DbvTema(conteudo: @Composable () -> Unit) {
    MaterialTheme(colorScheme = esquema, typography = tipografia, content = conteudo)
}
