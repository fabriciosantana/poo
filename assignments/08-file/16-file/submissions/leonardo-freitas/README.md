# I2-08 — Relatório de Compras por Cliente

**Aluno:** Leonardo Freitas

Classe única `PurchaseReport` que lê `compras.txt` com `Path`/`Files`, acumula os totais por cliente em listas paralelas (`ArrayList<String>` e `ArrayList<Double>`) e grava `report.txt`.

## Como executar

A partir de `assignments/08-file/16-file`:

```sh
javac -encoding UTF-8 -d out submissions/leonardo-freitas/src/PurchaseReport.java
java -cp out PurchaseReport data/compras.txt report.txt
```

Sem argumentos, usa `data/compras.txt` como entrada e `report.txt` como saída.

## Resultado com o arquivo da disciplina

```
João: 175.5
Maria: 350.0
```

- `LinhaInvalida,ProdutoE` é ignorada (menos de 3 campos).
- `Maria,ProdutoG,Invalido` é ignorada (`NumberFormatException` tratada).
- Arquivo inexistente gera mensagem de erro (`IOException` tratada) em vez de encerrar com stack trace.
