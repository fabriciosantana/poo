import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class PurchaseReport {

    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Uso: java PurchaseReport <arquivo_entrada> <arquivo_saida>");
            return;
        }

        Path inputPath = Path.of(args[0]);
        Path outputPath = Path.of(args[1]);

        ArrayList<String> clients = new ArrayList<>();
        ArrayList<Double> totals = new ArrayList<>();

        List<String> lines;
        try {
            lines = Files.readAllLines(inputPath);
        } catch (IOException e) {
            System.out.println("Erro ao ler o arquivo de entrada: " + e.getMessage());
            return;
        }

        for (String line : lines) {
            String[] fields = line.split(",", -1);
            if (fields.length < 3) {
                continue; 
            }

            String client = fields[0].trim();
            double value;
            try {
                value = Double.parseDouble(fields[2].trim());
            } catch (NumberFormatException e) {
                System.out.println("Valor inválido ignorado: " + line);
                continue;
            }

            int index = clients.indexOf(client);
            if (index == -1) {
                clients.add(client);
                totals.add(value);
            } else {
                totals.set(index, totals.get(index) + value);
            }
        }

        List<String> report = new ArrayList<>();
        for (int i = 0; i < clients.size(); i++) {
            report.add(clients.get(i) + ": " + totals.get(i));
        }

        try {
            Files.write(outputPath, report);
            System.out.println("Relatório gravado em: " + outputPath);
        } catch (IOException e) {
            System.out.println("Erro ao gravar o arquivo de saída: " + e.getMessage());
        }
    }
}
