import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Handles the JDBC connection and creates the tables on first run.
 * The database is a single file (exam_analysis.db) so data persists
 * after the application is closed and reopened.
 */
public class DBConnection {
    private static final String URL = "jdbc:sqlite:exam_analysis.db";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.sqlite.JDBC");          // load the SQLite JDBC driver
        } catch (ClassNotFoundException e) {
            throw new SQLException("SQLite JDBC driver not found. Add the jar from the lib folder to the classpath.");
        }
        Connection con = DriverManager.getConnection(URL);
        try (Statement st = con.createStatement()) {
            st.execute("PRAGMA foreign_keys = ON");    // enforce foreign key
        }
        return con;
    }

    public static void initDatabase() throws SQLException {
        String createExams =
            "CREATE TABLE IF NOT EXISTS exams (" +
            " exam_id INTEGER PRIMARY KEY AUTOINCREMENT," +
            " exam_name TEXT NOT NULL UNIQUE)";

        String createRecords =
            "CREATE TABLE IF NOT EXISTS test_records (" +
            " record_id INTEGER PRIMARY KEY AUTOINCREMENT," +
            " exam_id INTEGER NOT NULL," +
            " subject TEXT NOT NULL," +
            " test_date TEXT NOT NULL," +
            " marks REAL NOT NULL," +
            " max_marks REAL NOT NULL," +
            " accuracy REAL NOT NULL CHECK (accuracy >= 0 AND accuracy <= 100)," +
            " weak_points TEXT," +
            " mistakes TEXT," +
            " FOREIGN KEY (exam_id) REFERENCES exams(exam_id))";

        String insertExams =
            "INSERT OR IGNORE INTO exams (exam_name) VALUES ('CDS'), ('AFCAT'), ('CAPF'), ('CSE')";

        try (Connection con = getConnection(); Statement st = con.createStatement()) {
            st.execute(createExams);
            st.execute(createRecords);
            st.execute(insertExams);
        }
    }
}
