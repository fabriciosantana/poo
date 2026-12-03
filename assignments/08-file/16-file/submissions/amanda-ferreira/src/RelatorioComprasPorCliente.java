import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class RelatorioComprasPorCliente {

    public static void main(String[] args) {
        String caminhoEntradaStr = args.length >= 1 ? args[0] : "compras.txt";
        String caminhoSaidaStr = args.length >= 2 ? args[1] : "report.txt";

        Path entradaPath = Paths.get(caminhoEntradaStr);
        Path saidaPath = Paths.get(caminhoSaidaStr);

        ArrayList<String> clientes = new ArrayList<>();
        ArrayList<Double> totais = new ArrayList<>();

        List<String> linhas;
        try {
            linhas = Files.readAllLines(entradaPath, StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo de entrada (" + entradaPath + "): " + e.getMessage());
            return;
        }

        for (int i = 0; i < linhas.size(); i++) {
            String linha = linhas.get(i).trim();
            if (linha.isEmpty()) {
                continue;
            }

            String[] campos = linha.split(",");
            if (campos.length < 3) {
                System.err.println("Linha " + (i + 1) + " ignorada (menos de 3 campos): " + linha);
                continue;
            }

            String nomeCliente = campos[0].trim();
            String valorStr = campos[2].trim();

            if (nomeCliente.isEmpty()) {
                System.err.println("Linha " + (i + 1) + " ignorada (nome do cliente vazio): " + linha);
                continue;
            }

            double valor;
            try {
                valor = Double.parseDouble(valorStr);
            } catch (NumberFormatException e) {
                System.err.println("Linha " + (i + 1) + " ignorada (valor inválido '" + valorStr + "'): " + linha);
                continue;
            }

            int indice = clientes.indexOf(nomeCliente);
            if (indice >= 0) {
                totais.set(indice, totais.get(indice) + valor);
            } else {
                clientes.add(nomeCliente);
                totais.add(valor);
            }
        }

        ArrayList<String> linhasSaida = new ArrayList<>();
        for (int i = 0; i < clientes.size(); i++) {
            linhasSaida.add(clientes.get(i) + ": " + totais.get(i));
        }

        try {
            Files.write(saidaPath, linhasSaida, StandardCharsets.UTF_8);
            System.out.println("Relatório gerado com sucesso em: " + saidaPath.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Erro ao gravar o arquivo de saída (" + saidaPath + "): " + e.getMessage());
        }
    }
}