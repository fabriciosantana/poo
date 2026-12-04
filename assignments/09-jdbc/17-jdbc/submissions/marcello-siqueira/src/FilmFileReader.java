import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class FilmFileReader {

    // Formato: title;language_id;rent_duration;rental_rate;replacement_cost
    public static List<Film> read(String filePath) {
        List<Film> films = new ArrayList<>();
        try {
            List<String> lines = Files.readAllLines(Paths.get(filePath));
            // a primeira linha é o cabeçalho
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i).trim();
                if (line.isEmpty()) {
                    continue;
                }
                String[] fields = line.split(";");
                try {
                    films.add(new Film(
                            fields[0],
                            Integer.parseInt(fields[1]),
                            Integer.parseInt(fields[2]),
                            Double.parseDouble(fields[3]),
                            Double.parseDouble(fields[4])));
                } catch (NumberFormatException | ArrayIndexOutOfBoundsException e) {
                    System.out.println("Linha " + (i + 1) + " ignorada, formato inválido: " + line);
                }
            }
        } catch (IOException e) {
            System.out.println("Erro ao ler o arquivo " + filePath + ": " + e.getMessage());
        }
        return films;
    }
}
