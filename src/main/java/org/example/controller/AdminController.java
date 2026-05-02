package org.example.controller;

import org.example.dao.BookDao;
import org.example.dao.RentalDao;
import org.example.dao.UserDao;
import org.example.exception.DatabaseException;
import org.example.model.Books;
import org.example.model.Rental;
import org.example.model.Users;
import org.example.view.AdminView;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Scanner;
import java.util.Set;
import java.util.stream.Collectors;

public class AdminController {

    private final AdminView view;
    private final Scanner scanner;
    private final UserDao userDao;
    private final BookDao bookDao;
    private final RentalDao rentalDao;

    public AdminController(Scanner scanner, UserDao userDao, BookDao bookDao, RentalDao rentalDao) {
        this.view = new AdminView();
        this.scanner = scanner;
        this.userDao = userDao;
        this.bookDao = bookDao;
        this.rentalDao = rentalDao;
    }

    public void run() {
        int option = 0;
        while (option != 14) {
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
                case 3 -> editStudent();
                case 4 -> deleteStudent();
                case 5 -> registerBook();
                case 6 -> listAllBooks();
                case 7 -> editBook();
                case 8 -> deleteBook();
                case 9 -> searchBook();
                case 10 -> registerRental();
                case 11 -> listAllRentals();
                case 12 -> studentRentalHistory();
                case 13 -> studentFines();
                case 14 -> view.showMessage("Logout realizado!");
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
            Users user = new Users(name, email, password, role);
            user.validate();
            if (userDao.findByEmail(email).isPresent()) {
                view.showMessage("Email ja cadastrado!");
                return;
            }
            userDao.save(user);
            view.showMessage("Usuario cadastrado com sucesso!");
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao cadastrar usuario", e);
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    private void listStudents() {
        try {
            List<Users> students = userDao.findAll().stream()
                    .filter(u -> "student".equals(u.getRole()))
                    .collect(Collectors.toList());
            view.showStudentList(students);
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao listar usuarios", e);
        }
    }

    private void editStudent() {
        Users target = findStudentByEmail();
        if (target == null) return;
        System.out.print("Novo nome (Enter para manter '" + target.getName() + "'): ");
        String name = scanner.nextLine();
        System.out.print("Novo email (Enter para manter '" + target.getEmail() + "'): ");
        String email = scanner.nextLine();
        System.out.print("Nova senha (Enter para manter a atual): ");
        String password = scanner.nextLine();
        System.out.print("Novo role (Enter para manter '" + target.getRole() + "'): ");
        String role = scanner.nextLine();

        if (!name.isBlank()) target.setName(name);
        if (!email.isBlank()) target.setEmail(email);
        if (!password.isBlank()) target.setPassword(password);
        if (!role.isBlank()) target.setRole(role);

        try {
            target.validate();
            userDao.update(target);
            view.showMessage("Usuario atualizado com sucesso!");
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao atualizar usuario", e);
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    private void deleteStudent() {
        Users target = findStudentByEmail();
        if (target == null) return;
        System.out.print("Confirma exclusao? (s/n): ");
        if (!scanner.nextLine().trim().equalsIgnoreCase("s")) {
            view.showMessage("Exclusao cancelada.");
            return;
        }
        try {
            userDao.delete(target.getId());
            view.showMessage("Usuario excluido com sucesso!");
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao excluir usuario", e);
        }
    }

    private void registerBook() {
        System.out.print("Nome do livro: ");
        String name = scanner.nextLine();
        try {
            if (bookDao.findByName(name).isPresent()) {
                view.showMessage("Livro ja cadastrado!");
                return;
            }
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao verificar livro", e);
        }
        System.out.print("Descricao: ");
        String desc = scanner.nextLine();
        System.out.print("Autor: ");
        String author = scanner.nextLine();
        try {
            Books book = new Books(name, desc, author);
            book.validate();
            bookDao.save(book);
            view.showMessage("Livro cadastrado com sucesso!");
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao cadastrar livro", e);
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    private void listAllBooks() {
        try {
            view.showBookList(bookDao.findAll(), getRentedBookIds());
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao listar livros", e);
        }
    }

    private void editBook() {
        System.out.print("Nome do livro a editar: ");
        String name = scanner.nextLine();
        Books target;
        try {
            Optional<Books> opt = bookDao.findByName(name);
            if (opt.isEmpty()) {
                view.showMessage("Livro nao encontrado.");
                return;
            }
            target = opt.get();
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao buscar livro", e);
        }
        System.out.print("Novo nome (Enter para manter '" + target.getName() + "'): ");
        String newName = scanner.nextLine();
        System.out.print("Nova descricao (Enter para manter): ");
        String newDesc = scanner.nextLine();
        System.out.print("Novo autor (Enter para manter '" + target.getAuthor() + "'): ");
        String newAuthor = scanner.nextLine();

        if (!newName.isBlank()) target.setName(newName);
        if (!newDesc.isBlank()) target.setDescription(newDesc);
        if (!newAuthor.isBlank()) target.setAuthor(newAuthor);

        try {
            target.validate();
            bookDao.update(target);
            view.showMessage("Livro atualizado com sucesso!");
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao atualizar livro", e);
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    private void deleteBook() {
        System.out.print("Nome do livro a excluir: ");
        String name = scanner.nextLine();
        try {
            Optional<Books> opt = bookDao.findByName(name);
            if (opt.isEmpty()) {
                view.showMessage("Livro nao encontrado.");
                return;
            }
            System.out.print("Confirma exclusao? (s/n): ");
            if (!scanner.nextLine().trim().equalsIgnoreCase("s")) {
                view.showMessage("Exclusao cancelada.");
                return;
            }
            bookDao.delete(opt.get().getId());
            view.showMessage("Livro excluido com sucesso!");
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao excluir livro", e);
        }
    }

    private void searchBook() {
        System.out.print("Buscar livro (nome, autor ou descricao): ");
        String query = scanner.nextLine();
        try {
            view.showBookSearchResults(query, bookDao.findByQuery(query), getRentedBookIds());
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao buscar livro", e);
        }
    }

    private Set<Integer> getRentedBookIds() throws SQLException {
        Set<Integer> ids = new HashSet<>();
        for (Rental r : rentalDao.findAll()) {
            if (!r.isReturned()) {
                ids.add(r.getBook().getId());
            }
        }
        return ids;
    }

    private void registerRental() {
        Users user = findStudentByEmail();
        if (user == null) return;
        System.out.print("Nome do livro: ");
        String bookName = scanner.nextLine();
        try {
            Optional<Books> optBook = bookDao.findByName(bookName);
            if (optBook.isEmpty()) {
                view.showMessage("Livro nao encontrado.");
                return;
            }
            Books book = optBook.get();
            if (rentalDao.isBookCurrentlyRented(book.getId())) {
                view.showMessage("Livro nao esta disponivel no momento.");
                return;
            }
            Rental rental = new Rental(user, book);
            rentalDao.save(rental);
            view.showRentalConfirmation(rental);
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao registrar emprestimo", e);
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    private void listAllRentals() {
        try {
            view.showRentalList(rentalDao.findAll());
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao listar emprestimos", e);
        }
    }

    private void studentRentalHistory() {
        Users target = findStudentByEmail();
        if (target == null) return;
        try {
            view.showRentalHistory(target, rentalDao.findHistoryByUser(target.getId()));
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao buscar historico", e);
        }
    }

    private void studentFines() {
        Users target = findStudentByEmail();
        if (target == null) return;
        view.showStudentFines(target);
    }

    private Users findStudentByEmail() {
        System.out.print("Email do estudante: ");
        String email = scanner.nextLine();
        try {
            Optional<Users> opt = userDao.findByEmail(email);
            if (opt.isPresent()) return opt.get();
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao buscar usuario", e);
        }
        view.showMessage("Estudante nao encontrado.");
        return null;
    }
}
