import java.security.MessageDigest
import java.util.Properties
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("com.google.devtools.ksp")
}

// Dados da chave de assinatura ficam em keystore.properties, fora do Git
// Sem o arquivo, o build de release funciona, só que sem assinatura
val keystoreProps = Properties().apply {
    val arquivo = rootProject.file("keystore.properties")
    if (arquivo.exists()) arquivo.inputStream().use { load(it) }
}

// Contas prontas, uma de cada cargo
// Nomes e senhas vêm do gradle.properties da pasta .gradle do usuário, fora do projeto e fora do Git.
// Só o hash de cada senha entra no app. Sem essas propriedades, o app mostra a tela de primeiro acesso.
// O Java lê gradle.properties como ISO-8859-1, então um arquivo salvo em UTF-8 chega com os acentos quebrados
// Se todos os caracteres cabem em um byte, os bytes são relidos como UTF-8
fun textoUtf8(valor: String): String =
    if (valor.all { it.code <= 0xFF }) String(valor.toByteArray(Charsets.ISO_8859_1), Charsets.UTF_8) else valor

fun propriedade(nome: String): String =
    textoUtf8(providers.gradleProperty(nome).orNull.orEmpty()).trim().filterNot { it in "\"\\|;" }

fun hex(bytes: ByteArray) = bytes.joinToString("") { "%02x".format(it) }

// Mesmo cálculo de data/Senha.kt: PBKDF2WithHmacSHA1, 60.000 iterações, 256 bits
fun hashDaSenha(senha: String, sal: String): String {
    val spec = PBEKeySpec(senha.toCharArray(), sal.toByteArray(), 60_000, 256)
    return hex(SecretKeyFactory.getInstance("PBKDF2WithHmacSHA1").generateSecret(spec).encoded)
}

// Cargo e prefixo das propriedades de cada conta, por exemplo dbvDevNome e dbvDevSenha
val cargosProntos = listOf(
    "DESENVOLVEDOR" to "dbvDev",
    "REGIONAL" to "dbvRegional",
    "DIRETOR" to "dbvDiretor",
    "INSTRUTOR" to "dbvInstrutor",
    "SECRETARIA" to "dbvSecretaria",
    "DESBRAVADOR" to "dbvDesbravador",
)

// Cada conta vira "cargo|nome|sal|hash", e as contas são separadas por ";"
// O sal é fixo por cargo e nome, assim o build não muda a cada execução
val contasProntas = cargosProntos.mapNotNull { (cargo, prefixo) ->
    val nome = propriedade("${prefixo}Nome")
    val senha = textoUtf8(providers.gradleProperty("${prefixo}Senha").orNull.orEmpty())
    if (nome.isEmpty() || senha.isEmpty()) return@mapNotNull null
    val sal = hex(MessageDigest.getInstance("SHA-256").digest("dbv-estuda-mais:$cargo:$nome".toByteArray()).copyOf(16))
    "$cargo|$nome|$sal|${hashDaSenha(senha, sal)}"
}.joinToString(";")

android {
    namespace = "com.dbv.estudamais"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.dbv.estudamais"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "2.0.0"

        buildConfigField("String", "CONTAS_PRONTAS", "\"$contasProntas\"")
        // Onde ficam as contas de clube: sigla da associação, número da região e nome do clube
        buildConfigField("String", "LUGAR_ASSOCIACAO", "\"${propriedade("dbvAssociacao")}\"")
        buildConfigField("String", "LUGAR_REGIAO", "\"${propriedade("dbvRegiao")}\"")
        buildConfigField("String", "LUGAR_CLUBE", "\"${propriedade("dbvClube")}\"")
        buildConfigField("String", "CLASSE_DESBRAVADOR", "\"${propriedade("dbvDesbravadorClasse")}\"")
    }

    signingConfigs {
        if (keystoreProps.isNotEmpty()) {
            create("release") {
                storeFile = rootProject.file(keystoreProps.getProperty("storeFile"))
                storePassword = keystoreProps.getProperty("storePassword")
                keyAlias = keystoreProps.getProperty("keyAlias")
                keyPassword = keystoreProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        release {
            if (keystoreProps.isNotEmpty()) signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = false
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

ksp {
    arg("room.generateKotlin", "true")
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.12.01")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    debugImplementation("androidx.compose.ui:ui-tooling")

    implementation("androidx.core:core-ktx:1.15.0")
    implementation("androidx.activity:activity-compose:1.9.3")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.8.7")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.7")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.7")
    implementation("androidx.navigation:navigation-compose:2.8.5")

    // Banco de dados local
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Rede com Ktor e leitura do JSON com kotlinx.serialization
    // O Ktor 3.1.x é compilado com Kotlin 2.1, a mesma versão do projeto
    val ktor = "3.1.3"
    implementation("io.ktor:ktor-client-core:$ktor")
    implementation("io.ktor:ktor-client-okhttp:$ktor")
    implementation("io.ktor:ktor-client-content-negotiation:$ktor")
    implementation("io.ktor:ktor-serialization-kotlinx-json:$ktor")
}
