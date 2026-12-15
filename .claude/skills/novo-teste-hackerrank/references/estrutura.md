# Estrutura por tipo de teste

Caminhos de origem são relativos à raiz do repositório (`git rev-parse --show-toplevel`).
`BASE_BE = practice_bradesco/backend`, `BASE_FE = practice_bradesco/frontend`.

## Sumário
- [Backend comum (Java Core, Spring Backend, Spring/Angular)](#backend-comum)
- [Java Core](#java-core)
- [Spring Backend](#spring-backend)
- [Angular](#angular)
- [Spring/Angular](#springangular)

---

## Backend comum

Copie sem alterar:

```bash
mkdir -p <nome>/backend/.mvn/wrapper
cp $BASE_BE/mvnw $BASE_BE/mvnw.cmd $BASE_BE/.gitattributes $BASE_BE/.gitignore <nome>/backend/
cp $BASE_BE/.mvn/wrapper/maven-wrapper.properties <nome>/backend/.mvn/wrapper/
chmod +x <nome>/backend/mvnw
```

`pom.xml`: parta do `$BASE_BE/pom.xml` mantendo `spring-boot-starter-parent` (mesma versão) e
`java.version`. Troque:
- `artifactId` → o nome do projeto;
- remova os blocos vazios (`<licenses>`, `<developers>`, `<scm>`, `<name/>`, ...);
- deixe só as dependências que o tipo e o tópico usam (abaixo). Não carregue H2, Mongo ou
  Testcontainers se nenhuma questão precisar.

Pacote base: `com.example.<nome sem hífens, minúsculo>`, com um subpacote por nível:
`basico`, `iniciante`, `intermediario`, `avancado`. Testes no mesmo pacote, em `src/test/java`.

Aplicação: `<Nome>Application.java` (cópia de `HackerrankApplication.java` com o nome trocado)
e `src/main/resources/application.yaml` com `spring.application.name: <nome>`. Inclua um
`<Nome>ApplicationTests` com `contextLoads()` — é o teste "pré-existente" que deve ficar verde.

Esqueleto de teste (estilo de `J01TopAccountsTest`):

```java
/** B01 — <título>. */
class B01AlgumaCoisaTest {

    @Nested
    @Tag("visible")
    class Visible {
        @Test
        void B01_shouldDoTheSimpleCase() { ... }
    }

    @Nested
    @Tag("hidden")
    class Hidden {
        @Test
        void B01_shouldHandleEmptyInput() { ... }

        @Test
        void B01_shouldHandle100kItemsUnderOneSecond() {
            Random random = new Random(42);
            // gerar entrada
            assertTimeoutPreemptively(Duration.ofSeconds(1), () -> ...);
        }
    }
}
```

Use AssertJ (`assertThat`), que já vem no starter de teste.

Comandos do README:

```bash
cd backend
./mvnw test                                                         # tudo
./mvnw test -Dtest='B01*' -Dsurefire.failIfNoSpecifiedTests=false   # uma questão
./mvnw test -Dgroups=visible                                        # só visíveis
./mvnw test -Dgroups=hidden                                         # só ocultos
```

## Java Core

Dependências: `spring-boot-starter` e `spring-boot-starter-test` (test). Nada de web.

Classes de questão: `final`, construtor privado, métodos `static` quando o enunciado for uma
função pura (como `J01TopAccounts`); classes instanciáveis quando o tópico for OO ou
concorrência (como `SafeCounter` implementando `Counter`).

Concorrência (Threads, Executors, locks, CompletableFuture):
- forneça pronto o que é parte do enunciado (interface, versão não thread-safe para comparar);
- meça concorrência máxima com `AtomicInteger` (incrementa ao entrar, registra o máximo,
  decrementa ao sair) quando o critério for "no máximo N threads";
- use `CountDownLatch`/`CyclicBarrier` para forçar disputa, várias rodadas, e `assertTimeoutPreemptively`
  para não travar o build quando a solução tiver deadlock;
- teste de exceção: verifique tipo e causa (`hasCauseInstanceOf`).

## Spring Backend

Dependências: `spring-boot-starter-webmvc`, `spring-boot-starter-validation`,
`spring-boot-starter-webmvc-test` (test). Acrescente conforme o tópico: `spring-boot-starter-jdbc`
+ `h2` (test) para SQL; `spring-boot-starter-data-jpa` se o tópico for JPA.

Por nível, organize em `controller`, `service`, `repository`, `dto`, `exception` quando a
questão for uma API; questões menores podem ficar numa classe só.

Stubs:
- DTOs como `record`, **sem** anotações de Bean Validation quando validação fizer parte do
  desafio — marque `// TODO <ID>: validação`;
- controllers com os mappings declarados e o serviço com
  `throw new UnsupportedOperationException("TODO: <ID>")`, para os testes chegarem até o TODO
  (respondem 500) em vez de 404;
- se um teste espera 405 e o Spring já o daria sozinho, declare o mapping retornando o TODO,
  para o teste começar vermelho.

Testes de API (estilo de `S01TradesApiTest`):

```java
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc; // Spring Boot 4
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class I01AlgumaApiTest { @Autowired MockMvc mvc; ... }
```

Cubra status, corpo (`jsonPath`), headers e erros. Como o contexto é compartilhado entre
classes, não dependa de ids fixos: crie os dados no próprio teste e use os ids devolvidos.

## Angular

Base: `$BASE_FE`. Copie e ajuste o nome do projeto onde aparece (`package.json` → `name`,
`angular.json` → chave do projeto em `projects` e os `buildTarget` (`frontend:build:...`), `index.html` → `<title>`):

```
package.json  angular.json  tsconfig.json  tsconfig.app.json  tsconfig.spec.json
.editorconfig  .prettierrc  .gitignore  public/favicon.ico
src/main.ts  src/index.html  src/styles.css
src/app/app.ts  app.html  app.css  app.config.ts  app.routes.ts
.claude/CLAUDE.md   # regras de estilo Angular
```

Não copie `node_modules/`, `.angular/` nem `package-lock.json` (rode `npm install`).
Simplifique `app.html` para um `<router-outlet />` e crie uma rota por nível que carregue uma
página com os componentes das questões, se fizer sentido visualizá-los.

Questões em `src/app/<nivel>/<id-minúsculo>-<nome>/` (ex.: `src/app/basico/b01-contador/`),
cada uma com o componente/serviço stub e o `*.spec.ts` ao lado. Utilitários de teste
compartilhados (`byTestId`, `allByTestId`, `typeInto`, fixtures) em `src/app/testing.ts`, no
estilo de `practice/testing.ts`.

Siga as regras do `.claude/CLAUDE.md` do frontend: standalone sem `standalone: true`, signals,
`input()`/`output()`, `@if`/`@for`, `inject()`. Os stubs já usam essa API para que o usuário
pratique o Angular atual.

Testes (Vitest, builder `@angular/build:unit-test`, globals `vi`/`describe`/`it`):
- `describe('B01 <Componente>', () => { describe('visible', ...); describe('hidden', ...) })`;
- HTTP com `provideHttpClient()` + `provideHttpClientTesting()` e `HttpTestingController`,
  chamando `http.verify()` no `afterEach`;
- o projeto é **zoneless**: tempo com `vi.useFakeTimers()` + `vi.advanceTimersByTime(ms)`,
  nunca `fakeAsync`/`tick`;
- selecione elementos por `data-test-id`, e garanta que o template do stub já contém os
  `data-test-id` exigidos para o teste falhar por asserção, não por elemento ausente quando
  possível.

Comandos do README (carregue o nvm antes, no WSL):

```bash
cd frontend
npm install
npx ng test --watch=false                          # tudo
npx ng test --watch=false --filter 'B01_'          # uma questão
npx ng test --watch=false --filter 'visible '      # só visíveis
npx ng serve                                       # http://localhost:4200
```

## Spring/Angular

`<nome>/backend` (seção Spring Backend) + `<nome>/frontend` (seção Angular), com o mesmo ID
cobrindo as duas pontas da questão (ex.: `I01` tem `I01...ControllerTest` no backend e
`I01_...` no spec do frontend). Contrato da API descrito uma vez, no `ENUNCIADO.md`.

No frontend, copie `$BASE_FE/proxy.conf.json` trocando os paths pelos recursos do projeto e
referencie-o em `angular.json` (`serve.options.proxyConfig`), como na base. Os testes do
frontend mockam a API com `HttpTestingController`; não dependem do backend rodando.

README com uma seção "Rodando juntos":

```bash
cd backend && ./mvnw spring-boot:run   # :8080
cd frontend && npx ng serve            # :4200, proxy para :8080
```
