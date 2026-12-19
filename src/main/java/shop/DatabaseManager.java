package shop;

import org.sqlite.SQLiteConfig;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.*;

public final class DatabaseManager {
    private final Path file;

    public DatabaseManager(Path file) {
        this.file = file;
    }

    public Connection connect() throws SQLException {
        SQLiteConfig config = new SQLiteConfig();
        config.enforceForeignKeys(true);
        config.setTransactionMode(SQLiteConfig.TransactionMode.IMMEDIATE);
        return DriverManager.getConnection("jdbc:sqlite:" + file, config.toProperties());
    }

    public void initialize() throws SQLException, IOException {
        String schema = Files.readString(Path.of("database/schema.sql"));
        transaction(db -> {
            try (Statement statement = db.createStatement()) {
                for (String sql : schema.split(";")) {
                    if (!sql.isBlank()) statement.execute(sql);
                }
            }
            return null;
        });
    }

    @FunctionalInterface
    public interface Operation<T> {
        T run(Connection db) throws SQLException;
    }

    public <T> T transaction(Operation<T> operation) throws SQLException {
        try (Connection db = connect()) {
            db.setAutoCommit(false);
            try {
                T result = operation.run(db);
                db.commit();
                return result;
            } catch (SQLException | RuntimeException error) {
                db.rollback();
                throw error;
            }
        }
    }
}
