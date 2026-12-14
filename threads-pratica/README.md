# threads-pratica

Prática no estilo HackerRank de **Java Core: Threads**, com 8 questões do básico ao avançado.
Os enunciados e o gabarito escondido estão em [`ENUNCIADO.md`](ENUNCIADO.md).

Cada questão tem um stub que lança `UnsupportedOperationException("TODO: <ID>")` e testes que
começam vermelhos. Implemente até ficar tudo verde.

| Nível | Questões | Código | Testes |
|---|---|---|---|
| Básico | B01, B02 | `backend/src/main/java/com/example/threadspratica/basico` | `backend/src/test/java/.../basico` |
| Iniciante | I01, I02 | `.../iniciante` | `.../iniciante` |
| Intermediário | M01, M02 | `.../intermediario` | `.../intermediario` |
| Avançado | A01, A02 | `.../avancado` | `.../avancado` |

Os testes vêm em dois grupos, como no HackerRank: **visíveis** (`@Tag("visible")`, casos do
enunciado) e **ocultos** (`@Tag("hidden")`, bordas, volume e condições de corrida). O nome de
cada teste começa com o ID da questão, por exemplo `B01_emptyArrayReturnsZero`.
`support/ThreadTestSupport` tem os utilitários de teste (largada simultânea com latch, medição de
concorrência máxima, detecção de threads vazadas).

## Como rodar

```bash
cd backend
./mvnw test                                                         # tudo
./mvnw test -Dtest='B01*' -Dsurefire.failIfNoSpecifiedTests=false   # uma questão
./mvnw test -Dtest='B01*' -Dgroups=visible                          # só os visíveis de uma questão
./mvnw test -Dgroups=visible                                        # todos os visíveis
./mvnw test -Dgroups=hidden                                         # todos os ocultos
```

Testes de concorrência podem passar por sorte com uma solução errada. Se um teste oculto
falhar só às vezes, a solução tem uma condição de corrida: rode-o várias vezes para confirmar.
