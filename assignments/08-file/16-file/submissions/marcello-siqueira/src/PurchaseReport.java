import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class PurchaseReport {

    public static void main(String[] args) {
        // args[0] = arquivo de entrada, args[1] = arquivo de saída
        Path input = Path.of(args.length > 0 ? args[0] : "../../data/compras.txt");
        Path output = Path.of(args.length > 1 ? args[1] : "report.txt");

        ArrayList<String> clients = new ArrayList<>();
        ArrayList<Double> totals = new ArrayList<>();

        List<String> lines;
        try {
            lines = Files.readAllLines(input);
        } catch (IOException e) {
            System.out.println("Erro ao ler o arquivo " + input + ": " + e.getMessage());
            return;
        }

        for (String line : lines) {
            String[] fields = line.split(",");
            if (fields.length < 3) {
                System.out.println("Linha ignorada (menos de 3 campos): " + line);
                continue;
            }

            double value;
            try {
                value = Double.parseDouble(fields[2].trim());
            } catch (NumberFormatException e) {
                System.out.println("Linha ignorada (valor inválido): " + line);
                continue;
            }

            String client = fields[0].trim();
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
            Files.write(output, report);
            System.out.println("Relatório gravado em " + output);
        } catch (IOException e) {
            System.out.println("Erro ao gravar o arquivo " + output + ": " + e.getMessage());
        }
    }
}
