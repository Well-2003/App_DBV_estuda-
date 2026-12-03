package com.dbv.estudamais.data

/** Nome de cada área pelo prefixo do código, na ordem dos filtros do catálogo. */
val AREAS = linkedMapOf(
    "EN" to "Natureza",
    "AR" to "Recreativas",
    "CS" to "Saúde",
    "AM" to "Missionárias",
    "AM-EB" to "Bíblicos",
    "HM" to "Manuais",
    "AP" to "Profissionais",
    "AA" to "Agrícolas",
    "HD" to "Domésticas",
    "AD" to "ADRA",
    "ME" to "Mestrados",
)

/** Nome usado como título de cada área no passaporte. */
val AREAS_PASSAPORTE = mapOf(
    "AD" to "ADRA",
    "HM" to "ARTES E HABILIDADES MANUAIS",
    "AA" to "ATIVIDADES AGRÍCOLAS",
    "AM" to "ATIVIDADES MISSIONÁRIAS",
    "AM-EB" to "ENSINOS BÍBLICOS",
    "AP" to "ATIVIDADES PROFISSIONAIS",
    "AR" to "ATIVIDADES RECREATIVAS",
    "CS" to "CIÊNCIA E SAÚDE",
    "EN" to "ESTUDO DA NATUREZA",
    "HD" to "HABILIDADES DOMÉSTICAS",
    "ME" to "MESTRADOS",
)

/** Nome curto da área pelo prefixo do código. */
fun nomeArea(area: String) = AREAS[area] ?: area

/**
 * Associações da União Central Brasileira, que cobre o estado de São Paulo.
 * Fonte: diretório de clubes em clubes.adventistas.org/us/ucb.
 */
val ASSOCIACOES = linkedMapOf(
    "AP" to "Associação Paulistana",
    "APAC" to "Associação Paulista Central",
    "APL" to "Associação Paulista Leste",
    "APO" to "Associação Paulista Oeste",
    "APS" to "Associação Paulista Sul",
    "APSE" to "Associação Paulista Sudeste",
    "APSO" to "Associação Paulista Sudoeste",
    "APV" to "Associação Paulista do Vale",
)

/** Classe regular com a idade mínima e a cor do emblema. */
data class Classe(val nome: String, val idade: Int, val cor: Long)

val CLASSES = listOf(
    Classe("Amigo", 10, 0xFF2F6FD6),
    Classe("Companheiro", 11, 0xFFD63B3B),
    Classe("Pesquisador", 12, 0xFF2E9E55),
    Classe("Pioneiro", 13, 0xFF8A94A3),
    Classe("Excursionista", 14, 0xFF7B3FA0),
    Classe("Guia", 15, 0xFFE0A800),
)

/** Seções de requisitos de cada classe regular. */
val SECOES_CLASSE = listOf(
    "Gerais", "Descoberta espiritual", "Servindo a outros", "Desenvolvendo amizade", "Saúde e aptidão física",
    "Organização e liderança", "Estudo da natureza", "Arte de acampar", "Enriquecendo a vida",
)

/** As seis etapas de uma especialidade, da escolha até a investidura. */
val ETAPAS = listOf(
    "Planejamento: diretor define e designa o instrutor",
    "Requisitos: teoria e prática",
    "Avaliação: teste e nota do instrutor",
    "Registro: secretaria lança no SGC e no passaporte",
    "Insígnia: clube faz o pedido à Associação",
    "Investidura: insígnia na faixa",
)

/** Regras da prova teórica. */
const val PERGUNTAS_POR_PROVA = 10
const val PERCENTUAL_MINIMO = 70
const val NOTA_MINIMA_AVALIACAO = 7.0

/** Opções de tempo que o instrutor escolhe ao liberar a prova, 0 é sem limite. */
val TEMPOS_DE_PROVA = listOf(0, 10, 15, 20, 30)
