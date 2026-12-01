import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Properties;

public class FilmApp {

    private static final String DEFAULT_FILE = "data/new_films.txt";
    private static final String DEFAULT_CONFIG = "db.properties";

    private static final String INSERT_SQL =
            "INSERT INTO film (title, language_id, rental_duration, rental_rate, replacement_cost) VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE_SQL =
            "UPDATE film SET rental_rate = rental_rate * 1.1";
    private static final String SELECT_SQL =
            "SELECT title, rental_rate FROM film WHERE rental_duration = 99";

    public static void main(String[] args) {
        String filePath = args.length > 0 ? args[0] : DEFAULT_FILE;
        String configPath = args.length > 1 ? args[1] : DEFAULT_CONFIG;

        Properties config = loadConfig(configPath);
        if (config == null) {
            return;
        }

        List<Film> films = new FilmFileReader().read(filePath);
        System.out.println("Filmes lidos do arquivo: " + films.size());

        
        try (Connection connection = DriverManager.getConnection(
                config.getProperty("db.url"),
                config.getProperty("db.user"),
                config.getProperty("db.password"))) {

            insertFilms(connection, films);
            updateRentalRates(connection);
            listFilmsWithRentalDuration99(connection);

        } catch (SQLException e) {
            System.out.println("Erro de banco de dados: " + e.getMessage());
        }
    }

    private static void insertFilms(Connection connection, List<Film> films) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(INSERT_SQL)) {
            for (Film film : films) {
                statement.setString(1, film.getTitle());
                statement.setInt(2, film.getLanguageId());
                statement.setInt(3, film.getRentalDuration());
                statement.setDouble(4, film.getRentalRate());
                statement.setDouble(5, film.getReplacementCost());
                statement.executeUpdate();
            }
        }
        System.out.println("Filmes inseridos no banco de dados.");
    }

    private static void updateRentalRates(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(UPDATE_SQL)) {
            int updated = statement.executeUpdate();
            System.out.println("Valor de locação atualizado em 10% para " + updated + " filmes.");
        }
    }

    private static void listFilmsWithRentalDuration99(Connection connection) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(SELECT_SQL);
             ResultSet resultSet = statement.executeQuery()) {
            System.out.println();
            System.out.println("Filmes com duração de locação igual a 99:");
            while (resultSet.next()) {
                System.out.println(resultSet.getString("title") + " - " + resultSet.getDouble("rental_rate"));
            }
        }
    }

    private static Properties loadConfig(String configPath) {
        Properties properties = new Properties();
        try (FileInputStream input = new FileInputStream(configPath)) {
            properties.load(input);
            return properties;
        } catch (IOException e) {
            System.out.println("Erro ao ler a configuração do banco (" + configPath + "): " + e.getMessage());
            return null;
        }
    }
}
