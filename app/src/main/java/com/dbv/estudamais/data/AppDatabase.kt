package com.dbv.estudamais.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

@Database(
    entities = [
        Regiao::class, Clube::class, Usuario::class, Matricula::class,
        Especialidade::class, Requisito::class, Licao::class, LicaoLida::class, Pergunta::class,
        Turma::class, Inscricao::class, Liberacao::class, Tentativa::class, Resposta::class,
        Avaliacao::class, Registro::class, PedidoInsignia::class, Investidura::class,
        Versiculo::class,
    ],
    version = 1,
    exportSchema = false,
)
/** Banco Room do app, com todas as tabelas e os DAOs. */
@TypeConverters(Conversores::class)
abstract class AppDatabase : RoomDatabase() {
    /** Usuários, regiões, clubes e matrículas. */
    abstract fun usuarios(): UsuarioDao
    /** Catálogo, requisitos, lições e perguntas. */
    abstract fun conteudo(): ConteudoDao
    /** Etapas de cada especialidade, da inscrição à investidura. */
    abstract fun processos(): ProcessoDao
    /** Tentativas de treino e prova com as respostas. */
    abstract fun tentativas(): TentativaDao
    /** Cache do versículo do dia. */
    abstract fun versiculos(): VersiculoDao

    companion object {
        @Volatile private var instancia: AppDatabase? = null

        /** Uma instância só para o app inteiro. */
        fun obter(context: Context): AppDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, "dbv_estuda_mais.db")
                    .build()
                    .also { instancia = it }
            }
    }
}
