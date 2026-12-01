# Execução documentada do prompt 09 — Acesso a banco de dados com JDBC

**Aluno:** Leonardo Freitas · **Disciplina:** Programação Orientada a Objetos — IDP · **Prompt:** [prompts/09-jdbc.md](../../../09-jdbc.md)

Código em [src/JdbcUtils.java](src/JdbcUtils.java) e [src/JdbcDemo.java](src/JdbcDemo.java); saída real (Java 21 + PostgreSQL 16 + driver 42.7.6) em [saida-execucao.txt](saida-execucao.txt).

```sh
createdb livraria
cp db.properties.example db.properties   # ajuste a senha
javac -encoding UTF-8 -d out src/*.java
cp db.properties out/ && cd out
java -cp .:postgresql-42.7.6.jar JdbcDemo   # Windows: ";" no lugar de ":"
```

---

## Introdução aos Bancos de Dados Relacionais

Um banco **relacional** organiza dados em **tabelas** (relações), cada **linha** é um registro e cada **coluna** um atributo de tipo definido; tabelas se relacionam por chaves. Continua dominante no mundo corporativo por garantir transações ACID, integridade declarativa (PK, FK, CHECK) e por ter o SQL como linguagem padrão e madura.

| | Relacional | NoSQL documento (MongoDB) | NoSQL chave-valor (Redis) |
|---|---|---|---|
| Esquema | Rígido, normalizado | Flexível por documento | Nenhum |
| Pontos fortes | Consistência, consultas ad hoc, joins | Dados aninhados, evolução rápida | Latência mínima, cache, sessões |
| Limitações | Escala horizontal mais difícil | Joins e transações multi-documento limitados | Só busca por chave |

Esquema da livraria (criado em `criarEsquema`):

```
EDITORA (id PK, nome UNIQUE)
AUTOR   (id PK, nome)
LIVRO   (id PK, titulo, preco CHECK >= 0, autor_id FK→AUTOR, editora_id FK→EDITORA)
EDITORA 1 ──< N LIVRO >── 1 AUTOR
```

Para uma livraria on-line ainda entrariam CLIENTE, PEDIDO e ITEM_PEDIDO (PEDIDO 1:N ITEM, ITEM N:1 LIVRO), com regras como "item só referencia livro existente" e "quantidade > 0". A **integridade referencial** impede registros órfãos — na execução, inserir um livro com `autor_id = 999` foi recusado com SQLState `23503`. Sinais de modelo a revisar: dados repetidos em várias tabelas, colunas frequentemente nulas, necessidade de corrigir o mesmo dado em vários lugares.

## Introdução ao JDBC

JDBC é a API padrão (`java.sql`) que separa o código da aplicação do banco: a aplicação conversa com interfaces (`Connection`, `PreparedStatement`...) e um **driver** específico (PostgreSQL, MySQL, Oracle) as implementa — trocar de banco é trocar o driver e a URL. Drivers modernos são "tipo 4" (Java puro, falam o protocolo do banco) e se registram sozinhos via `ServiceLoader`, sem `Class.forName`. `versaoDoDriver()` lista os drivers carregados: `org.postgresql.Driver versão 42.7`.

## Principais classes da JDBC API

- `DriverManager`: abre conexões a partir da URL; simples, sem *pool*.
- `DataSource`: fábrica de conexões configurada externamente; implementações (HikariCP, servidores de aplicação) oferecem *pool* — preferido em produção.
- `Connection`: sessão com o banco; controla transações.
- `Statement`: SQL estático, sem parâmetros (usado no DDL).
- `PreparedStatement`: SQL pré-compilado com `?`; seguro contra injeção e reaproveitável.
- `CallableStatement`: chama *stored procedures*.
- `ResultSet`: cursor sobre o resultado de uma consulta.

```
obter Connection → criar PreparedStatement → setXxx(parâmetros) → executeQuery/executeUpdate
      → percorrer ResultSet → fechar ResultSet → fechar Statement → fechar Connection
```

`JdbcUtils` centraliza: `load` (lê o `.properties`), `getConnection` (abre a conexão) e `closeQuietly` (fecha vários recursos sem que uma falha esconda outra).

## Como conectar a um banco de dados

URL JDBC: `jdbc:<subprotocolo>://host:porta/banco?propriedades` — ex.: `jdbc:postgresql://localhost:5432/livraria?ssl=true`. Propriedades como `user`, `password` e fuso podem ir num `Properties`. Com `DataSource` + *pool*, cada thread pega uma conexão emprestada e a devolve no `close()`; **`Connection` não deve ser compartilhada entre threads**.

Credenciais ficam em `db.properties` (exemplo versionado: `db.properties.example`). Para alternar ambientes, `JdbcUtils` lê `db-dev.properties`, `db-stage.properties` ou `db-prod.properties` conforme a variável `APP_ENV`. PostgreSQL local: instalar, `createdb livraria`, testar com `psql -h localhost -U postgres -d livraria -c "select 1"`. Para garantir o fechamento mesmo após exceções, todo recurso é aberto em `try-with-resources`; para confirmar, consulte `SELECT count(*) FROM pg_stat_activity` antes e depois da execução.

## Como executar comandos SQL

DQL = consulta (`SELECT`); DML = alteração (`INSERT`, `UPDATE`, `DELETE`). Use `PreparedStatement` sempre que houver dados vindos de fora; `Statement` só para SQL fixo. Em `crud`: INSERT com chave gerada, UPDATE, SELECT com JOIN, DELETE e tratamento de erro. A busca com `x' OR '1'='1` retornou 0 linhas — o parâmetro é tratado como texto, não como SQL. Erros comuns: concatenar strings no SQL (injeção), esquecer um `setXxx` (`SQLException: No value specified for parameter`), índices de parâmetro começando em 0 (começam em 1).

**Batch**: `addBatch` + `executeBatch` envia vários comandos numa ida ao banco; dentro de uma transação, é tudo-ou-nada. Medição na execução: 2.000 inserções individuais em 193 ms vs batch em 75 ms (~2,6x).

## Como processar os resultados de uma query

O `ResultSet` mantém um cursor que começa **antes** da primeira linha; cada `next()` avança e retorna `false` no fim. `TYPE_FORWARD_ONLY` (padrão) só avança; `TYPE_SCROLL_INSENSITIVE` permite `last()`, `absolute(n)`, `previous()`. `ResultSet` é **conectado** (precisa da conexão aberta); `RowSet` desconectado (`CachedRowSet`) copia os dados e pode ser usado com a conexão fechada — útil para levar dados a outra camada, ruim para resultados grandes.

`consultar(conn, sql, mapper, params...)` é o mapper genérico `ResultSet → DTO`, usado com `mapLivro`, com `String` e em paginação. Nulos: `getInt` devolve 0 para NULL (verificar `wasNull()`), por isso preço usa `getBigDecimal`, que devolve `null`. Paginação: `LIMIT ? OFFSET ?` (página 2 → `[Individual 5 … 9]`) e alternativa com `ResultSet` rolável (`absolute`). Para nunca deixar `ResultSet` aberto: `try-with-resources` aninhado ao `PreparedStatement`.

**Checklist:** PreparedStatement sempre · try-with-resources em Connection/Statement/ResultSet · credenciais fora do código · pool em produção · transação explícita em operações múltiplas · selecione só as colunas necessárias · pagine resultados grandes · trate `SQLException` registrando o `SQLState`.

## O que é controle de transação

Transação é um conjunto de operações executado como unidade. **ACID**: Atomicidade (tudo ou nada), Consistência (regras sempre válidas), Isolamento (transações concorrentes não se enxergam pela metade), Durabilidade (o que foi confirmado sobrevive a falhas). Com *auto-commit* (padrão do JDBC) cada comando é uma transação; com commit manual, o programa decide quando confirmar.

Níveis de isolamento: **READ COMMITTED** (padrão do PostgreSQL; não lê dados não confirmados), **REPEATABLE READ** (a mesma consulta devolve o mesmo resultado dentro da transação), **SERIALIZABLE** (equivale a execução em série). *Dirty read* é ler dado ainda não confirmado — só ocorre em READ UNCOMMITTED; no PostgreSQL esse nível se comporta como READ COMMITTED, então o dirty read não é reproduzível ali (com duas conexões, a segunda não vê o `UPDATE` da primeira antes do `commit`). A propriedade mais desafiadora costuma ser o **Isolamento**: mais isolamento reduz anomalias, mas aumenta bloqueios e falhas de serialização em sistemas concorridos.

## Como implementar controle de transação em Java

Fluxo: `setAutoCommit(false)` → comandos → `commit()`; em `SQLException`, `rollback()`; no `finally`, restaurar `setAutoCommit(true)`. Em `transferir`: 50,00 foi confirmado (`Ana=50.00, Bruno=70.00`); 999,00 violou `CHECK (saldo >= 0)` e o **rollback** desfez também o crédito já feito — os saldos não mudaram. `Savepoint` permite desfazer só parte da transação: em `savepoint`, a editora duplicada foi revertida até o ponto salvo e "Casa do Código" foi confirmada. Exceções não checadas dentro da transação também devem disparar rollback — capture `RuntimeException` ou use um `finally` que faça rollback se o commit não aconteceu.

---

**Referências:** Oracle, *The Java Tutorials — JDBC Database Access*; documentação do driver PostgreSQL JDBC (jdbc.postgresql.org); PostgreSQL 16 Docs, *Transaction Isolation*; ELMASRI, R.; NAVATHE, S. *Sistemas de Banco de Dados*. 7. ed. Pearson, 2018.
