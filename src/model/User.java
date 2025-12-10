package model;

public class User {
    protected String idUser;
    protected String fullName;
    protected String email;
    protected String password;
    protected String phone;
    protected String address;
    protected String role;

    public User(String idUser, String fullName, String email, String password, String phone, String address, String role) {
        this.idUser = idUser;
        this.fullName = fullName;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.address = address;
        this.role = role;
    }

    public String getUserID() {
        return idUser;
    }
    
    public void editProfile(String fullName, String password, String phone, String address) {
        this.fullName = fullName;
        this.password = password;
        this.phone = phone;
        this.address = address;
    }    
}
