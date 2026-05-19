package tour.system.entity;

public class User {
    private String uid;
    private String login;
    private String password;
    private String name;
    private String email;
    private String role; // ADMIN, CLIENT

    public User() {}
    public User(String uid, String login, String password, String name, String email, String role) {
        this.uid = uid; this.login = login; this.password = password;
        this.name = name; this.email = email; this.role = role;
    }

    public String getUid()      { return uid; }
    public String getLogin()    { return login; }
    public String getPassword() { return password; }
    public String getName()     { return name; }
    public String getEmail()    { return email; }
    public String getRole()     { return role; }

    public void setUid(String uid)           { this.uid = uid; }
    public void setLogin(String login)       { this.login = login; }
    public void setPassword(String p)        { this.password = p; }
    public void setName(String name)         { this.name = name; }
    public void setEmail(String email)       { this.email = email; }
    public void setRole(String role)         { this.role = role; }
}
