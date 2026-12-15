---
name: novo-teste-hackerrank
description: Cria um novo projeto de prática no estilo HackerRank (Java Core, Spring Backend, Angular ou Spring/Angular) com questões, stubs vazios e testes visíveis/ocultos que começam vermelhos, usando practice_bradesco como base de estrutura. Use sempre que o usuário quiser gerar novos testes, exercícios, questões, desafios ou um simulado de HackerRank/prova técnica para estudar, mesmo que não diga "HackerRank" (ex.: "quero treinar threads", "monta uns exercícios de Spring pra mim", "cria um desafio de Angular nível intermediário").
---

# Novo teste no estilo HackerRank

Gera um projeto de estudo em que **o usuário resolve as questões**: você escreve enunciados,
stubs que compilam e testes que falham, imitando a plataforma. O valor do exercício está em o
usuário chegar à solução sozinho, então nada de solução no código — o gabarito fica escondido
num `<details>` do enunciado, para consulta depois.

É material de estudo: não crie tabela de progresso, controle de tempo, tempo sugerido nem
script que cronometra.

## 1. Perguntar

Faça as perguntas antes de escrever qualquer arquivo. Se o usuário já respondeu algo na
mensagem, não pergunte de novo.

1. **Nome do projeto** (texto livre). Vira o diretório `<nome>/` no diretório corrente
   (`pwd`), em kebab-case. Se o `pwd` do shell estiver dentro de `.claude/`, de
   `practice_bradesco/` ou de outro projeto de prática, use a raiz do repositório e diga isso ao
   perguntar o nome. Se o diretório já existir, pare e pergunte se deve usar outro nome —
   nunca sobrescreva.
2. **Tipo** (use `AskUserQuestion`, escolha única): `Java Core`, `Spring Backend`, `Angular`,
   `Spring/Angular`.
3. **Tópico** (texto livre), coerente com o tipo. Ex.: Java Core → Threads, Streams,
   Generics; Spring Backend → validação, paginação, transações; Angular → signals, formulários
   reativos, RxJS. Se vier algo vago ("qualquer coisa"), sugira 3 tópicos e deixe escolher.
4. **Níveis** (use `AskUserQuestion` com `multiSelect: true`): `Básico`, `Iniciante`,
   `Intermediário`, `Avançado`. Aceite faixas em texto ("iniciante até avançado" = os três).

Nome e tópico são texto livre: pergunte em uma mensagem normal (ou junto, se o usuário já
deu parte). Tipo e níveis vão num único `AskUserQuestion` com duas perguntas.

Por padrão, gere **2 questões por nível selecionado**; se o usuário pedir outra quantidade,
siga o pedido. Depois de coletar tudo, mostre um resumo curto (nome, tipo, tópico, níveis e
os títulos das questões que pretende criar) e siga em frente sem pedir nova aprovação, a
menos que algo esteja ambíguo.

## 2. Ler a base

A base de estrutura é o projeto `practice_bradesco` na raiz do repositório
(`git rev-parse --show-toplevel`). Antes de gerar, leia:

- `practice_bradesco/backend/pom.xml`, `mvnw`, `.mvn/wrapper/`, `.gitignore`,
  `src/main/java/.../HackerrankApplication.java` e `src/main/resources/application.yaml`;
- um stub e um teste de cada estilo relevante ao tipo, por exemplo
  `practice/core/J01TopAccounts.java` + `J01TopAccountsTest.java` (Java),
  `practice/api/trades/**` + `S01TradesApiTest.java` (Spring);
- para Angular: `practice_bradesco/frontend/` (`package.json`, `angular.json`, `tsconfig*.json`,
  `.editorconfig`, `.prettierrc`, `.gitignore`, `src/main.ts`, `src/index.html`,
  `src/styles.css`, `src/app/app.*`, `src/app/practice/testing.ts` e um `*.spec.ts`), e as regras
  de estilo em `practice_bradesco/frontend/.claude/CLAUDE.md`.

Copie arquivos de configuração e wrapper em vez de reescrevê-los, para herdar versões que já
funcionam nesta máquina. Detalhes de cada tipo em `references/estrutura.md` — leia a seção do
tipo escolhido.

## 3. Calibrar os níveis

Os níveis precisam soar diferentes entre si; o usuário escolhe mais de um justamente para
sentir a progressão.

| Nível | O que exige | Testes ocultos |
|---|---|---|
| Básico | Uso direto da API/conceito do tópico, uma ideia por questão | entrada vazia, nulos óbvios |
| Iniciante | Combinar 2 conceitos, pequenas regras de negócio | bordas e empates |
| Intermediário | Escolher a estrutura ou abordagem certa; complexidade importa | volume (performance com `assertTimeoutPreemptively` + `Random` de semente fixa), concorrência simples |
| Avançado | Design, concorrência real, trade-offs; pegadinhas que soluções ingênuas não passam | carga, condições de corrida, invariantes |

Cada questão tem 2–3 testes visíveis (casos do enunciado) e 3–6 ocultos (bordas, volume,
performance). Conceitos que não dá para testar automaticamente viram uma pergunta conceitual
no fim do enunciado, sem teste.

## 4. Gerar

Estrutura geral (ajuste ao tipo conforme `references/estrutura.md`):

```
<nome>/
├── README.md            # como rodar: todos, uma questão, só visíveis/ocultos
├── ENUNCIADO.md         # questões por nível + gabarito em <details>
├── .gitignore
├── backend/             # Java Core, Spring Backend, Spring/Angular
└── frontend/            # Angular, Spring/Angular
```

Regras:

- **IDs por nível**: `B01`, `B02` (Básico), `I01` (Iniciante), `M01` (Intermediário),
  `A01` (Avançado). O ID aparece no nome da classe/componente, no nome de cada teste
  (`B01_shouldReturnEmptyListForEmptyInput`, `it('I02_disablesSubmitWhenInvalid')`) e no
  título da seção do enunciado.
- **Stubs**: corpo `throw new UnsupportedOperationException("TODO: <ID>");` em Java;
  `throw new Error('TODO: <ID>')` ou template mínimo com os `data-test-id` exigidos em Angular.
  Javadoc/comentário em português com o enunciado resumido e link para a seção do
  `ENUNCIADO.md`. Tipos de apoio que fazem parte do enunciado (records, interfaces,
  implementações "erradas" para comparar) vêm prontos.
- **Grupos**: `@Nested @Tag("visible") class Visible` / `@Nested @Tag("hidden") class Hidden`
  no JUnit; `describe('visible')` / `describe('hidden')` no Vitest.
- **ENUNCIADO.md**: para cada questão, título `#### <ID> — <título> (<conceito>)`, descrição,
  assinatura ou contrato, critérios de aceite em lista e `<details><summary>Gabarito</summary>`
  com uma solução de referência. O gabarito só existe aqui.
- **README.md**: comandos para rodar tudo, uma questão (`-Dtest='B01*'` /
  `--filter 'B01_'`), só visíveis (`-Dgroups=visible` / `--filter 'visible '`) e a aplicação, se
  houver. Sem tabela de progresso.

## 5. Verificar

O projeto só está pronto quando compila e todos os testes de questão falham por
`UnsupportedOperationException`/`TODO` ou por asserção — nunca por erro de compilação.

- Backend: `cd <nome>/backend && ./mvnw -q test` (espere falhas; confira que são de TODO).
- Frontend: `npm install` e depois `npx ng test --watch=false`. No WSL, carregue o Node do nvm
  antes (`source ~/.nvm/nvm.sh`), porque o `npx` do PATH pode ser o do Windows.

Confirme também que os testes são **justos**, rodando o gabarito de verdade: copie o projeto
para o scratchpad da sessão, troque os stubs pelas soluções de referência e rode a suíte
(duas vezes, se houver testes de concorrência ou de tempo). Tudo tem que passar. Se algo falhar
com a solução correta, o problema está no teste (limite de tempo apertado demais, volume grande
demais para uma restrição do próprio enunciado, expectativa que o enunciado não diz): corrija o
teste ou o enunciado no projeto real e repita. Deixe folga de pelo menos 2× nos limites de
tempo. As soluções vivem só no scratchpad e no `ENUNCIADO.md`, nunca nos arquivos do projeto.

## 6. Reportar

Termine com: a árvore criada, a contagem de testes por questão (visíveis/ocultos), o resultado
da verificação e o comando para começar (ex.: `cd <nome>/backend && ./mvnw test -Dtest='B01*'`).
