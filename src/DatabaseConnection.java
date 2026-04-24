import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static Connection instance = null;

    private DatabaseConnection(){
    }

    public static Connection getInstance() {
        if (instance == null) {
            String url = "jdbc:sqlite:study_app.db";

            try {
                instance = DriverManager.getConnection(url);
            } catch (SQLException e) {
                System.err.println("Database connection failed: " + e.getMessage());
            }


        }
        return instance;
    }
}
