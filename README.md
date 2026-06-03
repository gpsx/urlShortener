# Encurtador de URLs (Nubank Mobile Test)

Este repositório contém a implementação de um encurtador de URLs para a plataforma Android. O principal objetivo deste projeto é demonstrar a aplicação prática de conceitos avançados de arquitetura de software, testabilidade automatizada, gerenciamento de estado previsível e legibilidade de código em um cenário de alta escala.

---

## 🏛️ Decisões de Arquitetura & Design Patterns

A arquitetura do projeto foi desenhada para garantir o máximo desacoplamento, facilidade de manutenção e isolamento de escopo entre as regras de negócio e os detalhes de infraestrutura do sistema operacional.

### 1. Single-Module Clean Architecture
Para evitar a complexidade desnecessária e o desperdício de tempo de build causados por múltiplos módulos Gradle em um aplicativo de tela única, optou-se por uma abordagem **monomódulo pragmática**. A separação de conceitos e o isolamento de responsabilidades são rigidamente garantidos a nível de pacotes:

* **`domain/` (Camada de Domínio):** É o coração do aplicativo. Contém as entidades de negócio e os Casos de Uso (Use Cases). É escrita em **Kotlin puro**, sendo totalmente agnóstica a frameworks de terceiros, bibliotecas de rede, persistência ou componentes do ecossistema Android.
* **`data/` (Camada de Dados):** Responsável pelo provimento, persistência e consumo de dados. Contém os clientes de API, modelos de transferência de dados (DTOs) e a implementação concreta dos contratos de repositório definidos pelo domínio.
* **`presentation/` (Camada de Apresentação):** Responsável pela interface do usuário e gerenciamento de estado através de componentes declarativos.
* **`di/` (Injeção de Dependência):** Centraliza a configuração e o provimento do grafo de dependências do aplicativo através de um framework de DI estável.

> **Fluxo de Dependência Unidirecional:** A direção das dependências flui estritamente para o centro: `presentation` ➔ `domain` 🠔 `data`. A camada de domínio nunca conhece detalhes externos, aplicando o princípio de **Inversão de Dependência (DIP)**.

### 2. Triple-Tier Composable Pattern (Arquitetura de UI)
A camada de interface em Jetpack Compose renega layouts monolíticos gigantes, sendo segmentada em três níveis bem definidos de responsabilidade:
* **Screen-Level (Stateful):** Atua como o controlador da tela. É o único componente que injeta e retém a instância do `ViewModel`. Ele observa o estado de forma segura ao ciclo de vida e intercepta eventos de efeito colateral de disparo único (como Toasts e diálogos de confirmação) via `LaunchedEffect`. Ele não renderiza regras de layout diretamente.
* **Content-Level (Stateless):** É uma função pura de layout que descreve o esqueleto da interface. Ela não conhece ViewModels ou contextos de plataforma; recebe apenas o estado imutável (`UiState`) e um despachante genérico de interações do usuário (`(UiEvent) -> Unit`). Isso viabiliza o uso pleno de `@Preview` locais para cobrir estados de sucesso, erro e carregamento instantaneamente.
* **Components-Level (Atoms & Molecules):** Widgets visuais menores e indivisíveis (como cartões de histórico ou campos de entrada). São altamente configuráveis, reaproveitáveis e possuem tags semânticas explícitas (`testTag`) para automação de testes instrumentados.

### 3. MVI Pragmático com Unidirectional Data Flow (UDF)
O gerenciamento de estado e interações da tela adota o fluxo unidirecional:
* **`ShortenerUiState`:** Uma *data class* imutável que centraliza a verdade absoluta de tudo o que pode ser renderizado na tela (`isLoading`, `history`, `urlInput`, `errorMessage`).
* **`ShortenerUiEvent` (`sealed interface`):** Centraliza e fecha todas as intenções e ações que o usuário pode tomar na interface (digitação, clique em encurtar, clique para excluir, limpeza em massa). O uso de uma interface selada garante a **exaustividade matemática no compilador** ao processar as ações no `when` do ViewModel, impedindo falhas humanas de esquecimento ou caminhos de execução não tratados (`else`).

---

## 🛠️ Stack Tecnológica & Justificativas

* **Jetpack Compose & Material 3:** Utilizados para a construção de uma interface de usuário moderna, declarativa e reativa, eliminando o overhead de inflar arquivos XML e facilitando o gerenciamento de estados visuais.
* **Ktor Client:** Adotado como o motor oficial de rede do aplicativo em detrimento do Retrofit. Por ser escrito em Kotlin nativo, ele elimina o uso de reflexão em tempo de execução (Java Reflection), melhorando a performance e simplificando o processo de otimização/ofuscação via R8/ProGuard. Sua arquitetura modular baseada em plugins permite estender apenas o necessário (Content Negotiation, Logging).
* **Kotlinx Serialization:** Utilizada para o parsing e serialização de JSONs de forma segura em tempo de compilação, integrada nativamente com o Ktor Client.
* **SharedPreferences com Sincronização Reativa:** Conforme os requisitos de resiliência, o histórico de links encurtados é persistido localmente através do armazenamento nativo do sistema, utilizando serialização em strings JSON. A leitura ocorre na inicialização e o estado físico permanece em total sincronia assíncrona com os fluxos (`Flow`) em memória do repositório, garantindo que as mutações de dados (adição, deleção unitária ou limpeza completa) se reflitam instantaneamente na interface sem travamentos.
* **Kotlin Coroutines & Dispatchers:** Utilizados para garantir a **Main-Safety** em todo o aplicativo. Operações bloqueantes de E/S (leitura/escrita de dados e requisições HTTP) são despachadas explicitamente no pool de threads otimizado do `Dispatchers.IO`, mantendo a thread principal (UI Thread) livre para renderização contínua a altas taxas de atualização (frames por segundo).

---

## 🧪 Estratégia de Testes Automatizados

A testabilidade foi um dos pilares determinantes para o desenho da arquitetura deste software, garantindo que cada componente possa ter seu comportamento validado de forma isolada e previsível.

### Testes de Unidade (JUnit + MockK)
* **Use Cases:** Testados de forma isolada para validar regras de negócio puras (como o comportamento de bloqueio caso o usuário insira inputs inválidos ou vazios).
* **Repository:** Valida o mapeamento correto dos DTOs de rede para os modelos de domínio puro, o tratamento de exceções de rede e a integridade lógica de leitura, persistência e deleção no mecanismo local.
* **ViewModel:** Valida o ciclo de transição de estados do `UiState`, assegurando que a tela exiba os sinalizadores corretos de carregamento, sucesso ou mensagens de erro controladas ao interceptar as intenções enviadas.

### Testes de Interface (Compose Testing Framework)
* Através da injeção de estados controlados diretamente na camada `Content-Level` (Stateless), a suíte de testes valida comportamentos de renderização sem depender de infraestrutura viva ou de rede.
* O uso de seletores estáveis via `testTag` semânticas garante a automação completa do fluxo ideal do usuário: inserção de URL, simulação de clique em encurtar, verificação do card renderizado na lista, clique de cópia com feedback (Toast) e acionamento dos botões de limpeza do histórico.