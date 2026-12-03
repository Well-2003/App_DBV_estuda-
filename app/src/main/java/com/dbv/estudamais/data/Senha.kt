package com.dbv.estudamais.data

import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

/**
 * Senhas guardadas com PBKDF2 e um sal aleatório por usuário.
 * O build.gradle.kts repete este cálculo para a conta pronta da equipe, se mudar aqui mude lá também.
 */
object Senha {
    private const val ITERACOES = 60_000
    private const val TAMANHO_BITS = 256

    /** PBKDF2WithHmacSHA1 existe desde o Android 1, por isso funciona no minSdk 24. */
    private const val ALGORITMO = "PBKDF2WithHmacSHA1"

    /** Gera um sal aleatório de 16 bytes em hexadecimal. */
    fun novoSal(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return hex(bytes)
    }

    /** Calcula o hash PBKDF2 da senha com o sal. */
    fun hash(senha: String, sal: String): String {
        val spec = PBEKeySpec(senha.toCharArray(), sal.toByteArray(), ITERACOES, TAMANHO_BITS)
        val chave = SecretKeyFactory.getInstance(ALGORITMO).generateSecret(spec).encoded
        spec.clearPassword()
        return hex(chave)
    }

    /** Comparação em tempo constante, para não revelar onde a senha difere. */
    fun confere(senha: String, sal: String, hashSalvo: String): Boolean =
        MessageDigest.isEqual(hash(senha, sal).toByteArray(), hashSalvo.toByteArray())

    /** Converte bytes em texto hexadecimal. */
    private fun hex(bytes: ByteArray) = bytes.joinToString("") { "%02x".format(it) }
}
