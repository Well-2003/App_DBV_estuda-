package com.dbv.estudamais

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.dbv.estudamais.ui.Navegacao
import com.dbv.estudamais.ui.theme.DbvTema

/** Única Activity do app. Mostra a navegação dentro do tema. */
class MainActivity : ComponentActivity() {
    /** Liga o Compose com o tema e a navegação. */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DbvTema {
                Surface(Modifier.fillMaxSize()) { Navegacao() }
            }
        }
    }
}
