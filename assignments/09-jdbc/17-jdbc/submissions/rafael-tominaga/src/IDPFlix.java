import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Properties;

public class IDPFlix {

    private static final String SQL_INSERT =
            "INSERT INTO film (title, language_id, rental_duration, rental_rate, replacement_cost) VALUES (?, ?, ?, ?, ?)";

    private static final String SQL_UPDATE =
            "UPDATE film SET rental_rate = rental_rate * 1.1";

    // Obs.: no banco dvd_rental a coluna se chama rental_duration (o enunciado escreve rent_duration)
    private static final String SQL_SELECT =
            "SELECT title, rental_rate FROM film WHERE rental_duration = ?";

    public static void main(String[] args) {
        // Caminhos opcionais por parâmetro: arquivo de filmes e arquivo de configuração
        String filmsPath = args.length > 0 ? args[0] : "data/new_films.txt";
        String configPath = args.length > 1 ? args[1] : "db.properties";

        // Configuração da conexão (url, user, password), como visto em aula
        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(Paths.get(configPath))) {
            props.load(in);
        } catch (IOException e) {
            System.err.println("Erro ao ler o arquivo de configuração '" + configPath + "': " + e.getMessage());
            return;
        }

        String url = props.getProperty("url");
        String user = props.getProperty("user");
        String password = props.getProperty("password");

        // 1. Leitura do arquivo de texto
        List<Film> films = FilmFileReader.readFilms(filmsPath);
        System.out.println("Filmes lidos do arquivo: " + films.size());

        try (Connection conn = DriverManager.getConnection(url, user, password)) {
            importFilms(conn, films);
            updateRentalRates(conn);
            listFilmsByRentalDuration(conn, 99);
        } catch (SQLException e) {
            System.err.println("Erro de banco de dados: " + e.getMessage());
        }
    }

    // 2. Importa os filmes para a tabela film
    private static void importFilms(Connection conn, List<Film> films) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(SQL_INSERT)) {
            for (Film film : films) {
                stmt.setString(1, film.getTitle());
                stmt.setInt(2, film.getLanguageId());
                stmt.setInt(3, film.getRentalDuration());
                stmt.setDouble(4, film.getRentalRate());
                stmt.setDouble(5, film.getReplacementCost());
                stmt.addBatch();
            }
            int[] results = stmt.executeBatch();
            System.out.println("Filmes inseridos: " + results.length);
        }
    }

    // 3. Atualiza em 10% o valor de locação de todos os filmes
    private static void updateRentalRates(Connection conn) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(SQL_UPDATE)) {
            int updated = stmt.executeUpdate();
            System.out.println("Filmes com rental_rate atualizado: " + updated);
        }
    }

    // 4. Lista título e valor de locação dos filmes com a duração informada
    private static void listFilmsByRentalDuration(Connection conn, int rentalDuration) throws SQLException {
        try (PreparedStatement stmt = conn.prepareStatement(SQL_SELECT)) {
            stmt.setInt(1, rentalDuration);
            try (ResultSet rs = stmt.executeQuery()) {
                System.out.println("\nFilmes com duração de locação = " + rentalDuration + ":");
                System.out.printf("%-40s %s%n", "title", "rental_rate");
                int count = 0;
                while (rs.next()) {
                    System.out.printf("%-40s %.2f%n", rs.getString("title"), rs.getDouble("rental_rate"));
                    count++;
                }
                if (count == 0) {
                    System.out.println("(nenhum filme encontrado)");
                }
            }
        }
    }
}
