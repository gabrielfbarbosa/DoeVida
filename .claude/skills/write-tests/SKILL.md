---
name: write-tests
description: Convenções de testes do DoeVida — testes unitários (JUnit + Mockito) e de UI (Compose Testing/Espresso), nomenclatura given/when/then e o que é cobertura obrigatória. Usar SEMPRE que escrever ou revisar qualquer teste, e como checklist antes de fechar qualquer fase.
---

# Testes no DoeVida

## Onde ficam

- `app/src/test/` — unitários (JVM): domain, ViewModels, mapeamentos.
- `app/src/androidTest/` — instrumentados: DAOs do Room, telas Compose.

## Ferramentas

- **JUnit 4** como runner; **Mockito** (`mockito-kotlin`) para dublês.
- **kotlinx-coroutines-test** (`runTest` + `StandardTestDispatcher`) para corrotinas;
  **Turbine** para asserções sobre `Flow`.
- **Room in-memory** (`Room.inMemoryDatabaseBuilder`) para DAOs.
- **Compose Testing** (`createComposeRule` + `testTag`) para UI; Espresso onde Compose não alcança.

## Cobertura obrigatória

Consolidada na **Fase 4** (qualidade). Antes dela vale o mínimo inegociável:
**toda regra de negócio pura nasce com teste** (ex.: cálculo de aptidão, Fase 3).

1. **100% das regras de negócio do domain**, incluindo todos os casos de borda
   (ex.: exatamente 60/90 dias, limite anual atingido, histórico vazio).
2. **Toda transição de estado de ViewModel** (inicial → loading → sucesso/erro).
3. **Todo DAO** (queries; migrações quando existirem).
4. Fluxos críticos de UI com testes instrumentados (Fase 4+).

## Convenções de escrita

- Nome em backticks, legível como frase:
  `` fun `given male donor when 60 days passed then eligible`() ``
- Estrutura **given / when / then** com linha em branco entre os blocos.
- Um comportamento por teste; proibido `if`/loop dentro de teste.
- Mockar **apenas fronteiras** (repositórios, clock, APIs). Nunca mockar o que podemos
  instanciar de verdade (data classes, calculadoras puras) — teste com o objeto real.
- Datas: injetar `java.time.Clock` no código de produção para que cálculos de tempo
  sejam determinísticos nos testes (nunca `LocalDate.now()` solto).

## Como rodar

```bash
./gradlew :app:testDebugUnitTest          # unitários
./gradlew :app:connectedDebugAndroidTest  # instrumentados (requer device/emulador)
```
