import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

// Lê o arquivo de texto no formato: title;language_id;rent_duration;rental_rate;replacement_cost
public class FilmFileReader {

    public static List<Film> readFilms(String filePath) {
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

            // Ignora linhas em branco e a linha de cabeçalho, se existir
            if (line.isBlank() || line.toLowerCase().startsWith("title;")) {
                continue;
            }

            String[] fields = line.split(";");
            if (fields.length < 5) {
                System.err.println("Linha " + lineNumber + " ignorada (campos insuficientes): " + line);
                continue;
            }

            try {
                String title = fields[0].trim();
                int languageId = Integer.parseInt(fields[1].trim());
                int rentalDuration = Integer.parseInt(fields[2].trim());
                double rentalRate = Double.parseDouble(fields[3].trim());
                double replacementCost = Double.parseDouble(fields[4].trim());

                films.add(new Film(title, languageId, rentalDuration, rentalRate, replacementCost));
            } catch (NumberFormatException e) {
                System.err.println("Linha " + lineNumber + " ignorada (valor numérico inválido): " + line);
            }
        }

        return films;
    }
}
