---
name: git-commit
description: Padrão de Git do DoeVida — Conventional Commits em inglês, um commit por unidade lógica, fluxo GitFlow simplificado (main/develop/feature) e a regra de que somente o Gabriel faz push. Usar em TODO commit, merge ou criação de branch neste repositório.
---

# Git no DoeVida

## Mensagens — Conventional Commits (em inglês)

```
<type>(<scope opcional>): <resumo imperativo, minúsculas, ≤ 72 caracteres>

Corpo opcional: explica O PORQUÊ da mudança (o diff já mostra o quê).
```

Types permitidos: `feat`, `fix`, `refactor`, `test`, `docs`, `chore`, `build`, `ci`,
`style`, `perf`.

## Um commit = uma unidade lógica

- Nunca misturar feature + refactor + formatação no mesmo commit.
- Os testes de uma mudança entram **no mesmo commit** da mudança — todo commit deve
  buildar e passar os testes sozinho.
- Docs que registram uma decisão (CLAUDE.md, ROADMAP.md) entram no commit da decisão.

## Branches — GitFlow simplificado

| Branch | Papel | Recebe merge de |
|--------|-------|-----------------|
| `main` | **Produção** — sempre estável e publicável | `develop` (fim de fase, via PR) e `hotfix/*` |
| `develop` | **Integração** — acumula o trabalho da fase em andamento | `feature/*` |
| `feature/<slug>` | Uma funcionalidade (ex.: `feature/donor-registration`) | — |
| `release/x.y.z` | Preparação de versão — entra na Fase 5 (publicação) | `develop` |
| `hotfix/<slug>` | Correção urgente em produção — nasce de `main` | — |

- `feature/*` sempre nasce de `develop`; volta para `develop` com `git merge --no-ff`.
- Commit direto em `main` é proibido a partir de agora.
- **Não usamos branch fixa de staging/QA**: em Android, ambientes são build
  types/flavors + faixas de teste do Google Play (interno/fechado/aberto), e o QA
  automatizado roda no CI a cada PR. Branch de ambiente de longa duração é
  considerado anti-pattern hoje (divergência e merges dolorosos).
- Antes de qualquer merge: `assembleDebug` + `testDebugUnitTest` verdes, obrigatório.

## Divisão de responsabilidades (regra fixa)

- **Claude:** cria branches locais `feature/*`, faz commits e merges locais em `develop`.
- **Claude NUNCA executa `git push`, não cria remotes, tags remotas nem releases.**
- **Gabriel:** faz push quando decidir, abre o PR `develop → main` ao fechar cada fase
  e administra o repositório no GitHub (default branch, proteções).
