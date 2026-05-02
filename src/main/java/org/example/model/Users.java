package org.example.model;

public class Users {

    private Integer id;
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

    public Users(Integer id, String name, String email, String password, String role, double pendingFines) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
        this.pendingFines = pendingFines;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }

    public double getPendingFines() { return pendingFines; }
    public void setPendingFines(double pendingFines) { this.pendingFines = pendingFines; }

    public boolean hasPendingFines() { return this.pendingFines > 0.0; }

    public void addFine(double amount) {
        if (amount > 0) this.pendingFines += amount;
    }

    public void payFine(double amount) throws Exception {
        if (this.pendingFines <= 0)
            throw new Exception("Voce nao possui multas pendentes.");
        if (amount <= 0)
            throw new Exception("Valor de pagamento invalido.");
        if (amount > this.pendingFines)
            throw new Exception(String.format("Valor maior que a multa pendente (R$ %.2f).", this.pendingFines));
        this.pendingFines -= amount;
    }

    public void validate() throws Exception {
        if (this.name == null || this.name.length() <= 4)
            throw new Exception("Nome invalido (minimo 5 caracteres).");
        if (this.email == null || this.email.length() <= 4)
            throw new Exception("Email invalido.");
        if (this.password == null || this.password.length() <= 5)
            throw new Exception("Senha invalida (minimo 6 caracteres).");
    }
}
