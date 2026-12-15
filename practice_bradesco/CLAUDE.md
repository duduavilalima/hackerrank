# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## O que é este projeto

Ambiente de **treino para provas no estilo HackerRank**: backend Java 17 / Spring Boot 4.2 (Maven) em
`backend/` e frontend Angular 22 (Vitest, zoneless) em `frontend/`. Cada questão (IDs `J01`–`J06`,
`E01`–`E08`, `S01`–`S04`, `D01`–`D07`, `F01`–`F04`) tem stubs que lançam
`UnsupportedOperationException("TODO: <ID>")` ou trazem `// TODO <ID>`, e testes que começam vermelhos.

- **Fonte de verdade** dos enunciados, contratos e critérios de aceite: `docs/hackerrank-pratica.md`
  (Parte 1). A Parte 2 é o prompt que gerou o boilerplate.
- Guia operacional, mapa questão → arquivo e tabela de progresso: `PRACTICE.md`.
- Respostas conceituais (J06, D05, D07, análise de E01–E08): `docs/respostas/<ID>.md`.

**Quem resolve as questões é o usuário.** Não implemente soluções, não coloque gabaritos no código
e não altere testes para "fazê-los passar", a menos que o usuário peça explicitamente. Os gabaritos
ficam apenas nos blocos `<details>` do documento. O pacote `com.example.hackerrank.example` é
código pré-existente, fora da prática.

## Comandos

Atalho (da raiz `practice_bradesco/`), mostra o tempo gasto:

```bash
./practice.sh J01            # uma questão (J0X, E0X, S0X, D0X, F0X)
./practice.sh S01 visible    # só os visíveis (ou: hidden)
./practice.sh all            # backend + frontend
```

Backend (`cd backend`):

```bash
./mvnw test                                                      # tudo
./mvnw test -Dtest='J01*' -Dsurefire.failIfNoSpecifiedTests=false # uma questão
./mvnw test -Dtest='SqlQuestionsTest*#D02*'                      # uma questão SQL (D01–D04)
./mvnw test -Dgroups=visible                                     # só visíveis (@Tag)
./mvnw spring-boot:run                                           # API em :8080
```

Frontend (`cd frontend`; no WSL, carregue o Node do nvm antes — o `npx` do PATH pode ser o do Windows):

```bash
npx ng test --watch=false --include src/app/practice --filter 'F01_'          # uma questão
npx ng test --watch=false --include src/app/practice --filter 'visible F01_'  # só visíveis
npx ng serve                                                                  # :4200/practice
```

`--filter` é uma regex sobre o nome completo `<suite> <visible|hidden> <teste>`. O
`proxy.conf.json` encaminha `/trades` e `/payments` para `localhost:8080`.

## Convenções de teste

- Nomes de teste começam com o ID (`J01_shouldBreakTiesByAccountName`); grupos `@Tag("visible"/"hidden")`
  no JUnit e `describe('visible'/'hidden')` no Vitest.
- Performance (J01, E0X): `assertTimeoutPreemptively` com `Random` de semente fixa.
- SQL (D01–D04): `SqlQuestionsTest` lê `backend/src/main/resources/db/questions/D0X.sql`, executa em
  H2 `MODE=Oracle` (seeds em `src/test/resources/db`) e compara **ordem das linhas** e colunas por
  posição (aliases livres). D05 aplica `db/D05_schema.sql` e checa UNIQUE, CHECK e FK sem cascade.
- D06 usa Testcontainers `mongo:7`; sem Docker a classe é pulada.
- F03: projeto zoneless → `vi.useFakeTimers()`/`vi.advanceTimersByTime()`, não `fakeAsync`/`tick`.
  Specs usam os helpers de `frontend/src/app/practice/testing.ts` (`byTestId`, `typeInto`, `TRADES`)
  e seletores `data-test-id`.

## Armadilhas da Trades/Payments API (S01–S04)

- DTOs são `record`s com `@JsonNaming` snake_case **só** na Trades API; Bean Validation faz parte do
  desafio (marcado `// TODO S01: validação`).
- S02 (ProblemDetail) é o estado final, mas S01 tem que continuar verde: manter `errors` como
  extensão no 400 e `message: "Trade not found"` no 404; definir `type` explicitamente (o Jackson
  omite `about:blank`).
- PUT/PATCH/DELETE estão declarados no controller apenas para o teste de 405 começar vermelho.
- S03 roda em contexto Spring isolado (property `practice.s03.isolated-context`). Não use
  `@DirtiesContext`: com `@JsonNaming`, o Jackson 3 reaproveita um `HandlerInstantiator` de contexto
  fechado e o POST passa a dar 500.
- S04: `PaymentService.count()` é usado pelos testes para detectar duplicatas.

## Frontend

`frontend/.claude/CLAUDE.md` traz as regras de estilo Angular (standalone sem `standalone: true`,
OnPush padrão, signals, `input()`/`output()`, `@if`/`@for`, Signal Forms, `inject()`, `@Service`,
acessibilidade AXE/WCAG AA).
