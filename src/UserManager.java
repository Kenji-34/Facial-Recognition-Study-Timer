public class UserManager {
    private Database database;

    public UserManager(Database database){
        this.database = database;
    }
    public boolean register(String name, int age, String gender, String password){
        if(database.findUserByName(name)!= null){
            return false;
        }

        User user = new User(name, age, gender, password);
        database.addUser(user);
        return true;
    }

    public User login(String name, String password){
        User user = database.findUserByName(name);

        if(user == null){
            return null;
        }

        if(user.getPassword().equals(password)){
            return user;
        }
        return null;
    }
}
