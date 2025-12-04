package expensetracker;

import java.sql.Connection;
import java.sql.DriverManager;

public class Database {

    private static final String URL = "jdbc:sqlite:expense.db";

    public static Connection getConnection() {
        try {
            // SQLite JDBC driver
            Class.forName("org.sqlite.JDBC");
            Connection conn = DriverManager.getConnection(URL);
            initialize(conn);
            return conn;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static void initialize(Connection conn) {
        String sql = """
                CREATE TABLE IF NOT EXISTS expenses (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    amount REAL,
                    category TEXT,
                    date TEXT,
                    note TEXT
                );
                """;
        try (java.sql.Statement stmt = conn.createStatement()) {
            stmt.execute(sql);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
