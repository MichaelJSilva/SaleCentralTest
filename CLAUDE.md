# CLAUDE.md

Contexto do projeto para assistentes de IA. Leia antes de gerar código.

## Visão geral

App Android nativo de vendas, escrito em Kotlin com Jetpack Compose.

Objetivo funcional:

- Registrar pedidos contendo múltiplos itens (descrição, quantidade, valor unitário, valor total do item).
- Calcular o valor total do pedido somando o valor total de cada item.
- Listar todos os pedidos registrados, com seus itens e totais.
- Exibir o total acumulado de vendas.

Escopo enxuto: o app é pequeno. Não adicionar features que não estão nos requisitos acima.

## Telas

Três telas no total:

1. **HomeScreen** — card com "Total de vendas" + lista de pedidos registrados + FAB "Nova venda".
2. **NewSaleScreen** — formulário para registrar um pedido novo (cliente + lista de itens + total).
3. **OrderDetailScreen** (opcional) — exibe um pedido salvo em modo leitura.

Adicionar item dentro de `NewSaleScreen` acontece via `ModalBottomSheet`, não como tela separada.

## Arquitetura

Padrão: **MVI (Model-View-Intent)** com Jetpack Compose.

Para cada tela:

- **State**: `data class` imutável representando o estado completo da UI. Tudo que a View desenha vem daqui — sem estado paralelo.
- **Intent**: `sealed interface` com todas as ações que o usuário pode disparar (`OnClienteChanged`, `OnAddItemClicked`, `OnSaveClicked`, etc.).
- **Effect** (one-shot): `sealed interface` para eventos não-estado — navegação, snackbars, toasts. Emitidos via `Channel` → `receiveAsFlow()`.
- **ViewModel**: expõe `StateFlow<State>` + `SharedFlow<Effect>`, recebe `Intent` via função única `onIntent(intent: Intent)`. Reduz o State de forma pura; side effects vão pra coroutines dentro do próprio handler.

Regras:

- `collectAsStateWithLifecycle()` na UI, nunca `collectAsState()`.
- Cálculos derivados (subtotal do item, total do pedido, total de vendas) ficam no reducer do ViewModel — nunca em `@Composable`.
- Composables são "burros": recebem `state: State` e `onIntent: (Intent) -> Unit`. Sem `ViewModel` direto dentro de Composable filho.
- Effects são consumidos via `LaunchedEffect(Unit) { vm.effects.collect { ... } }` na tela.
- Persistência: Room. `Order` e `OrderItem` com `@Relation`. Repository expõe `Flow<List<Order>>` que o ViewModel mapeia pro State.

Estrutura de pastas por feature:

```
feature/sales/
  ui/
    SalesScreen.kt          // Composable + collectAsStateWithLifecycle
    SalesViewModel.kt       // StateFlow<State>, onIntent(Intent)
    SalesContract.kt        // State, Intent, Effect (sealed)
  data/
    SalesRepository.kt
    local/                  // Room: dao, entities
```

## Design system

Stack: Jetpack Compose + Material 3 (`androidx.compose.material3`).
Tema único, claro e escuro automáticos via `MaterialTheme` + `dynamicColor` quando disponível (Android 12+); fallback para paleta estática.

### Princípios

- **Layout em coluna única.** Nunca colocar campos de formulário lado a lado, exceto Quantidade + Valor unitário (são curtos e lidos em conjunto).
- **Material 3 puro.** Não criar componentes custom quando o M3 já oferece (`OutlinedTextField`, `Card`, `ListItem`, `ModalBottomSheet`, `ExtendedFloatingActionButton`, `TopAppBar`, `Scaffold`).
- **Sentence case** em todos os textos de UI. Nunca Title Case nem MAIÚSCULAS, exceto em rótulos curtos de seção tipo "CLIENTE", "ITENS" (`labelSmall` com `letterSpacing`).
- **Hierarquia visual clara.** Total do pedido é a informação mais importante da tela → sempre em `primaryContainer` com `displaySmall` ou `headlineMedium`.

### Componentes

- **TopAppBar**: cada tela tem uma. `CenterAlignedTopAppBar` na home, `TopAppBar` com `navigationIcon = ArrowBack` nas demais.
- **FAB**: `ExtendedFloatingActionButton` "Nova venda" apenas na home. Em telas internas, ações primárias vão no `BottomAppBar` ou rodapé fixo.
- **Bottom actions**: Cancelar (`OutlinedButton`) à esquerda, Salvar (`Button` preenchido) à direita. O preenchido ocupa mais flex que o outline (1.6 vs 1).
- **Adicionar item**: `ModalBottomSheet`, não nova tela nem dialog. Mostra subtotal calculado em tempo real.
- **Itens do pedido**: `Card` com `tonalElevation = 1.dp`, não `ListItem`, pra dar afford de "objeto editável".

### Inputs

- Todo `OutlinedTextField` define `keyboardOptions` apropriado:
  - Nome do cliente / produto → `KeyboardType.Text` + `capitalization = Words`
  - Quantidade → `KeyboardType.Number`
  - Valor unitário → `KeyboardType.Decimal` + `VisualTransformation` de moeda BRL
- Validação inline via `isError` + `supportingText`. Nunca validar só no submit.
- Botão "Salvar" começa desabilitado e habilita quando: cliente preenchido E pelo menos 1 item.

### Cores e tipografia

- Paleta seed: roxo `#6750A4` (gerada pelo Material Theme Builder). Substituir aqui se o time decidir outra cor.
- Tipografia: default do M3 (`Typography()`). Sem custom fonts no MVP.
- Espaçamento: múltiplos de 4dp. Padding padrão de tela: 16dp horizontal. Gap entre seções: 16dp. Gap interno: 8dp.

### Acessibilidade

- Alvos de toque ≥ 48dp (`Modifier.minimumInteractiveComponentSize()` quando custom).
- `contentDescription` obrigatório em todo `Icon` que não esteja acompanhado de label visível.
- Testar em modo escuro antes de considerar tela "pronta".
- Formatação de moeda via `NumberFormat.getCurrencyInstance(Locale("pt", "BR"))` — nunca string concat com "R$".

### Textos e strings

- **Todo texto visível na UI deve estar em `res/values/strings.xml`.** Nunca usar string literal hardcoded em Composable (ex: `Text("Salvar")` → usar `stringResource(R.string.salvar)`).
- Isso inclui: rótulos de campos, botões, títulos de tela, mensagens de erro, placeholders, content descriptions de ícones e textos de estado vazio.
- Nomes de chave em `snake_case` descritivos (`new_sale_save_button`, `home_total_sales_label`).

### O que NÃO fazer

- Não adicionar ticket médio, contagem de pedidos, gráficos ou métricas extras na home — o requisito pede só "total de vendas".
- Não usar `AlertDialog` pra adicionar item (usar `ModalBottomSheet`).
- Não usar `Snackbar` pra erro de validação (usar `supportingText` no campo).
- Não criar telas a mais do que: HomeScreen, NewSaleScreen, e opcionalmente OrderDetailScreen.

## Código

- Não adicionar comentários ao código.

## Dependências (libs)

- **Não adicionar bibliotecas novas sem avisar antes.** Antes de incluir qualquer dependência fora das já listadas em "Libs aprovadas", parar e perguntar — explicando o que a lib faz, por que ela é necessária, e se há alternativa nativa do Android/Compose.
- **Não substituir bibliotecas existentes sem avisar antes.** Trocar Room por SQLDelight, Navigation Compose por Voyager, ou qualquer swap equivalente exige aprovação prévia. Mesmo que a alternativa pareça "melhor", a decisão é do time.
- Se durante uma task surgir uma necessidade que só uma nova lib resolve bem, sugerir 1-2 opções e esperar a escolha — não decidir sozinho.
- **Toda lib adicionada deve ser declarada no catálogo de versões (`gradle/libs.versions.toml`).** Nunca adicionar dependências diretamente no `build.gradle.kts` com versão inline — sempre usar aliases do catálogo (`libs.androidx.room.runtime`, etc.).

### Libs aprovadas

- `androidx.compose.material3`
- `androidx.compose.material:material-icons-extended`
- `androidx.navigation:navigation-compose`
- `androidx.lifecycle:lifecycle-viewmodel-compose`
- `androidx.lifecycle:lifecycle-runtime-compose`
- `androidx.room:room-runtime` / `room-ktx` / `room-compiler` (via ksp)

Qualquer coisa fora desta lista → perguntar.

## Navegação

- `androidx.navigation:navigation-compose`.
- Rotas type-safe via `@Serializable` data classes (Navigation 2.8+).
- Cada destino mapeia para uma `*Screen` Composable; nada de Composables aninhados pegando `NavController` direto — passar callbacks de navegação de cima.
