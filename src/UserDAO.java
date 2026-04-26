import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {
    private Connection connection;

    public UserDAO(){
        connection = DatabaseConnection.getInstance();
    }

    public void createTable() {

    }
    public void insert(User user){

    }
    public void update(User user){

    }
    public void delete(int id) {

    }
    public List<User> getAll() {
        List<User> users = new ArrayList<>();
        return users;
    }

    public User getById(int id) {

        return null;
    }
    public User getByName(String name){

        return null;
    }

    public void connectionClose() {
        try {
            connection.close();
        } catch (SQLException e) {
            System.err.println(e.getMessage());

        }
    }
}
