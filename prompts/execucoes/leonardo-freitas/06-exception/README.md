# Execução documentada do prompt 06 — Tratamento de Exceções em Java

**Aluno:** Leonardo Freitas · **Disciplina:** Programação Orientada a Objetos — IDP · **Prompt:** [prompts/06-exception.md](../../../06-exception.md)

Todo o código citado está em [src/ExceptionsDemo.java](src/ExceptionsDemo.java) e a saída real da execução (Java 21) em [saida-execucao.txt](saida-execucao.txt).

```sh
javac -encoding UTF-8 -d out src/*.java
java -cp out ExceptionsDemo
```

---

## Fundamentos e Motivação

Uma **exceção** é um objeto que representa uma condição anormal ocorrida em tempo de execução. Quando ela é lançada e ninguém a captura, a JVM desempilha as chamadas até `main`, imprime o *stack trace* e encerra a thread — o usuário perde o que estava fazendo.

Sem tratamento, `int r = 10 / 0;` produz no console:

```
Exception in thread "main" java.lang.ArithmeticException: / by zero
	at Main.main(Main.java:3)
```

Três situações reais: (1) arquivo de configuração ausente → `NoSuchFileException`; (2) usuário digita letras onde se espera número → `InputMismatchException`; (3) banco de dados fora do ar → `SQLException`. Tratando-as, o sistema registra o erro, mostra uma mensagem compreensível e continua operando (tenta de novo, usa um valor padrão ou cancela só aquela operação). Deixar a exceção derrubar o programa expõe detalhes internos ao usuário e pode deixar dados pela metade; tratá-la mantém o controle do fluxo.

## Delimitando Código com `try`

O bloco `try` marca o trecho que **pode** falhar. Em `dividir(...)` o `Scanner` lê dois inteiros e a divisão ocorre dentro do `try`: se tudo der certo, os `catch` são ignorados; se `nextInt()` ou a divisão falhar, a execução **salta imediatamente** do ponto da falha para o primeiro `catch` compatível — as linhas restantes do `try` não rodam. Se nenhum `catch` for compatível, o `finally` (se houver) executa e a exceção continua subindo a pilha até derrubar o programa.

## Capturando Erros com `catch`

O `catch` declara o tipo que sabe tratar: isso evita esconder erros que não entendemos (um `catch (Exception e)` genérico engoliria até um `NullPointerException` causado por bug). Em `dividir(...)` há dois blocos, `ArithmeticException` e `InputMismatchException`. A **ordem importa**: subclasses antes das superclasses — colocar `catch (RuntimeException e)` antes de `ArithmeticException` faz o compilador acusar *exception has already been caught*. Mensagens exibidas na execução:

```
10 / 2 = 5
Não é possível dividir por zero.
Entrada inválida: digite apenas números inteiros.
```

## Lançando Exceções com `throw`

`throw` lança manualmente um objeto de exceção quando o **nosso** código detecta uma regra violada; a JVM lança automaticamente apenas falhas da própria linguagem (divisão por zero, índice inválido). `validarIdade(-3)` lança `IllegalArgumentException`, capturada no `main`. `throw` é uma **instrução** que dispara a exceção; `throws` é parte da **assinatura** e avisa ao chamador que o método pode propagar exceções checadas (ex.: `void sacar(double v) throws SaldoInsuficienteException`).

## Quando Tratar ou Prevenir Erros

Regra prática: **previna** o que é barato e previsível de validar; **trate** o que não depende do seu código. Verificar `b == 0` antes de dividir (`divisaoSegura`) é controle de fluxo normal — não é necessário provocar a exceção. Já a leitura de dados do usuário, de arquivo ou de rede é inevitavelmente incerta: o `catch` é a melhor estratégia. Exceções são para falhas inesperadas; decisões previstas usam `if`.

## Hierarquia de Exceções

```
Throwable
├── Error                       (falhas graves da JVM — não tratar)
│   └── OutOfMemoryError, StackOverflowError
└── Exception                   (checadas: o compilador exige tratar ou declarar)
    ├── IOException, SQLException
    └── RuntimeException        (não checadas: em geral, bugs de programação)
        └── NullPointerException, ArithmeticException, IllegalArgumentException
```

Exceções **checadas** representam situações externas que um programa correto ainda pode encontrar, por isso precisam aparecer em `throws` ou ser capturadas. **Não checadas** indicam uso incorreto da API e não poluem as assinaturas.

## Garantindo Limpeza com `finally`

O `finally` executa **sempre** — com ou sem exceção, e até se houver `return` dentro do `try` ou `catch`. Em `lerComFinally(...)` o `Scanner` é fechado nos dois cenários (saída: "finally executado: Scanner fechado" após "42" e após "quarenta"). É essencial para liberar arquivos, conexões e *locks*.

## Encadeamento de Exceções

Encadear é criar uma nova exceção mais significativa e anexar a original como **causa**, preservando o diagnóstico. `converter("12x")` captura `NumberFormatException` e lança `new IllegalArgumentException("...", e)`. O `printStackTrace()` mostra a cadeia completa com `Caused by: java.lang.NumberFormatException: For input string: "12x"`.

## Exceções Personalizadas

Vale criar uma exceção própria quando o erro é uma regra de negócio que o chamador precisa reconhecer e tratar especificamente. `SaldoInsuficienteException` foi feita **checada** (estende `Exception`): saldo insuficiente é um cenário esperado do domínio e o compilador obriga quem chama `sacar` a decidir o que fazer. A mensagem traz saldo e valor solicitado — útil ao usuário e ao desenvolvedor. Valores negativos, por serem erro de uso, continuam como `IllegalArgumentException` (não checada).

## Uso de `try-with-resources`

Recursos declarados no parêntese do `try` são fechados automaticamente, na ordem inversa da abertura, desde que implementem `AutoCloseable`. No exemplo, `Scanner` e o `record Recurso` são fechados sem `finally`. Vantagens sobre `try` + `finally`: menos código, sem risco de esquecer o `close()` e as exceções do `close()` ficam *suprimidas* em vez de mascarar a original. Limitação: só serve para objetos `AutoCloseable` e o escopo do recurso fica restrito ao bloco.

---

**Referências:** Oracle, *The Java Tutorials — Exceptions*; DEITEL, P.; DEITEL, H. *Java: How to Program, Early Objects*. 11. ed. Pearson, 2017, cap. 11.
