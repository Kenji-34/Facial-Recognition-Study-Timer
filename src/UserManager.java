import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.ResultSet;

public class UserManager {
    private Connection connection;

    public UserManager() {
        connection = DatabaseConnection.getInstance();
    }

    public boolean register(String name, int age, String gender, String password) {
    return false;
    }
    public User login(String name, String password) {
        return null;
    }
}
