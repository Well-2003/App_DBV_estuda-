Membros do Grupo (Kelly Dantas, Rubens, Iuji, Wesley)

# DBV Estuda+ (Android · Kotlin)

App do Clube de Desbravadores que leva o **Passaporte de Especialidades** para o celular. O desbravador estuda, treina e faz a prova teórica, e a equipe do clube cuida de cada etapa até a investidura.

Trabalho final de Programação Mobile · UNASP-SP · 2026/2.

## Capturas de tela

| Boas-vindas | Primeiro acesso | Login | Início |
|---|---|---|---|
| ![](docs/telas/01-boas-vindas.png) | ![](docs/telas/02-primeiro-acesso.png) | ![](docs/telas/03-login.png) | ![](docs/telas/04-inicio.png) |

| Especialidades | Estudo | Treino | Prova |
|---|---|---|---|
| ![](docs/telas/05-especialidades.png) | ![](docs/telas/06-estudo.png) | ![](docs/telas/07-treino.png) | ![](docs/telas/08-prova.png) |

| Resultado | Passaporte | Identificação | Investidura |
|---|---|---|---|
| ![](docs/telas/09-resultado.png) | ![](docs/telas/10-passaporte.png) | ![](docs/telas/11-identificacao.png) | ![](docs/telas/12-investidura.png) |

| Instrutor: liberar | Avaliação prática | Secretaria | Diretoria: planejamento |
|---|---|---|---|
| ![](docs/telas/13-instrutor-liberar.png) | ![](docs/telas/14-avaliacao.png) | ![](docs/telas/15-secretaria.png) | ![](docs/telas/16-diretoria-planejamento.png) |

| Diretoria: insígnias | Regional | Desenvolvedor | Sem conexão |
|---|---|---|---|
| ![](docs/telas/17-diretoria-insignias.png) | ![](docs/telas/18-regional.png) | ![](docs/telas/19-desenvolvedor.png) | ![](docs/telas/20-sem-conexao.png) |

Tela larga (celular deitado ou tablet), com a barra de navegação na lateral:

![](docs/telas/21-tela-larga.png)

## Requisitos

Para usar o app:

- Celular ou emulador com Android 7.0 ou mais novo
- Internet só para o versículo do dia. O resto funciona sem conexão.

Para compilar o código:

- Android Studio Ladybug (2024.2) ou mais novo
- JDK 17 ou 21
- Android SDK 35

## Instalação

**Pelo APK**

1. Copie o arquivo `.apk` para o celular.
2. Abra o arquivo e permita a instalação de apps desta fonte, se o Android pedir.
3. Toque em **Instalar** e depois em **Abrir**.

**Pelo código-fonte**

1. Clone o repositório e abra a pasta no Android Studio em *File › Open*.
2. Espere o Gradle sincronizar.
3. Escolha um emulador ou celular e clique em **Run**.

Pela linha de comando, `./gradlew assembleDebug` gera o APK em `app/build/outputs/apk/debug/app-debug.apk`.

## Guia de execução

**Entrar no app**

- Na primeira abertura, se o aparelho ainda não tiver nenhuma conta, o app pede para criar a conta de desenvolvedor.
- Para entrar, cada pessoa informa nome, senha, associação, região e clube. O regional escolhe **Diretoria regional** no campo Clube, e o desenvolvedor escolhe **Equipe do app** no campo Associação.
- As 8 associações de São Paulo e as regiões de Desbravadores de cada uma já vêm no app.

**Cadastro e aprovação**

Todo cadastro novo fica pendente até alguém acima aprovar:

| Cargo | Quem aprova |
|---|---|
| Regional | desenvolvedor |
| Diretor(a) | regional |
| Instrutor e secretaria | diretor(a) |
| Desbravador | instrutor ou diretor(a) |

O regional cadastra os clubes da região. O desbravador pendente já pode estudar e treinar, mas a prova fica bloqueada.

**As 6 etapas de uma especialidade**

1. **Planejamento**: a diretoria põe a especialidade no calendário e escolhe o instrutor, ou o desbravador começa sozinho em *Estudar › Começar especialidade*.
2. **Requisitos**: o desbravador estuda e treina à vontade. Quando estiver pronto, toca em *Pedir liberação ao instrutor*. A prova só abre depois que o instrutor libera, e precisa de 70% para passar.
3. **Avaliação**: o instrutor confere a parte prática, dá a nota (mínimo 7,0) e envia a lista de aprovados à secretaria.
4. **Registro**: a secretaria lança no SGC e registra a linha do passaporte.
5. **Insígnia**: a diretoria faz o pedido à Associação e marca quando as insígnias chegam.
6. **Investidura**: a diretoria agenda, o regional confirma a presença e a diretoria conclui. O desbravador vê tudo no Passaporte e marca quando costurou a insígnia na faixa.

**Sem internet**

Tudo fica salvo no aparelho. Sem conexão, o versículo do dia mostra o último salvo. Em *Mais › Testar conexão* o app explica o motivo da falha.
