public class User {
    private String name;
    private int age;
    private String gender;
    private String password;

    public User(String name, int age, String gender, String password){
        this.name = name;
        this.age = age;
        this.gender = gender;
        this.password = password;
    }

    public String getName(){
        return name;
    }

    public int getAge(){
        return age;
    }

    public String getPassword(){ return password; }

    public void setName(String name){
        this.name = name;
    }

    public void setAge(int age){
        this.age = age;
    }

}
