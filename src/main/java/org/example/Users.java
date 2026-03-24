package org.example;

import java.util.ArrayList;
import java.util.List;

public class Users {
    private static List<Users> usersList = new ArrayList<>();

    private String name;
    private String email;
    private String password;
    private String role;
    private double pendingFines;

    public Users(String name, String email, String password, String role) {
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.pendingFines = 0.0;
    }

    public String getName() { return this.name; }
    public String getEmail() { return this.email; }
    public String getRole() { return this.role; }
    public double getPendingFines() { return this.pendingFines; }
    public boolean hasPendingFines() { return this.pendingFines > 0.0; }

    public void addFine(double amount) {
        if (amount > 0) this.pendingFines += amount;
    }

    public void payFine(double amount) throws Exception {
        if (this.pendingFines <= 0) {
            throw new Exception("Voce nao possui multas pendentes.");
        }
        if (amount <= 0) {
            throw new Exception("Valor de pagamento invalido.");
        }
        if (amount > this.pendingFines) {
            throw new Exception(String.format("Valor maior que a multa pendente (R$ %.2f).", this.pendingFines));
        }
        this.pendingFines -= amount;
    }

    public void store() throws Exception {
        if (this.name.length() <= 4) throw new Exception("Nome invalido (minimo 5 caracteres).");
        if (this.email.length() <= 4) throw new Exception("Email invalido.");
        if (this.password.length() <= 5) throw new Exception("Senha invalida (minimo 6 caracteres).");
        usersList.add(this);
    }

    public void updateName(String name) throws Exception {
        if (name.length() <= 4) throw new Exception("Nome invalido.");
        this.name = name;
    }

    public void updateEmail(String email) throws Exception {
        if (email.length() <= 3) throw new Exception("Email invalido.");
        this.email = email;
    }

    public boolean canPermission(String role) {
        return "admin".equals(role);
    }

    public static List<Users> findAll() { return usersList; }

    public static Users login(String email, String password) throws Exception {
        for (Users user : usersList) {
            if (user.email.equalsIgnoreCase(email) && user.password.equals(password)) {
                return user;
            }
        }
        throw new Exception("Credenciais invalidas.");
    }
}
