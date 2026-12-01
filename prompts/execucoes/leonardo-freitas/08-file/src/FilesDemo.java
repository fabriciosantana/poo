import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Formatter;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Demonstrações do prompt 08 — Manipulação de arquivos e serialização.
 * Tudo acontece dentro de um diretório temporário, apagado ao final.
 *
 * Execução: javac -d out src/*.java && java -cp out FilesDemo
 */
public class FilesDemo {

    public static void main(String[] args) throws IOException {
        Path base = Files.createTempDirectory("files-demo");
        try {
            criarEEscrever(base);
            informacoesDoArquivo(base.resolve("dados.txt"));
            leituraEEscrita(base);
            appendSemSobrescrever(base.resolve("dados.txt"));
            diretorios(base);
            listarTxt(base);
            copiarMoverExcluir(base);
            erroArquivoInexistente(base.resolve("nao-existe.txt"));
            binario(base.resolve("numeros.bin"));
            formatterEScanner(base.resolve("clientes.txt"));
            serializacao(base.resolve("aluno.ser"));
        } finally {
            apagarRecursivo(base);
        }
    }

    // Item 7/8: cria dados.txt com três linhas (Files.write sobrescreve por padrão)
    static void criarEEscrever(Path base) throws IOException {
        secao("Criar dados.txt com três linhas");
        Path dados = base.resolve("dados.txt");
        Files.write(dados, List.of("Linha 1", "Linha 2", "Linha 3"), StandardCharsets.UTF_8);
        Files.write(dados, List.of("Linha 1", "Linha 2", "Linha 3"), StandardCharsets.UTF_8);
        System.out.println("Executado duas vezes -> linhas no arquivo: " + Files.readAllLines(dados).size());
    }

    // Item 6: nome, tamanho, legível/escrevível
    static void informacoesDoArquivo(Path arquivo) throws IOException {
        secao("Informações do arquivo");
        System.out.println("Nome: " + arquivo.getFileName());
        System.out.println("Tamanho: " + Files.size(arquivo) + " bytes");
        System.out.println("Legível: " + Files.isReadable(arquivo) + " | Escrevível: " + Files.isWritable(arquivo));
    }

    // Item 11: createFile/delete, readString, write, BufferedReader/Writer
    static void leituraEEscrita(Path base) throws IOException {
        secao("createFile, BufferedWriter, BufferedReader, readString, delete");
        Path notas = Files.createFile(base.resolve("notas.txt"));
        try (BufferedWriter writer = Files.newBufferedWriter(notas, StandardCharsets.UTF_8)) {
            writer.write("Java NIO.2");
            writer.newLine();
            writer.write("Path + Files");
        }
        try (BufferedReader reader = Files.newBufferedReader(notas, StandardCharsets.UTF_8)) {
            String linha;
            while ((linha = reader.readLine()) != null) {
                System.out.println("BufferedReader: " + linha);
            }
        }
        System.out.println("readString: " + Files.readString(notas).replace(System.lineSeparator(), " | "));
        Files.delete(notas);
        System.out.println("notas.txt existe após delete? " + Files.exists(notas));
    }

    static void appendSemSobrescrever(Path dados) throws IOException {
        secao("APPEND");
        Files.writeString(dados, "Linha 4 (append)" + System.lineSeparator(), StandardOpenOption.APPEND);
        System.out.println(Files.readAllLines(dados));
    }

    static void diretorios(Path base) throws IOException {
        secao("createDirectory e createDirectories");
        Path relatorios = Files.createDirectory(base.resolve("relatorios"));
        Path profundo = Files.createDirectories(base.resolve("a/b/c"));
        Files.writeString(relatorios.resolve("jan.txt"), "janeiro");
        Files.writeString(relatorios.resolve("fev.csv"), "fevereiro");
        System.out.println("Criados: " + base.relativize(relatorios) + " e " + base.relativize(profundo));
    }

    // DirectoryStream com filtro glob
    static void listarTxt(Path base) throws IOException {
        secao("DirectoryStream: arquivos .txt");
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(base, "*.txt")) {
            for (Path p : stream) {
                System.out.println(" - " + p.getFileName());
            }
        }
    }

    static void copiarMoverExcluir(Path base) throws IOException {
        secao("copy, move, deleteIfExists");
        Path origem = base.resolve("dados.txt");
        Path copia = Files.copy(origem, base.resolve("relatorios/dados-copia.txt"), StandardCopyOption.REPLACE_EXISTING);
        Path movido = Files.move(copia, base.resolve("a/dados-movido.txt"), StandardCopyOption.REPLACE_EXISTING);
        System.out.println("Cópia existe? " + Files.exists(copia) + " | Movido existe? " + Files.exists(movido));
        System.out.println("deleteIfExists: " + Files.deleteIfExists(movido));
    }

    static void erroArquivoInexistente(Path arquivo) {
        secao("Erro comum: ler arquivo inexistente");
        try {
            Files.readString(arquivo);
        } catch (NoSuchFileException e) {
            System.out.println("Arquivo não encontrado: " + arquivo.getFileName());
        } catch (IOException e) {
            System.out.println("Falha de E/S: " + e.getMessage());
        }
    }

    static void binario(Path arquivo) throws IOException {
        secao("DataOutputStream / DataInputStream");
        int[] numeros = {7, 42, 1000, -5};
        try (DataOutputStream out = new DataOutputStream(Files.newOutputStream(arquivo))) {
            for (int n : numeros) {
                out.writeInt(n);
            }
        }
        List<Integer> lidos = new ArrayList<>();
        try (DataInputStream in = new DataInputStream(Files.newInputStream(arquivo))) {
            while (true) {
                lidos.add(in.readInt());
            }
        } catch (EOFException fim) {
            // fim do arquivo: forma normal de encerrar a leitura com DataInputStream
        }
        System.out.println("Gravados " + numeros.length + " ints em " + Files.size(arquivo) + " bytes; lidos: " + lidos);
    }

    static void formatterEScanner(Path arquivo) throws IOException {
        secao("Formatter (escrita) e Scanner (leitura)");
        try (Formatter fmt = new Formatter(arquivo.toFile(), StandardCharsets.UTF_8, Locale.US)) {
            fmt.format("%s %d %.2f%n", "Ana", 30, 1520.5);
            fmt.format("%s %d %.2f%n", "Bruno", 45, 89.9);
            fmt.format("%s %s %.2f%n", "Carla", "trinta", 10.0); // linha com erro de formato
        }
        try (Scanner sc = new Scanner(arquivo, StandardCharsets.UTF_8).useLocale(Locale.US)) {
            while (sc.hasNextLine()) {
                String linha = sc.nextLine();
                try (Scanner campos = new Scanner(linha).useLocale(Locale.US)) {
                    System.out.printf("%-6s | %3d anos | saldo %8.2f%n", campos.next(), campos.nextInt(), campos.nextDouble());
                } catch (java.util.InputMismatchException e) {
                    System.out.println("Linha com formato inválido ignorada: " + linha);
                }
            }
        }
    }

    record Aluno(String nome, int matricula, double media) implements Serializable {}

    static void serializacao(Path arquivo) throws IOException {
        secao("Serialização de objetos");
        Aluno aluno = new Aluno("Leonardo", 2026, 9.1);
        try (ObjectOutputStream out = new ObjectOutputStream(Files.newOutputStream(arquivo))) {
            out.writeObject(aluno);
        }
        try (ObjectInputStream in = new ObjectInputStream(Files.newInputStream(arquivo))) {
            Aluno lido = (Aluno) in.readObject();
            System.out.println("Desserializado: " + lido + " | igual ao original? " + lido.equals(aluno));
        } catch (ClassNotFoundException e) {
            throw new IOException("Classe não encontrada na desserialização", e);
        }
    }

    static void apagarRecursivo(Path base) throws IOException {
        try (var paths = Files.walk(base)) {
            for (Path p : paths.sorted((a, b) -> b.getNameCount() - a.getNameCount()).toList()) {
                Files.deleteIfExists(p);
            }
        }
    }

    static void secao(String titulo) {
        System.out.println();
        System.out.println("== " + titulo + " ==");
    }
}
