# Roadmap — DoeVida

O projeto evolui em fases incrementais definidas pelo Gabriel. **Regra de ouro: nunca
avançar para a próxima fase sem confirmação explícita dele.** Ao fechar cada fase:
resumir o que foi feito, listar as competências de vaga demonstradas e pedir aprovação.

## Fases

| Fase | Status | Entrega | Competências demonstradas |
|------|--------|---------|---------------------------|
| **0 — Setup** | ✅ | Projeto Kotlin + Compose (minSdk 24 / target 37), estrutura inicial, CLAUDE.md + Skills, Git com GitFlow simplificado, primeiro push | Git/GitFlow, conventional commits, Gradle version catalog |
| **1 — MVP funcional** | ✅ | Tela única: formulário de cadastro do doador (nome, tipo sanguíneo, última doação) + lista do histórico local; persistência com Room; MVVM básico (ViewModel + State). Sem rede, sem Firebase | Compose (formulários, estado), Room, MVVM |
| **2 — Assíncrono + DI** | ✅ | Coroutines + Flow observando o Room reativamente; Hilt injetando Repository e ViewModel; comparação explícita com a Fase 1 | Coroutines/Flow, Hilt, Repository pattern |
| **3 — Backend e notificações** | 🚧 | Firebase (Auth simples, Firestore/RTDB, Cloud Messaging); cálculo de aptidão (homens 60 dias / mulheres 90) com notificação local via WorkManager; API externa via Retrofit (hemocentros — decidido: API de Dados Abertos do Ministério da Saúde/CNES, tipo de unidade 69) | Firebase, WorkManager, Retrofit, permissões de notificação |
| **4 — Arquitetura avançada e qualidade** | ⬜ | Clean Architecture (data/domain/presentation); modularização (`:core`, `:feature-cadastro`, `:feature-historico`, `:feature-hemocentros`); testes unitários (JUnit + Mockito) de ViewModels e UseCases; testes de UI (Compose Testing/Espresso) do fluxo principal | Clean Architecture, multi-módulo, testes |
| **5 — CI/CD e publicação** | ⬜ | GitHub Actions (lint + build + testes por push/PR); preparação para teste fechado na Play (assinatura, ícone, ficha da loja); revisão de CLAUDE.md e Skills | GitHub Actions, release engineering, Play Console |
| **6 — Polimento para portfólio** | ⬜ | README completo (problema, solução, stack, prints/gif, como rodar); revisão de código com olhar de recrutador/entrevistador | Comunicação técnica, code review |

## Fluxo de branches (GitFlow simplificado)

```
main      ← produção; recebe PR de develop ao fechar cada fase
develop   ← integração; recebe merge --no-ff das features
feature/* ← uma por funcionalidade, sempre a partir de develop
release/* ← preparação de versão (entra na Fase 5)
hotfix/*  ← correção urgente, a partir de main
```

Sem branch fixa de staging/QA — em Android, ambientes são build types/flavors e
faixas de teste do Google Play; QA automatizado roda no CI a cada PR.

## Por que essa ordem

- **Fase 1 mínima de propósito:** um esqueleto MVVM + Room compreensível de ponta a
  ponta, sem abstrações — a base de comparação para tudo que vem depois.
- **Fase 2 é uma refatoração consciente:** introduzir Flow e Hilt *depois* de sentir
  o código sem eles gera a resposta de entrevista "adotei X porque sofri com Y".
- **Regras de negócio chegam com testes (Fase 3):** o cálculo 60/90 dias nasce como
  Kotlin puro testado na JVM.
- **Clean Architecture e modularização só na Fase 4:** camadas e módulos antes de
  existir complexidade real seriam overengineering.
- **CI/CD na Fase 5:** com testes existindo desde antes, ligar o pipeline é barato —
  e ele protege as fases finais e os PRs `develop → main`.
