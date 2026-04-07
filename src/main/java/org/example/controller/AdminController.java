package org.example.controller;

import org.example.model.Books;
import org.example.model.Rental;
import org.example.model.Users;
import org.example.view.AdminView;

import java.util.List;
import java.util.Scanner;
import java.util.stream.Collectors;

public class AdminController {

    private final AdminView view;
    private final Scanner scanner;

    public AdminController(Scanner scanner) {
        this.view = new AdminView();
        this.scanner = scanner;
    }

    public void run() {
        int option = 0;
        while (option != 8) {
            view.showMenu();
            try {
                option = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                view.showMessage("Opcao invalida!");
                continue;
            }

            switch (option) {
                case 1 -> registerStudent();
                case 2 -> listStudents();
                case 3 -> registerBook();
                case 4 -> searchBook();
                case 5 -> listAllBooks();
                case 6 -> studentRentalHistory();
                case 7 -> studentFines();
                case 8 -> view.showMessage("Logout realizado!");
                default -> view.showMessage("Opcao invalida!");
            }
        }
    }

    private void registerStudent() {
        System.out.print("Nome: ");
        String name = scanner.nextLine();
        System.out.print("Email: ");
        String email = scanner.nextLine();
        System.out.print("Senha: ");
        String password = scanner.nextLine();
        System.out.print("Role (admin/student): ");
        String role = scanner.nextLine();
        try {
            new Users(name, email, password, role).store();
            view.showMessage("Usuario cadastrado com sucesso!");
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    private void listStudents() {
        List<Users> students = Users.findAll().stream()
                .filter(u -> "student".equals(u.getRole()))
                .collect(Collectors.toList());
        view.showStudentList(students);
    }

    private void registerBook() {
        System.out.print("Nome do livro: ");
        String name = scanner.nextLine();
        if (Books.findByName(name) != null) {
            view.showMessage("Livro ja cadastrado!");
            return;
        }
        System.out.print("Descricao: ");
        String desc = scanner.nextLine();
        System.out.print("Autor: ");
        String author = scanner.nextLine();
        try {
            new Books(name, desc, author).store();
            view.showMessage("Livro cadastrado com sucesso!");
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    private void searchBook() {
        System.out.print("Buscar livro (nome, autor ou descricao): ");
        String query = scanner.nextLine();
        view.showBookSearchResults(query, Books.findByQuery(query));
    }

    private void listAllBooks() {
        view.showBookList(Books.findAll());
    }

    private void studentRentalHistory() {
        Users target = findStudentByEmail();
        if (target == null) return;
        view.showRentalHistory(target, Rental.findHistoryByUser(target));
    }

    private void studentFines() {
        Users target = findStudentByEmail();
        if (target == null) return;
        view.showStudentFines(target);
    }

    private Users findStudentByEmail() {
        System.out.print("Email do estudante: ");
        String email = scanner.nextLine();
        for (Users u : Users.findAll()) {
            if (u.getEmail().equalsIgnoreCase(email)) return u;
        }
        view.showMessage("Estudante nao encontrado.");
        return null;
    }
}
