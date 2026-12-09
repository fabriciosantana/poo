import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class Relatorio {

    public static void main(String[] args) {
        // Caminhos recebidos por parâmetro; se não forem informados, usa os padrões do enunciado
        String caminhoEntrada = args.length > 0 ? args[0] : "data/compras.txt";
        String caminhoSaida = args.length > 1 ? args[1] : "report.txt";

        Path entrada = Path.of(caminhoEntrada);
        Path saida = Path.of(caminhoSaida);

        // Listas paralelas: o índice i de clientes corresponde ao índice i de totais
        ArrayList<String> clientes = new ArrayList<>();
        ArrayList<Double> totais = new ArrayList<>();

        List<String> linhas;
        try {
            linhas = Files.readAllLines(entrada);
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo de entrada '" + entrada + "': " + e.getMessage());
            return;
        }

        int numeroLinha = 0;
        for (String linha : linhas) {
            numeroLinha++;
            String[] campos = linha.split(",");

            // Ignora linhas malformadas (menos de 3 campos)
            if (campos.length < 3) {
                System.err.println("Linha " + numeroLinha + " ignorada (malformada): " + linha);
                continue;
            }

            String nomeCliente = campos[0].trim();
            double valor;
            try {
                valor = Double.parseDouble(campos[2].trim());
            } catch (NumberFormatException e) {
                System.err.println("Linha " + numeroLinha + " ignorada (valor inválido): " + linha);
                continue;
            }

            // Acumulação por comparação de nomes nas listas paralelas
            int indice = -1;
            for (int i = 0; i < clientes.size(); i++) {
                if (clientes.get(i).equals(nomeCliente)) {
                    indice = i;
                    break;
                }
            }

            if (indice == -1) {
                clientes.add(nomeCliente);
                totais.add(valor);
            } else {
                totais.set(indice, totais.get(indice) + valor);
            }
        }

        // Monta as linhas do relatório no formato "Cliente: total"
        ArrayList<String> relatorio = new ArrayList<>();
        for (int i = 0; i < clientes.size(); i++) {
            relatorio.add(clientes.get(i) + ": " + totais.get(i));
        }

        try {
            Files.write(saida, relatorio);
            System.out.println("Relatório gravado em: " + saida.toAbsolutePath());
        } catch (IOException e) {
            System.err.println("Erro ao gravar o arquivo de saída '" + saida + "': " + e.getMessage());
        }
    }
}
