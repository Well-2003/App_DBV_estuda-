package com.dbv.estudamais.ui.comum

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dbv.estudamais.ui.theme.Azul
import com.dbv.estudamais.ui.theme.Cinza

private val FORMA_CAMPO = RoundedCornerShape(10.dp)

/** Cores de borda dos campos, iguais às do protótipo. */
@Composable
private fun cores() = OutlinedTextFieldDefaults.colors(focusedBorderColor = Azul, unfocusedBorderColor = androidx.compose.ui.graphics.Color(0xFFD5DBE3))

/** Rótulo em cima de cada campo. */
@Composable
fun Rotulo(texto: String) {
    Text(texto, fontSize = 14.sp, fontWeight = FontWeight.Medium)
}

/** Campo de texto com rótulo e dica. */
@Composable
fun CampoTexto(
    rotulo: String,
    valor: String,
    aoMudar: (String) -> Unit,
    modifier: Modifier = Modifier,
    dica: String = "",
    linhas: Int = 1,
    teclado: KeyboardType = KeyboardType.Text,
) {
    Column(modifier) {
        Rotulo(rotulo)
        OutlinedTextField(
            valor, aoMudar, Modifier.fillMaxWidth(),
            placeholder = { Text(dica, color = Cinza) },
            singleLine = linhas == 1, minLines = linhas, shape = FORMA_CAMPO, colors = cores(),
            keyboardOptions = KeyboardOptions(keyboardType = teclado),
        )
    }
}

/** Campo de senha com botão para mostrar ou esconder o texto. */
@Composable
fun CampoSenha(rotulo: String, valor: String, aoMudar: (String) -> Unit, modifier: Modifier = Modifier) {
    var ver by rememberSaveable { mutableStateOf(false) }
    Column(modifier) {
        Rotulo(rotulo)
        OutlinedTextField(
            valor, aoMudar, Modifier.fillMaxWidth(),
            placeholder = { Text("Sua senha", color = Cinza) },
            singleLine = true, shape = FORMA_CAMPO, colors = cores(),
            visualTransformation = if (ver) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton({ ver = !ver }) {
                    Icon(if (ver) Icons.Outlined.Lock else Icons.Filled.Lock, if (ver) "Ocultar senha" else "Mostrar senha", tint = Cinza)
                }
            },
        )
    }
}

/** Campo de busca com ícone de lupa. */
@Composable
fun CampoBusca(valor: String, aoMudar: (String) -> Unit, dica: String, modifier: Modifier = Modifier) {
    OutlinedTextField(
        valor, aoMudar, modifier.fillMaxWidth(),
        placeholder = { Text(dica, color = Cinza) },
        leadingIcon = { Icon(Icons.Filled.Search, null, tint = Azul) },
        singleLine = true, shape = FORMA_CAMPO, colors = cores(),
    )
}

/** Lista de escolha, por exemplo região e clube. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> Selecao(
    rotulo: String,
    opcoes: List<Pair<T, String>>,
    selecionado: T?,
    aoEscolher: (T) -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    vazio: String = "Escolha",
) {
    var aberto by rememberSaveable { mutableStateOf(false) }
    val texto = opcoes.firstOrNull { it.first == selecionado }?.second ?: ""
    Column(modifier) {
        Rotulo(rotulo)
        ExposedDropdownMenuBox(aberto && habilitado, { aberto = it }) {
            OutlinedTextField(
                texto, {}, Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable, habilitado),
                readOnly = true, enabled = habilitado, singleLine = true, shape = FORMA_CAMPO, colors = cores(),
                placeholder = { Text(vazio, color = Cinza) },
                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(aberto) },
            )
            ExposedDropdownMenu(aberto && habilitado, { aberto = false }) {
                opcoes.forEach { (valor, nome) ->
                    DropdownMenuItem({ Text(nome) }, { aoEscolher(valor); aberto = false })
                }
            }
        }
    }
}
