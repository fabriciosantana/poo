# Execução documentada do prompt 08 — Manipulação de arquivos e serialização

**Aluno:** Leonardo Freitas · **Disciplina:** Programação Orientada a Objetos — IDP · **Prompt:** [prompts/08-file.md](../../../08-file.md)

Código em [src/FilesDemo.java](src/FilesDemo.java), saída real (Java 21) em [saida-execucao.txt](saida-execucao.txt). O programa trabalha num diretório temporário e o apaga ao final.

```sh
javac -encoding UTF-8 -d out src/*.java
java -cp out FilesDemo
```

---

## Criação e escrita em arquivos de texto com `java.nio`

1. **`java.nio`** (*New I/O*) é o conjunto de pacotes de E/S baseado em *buffers*, *channels* e, desde o Java 7, na API de sistema de arquivos `java.nio.file` (NIO.2). Criar um arquivo de texto é uma linha: `Files.writeString(Path.of("a.txt"), "conteúdo")`.
2. **`Path`** é a representação imutável de um caminho (`Path.of("dados", "a.txt")`) — não abre nem garante que o arquivo exista. **`Files`** é uma classe utilitária com métodos estáticos que recebem um `Path` e executam a operação no sistema de arquivos. Separar "onde" (`Path`) de "o que fazer" (`Files`) é a ideia central.
3. Principais métodos — `Path`: `of`, `resolve`, `getFileName`, `getParent`, `relativize`, `normalize`, `toAbsolutePath`. `Files`: `exists`, `createFile`, `createDirectory(ies)`, `readString`, `readAllLines`, `write`, `writeString`, `newBufferedReader/Writer`, `newInputStream/OutputStream`, `copy`, `move`, `delete`, `deleteIfExists`, `size`, `isReadable`, `isWritable`, `newDirectoryStream`, `walk`.
4. `Files` resolve problemas do `java.io.File`: métodos que retornavam `false` sem explicar o motivo agora lançam exceções específicas (`NoSuchFileException`, `AccessDeniedException`); há suporte a links simbólicos, atributos e permissões; leitura/escrita completas em uma chamada com charset explícito.
5. **`File` vs `Path`/`Files`**: `File` mistura caminho e operações, tem tratamento de erro pobre e é legado — ainda útil para APIs antigas (converta com `toPath()`/`toFile()`). `Path`/`Files` é a escolha para código novo.
6. Nome, tamanho e permissões: ver `informacoesDoArquivo` → `Nome: dados.txt`, `Tamanho: 24 bytes`, `Legível: true | Escrevível: true`.
7. `criarEEscrever` grava "Linha 1/2/3" em `dados.txt` com `Files.write(path, List.of(...))`.
8. **Executar duas vezes sobrescreve**: as opções padrão de `Files.write` são `CREATE`, `TRUNCATE_EXISTING` e `WRITE`; a saída confirma 3 linhas, não 6.
9. **NIO.2 (Java 7)** modernizou a área com `Path`/`Files`, `FileSystem` plugável (inclusive ZIP como sistema de arquivos), `WatchService` para monitorar diretórios, atributos POSIX e percurso de árvores com `Files.walk`/`walkFileTree`.
10. **Síncrono vs assíncrono**: `Files.readAllLines` bloqueia a thread até terminar. `AsynchronousFileChannel.read(...)` retorna um `Future` (ou chama um `CompletionHandler`) e a thread segue livre — útil em servidores que atendem muitas requisições de E/S simultâneas.
11. Exemplos executados em `FilesDemo`: `createFile`/`delete` (`leituraEEscrita`), `readString`, `write`, `newBufferedReader`/`newBufferedWriter`, `createDirectory`/`createDirectories` (`diretorios`), `StandardOpenOption.APPEND` (`appendSemSobrescrever` → `[Linha 1, Linha 2, Linha 3, Linha 4 (append)]`), `newDirectoryStream` (`listarTxt`) e o erro comum de arquivo inexistente tratado com `NoSuchFileException`/`IOException` (`erroArquivoInexistente`).

## Listagem de diretórios com `DirectoryStream`

`Files.newDirectoryStream(dir)` devolve um iterável sobre as entradas **de um nível** do diretório; deve ser fechado (usar `try-with-resources`). Com um *glob* filtra-se por extensão: `Files.newDirectoryStream(dir, "*.txt")` — ver `listarTxt`. Para percorrer subdiretórios, usar `Files.walk`.

## Criação, cópia, movimentação e exclusão com NIO.2

`Files.createFile` falha com `FileAlreadyExistsException` se o arquivo já existe; `createDirectory` exige que o pai exista, `createDirectories` cria a cadeia inteira (`a/b/c`). `Files.copy(origem, destino, REPLACE_EXISTING)`, `Files.move(...)` e `Files.delete`/`deleteIfExists` completam o ciclo — ver `copiarMoverExcluir` (cópia movida deixa de existir na origem; `deleteIfExists` retorna `true`).

## Arquivos texto vs binários

1. Texto guarda caracteres codificados (UTF-8 etc.) legíveis por humanos; binário guarda bytes na representação interna dos dados.
2. Texto: `.txt`, `.csv`, `.json`, `.java`. Binário: `.png`, `.mp3`, `.class`, `.pdf`, bancos de dados.
3. Binário é mais eficiente para dados estruturados: um `int` ocupa sempre 4 bytes (não precisa ser convertido de/para texto nem separado por delimitadores), e o acesso a posições fixas é direto.

## `DataInputStream` e `DataOutputStream`

São *decorators* sobre fluxos de bytes que escrevem/leem tipos primitivos em formato binário portátil (`writeInt`, `readDouble`...). A leitura precisa seguir a mesma ordem e os mesmos tipos da escrita; o fim do arquivo é sinalizado por `EOFException`. Em `binario`: 4 inteiros → 16 bytes, lidos de volta como `[7, 42, 1000, -5]`.

## `Formatter` e `Scanner`

`Formatter` grava texto formatado com a mesma sintaxe de `printf` (`%s %d %.2f%n`), ideal para dados tabulados; com `Locale.US` o separador decimal fica previsível. `Scanner` lê o mesmo arquivo token a token (`next`, `nextInt`, `nextDouble`). Erros de formato geram `InputMismatchException`, tratados linha a linha para que uma linha ruim não interrompa a leitura (`Carla trinta 10.00` é ignorada); erros de acesso ao arquivo geram `IOException`.

## Serialização de objetos

1. **Serialização** converte o estado de um objeto em uma sequência de bytes (`ObjectOutputStream.writeObject`) que pode ser gravada ou transmitida; a **desserialização** reconstrói o objeto (`readObject`). A classe precisa implementar `Serializable`; campos `transient` são ignorados.
2. Benefícios: persistir objetos sem escrever um formato manual, enviá-los pela rede (RMI, caches distribuídos) e copiá-los em profundidade. Cuidados: compatibilidade entre versões da classe (`serialVersionUID`) e **nunca desserializar dados não confiáveis**, pois isso permite ataques de execução de código — para troca com sistemas externos prefira JSON.

Em `serializacao`, o `record Aluno` é gravado e lido de volta: `igual ao original? true`.

---

**Referências:** Oracle, *The Java Tutorials — Basic I/O* e *File I/O (Featuring NIO.2)*; API `java.nio.file.Files` (Java 21); DEITEL, P.; DEITEL, H. *Java: How to Program, Early Objects*. 11. ed. Pearson, 2017, cap. 15.
