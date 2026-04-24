import java.util.ArrayList;
import java.util.List;

public class Database {
    private List<User> users;

    public Database(){
        users = new ArrayList<>();
    }

    public void addUser(User user){
        users.add(user);
    }

    public User findUserByName(String name){
        for(User user : users){
            if(user.getName().equalsIgnoreCase(name)){
                return user;
            }
        }
        return null;
    }
    public List<User> getAllUsers(){
        return users;
    }


}
