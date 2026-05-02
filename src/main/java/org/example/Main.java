package org.example;

import org.example.controller.AdminController;
import org.example.controller.StudentController;
import org.example.dao.BookDao;
import org.example.dao.RentalDao;
import org.example.dao.UserDao;
import org.example.dao.impl.BookDaoImpl;
import org.example.dao.impl.RentalDaoImpl;
import org.example.dao.impl.UserDaoImpl;
import org.example.model.Books;
import org.example.model.Users;

import java.sql.SQLException;
import java.util.Optional;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        UserDao userDao = new UserDaoImpl();
        BookDao bookDao = new BookDaoImpl();
        RentalDao rentalDao = new RentalDaoImpl();

        try {
            seedData(userDao, bookDao);
        } catch (SQLException e) {
            System.out.println("Erro ao inicializar dados: " + e.getMessage());
            return;
        }

        Scanner scanner = new Scanner(System.in);

        while (true) {
            System.out.println("\n===== LOGIN =====");
            System.out.print("Email: ");
            String email = scanner.nextLine();
            System.out.print("Senha: ");
            String password = scanner.nextLine();

            Optional<Users> userOpt;
            try {
                userOpt = userDao.findByEmailAndPassword(email, password);
            } catch (SQLException e) {
                System.out.println("Erro no login: " + e.getMessage());
                continue;
            }

            if (userOpt.isEmpty()) {
                System.out.println("Erro: Credenciais invalidas.");
                continue;
            }

            Users user = userOpt.get();
            switch (user.getRole()) {
                case "admin"   -> new AdminController(scanner, userDao, bookDao, rentalDao).run();
                case "student" -> new StudentController(user, scanner, bookDao, rentalDao, userDao).run();
                default        -> System.out.println("Role nao reconhecida. Acesso negado.");
            }
        }
    }

    private static void seedData(UserDao userDao, BookDao bookDao) throws SQLException {
        if (userDao.findByEmail("jotadev66@outlook.com").isEmpty()) {
            Users admin = new Users("joao emilio", "jotadev66@outlook.com", "12345678", "admin");
            userDao.save(admin);
        }
        if (userDao.findByEmail("maria@email.com").isEmpty()) {
            Users student = new Users("Maria Silva", "maria@email.com", "123456789", "student");
            userDao.save(student);
        }
        if (bookDao.findByName("Clean Code").isEmpty()) {
            bookDao.save(new Books("Clean Code", "Boas praticas de programacao", "Robert C. Martin"));
        }
        if (bookDao.findByName("Design Patterns").isEmpty()) {
            bookDao.save(new Books("Design Patterns", "Padroes de projeto", "Gang of Four"));
        }
    }
}
