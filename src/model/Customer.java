package model;

public class Customer extends User {
    private double balance;

    public Customer(String idUser, String fullName, String email, String password, String phone, String address, double balance) {
        super(idUser, fullName, email, password, phone, address, "Customer");
        this.balance = balance;
    }

    public double getBalance() {
        return balance;
    }
    
    public boolean topUpBalance(double amount) {
        if (amount > 0) {
            this.balance += amount;
            System.out.println("Top up berhasil. Saldo baru: " + this.balance);
            return true;
        } else {
            System.out.println("Jumlah top up harus positif.");
            return false;
        }
    }
}
