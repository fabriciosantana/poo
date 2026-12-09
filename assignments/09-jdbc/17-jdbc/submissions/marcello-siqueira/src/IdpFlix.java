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

public class IdpFlix {

    private static final String INSERT_SQL =
            "INSERT INTO film (title, language_id, rental_duration, rental_rate, replacement_cost) VALUES (?, ?, ?, ?, ?)";
    private static final String UPDATE_SQL = "UPDATE film SET rental_rate = rental_rate * 1.1";
    // o enunciado escreve rent_duration, mas a coluna da tabela film é rental_duration
    private static final String SELECT_SQL = "SELECT title, rental_rate FROM film WHERE rental_duration = 99";

    public static void main(String[] args) {
        List<Film> films = FilmFileReader.read("data/new_films.txt");
        if (films.isEmpty()) {
            System.out.println("Nenhum filme para importar.");
            return;
        }

        Properties props = new Properties();
        try (InputStream in = Files.newInputStream(Paths.get("db.properties"))) {
            props.load(in);
        } catch (IOException e) {
            System.out.println("Erro ao ler db.properties: " + e.getMessage());
            return;
        }

        try (Connection conn = DriverManager.getConnection(
                props.getProperty("url"), props.getProperty("user"), props.getProperty("password"))) {

            // importação e reajuste juntos: ou entra tudo, ou nada
            conn.setAutoCommit(false);
            try {
                int inserted = insertFilms(conn, films);
                System.out.println(inserted + " filmes importados.");

                int updated = updateRentalRate(conn);
                System.out.println(updated + " filmes com valor de locação reajustado em 10%.");

                conn.commit();
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            }

            listFilmsWithDuration99(conn);

        } catch (SQLException e) {
            System.out.println("Erro de banco de dados: " + e.getMessage());
        }
    }

    private static int insertFilms(Connection conn, List<Film> films) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {
            for (Film film : films) {
                ps.setString(1, film.getTitle());
                ps.setInt(2, film.getLanguageId());
                ps.setInt(3, film.getRentalDuration());
                ps.setDouble(4, film.getRentalRate());
                ps.setDouble(5, film.getReplacementCost());
                ps.addBatch();
            }
            return ps.executeBatch().length;
        }
    }

    private static int updateRentalRate(Connection conn) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(UPDATE_SQL)) {
            return ps.executeUpdate();
        }
    }

    private static void listFilmsWithDuration99(Connection conn) throws SQLException {
        System.out.println();
        System.out.println("Filmes com duração de locação igual a 99:");
        try (PreparedStatement ps = conn.prepareStatement(SELECT_SQL);
             ResultSet rs = ps.executeQuery()) {
            int count = 0;
            while (rs.next()) {
                System.out.printf("%-40s %6.2f%n", rs.getString("title"), rs.getDouble("rental_rate"));
                count++;
            }
            if (count == 0) {
                System.out.println("(nenhum filme encontrado)");
            }
        }
    }
}
