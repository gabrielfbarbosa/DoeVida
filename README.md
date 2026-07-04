# 🩸 DoeVida

Aplicativo Android nativo que ajuda pessoas a doarem sangue com mais frequência: calcula quando você está apto a doar novamente, lembra você na hora certa e conecta você a hemocentros próximos.

## Por que este app existe

No Brasil, apenas cerca de 1,4% da população doa sangue regularmente — abaixo do ideal recomendado pela OMS. Um dos motivos é simples: as pessoas doam uma vez e **esquecem quando podem voltar**. O DoeVida resolve isso.

**Regras de intervalo entre doações (Ministério da Saúde):**

| Sexo | Intervalo mínimo | Máximo por ano |
|------|------------------|----------------|
| Masculino | 60 dias | 4 doações |
| Feminino | 90 dias | 3 doações |

## Funcionalidades (em desenvolvimento por fases)

- ⏳ Contagem regressiva para a próxima doação, baseada no seu histórico
- 📒 Histórico de doações com persistência local (offline-first)
- 🔔 Lembrete automático quando você voltar a estar apto
- 📍 Hemocentros próximos
- ☁️ Sincronização na nuvem e login

Veja o plano completo em [ROADMAP.md](ROADMAP.md).

## Stack técnica

| Camada | Tecnologia |
|--------|------------|
| Linguagem | Kotlin |
| UI | Jetpack Compose + Material 3 |
| Arquitetura | MVVM → Clean Architecture (evolução planejada) |
| Assincronismo | Coroutines + Flow |
| Persistência | Room |
| Injeção de dependência | Hilt |
| Rede | Retrofit |
| Backend | Firebase (Auth, Firestore, Crashlytics) |
| Testes | JUnit, MockK, Turbine, Compose UI Test |
| CI/CD | GitHub Actions |

## Como rodar

1. Clone o repositório
2. Abra no Android Studio (versão com suporte a AGP 9.2+)
3. Rode o app em um emulador ou dispositivo com Android 7.0+ (API 24)

```bash
./gradlew :app:assembleDebug   # build
./gradlew :app:testDebugUnitTest   # testes unitários
```

## Sobre o projeto

Projeto de portfólio desenvolvido por **Gabriel F. Barbosa**, evoluindo em fases incrementais — cada fase introduz uma competência do desenvolvimento Android moderno com decisões técnicas documentadas nos commits.
