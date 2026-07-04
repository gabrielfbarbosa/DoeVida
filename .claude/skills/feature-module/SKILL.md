---
name: feature-module
description: Como criar uma nova feature/tela no DoeVida seguindo a arquitetura do projeto — camadas presentation/domain/data, nomenclatura de pacotes e classes, onde colocar ViewModel, UseCase e Repository. Usar SEMPRE que for criar uma feature nova, uma tela nova, ou mover código entre camadas — sem que o Gabriel precise reexplicar o padrão.
---

# Criar feature no DoeVida

## Estrutura de pacotes (single-module até a Fase 4)

```
br.com.doevida/
├── domain/
│   ├── model/        # Entidades de negócio: data classes puras e imutáveis
│   └── <área>/       # Regras de negócio e use cases (ex.: donation/)
├── data/
│   ├── local/        # Room: entities, DAOs, database
│   ├── remote/       # Retrofit: services, DTOs
│   └── repository/   # Implementações de repositório
└── ui/
    └── <feature>/    # HomeScreen.kt, HomeViewModel.kt, HomeUiState.kt
```

## Regras por camada

- **domain** — Kotlin puro. Proibido importar `android.*`/`androidx.*`. Contém regras de
  negócio, modelos e (a partir da Fase 2) as *interfaces* de repositório.
- **data** — implementa as interfaces do domain. Sempre mapeia DTO/Entity → modelo de
  domínio; Entity do Room e DTO do Retrofit nunca chegam à UI.
- **ui (presentation)** — Compose + ViewModel. O ViewModel expõe um único
  `StateFlow<XxxUiState>`; a tela apenas coleta estado e emite eventos para o ViewModel.

## Direção de dependência

`ui → domain ← data`. A UI nunca acessa `data` diretamente.
Até a Fase 3, o ViewModel pode chamar o Repository direto (MVVM simples).
A partir da Fase 4 (Clean Architecture), a chamada passa por UseCase.

## Nomenclatura

| Elemento | Padrão | Exemplo |
|----------|--------|---------|
| Tela (composable) | `XxxScreen` — stateless, recebe UiState + callbacks | `HomeScreen` |
| Estado | `XxxUiState` — data class imutável com defaults | `HomeUiState` |
| ViewModel | `XxxViewModel` — um por tela | `HomeViewModel` |
| Use case (Fase 4+) | `VerbNounUseCase` com `operator fun invoke()` | `GetNextDonationDateUseCase` |
| Repositório | interface `XxxRepository` (domain) / `XxxRepositoryImpl` (data) | `DonationRepository` |

## Checklist ao criar uma feature

1. Modelo/regra de negócio no `domain` — com teste unitário (skill `write-tests`)
2. DAO/Repository no `data`, se a feature precisar de dados — com teste
3. `UiState` + `ViewModel` — com teste das transições de estado
4. `XxxScreen` composable stateless + `@Preview`
5. Fiação: rota no NavHost (quando houver múltiplas telas) e binding no Hilt (Fase 2+)
6. Strings de UI em `strings.xml` (pt-BR), nunca hardcoded
