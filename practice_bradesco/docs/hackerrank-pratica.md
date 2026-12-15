# Prática HackerRank — Questões e Prompt de Boilerplate

Projeto de estudo com **backend Java/Spring Boot** e **frontend Angular** para treinar questões no estilo HackerRank.

O documento tem duas partes:

1. **Catálogo de questões**: enunciado, contrato e critérios de aceite de cada questão. O gabarito fica escondido, para você consultar só depois de implementar.
2. **Prompt para o Claude Code**: gera o boilerplate. Cada questão ganha stubs vazios e testes já escritos que falham, imitando o formato da plataforma: você implementa até ficar tudo verde.

---

## Parte 1 — Catálogo de questões

Convenções:
- **ID**: usado em nomes de pacotes, arquivos e testes (ex.: `J01`).
- **Tempo sugerido**: referência de prova real.
- **Critérios de aceite**: viram casos de teste, visíveis e "ocultos".

### Módulo 1 — Java (core)

#### J01 — Top N contas por valor movimentado (Coleções/Streams) · 15 min
Dada uma `List<Transaction>` com `record Transaction(String account, BigDecimal amount)`, retorne as `n` contas com maior total movimentado, em ordem decrescente de total.

Assinatura:
```java
public static List<String> topAccounts(List<Transaction> txs, int n)
```
Critérios de aceite:
- Em empate de total, ordenar pelo nome da conta em ordem crescente.
- Lista vazia retorna lista vazia.
- `n` maior que o número de contas retorna todas.
- Valores negativos (estornos) entram na soma.
- Precisa rodar com 10⁵ transações em menos de 1 s.

<details><summary>Gabarito</summary>

```java
return txs.stream()
    .collect(Collectors.groupingBy(Transaction::account,
             Collectors.reducing(BigDecimal.ZERO, Transaction::amount, BigDecimal::add)))
    .entrySet().stream()
    .sorted(Map.Entry.<String, BigDecimal>comparingByValue().reversed()
            .thenComparing(Map.Entry.comparingByKey()))
    .limit(n)
    .map(Map.Entry::getKey)
    .toList();
```
</details>

#### J02 — Folha de pagamento polimórfica (Orientação a objetos) · 20 min
Crie a classe abstrata `Employee` com `name` e o método abstrato `BigDecimal calculateSalary()`. As subclasses são:
- `Manager`: `baseSalary + bonus`
- `Developer`: `hoursWorked × hourlyRate`
- `Intern`: salário fixo, com teto de 2000.00 (se informado acima disso, usar 2000.00)

Implemente `Payroll.total(List<Employee>)` e `Payroll.byType(List<Employee>)`. Este último retorna `Map<String, BigDecimal>` com o nome simples da classe como chave.

Critérios de aceite:
- Campos privados e imutáveis.
- Valores negativos no construtor lançam `IllegalArgumentException`.
- Arredondamento `HALF_EVEN` com 2 casas.
- Lista vazia retorna `0.00`.

#### J03 — Calculadora com exceções (Tratamento de exceções) · 10 min
Implemente `long power(int n, int p) throws Exception`:
- `n < 0` ou `p < 0` → `Exception("n or p should not be negative.")`
- `n == 0 && p == 0` → `Exception("n and p should not be zero.")`
- Caso contrário, retorna nᵖ.

Extra: crie `InvalidPowerArgumentException extends RuntimeException` e a versão `powerStrict`, que usa essa exceção.

Critérios de aceite:
- As mensagens são comparadas caractere a caractere.
- `power(0, 5) == 0` e `power(5, 0) == 1`.

<details><summary>Gabarito</summary>

```java
if (n < 0 || p < 0) throw new Exception("n or p should not be negative.");
if (n == 0 && p == 0) throw new Exception("n and p should not be zero.");
long r = 1; for (int i = 0; i < p; i++) r *= n; return r;
```
</details>

#### J04 — Contador thread-safe (Concorrência) · 10 min
A classe `UnsafeCounter`, com `int count` e `increment()` fazendo `count++`, já vem pronta e quebrada. Implemente `SafeCounter` com a mesma interface `Counter`, de duas formas: `SynchronizedCounter` e `AtomicCounter`.

Critérios de aceite:
- Com 8 threads × 10.000 incrementos, `SafeCounter.get() == 80000`, testado 20 vezes seguidas.
- Um teste documenta que `UnsafeCounter` *pode* falhar. Ele fica marcado `@Disabled` com explicação.

#### J05 — Processamento paralelo com limite de threads (Concorrência) · 20 min
Dada uma `List<String>` de "tarefas" e uma função `Function<String, Integer> worker`, que simula uma chamada lenta, retorne a soma dos resultados usando **no máximo 4 threads**.

Assinatura:
```java
public static int processAll(List<String> tasks, Function<String, Integer> worker)
```
Critérios de aceite:
- Nunca mais que 4 execuções simultâneas (o teste mede isso com um `AtomicInteger` de concorrência máxima).
- Se algum worker lançar exceção, `processAll` lança `TaskProcessingException` com a causa original.
- O executor é sempre encerrado (`shutdown`) no `finally`.
- 20 tarefas de 100 ms cada terminam em menos de 1 s.

#### J06 — Quiz conceitual de concorrência (múltipla escolha)
Responda em `docs/respostas/J06.md`:
1. Qual a diferença entre `HashMap` e `ConcurrentHashMap` sob escrita concorrente?
2. O que `volatile` garante e o que **não** garante?
3. Dê um exemplo mínimo de deadlock e duas formas de evitá-lo.
4. `parallelStream()` em uma API web: quando é má ideia?

---

### Módulo 2 — Spring Boot e APIs REST (formato projeto)

#### S01 — Trades API · 45 min
Recurso `Trade`, com persistência em memória ou H2 via JPA:
```json
{ "id": 1, "type": "buy", "user_id": 23, "symbol": "ABX", "shares": 30, "price": 134, "timestamp": 1531522701000 }
```

| Método | Path | Sucesso | Erros |
|---|---|---|---|
| POST | `/trades` | 201 + corpo criado | 400 se a validação falhar |
| GET | `/trades` | 200, lista ordenada por `id` asc | — |
| GET | `/trades?type=buy&user_id=23` | 200, lista filtrada (filtros opcionais e combináveis) | — |
| GET | `/trades/{id}` | 200 | 404 |
| PUT/PATCH/DELETE | `/trades/{id}` | — | 405 sempre |

Validação (gera 400):
- `type` ∈ {`buy`, `sell`}
- `shares` entre 1 e 100
- `price > 0`
- `symbol` não vazio
- `user_id` obrigatório

Critérios de aceite:
- O JSON usa **snake_case** (`user_id`).
- O `id` é gerado pelo servidor e ignorado se vier no POST.
- Corpo de erro 400 no formato `{ "errors": { "campo": "mensagem" } }`.
- 404 com corpo `{ "message": "Trade not found" }`.

#### S02 — Tratamento global de erros e Problem Details · 20 min
Refatore S01 para retornar erros no padrão **RFC 9457 (ProblemDetail)**, usando `@RestControllerAdvice`.

Critérios de aceite:
- Erros de validação → 400 com `type`, `title`, `status`, `detail` e a extensão `errors`.
- Recurso inexistente → 404.
- JSON malformado → 400 com `title = "Malformed request"`.
- Exceção inesperada → 500, sem stack trace no corpo.

#### S03 — Paginação e ordenação · 20 min
`GET /trades/page?page=0&size=10&sort=price,desc` retorna `{ content, page, size, totalElements, totalPages }`.

Critérios de aceite:
- `size` máximo 50; acima disso, 400.
- `sort` só aceita `id`, `price` ou `timestamp`; outro campo dá 400.

#### S04 — Idempotência no POST · 25 min
`POST /payments` com o header `Idempotency-Key`.

Critérios de aceite:
- Mesma chave e mesmo corpo → mesma resposta, com 201 na primeira e 200 nas repetições, sem duplicar o registro.
- Mesma chave com corpo diferente → 422.
- Header ausente → 400.

---

### Módulo 3 — Bancos de dados

Schema de apoio (seed gerado pelo boilerplate): `departments`, `employees`, `customers`, `orders`, `students`, `courses` e `enrollments`.

#### D01 — Segundo maior salário por departamento (SQL) · 10 min
Retorne `department_id, name, salary` dos funcionários com o **segundo maior salário distinto** de cada departamento, ordenado por `department_id, name`.

Critérios de aceite:
- Empates entram todos.
- Departamento com um único salário distinto não aparece.

<details><summary>Gabarito</summary>

```sql
SELECT department_id, name, salary FROM (
  SELECT e.*, DENSE_RANK() OVER (PARTITION BY department_id ORDER BY salary DESC) rk
  FROM employees e) t
WHERE rk = 2 ORDER BY department_id, name;
```
</details>

#### D02 — Clientes recorrentes (SQL: JOIN + HAVING) · 10 min
Liste `id, name, qtd, total` dos clientes com **mais de 3 pedidos em 2025**, ordenado por `total` decrescente e depois `id`.

#### D03 — Clientes sem pedidos (SQL: LEFT JOIN) · 5 min
Liste os clientes que nunca fizeram pedido, ordenados por `name`.

#### D04 — Relatório com CASE (SQL) · 10 min
Para cada pedido, classifique em `LOW` (< 100), `MEDIUM` (100–999.99) ou `HIGH` (≥ 1000). Retorne a contagem por classe, na ordem LOW, MEDIUM, HIGH.

#### D05 — Modelagem: matrículas · 15 min
Escreva o DDL (em `db/D05_schema.sql`) para alunos, cursos e matrículas com nota e data, respeitando:
- Um aluno não pode se matricular duas vezes no mesmo curso.
- A nota vai de 0 a 10 e pode ser nula enquanto o curso estiver em andamento.
- Apagar um curso com matrículas deve falhar.

Responda também em `docs/respostas/D05.md`: em que forma normal está o modelo e quando você desnormalizaria.

#### D06 — MongoDB: pipeline de agregação · 15 min
Coleção `orders` com `{ customerId, status, amount, items: [{ sku, qty }] }`.
1. Top 5 clientes por valor pago (`status: "PAID"`).
2. Quantidade total vendida por `sku`, usando `$unwind`.

Implemente os dois com `MongoTemplate`/`Aggregation` no Spring Data MongoDB.

#### D07 — MongoDB: embutir ou referenciar (conceitual)
Em `docs/respostas/D07.md`, justifique a modelagem de: itens do pedido, endereço do cliente, comentários de um post viral e catálogo de produtos compartilhado entre pedidos.

---

### Módulo 4 — Front-end Angular/TypeScript

Os componentes consomem a API do Módulo 2. Os `data-test-id` são obrigatórios, porque os testes dependem deles.

#### F01 — Lista de trades com filtro · 30 min
O componente `TradeListComponent` busca `GET /trades` via `TradeService`.

Critérios de aceite:
- Input `data-test-id="search"` filtra por `symbol`, sem diferenciar maiúsculas e minúsculas.
- Cada item tem `data-test-id="trade-item"`.
- Lista vazia mostra `data-test-id="no-results"` com o texto `No results`.
- Enquanto carrega, mostra `data-test-id="loading"`.
- Em erro HTTP, mostra `data-test-id="error"`.

#### F02 — Formulário reativo de novo trade · 30 min
`TradeFormComponent` com `FormGroup` e os mesmos campos e validações do S01.

Critérios de aceite:
- O botão `data-test-id="submit"` fica desabilitado enquanto o formulário for inválido.
- Cada campo inválido e tocado mostra `data-test-id="error-<campo>"`.
- No 201, emite `@Output() created` com o trade e limpa o formulário.
- No 400, mostra as mensagens vindas do backend.

#### F03 — Busca com debounce (RxJS) · 20 min
Input de busca que chama `GET /trades?symbol=` com `debounceTime(300)`, `distinctUntilChanged` e `switchMap`.

Critérios de aceite:
- Digitar rápido "A", "AB" e "ABX" dispara uma única requisição (o teste usa `fakeAsync`).
- Uma requisição anterior em voo é cancelada.

#### F04 — Comunicação entre componentes · 15 min
O `TradeDetailComponent` recebe `@Input() trade` e emite `@Output() close`. O componente pai exibe o detalhe ao clicar num item da lista.

---

### Módulo 5 — Estruturas de dados e complexidade

Cada questão exige complexidade-alvo. Os testes "ocultos" usam entradas grandes com timeout.

| ID | Questão | Assinatura | Complexidade-alvo |
|---|---|---|---|
| E01 | Two Sum: índices de dois números que somam `target` | `int[] twoSum(int[] a, int target)` | O(n) |
| E02 | Balanced Brackets: `()[]{}` balanceados? Retorna `"YES"`/`"NO"` | `String isBalanced(String s)` | O(n) |
| E03 | Ordenar strings por frequência desc e depois alfabética | `List<String> sortByFrequency(List<String> words)` | O(n log n) |
| E04 | Primeira posição com `a[i] >= x` em array ordenado (`a.length` se não houver) | `int lowerBound(int[] a, int x)` | O(log n) |
| E05 | Maior substring sem caracteres repetidos | `int longestUniqueSubstring(String s)` | O(n) |
| E06 | K elementos mais frequentes | `List<Integer> topKFrequent(int[] a, int k)` | O(n log k) |
| E07 | Merge de intervalos sobrepostos | `int[][] mergeIntervals(int[][] intervals)` | O(n log n) |
| E08 | Cache LRU com `get`/`put` | `class LRUCache(int capacity)` | O(1) por operação |

Casos de borda obrigatórios em todas: entrada vazia, um elemento, duplicados, negativos e valores extremos (`Integer.MAX_VALUE`, overflow).

Para cada questão, responda também em `docs/respostas/E0X.md`: a complexidade de tempo e espaço da sua solução e por que a força bruta não passaria.

---

## Parte 2 — Prompt para o Claude Code

Cole o texto abaixo no Claude Code a partir da raiz do projeto, com este arquivo salvo como `docs/hackerrank-pratica.md`.

````markdown
# Tarefa: gerar o boilerplate de prática HackerRank

## Contexto
Este repositório tem um backend Java/Spring Boot e um frontend Angular. O arquivo
`docs/hackerrank-pratica.md` (Parte 1) é a **fonte de verdade** das questões: IDs,
assinaturas, contratos e critérios de aceite.

Objetivo: criar a estrutura em que **eu** vou implementar as soluções. Você cria
os stubs e os testes. Você **NÃO implementa as soluções**.

## Antes de começar
1. Inspecione o projeto existente: estrutura de pastas, `pom.xml`/`build.gradle`,
   versões de Java, Spring Boot e Angular, pacote base e configuração de testes.
   Adapte-se ao que existe e não recrie o projeto.
2. Apresente um plano curto com a árvore de diretórios que vai criar, as
   dependências que vai adicionar e as dúvidas que tiver. **Espere minha
   aprovação antes de escrever arquivos.**

## Regras gerais
- Não implemente nenhuma solução. Os corpos dos métodos lançam
  `UnsupportedOperationException("TODO: <ID>")`. Endpoints e componentes ficam
  com a estrutura mínima para compilar.
- Gabaritos ficam fora do código.
- Cada critério de aceite da Parte 1 vira **pelo menos um teste**. O nome do
  teste referencia o ID, por exemplo `J01_shouldBreakTiesByAccountName`.
- Separe os testes em dois grupos, imitando o HackerRank:
  - **visíveis**: casos simples, com `@Tag("visible")` no JUnit e um `describe('visible')` no Angular;
  - **ocultos**: bordas, volume e performance, com `@Tag("hidden")` e `describe('hidden')`.
- Todo o código deve compilar e todos os testes devem **falhar** (vermelho) no
  estado inicial. Nenhum teste pode falhar por erro de compilação.
- Comentários e Javadoc dos stubs em português, com o enunciado resumido e um
  link para a seção correspondente do `docs/hackerrank-pratica.md`.

## Backend (Java)
- Use o pacote base existente e crie um subpacote `practice` com um pacote por módulo:
  - `practice.core` → J01–J05 (uma classe por questão, ex.: `J01TopAccounts`);
  - `practice.ds` → E01–E08;
  - `practice.api.trades` → S01–S03, organizado em `controller`, `service`,
    `repository`, `dto` e `exception`;
  - `practice.api.payments` → S04;
  - `practice.db.mongo` → D06.
- S01–S04: crie os DTOs como `record`s com os campos do contrato, mas **sem** as
  anotações de Bean Validation, porque a validação faz parte do desafio. Marque
  `// TODO S01: validação`. Controllers com os mappings declarados e corpo
  `TODO`. Configure o Jackson para snake_case **apenas** nos DTOs da Trades API
  (`@JsonNaming`).
- Testes de API: use `@SpringBootTest` + `MockMvc`, cobrindo status, corpo, headers
  e o 405.
- Testes de performance (J01, E01–E08): use `assertTimeoutPreemptively`, com entradas
  geradas por um `Random` de semente fixa.
- J04/J05: forneça `UnsafeCounter` e a interface `Counter` prontos, porque fazem
  parte do enunciado. Os testes de concorrência medem a concorrência máxima com
  `AtomicInteger`.

## SQL (D01–D05)
- Crie `src/test/resources/db/schema.sql` e `data.sql` com o schema de apoio e
  seeds pensados para exercitar empates, departamentos com um único salário,
  clientes sem pedidos e as fronteiras de 2025 e dos valores do D04.
- Cada questão SQL é um arquivo `src/main/resources/db/questions/D0X.sql` que
  começa vazio, com só o enunciado em comentário.
- O teste `SqlQuestionsTest` lê o arquivo, executa com `JdbcTemplate` e compara
  com o resultado esperado, **incluindo a ordem**.
- Banco: H2 com `MODE=Oracle`. Deixe comentada uma configuração alternativa com
  Testcontainers (Oracle Free ou PostgreSQL), para eu validar no dialeto real.
- D05: o teste aplica `db/D05_schema.sql` num schema isolado e verifica as
  restrições: UNIQUE, CHECK da nota e FK sem cascade.

## MongoDB (D06)
- Spring Data MongoDB, testado com Testcontainers (`mongo:7`). Se não houver Docker,
  o teste deve ser pulado com `@EnabledIf`/`assumeTrue`, sem falhar o build.
- Seed com dados que tenham itens repetidos entre pedidos e status variados.

## Frontend (Angular)
- Detecte a versão e siga o estilo do projeto. Se for Angular 17+, use componentes
  standalone e a sintaxe `@if`/`@for`.
- Crie `src/app/practice/` com `trade.model.ts`, `trade.service.ts` (métodos
  declarados, corpo `TODO`) e os componentes F01–F04 com template mínimo contendo
  os `data-test-id` exigidos.
- Testes com o runner já configurado no projeto (Jasmine/Karma ou Jest). Use
  `HttpTestingController` para mockar a API e `fakeAsync`/`tick` no F03.
- Configure um proxy (`proxy.conf.json`) de `/trades` e `/payments` para o backend local.

## Documentação e scripts
- Crie `docs/respostas/` com um arquivo vazio por questão conceitual:
  J06, D05, D07 e E01–E08.
- Crie `PRACTICE.md` na raiz com:
  - como rodar só uma questão (ex.: `./mvnw test -Dtest='J01*'` e o equivalente no Angular);
  - como rodar só os visíveis (`-Dgroups=visible`) ou todos;
  - uma tabela de progresso (ID | Status | Tempo gasto) para eu preencher.
- Se fizer sentido no projeto, adicione um script `practice.sh <ID>` que roda os
  testes de uma questão e mostra o tempo.

## Critério de pronto
1. `./mvnw test` (ou o equivalente Gradle) compila; os testes de prática falham
   com `UnsupportedOperationException` ou asserção, e os testes pré-existentes
   continuam passando.
2. `ng test` (ou equivalente) compila e os testes de prática falham por asserção.
3. Nenhuma solução implementada, em nenhum lugar.
4. Ao final, me mostre a árvore criada, a contagem de testes por questão
   (visíveis/ocultos) e qualquer critério de aceite que não conseguiu
   transformar em teste, com o motivo.
````
