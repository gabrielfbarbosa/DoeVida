# CLAUDE.md — DoeVida

> **Documento vivo.** Deve ser atualizado sempre que tomarmos uma nova decisão de
> arquitetura ou mudarmos uma convenção — no mesmo commit da decisão. Nunca deixe
> este arquivo defasado em relação ao código.

## Why — por que este projeto existe

- **Impacto social:** lembrar doadores de sangue quando estão aptos a doar novamente
  (regras do Ministério da Saúde: homens 60 dias / máx. 4x ano; mulheres 90 dias / máx. 3x ano)
  e conectá-los a hemocentros próximos.
- **Portfólio técnico:** demonstrar as competências exigidas no mercado Android brasileiro
  (Júnior → Pleno → Sênior).
- **Público-alvo do código:** Gabriel — estudante de Android que revisa e aprende com cada
  mudança. Todo código deve ser explicável em entrevista técnica; clareza > esperteza.

## What — o que estamos construindo

**Stack:** Kotlin · Jetpack Compose + Material 3 · MVVM (→ Clean Architecture na Fase 4)
· Coroutines/Flow · Room · Hilt · Retrofit · Firebase · JUnit/Mockito/Compose UI Test
· GitHub Actions.

**Estrutura de pastas** (single-module até a Fase 4; pacote raiz `br.com.doevida`):

```
br.com.doevida/
├── ui/theme/        # Tema Material 3 (gerado pelo template)
├── ui/<feature>/    # Telas Compose + ViewModels, uma pasta por feature
├── data/            # Room (Fase 1) · repositórios e Retrofit (Fases 2–3)
└── domain/          # Regras de negócio puras (Fase 3) · camada formal na Fase 4
```

**Fases de evolução:** ver [ROADMAP.md](ROADMAP.md). Resumo: 0 setup · 1 MVP com
Room+MVVM · 2 Coroutines/Flow+Hilt · 3 Firebase+WorkManager+Retrofit · 4 Clean
Architecture+modularização+testes · 5 CI/CD+publicação · 6 polimento para portfólio.

## How — como trabalhamos

**Convenções de código**
- Código, nomes e commits em **inglês**; textos de UI em **pt-BR** via `strings.xml`.
- Comentários somente quando o código não se explica sozinho — e então explicando
  **o porquê** da escolha técnica, nunca o quê.
- `domain/` não pode importar `android.*`/`androidx.*` (testável na JVM pura).

**Git — GitFlow simplificado** (detalhes na skill `git-commit`)
- Conventional Commits em inglês; um commit por unidade lógica de mudança.
- `main` = produção (proibido commit direto) · `develop` = integração ·
  `feature/<slug>` nasce de `develop` e volta com merge `--no-ff` ·
  `release/*` e `hotfix/*` entram na Fase 5.
- Sem branch fixa de staging/QA: ambientes são build types/flavors + faixas de
  teste do Google Play; QA automatizado roda no CI a cada PR.
- **Claude nunca executa `git push`.** Gabriel faz push, abre o PR `develop → main`
  ao fechar cada fase e administra o repositório no GitHub.

**Build e testes**
```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew :app:assembleDebug              # build debug
./gradlew :app:testDebugUnitTest          # testes unitários (JVM)
./gradlew :app:connectedDebugAndroidTest  # testes instrumentados (requer device/emulador)
```

**Regras de processo**
1. **Nunca avançar para a próxima fase sem confirmação explícita do Gabriel.**
   Ao fechar uma fase: resumir o que foi feito, listar as competências de vaga
   demonstradas e perguntar se pode seguir.
2. Regras de negócio puras nascem com teste (ex.: cálculo de aptidão, Fase 3);
   a cobertura formal (ViewModels, UseCases, UI) é consolidada na Fase 4 (skill `write-tests`).
3. Pedido de nova feature ⇒ aplicar automaticamente a skill `feature-module`.
4. Mudança em pipeline/workflow ⇒ aplicar a skill `ci-pipeline`.
5. Nova decisão de arquitetura ⇒ atualizar este arquivo (e o ROADMAP.md se afetar fases).
6. Evitar trabalhar com sync/refactor do Android Studio em paralelo às sessões do Claude
   (já causou divergência de leitura no catálogo de versões na Fase 0).
