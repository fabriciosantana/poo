import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Relatório de compras por cliente.
 *
 * Lê um arquivo no formato "nomeCliente,nomeProduto,valor", acumula o total
 * comprado por cliente usando duas listas paralelas e grava o relatório.
 *
 * Uso: java PurchaseReport [arquivoEntrada] [arquivoSaida]
 * Padrão: data/compras.txt e report.txt
 */
public class PurchaseReport {

    public static void main(String[] args) {
        Path input = Path.of(args.length > 0 ? args[0] : "data/compras.txt");
        Path output = Path.of(args.length > 1 ? args[1] : "report.txt");

        List<String> lines;
        try {
            lines = Files.readAllLines(input, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo de entrada '" + input + "': " + e.getMessage());
            return;
        }

        // Listas paralelas: clients.get(i) corresponde a totals.get(i)
        ArrayList<String> clients = new ArrayList<>();
        ArrayList<Double> totals = new ArrayList<>();

        int lineNumber = 0;
        for (String line : lines) {
            lineNumber++;
            if (line.isBlank()) {
                continue;
            }

            String[] fields = line.split(",");
            if (fields.length < 3) {
                System.err.println("Linha " + lineNumber + " ignorada (malformada): " + line);
                continue;
            }

            String client = fields[0].trim();
            double value;
            try {
                value = Double.parseDouble(fields[2].trim());
            } catch (NumberFormatException e) {
                System.err.println("Linha " + lineNumber + " ignorada (valor inválido): " + line);
                continue;
            }

            // Procura o cliente comparando os nomes na lista paralela
            int index = -1;
            for (int i = 0; i < clients.size(); i++) {
                if (clients.get(i).equals(client)) {
                    index = i;
                    break;
                }
            }

            if (index == -1) {
                clients.add(client);
                totals.add(value);
            } else {
                totals.set(index, totals.get(index) + value);
            }
        }

        ArrayList<String> report = new ArrayList<>();
        for (int i = 0; i < clients.size(); i++) {
            report.add(clients.get(i) + ": " + totals.get(i));
        }

        try {
            Files.write(output, report, StandardCharsets.UTF_8);
            System.out.println("Relatório gravado em " + output.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Erro ao gravar o arquivo de saída '" + output + "': " + e.getMessage());
        }
    }
}
