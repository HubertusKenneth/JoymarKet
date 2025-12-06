package model;

public class User {
    protected String userID;
    protected String fullName;
    protected String email;
    protected String password;
    protected String phone;
    protected String address;
    protected String role;

    public User(String userID, String fullName, String email, String password, String phone, String address, String role) {
        this.userID = userID;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.address = address;
        this.role = role;
    }

    public String getuserID() {
        return userID;
    }
}
