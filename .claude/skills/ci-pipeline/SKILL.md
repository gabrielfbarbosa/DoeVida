---
name: ci-pipeline
description: Como configurar e manter o pipeline de GitHub Actions do DoeVida — lint, build e testes em PRs, cache do Gradle e política de segredos. Usar ao criar ou alterar qualquer arquivo em .github/workflows/ (previsto para a Fase 9, ou ajustes incrementais antes dela).
---

# CI/CD no DoeVida

## Workflow principal: `.github/workflows/ci.yml`

- **Triggers:** `pull_request` e `push` para `main`.
- **Jobs**, do mais barato ao mais caro (falhar rápido economiza minutos de CI):
  1. **lint** — `./gradlew lint` (+ `detekt`/`ktlint` quando entrarem, na Fase 9)
  2. **test** — `./gradlew :app:testDebugUnitTest`
  3. **build** — `./gradlew :app:assembleDebug`

## Setup padrão dos jobs

- `actions/checkout@v4`
- `actions/setup-java@v4` com distribution `temurin`, Java **21**
  (mesma major do JBR usado localmente — build reprodutível)
- `gradle/actions/setup-gradle@v4` (cache automático de dependências e wrapper)
- Em caso de falha: upload dos relatórios de teste/lint como artifacts
  (`actions/upload-artifact@v4`).

## Regras

- **Nunca commitar segredos:** keystore, `google-services.json`, tokens de API →
  sempre via GitHub Secrets, injetados no workflow.
- Workflow deve estar verde antes de merge em `main` (ativar branch protection
  quando o fluxo de PRs começar).
- Testes instrumentados em CI exigem emulador headless
  (`reactivecircus/android-emulator-runner`) — avaliar custo/benefício na Fase 9;
  até lá, instrumentados rodam localmente.
- Toda mudança de pipeline vai em commit isolado com type `ci:`.
