---
name: git-commit
description: Padrão de Git do DoeVida — Conventional Commits em inglês, um commit por unidade lógica, branches locais por fase e a regra de que somente o Gabriel faz push. Usar em TODO commit, merge ou criação de branch neste repositório.
---

# Git no DoeVida

## Mensagens — Conventional Commits (em inglês)

```
<type>(<scope opcional>): <resumo imperativo, minúsculas, ≤ 72 caracteres>

Corpo opcional: explica O PORQUÊ da mudança (o diff já mostra o quê).

Co-Authored-By: Claude Fable 5 <noreply@anthropic.com>
```

Types permitidos: `feat`, `fix`, `refactor`, `test`, `docs`, `chore`, `build`, `ci`,
`style`, `perf`.

## Um commit = uma unidade lógica

- Nunca misturar feature + refactor + formatação no mesmo commit.
- Os testes de uma mudança entram **no mesmo commit** da mudança — todo commit deve
  buildar e passar os testes sozinho.
- Docs que registram uma decisão (CLAUDE.md, ROADMAP.md) entram no commit da decisão.

## Branches e fluxo de trabalho

- Branch local por fase: `phase-N/<slug>` (ex.: `phase-1/eligibility-home`).
- Ao concluir a fase: `git merge --no-ff` em `main`, preservando a história da fase.
- Antes de fechar a fase: `assembleDebug` + `testDebugUnitTest` verdes, obrigatório.

## Divisão de responsabilidades (regra fixa)

- **Claude:** cria branches locais, faz commits e merges locais.
- **Claude NUNCA executa `git push`, `git remote add` novo, nem cria releases/tags remotas.**
- **Gabriel:** cria o repositório no GitHub e faz o push, com revisão manual,
  ao final de cada fase.
