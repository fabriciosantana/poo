import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Centraliza a obtenção e o fechamento seguro de recursos JDBC.
 * As credenciais vêm de um arquivo .properties (nunca fixas no código).
 */
public final class JdbcUtils {

    private static Properties props;

    private JdbcUtils() {
    }

    /** Carrega db.properties (ou db-{env}.properties se APP_ENV estiver definido: dev, stage, prod). */
    public static synchronized void load(Path arquivo) {
        try (InputStream in = Files.newInputStream(arquivo)) {
            Properties p = new Properties();
            p.load(in);
            props = p;
        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível ler " + arquivo, e);
        }
    }

    public static Connection getConnection() throws SQLException {
        if (props == null) {
            String env = System.getenv("APP_ENV");
            load(Path.of(env == null ? "db.properties" : "db-" + env + ".properties"));
        }
        Properties credenciais = new Properties();
        credenciais.setProperty("user", props.getProperty("db.user"));
        credenciais.setProperty("password", props.getProperty("db.password"));
        return DriverManager.getConnection(props.getProperty("db.url"), credenciais);
    }

    /** Fecha qualquer recurso sem deixar uma falha no close() esconder outra. */
    public static void closeQuietly(AutoCloseable... recursos) {
        for (AutoCloseable r : recursos) {
            if (r != null) {
                try {
                    r.close();
                } catch (Exception e) {
                    System.err.println("Falha ao fechar recurso: " + e.getMessage());
                }
            }
        }
    }
}
