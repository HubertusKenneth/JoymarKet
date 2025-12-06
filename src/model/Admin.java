package model;

public class Admin extends User {
    private String emergencyContact;

    public Admin(String idUser, String fullName, String email, String password, String phone, String address, String emergencyContact) {
        super(idUser, fullName, email, password, phone, address, "Admin");
        this.emergencyContact = emergencyContact;
    }
}
