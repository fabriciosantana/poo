import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;

/**
 * IDP Flix: importa novos filmes, reajusta o valor de locação em 10%
 * e lista os filmes com duração de locação igual a 99.
 *
 * Conexão configurável por variáveis de ambiente:
 * DB_URL (padrão jdbc:postgresql://localhost:5432/dvd_rental), DB_USER, DB_PASSWORD.
 *
 * Uso: java -cp out:postgresql-42.7.6.jar IdpFlix [arquivoFilmes]
 */
public class IdpFlix {

    private static final String URL = env("DB_URL", "jdbc:postgresql://localhost:5432/dvd_rental");
    private static final String USER = env("DB_USER", "postgres");
    private static final String PASSWORD = env("DB_PASSWORD", "postgres");

    private static final String INSERT_SQL =
            "INSERT INTO film (title, language_id, rental_duration, rental_rate, replacement_cost) VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE_SQL = "UPDATE film SET rental_rate = rental_rate * 1.1";
    // No dvd_rental a coluna se chama rental_duration (o enunciado escreve rent_duration)
    private static final String SELECT_SQL = "SELECT title, rental_rate FROM film WHERE rental_duration = ?";

    public static void main(String[] args) {
        String filePath = args.length > 0 ? args[0] : "data/new_films.txt";
        List<Film> films = new FilmFileReader().read(filePath);
        System.out.println(films.size() + " filme(s) lido(s) de " + filePath);

        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD)) {
            int inserted = importFilms(connection, films);
            System.out.println(inserted + " filme(s) importado(s).");

            int updated = increaseRentalRate(connection);
            System.out.println(updated + " filme(s) com valor de locação reajustado em 10%.");

            System.out.println();
            System.out.println("Filmes com duração de locação igual a 99:");
            listByRentalDuration(connection, 99);
        } catch (SQLException e) {
            System.err.println("Erro de banco de dados: " + e.getMessage());
        }
    }

    static int importFilms(Connection connection, List<Film> films) throws SQLException {
        int count = 0;
        try (PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
            for (Film film : films) {
                statement.setString(1, film.getTitle());
                statement.setInt(2, film.getLanguageId());
                statement.setInt(3, film.getRentalDuration());
                statement.setDouble(4, film.getRentalRate());
                statement.setDouble(5, film.getReplacementCost());
                count += statement.executeUpdate();
            }
        }
        return count;
    }

    static int increaseRentalRate(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
            return statement.executeUpdate();
        }
    }

    static void listByRentalDuration(Connection connection, int duration) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_SQL)) {
            statement.setInt(1, duration);
            try (ResultSet resultSet = statement.executeQuery()) {
                boolean found = false;
                while (resultSet.next()) {
                    found = true;
                    System.out.printf("%-40s %8.2f%n", resultSet.getString("title"), resultSet.getDouble("rental_rate"));
                }
                if (!found) {
                    System.out.println("(nenhum filme encontrado)");
                }
            }
        }
    }

    private static String env(String name, String defaultValue) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? defaultValue : value;
    }
}
