package org.example;

import org.example.controller.AdminController;
import org.example.controller.StudentController;
import org.example.model.Books;
import org.example.model.Users;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);

        new Users("joao emilio", "jotadev66@outlook.com", "12345678", "admin").store();
        new Users("Maria Silva", "maria@email.com", "123456789", "student").store();
        new Books("Clean Code", "Boas praticas de programacao", "Robert C. Martin").store();
        new Books("Design Patterns", "Padroes de projeto", "Gang of Four").store();

        while (true) {
            System.out.println("\n===== LOGIN =====");
            System.out.print("Email: ");
            String email = scanner.nextLine();
            System.out.print("Senha: ");
            String password = scanner.nextLine();

            Users user;
            try {
                user = Users.login(email, password);
            } catch (Exception e) {
                System.out.println("Erro: " + e.getMessage());
                continue;
            }

            switch (user.getRole()) {
                case "admin"   -> new AdminController(scanner).run();
                case "student" -> new StudentController(user, scanner).run();
                default        -> System.out.println("Role nao reconhecida. Acesso negado.");
            }
        }
    }
}
