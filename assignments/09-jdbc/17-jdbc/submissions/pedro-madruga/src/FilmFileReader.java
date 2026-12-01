import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

public class FilmFileReader {

    private static final String SEPARATOR = ";";

    public List<Film> read(String filePath) {
        List<Film> films = new ArrayList<>();
        Path path = Paths.get(filePath);

        List<String> lines;
        try {
            lines = Files.readAllLines(path);
        } catch (IOException e) {
            System.out.println("Erro ao ler o arquivo " + filePath + ": " + e.getMessage());
            return films; 
        }

        for (String line : lines) {
            if (line.isBlank()) {
                continue;
            }
            String[] fields = line.split(SEPARATOR, -1);
            try {
                films.add(new Film(
                        fields[0].trim(),
                        Integer.parseInt(fields[1].trim()),
                        Integer.parseInt(fields[2].trim()),
                        Double.parseDouble(fields[3].trim()),
                        Double.parseDouble(fields[4].trim())));
            } catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
                System.out.println("Linha inválida ignorada: " + line);
            }
        }
        return films;
    }
}
