# I2-09 — IDP Flix (JDBC)

**Aluno:** Leonardo Freitas

| Classe | Responsabilidade |
|---|---|
| `Film` | Modelo da tabela `film` (`title`, `languageId`, `rentalDuration`, `rentalRate`, `replacementCost`) |
| `FilmFileReader` | Lê o arquivo com `Files.readAllLines(Paths.get(...))`, ignora cabeçalho e linhas inválidas, trata `IOException` e `NumberFormatException` |
| `IdpFlix` | Conecta com `DriverManager.getConnection()`, importa os filmes, reajusta `rental_rate` em 10% e lista os filmes com duração 99 — tudo com `PreparedStatement` e `try-with-resources` |

## Como executar

Banco `dvd_rental` da aula rodando em `localhost:5432`. Credenciais por variável de ambiente (padrão `postgres`/`postgres`):

```sh
export DB_URL=jdbc:postgresql://localhost:5432/dvd_rental
export DB_USER=postgres
export DB_PASSWORD=sua_senha

javac -encoding UTF-8 -d out src/*.java
java -cp out:postgresql-42.7.6.jar IdpFlix data/new_films.txt
```

No Windows, troque `:` por `;` no classpath.

## Observações

- O arquivo `data/new_films.txt` citado no enunciado não está no repositório da disciplina; incluí um arquivo de exemplo no formato `title;language_id;rent_duration;rental_rate;replacement_cost`, com duas linhas inválidas para demonstrar o tratamento.
- No `dvd_rental`, a coluna se chama `rental_duration`. O `SELECT` do enunciado usa `rent_duration`, que não existe na tabela; por isso a consulta usa `rental_duration` (igual ao `INSERT` do enunciado).
- O programa reajusta **todos** os filmes a cada execução, como pede o enunciado — rodar duas vezes aplica 10% duas vezes.

## Execução de teste (PostgreSQL 16, tabela `film` com o esquema do dvd_rental)

```
4 filme(s) lido(s) de data/new_films.txt
4 filme(s) importado(s).
6 filme(s) com valor de locação reajustado em 10%.

Filmes com duração de locação igual a 99:
Codigo Limpo                                 3.29
O Ultimo Commit                              3.84
Deploy na Sexta                              5.49
```
