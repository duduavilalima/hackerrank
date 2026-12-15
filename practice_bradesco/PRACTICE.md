# Prática HackerRank

Os enunciados, contratos e critérios de aceite estão em
[`docs/hackerrank-pratica.md`](docs/hackerrank-pratica.md) (Parte 1). Cada questão já tem os
stubs, que lançam `UnsupportedOperationException("TODO: <ID>")` ou trazem um `// TODO <ID>`,
e os testes, que começam **vermelhos**. Implemente até ficar tudo verde.

Os testes vêm em dois grupos, como no HackerRank:

| Grupo | JUnit | Angular (Vitest) | Conteúdo |
|---|---|---|---|
| visíveis | `@Tag("visible")` | `describe('visible')` | casos simples do enunciado |
| ocultos | `@Tag("hidden")` | `describe('hidden')` | bordas, volume e performance |

O nome de cada teste começa com o ID da questão, por exemplo `J01_shouldBreakTiesByAccountName`.

## Onde fica cada questão

| Módulo | Código | Testes |
|---|---|---|
| J01–J05 | `backend/src/main/java/com/example/hackerrank/practice/core` | `…/src/test/…/practice/core/J0X*Test` |
| E01–E08 | `…/practice/ds` | `…/practice/ds/E0X*Test` |
| S01–S03 | `…/practice/api/trades/{controller,service,repository,dto,exception}` | `S01TradesApiTest`, `S02ProblemDetailTest`, `S03PaginationTest` |
| S04 | `…/practice/api/payments` | `S04IdempotencyTest` |
| D01–D04 | `backend/src/main/resources/db/questions/D0X.sql` | `SqlQuestionsTest` (seeds em `src/test/resources/db`) |
| D05 | `backend/src/main/resources/db/D05_schema.sql` + `docs/respostas/D05.md` | `D05SchemaTest` |
| D06 | `…/practice/db/mongo/MongoOrderAggregations` | `D06AggregationTest` (Testcontainers `mongo:7`) |
| F01–F04 | `frontend/src/app/practice/` | `*.spec.ts` ao lado de cada componente |
| J06, D07 | `docs/respostas/J06.md`, `docs/respostas/D07.md` | conceituais, sem teste |
| E01–E08 (análise) | `docs/respostas/E0X.md` | conceituais, sem teste |

## Como rodar

### Atalho: `practice.sh`

```bash
./practice.sh J01            # uma questão, com o tempo gasto no final
./practice.sh S01 visible    # só os visíveis
./practice.sh F03 hidden     # só os ocultos
./practice.sh all            # tudo (backend + frontend)
./practice.sh all visible    # todos os visíveis
```

### Backend (Maven)

```bash
cd backend
./mvnw test                                          # tudo (prática + testes pré-existentes)
./mvnw test -Dtest='J01*'                            # uma questão (J0X, E0X, S0X, D05, D06)
./mvnw test -Dtest='SqlQuestionsTest*#D02*'          # uma questão SQL (D01–D04)
./mvnw test -Dtest='J01*' -Dgroups=visible           # só os visíveis de uma questão
./mvnw test -Dgroups=visible                         # todos os visíveis
./mvnw test -Dgroups=hidden                          # todos os ocultos
```

> Com `-Dtest` filtrando uma só questão, acrescente `-Dsurefire.failIfNoSpecifiedTests=false`
> caso o Maven reclame que nenhum teste casou o padrão.

### Frontend (Angular 22 + Vitest)

```bash
cd frontend
npx ng test --watch=false                                           # tudo
npx ng test --watch=false --include src/app/practice --filter 'F01_'          # uma questão
npx ng test --watch=false --include src/app/practice --filter 'visible F01_'  # só os visíveis da F01
npx ng test --watch=false --include src/app/practice --filter 'visible '      # todos os visíveis
npx ng test --include src/app/practice/trade-search                 # modo watch numa pasta
```

`--filter` é uma regex aplicada ao nome completo (`<suite> <visible|hidden> <teste>`).

### Rodando contra o backend real

```bash
cd backend && ./mvnw spring-boot:run      # http://localhost:8080
cd frontend && npx ng serve               # http://localhost:4200/practice
```

O `frontend/proxy.conf.json` encaminha `/trades` e `/payments` para `localhost:8080`.

## Notas e convenções

- **Nada de gabarito no código.** Os gabaritos ficam só nos `<details>` do documento.
- **S01 × S02.** Os testes de S02 descrevem o estado final, com ProblemDetail. Para os de S01
  continuarem verdes depois da refatoração, mantenha `errors` como extensão no 400 e
  `message: "Trade not found"` como extensão no 404. A chave do erro de `user_id` pode ser
  `user_id` ou `userId`. Em S02, defina `type` explicitamente: o Jackson omite o padrão
  `about:blank`.
- **405 (S01).** O controller declara PUT/PATCH/DELETE só para o teste começar vermelho. Sem
  esses mappings, o próprio Spring já responderia 405.
- **S03.** O contexto Spring é exclusivo da classe (property `practice.s03.isolated-context`).
  Não use `@DirtiesContext`: com `@JsonNaming`, o Jackson 3 reaproveita o `HandlerInstantiator`
  de um contexto já fechado e o POST passa a dar 500.
- **S04.** `PaymentService.count()` é usado pelos testes para detectar registros duplicados.
- **SQL.** H2 em memória com `MODE=Oracle`. A comparação inclui a ordem das linhas e usa a
  posição das colunas (os aliases são livres). Para validar no dialeto real, veja o Javadoc de
  `SqlQuestionsTest` e as dependências comentadas no `pom.xml` (Oracle Free ou PostgreSQL via
  Testcontainers).
- **D05.** Nomes obrigatórios: `students(id, name)`, `courses(id, name)` e
  `enrollments(student_id, course_id, grade, enrolled_at)`.
- **D06.** O SKU considera todos os status e ordena por quantidade decrescente e depois por
  `sku`. Sem Docker, a classe é pulada sem quebrar o build.
- **F03.** O projeto é zoneless (sem `zone.js`), então os testes usam `vi.useFakeTimers()` e
  `vi.advanceTimersByTime()` no lugar de `fakeAsync`/`tick`.
- **E0X.** Os testes de performance usam `assertTimeoutPreemptively` com `Random` de semente
  fixa. Os limites (1–2 s) folgam bastante para soluções na complexidade-alvo e reprovam a força
  bruta.

## Progresso

| ID | Status | Tempo gasto |
|---|---|---|
| J01 | | |
| J02 | | |
| J03 | | |
| J04 | | |
| J05 | | |
| J06 | | |
| S01 | | |
| S02 | | |
| S03 | | |
| S04 | | |
| D01 | | |
| D02 | | |
| D03 | | |
| D04 | | |
| D05 | | |
| D06 | | |
| D07 | | |
| F01 | | |
| F02 | | |
| F03 | | |
| F04 | | |
| E01 | | |
| E02 | | |
| E03 | | |
| E04 | | |
| E05 | | |
| E06 | | |
| E07 | | |
| E08 | | |
