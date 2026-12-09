import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/**
 * Lê o arquivo de novos filmes no formato:
 * title;language_id;rent_duration;rental_rate;replacement_cost
 */
public class FilmFileReader {

    public List<Film> read(String filePath) {
        List<Film> films = new ArrayList<>();
        Path path = Paths.get(filePath);

        List<String> lines;
        try {
            lines = Files.readAllLines(path);
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo '" + filePath + "': " + e.getMessage());
            return films;
        }

        int lineNumber = 0;
        for (String line : lines) {
            lineNumber++;
            if (line.isBlank() || line.toLowerCase().startsWith("title;")) {
                continue; // linha vazia ou cabeçalho
            }

            String[] fields = line.split(";");
            if (fields.length < 5) {
                System.err.println("Linha " + lineNumber + " ignorada (campos insuficientes): " + line);
                continue;
            }

            try {
                films.add(new Film(
                        fields[0].trim(),
                        Integer.parseInt(fields[1].trim()),
                        Integer.parseInt(fields[2].trim()),
                        Double.parseDouble(fields[3].trim()),
                        Double.parseDouble(fields[4].trim())));
            } catch (NumberFormatException e) {
                System.err.println("Linha " + lineNumber + " ignorada (valor numérico inválido): " + line);
            }
        }
        return films;
    }
}
