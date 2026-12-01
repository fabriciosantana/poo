import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.Driver;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Savepoint;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Demonstrações do prompt 09 — JDBC (PostgreSQL).
 * Cria as tabelas editora/autor/livro e conta, executa CRUD, batch, mapper,
 * paginação, transação com rollback e savepoint.
 *
 * Execução: java -cp out:postgresql-42.7.6.jar JdbcDemo   (lê db.properties)
 */
public class JdbcDemo {

    record Livro(Integer id, String titulo, String autor, BigDecimal preco) {}

    @FunctionalInterface
    interface RowMapper<T> {
        T map(ResultSet rs) throws SQLException;
    }

    public static void main(String[] args) throws SQLException {
        versaoDoDriver();
        try (Connection conn = JdbcUtils.getConnection()) {
            DatabaseMetaData meta = conn.getMetaData();
            System.out.println("Conectado: " + meta.getDatabaseProductName() + " " + meta.getDatabaseProductVersion());

            criarEsquema(conn);
            crud(conn);
            batchInsert(conn, 2_000);
            paginar(conn, 2, 5);
            transferir(conn, 1, 2, new BigDecimal("50.00"));
            transferir(conn, 1, 2, new BigDecimal("999.00"));
            savepoint(conn);
        }
    }

    static void versaoDoDriver() {
        secao("Driver JDBC");
        for (Driver d : Collections.list(DriverManager.getDrivers())) {
            System.out.println(d.getClass().getName() + " versão " + d.getMajorVersion() + "." + d.getMinorVersion());
        }
    }

    static void criarEsquema(Connection conn) throws SQLException {
        secao("Esquema Editora / Autor / Livro");
        try (Statement st = conn.createStatement()) {
            st.execute("DROP TABLE IF EXISTS livro, autor, editora, conta");
            st.execute("CREATE TABLE editora (id SERIAL PRIMARY KEY, nome VARCHAR(100) NOT NULL UNIQUE)");
            st.execute("CREATE TABLE autor (id SERIAL PRIMARY KEY, nome VARCHAR(100) NOT NULL)");
            st.execute("""
                    CREATE TABLE livro (
                      id SERIAL PRIMARY KEY,
                      titulo VARCHAR(200) NOT NULL,
                      preco NUMERIC(8,2) CHECK (preco >= 0),
                      autor_id INT NOT NULL REFERENCES autor(id),
                      editora_id INT NOT NULL REFERENCES editora(id))""");
            st.execute("CREATE TABLE conta (id INT PRIMARY KEY, titular VARCHAR(60), saldo NUMERIC(10,2) CHECK (saldo >= 0))");
            st.execute("INSERT INTO editora (nome) VALUES ('Pearson'), ('Novatec')");
            st.execute("INSERT INTO autor (nome) VALUES ('Deitel'), ('Robert C. Martin')");
            st.execute("INSERT INTO conta VALUES (1, 'Ana', 100.00), (2, 'Bruno', 20.00)");
        }
        System.out.println("Tabelas criadas com PK, FK, UNIQUE e CHECK");
    }

    static void crud(Connection conn) throws SQLException {
        secao("CRUD com PreparedStatement");
        int id;
        String insert = "INSERT INTO livro (titulo, preco, autor_id, editora_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, "Java: How to Program");
            ps.setBigDecimal(2, new BigDecimal("399.90"));
            ps.setInt(3, 1);
            ps.setInt(4, 1);
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                keys.next();
                id = keys.getInt(1);
            }
        }
        System.out.println("INSERT -> id " + id);

        try (PreparedStatement ps = conn.prepareStatement("UPDATE livro SET preco = ? WHERE id = ?")) {
            ps.setBigDecimal(1, new BigDecimal("349.90"));
            ps.setInt(2, id);
            System.out.println("UPDATE -> " + ps.executeUpdate() + " linha(s)");
        }

        System.out.println("SELECT -> " + consultar(conn, "SELECT l.id, l.titulo, a.nome AS autor, l.preco "
                + "FROM livro l JOIN autor a ON a.id = l.autor_id WHERE l.id = ?", JdbcDemo::mapLivro, id));

        // SQL injection evitada: o valor malicioso é tratado como texto literal
        String malicioso = "x' OR '1'='1";
        System.out.println("Busca com entrada maliciosa -> " + consultar(conn,
                "SELECT l.id, l.titulo, a.nome AS autor, l.preco FROM livro l JOIN autor a ON a.id = l.autor_id WHERE titulo = ?",
                JdbcDemo::mapLivro, malicioso).size() + " resultado(s)");

        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM livro WHERE id = ?")) {
            ps.setInt(1, id);
            System.out.println("DELETE -> " + ps.executeUpdate() + " linha(s)");
        }

        try (PreparedStatement ps = conn.prepareStatement(insert)) {
            ps.setString(1, "Livro órfão");
            ps.setNull(2, java.sql.Types.NUMERIC);
            ps.setInt(3, 999); // autor inexistente
            ps.setInt(4, 1);
            ps.executeUpdate();
        } catch (SQLException e) {
            System.out.println("Integridade referencial bloqueou INSERT (SQLState " + e.getSQLState() + ")");
        }
    }

    /** Mapper genérico ResultSet -> DTO, reaproveitado por qualquer consulta. */
    static <T> List<T> consultar(Connection conn, String sql, RowMapper<T> mapper, Object... params) throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            for (int i = 0; i < params.length; i++) {
                ps.setObject(i + 1, params[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                List<T> lista = new ArrayList<>();
                while (rs.next()) {
                    lista.add(mapper.map(rs));
                }
                return lista;
            }
        }
    }

    static Livro mapLivro(ResultSet rs) throws SQLException {
        BigDecimal preco = rs.getBigDecimal("preco"); // getBigDecimal retorna null para NULL
        return new Livro(rs.getInt("id"), rs.getString("titulo"), rs.getString("autor"), preco);
    }

    static void batchInsert(Connection conn, int quantidade) throws SQLException {
        secao("Batch insert vs inserção individual (" + quantidade + " linhas cada)");
        String sql = "INSERT INTO livro (titulo, preco, autor_id, editora_id) VALUES (?, ?, 2, 2)";
        boolean autoCommit = conn.getAutoCommit();
        conn.setAutoCommit(false);
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            long t0 = System.nanoTime();
            for (int i = 0; i < quantidade; i++) {
                ps.setString(1, "Individual " + i);
                ps.setBigDecimal(2, BigDecimal.TEN);
                ps.executeUpdate();
            }
            long individual = System.nanoTime() - t0;

            t0 = System.nanoTime();
            for (int i = 0; i < quantidade; i++) {
                ps.setString(1, "Batch " + i);
                ps.setBigDecimal(2, BigDecimal.ONE);
                ps.addBatch();
            }
            ps.executeBatch();
            long batch = System.nanoTime() - t0;
            conn.commit();
            System.out.printf("Individual: %d ms | Batch: %d ms (%.1fx mais rápido)%n",
                    individual / 1_000_000, batch / 1_000_000, (double) individual / batch);
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(autoCommit);
        }
    }

    static void paginar(Connection conn, int pagina, int tamanho) throws SQLException {
        secao("Paginação com LIMIT/OFFSET (página " + pagina + ", " + tamanho + " por página)");
        List<String> titulos = consultar(conn, "SELECT titulo FROM livro ORDER BY id LIMIT ? OFFSET ?",
                rs -> rs.getString("titulo"), tamanho, (pagina - 1) * tamanho);
        System.out.println(titulos);

        try (Statement st = conn.createStatement(ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
             ResultSet rs = st.executeQuery("SELECT titulo FROM livro ORDER BY id")) {
            rs.last();
            int total = rs.getRow();
            rs.absolute((pagina - 1) * tamanho + 1);
            System.out.println("ResultSet rolável: total " + total + " linhas, 1º da página = " + rs.getString(1));
        }
    }

    static void transferir(Connection conn, int origem, int destino, BigDecimal valor) throws SQLException {
        secao("Transação: transferir " + valor + " da conta " + origem + " para " + destino);
        conn.setAutoCommit(false);
        try (PreparedStatement debito = conn.prepareStatement("UPDATE conta SET saldo = saldo - ? WHERE id = ?");
             PreparedStatement credito = conn.prepareStatement("UPDATE conta SET saldo = saldo + ? WHERE id = ?")) {
            credito.setBigDecimal(1, valor);
            credito.setInt(2, destino);
            credito.executeUpdate();
            debito.setBigDecimal(1, valor);
            debito.setInt(2, origem);
            debito.executeUpdate(); // CHECK (saldo >= 0) falha se não houver saldo
            conn.commit();
            System.out.println("COMMIT realizado");
        } catch (SQLException e) {
            conn.rollback();
            System.out.println("ROLLBACK: " + e.getMessage().lines().findFirst().orElse(""));
        } finally {
            conn.setAutoCommit(true);
        }
        System.out.println("Saldos: " + consultar(conn, "SELECT titular || '=' || saldo AS s FROM conta ORDER BY id",
                rs -> rs.getString("s")));
    }

    static void savepoint(Connection conn) throws SQLException {
        secao("Savepoint");
        conn.setAutoCommit(false);
        try (Statement st = conn.createStatement()) {
            st.executeUpdate("INSERT INTO editora (nome) VALUES ('Casa do Código')");
            Savepoint sp = conn.setSavepoint("antes_da_duplicada");
            try {
                st.executeUpdate("INSERT INTO editora (nome) VALUES ('Pearson')"); // viola UNIQUE
            } catch (SQLException e) {
                conn.rollback(sp); // desfaz só a parte que falhou
                System.out.println("Rollback parcial até o savepoint");
            }
            conn.commit();
        } finally {
            conn.setAutoCommit(true);
        }
        System.out.println("Editoras: " + consultar(conn, "SELECT nome FROM editora ORDER BY id", rs -> rs.getString(1)));
    }

    static void secao(String titulo) {
        System.out.println();
        System.out.println("== " + titulo + " ==");
    }
}
