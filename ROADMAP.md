# Roadmap — DoeVida

O projeto evolui em fases incrementais. Cada fase entrega valor de produto **e** demonstra uma competência técnica, com seus próprios testes — testes não são uma fase separada, são parte da definição de pronto.

## Fases

| Fase | Status | Entrega | Competências |
|------|--------|---------|--------------|
| 0 — Fundações | 🚧 | Git, README, roadmap, dependências atualizadas | Git, conventional commits, version catalog |
| 1 — Domínio + Home | ⬜ | Regra de aptidão (60/90 dias) em Kotlin puro com testes; tela Home com contagem regressiva | Kotlin, Compose, MVVM, StateFlow, JUnit |
| 2 — Persistência | ⬜ | Registro e histórico de doações | Room, Hilt, Repository pattern, Flow |
| 3 — Navegação + Perfil | ⬜ | Navigation Compose, perfil (sexo, tipo sanguíneo), validação | Navigation, gerenciamento de estado |
| 4 — Lembretes | ⬜ | Notificação quando o usuário volta a estar apto | WorkManager, permissões (Android 13+) |
| 5 — Hemocentros | ⬜ | Busca de hemocentros próximos via API | Retrofit, Clean Architecture, MockK, Turbine |
| 6 — Firebase | ⬜ | Login, sync na nuvem, crash reporting | Firebase Auth, Firestore, Crashlytics |
| 7 — Testes de UI | ⬜ | Testes instrumentados das telas principais | Compose UI Test, Espresso |
| 8 — Modularização | ⬜ | Módulos `:core:*` e `:feature:*` | Multi-módulo, Gradle avançado |
| 9 — CI/CD | ⬜ | Build + lint + testes por PR; release com R8 | GitHub Actions, detekt/ktlint |

## Por que essa ordem

- **Domínio primeiro (Fase 1):** a regra de aptidão é Kotlin puro, testável sem Android. É o coração do app e o lugar mais barato para começar a testar.
- **Persistência antes de rede (Fase 2 vs 5):** o app é *offline-first* — ninguém precisa de internet para saber quando pode doar.
- **Clean Architecture só na Fase 5:** MVVM simples resolve até lá; camadas extras antes de existir complexidade real seria overengineering.
- **Modularização tarde (Fase 8):** modularizar cedo é custo sem benefício; modularizamos quando o monolito começar a doer (builds lentos, acoplamento entre features).
- **CI/CD por último (Fase 9):** mas cada fase mantém os testes verdes, então ligar o pipeline será trivial.
