package org.example.controller;

import org.example.dao.BookDao;
import org.example.dao.RentalDao;
import org.example.dao.UserDao;
import org.example.exception.DatabaseException;
import org.example.model.Books;
import org.example.model.Rental;
import org.example.model.Users;
import org.example.view.StudentView;

import java.sql.SQLException;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

public class StudentController {

    private final StudentView view;
    private final Scanner scanner;
    private final Users user;
    private final BookDao bookDao;
    private final RentalDao rentalDao;
    private final UserDao userDao;

    public StudentController(Users user, Scanner scanner, BookDao bookDao, RentalDao rentalDao, UserDao userDao) {
        this.view = new StudentView();
        this.scanner = scanner;
        this.user = user;
        this.bookDao = bookDao;
        this.rentalDao = rentalDao;
        this.userDao = userDao;
    }

    public void run() {
        int option = 0;
        while (option != 7) {
            view.showMenu(user);
            try {
                option = Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                view.showMessage("Opcao invalida!");
                continue;
            }

            switch (option) {
                case 1 -> rentBook();
                case 2 -> searchBook();
                case 3 -> listMyRentals();
                case 4 -> returnBook();
                case 5 -> myHistory();
                case 6 -> payFine();
                case 7 -> view.showMessage("Logout realizado!");
                default -> view.showMessage("Opcao invalida!");
            }
        }
    }

    private void rentBook() {
        List<Books> books;
        try {
            books = bookDao.findAll();
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao buscar livros", e);
        }
        if (books.isEmpty()) {
            view.showMessage("Nenhum livro disponivel.");
            return;
        }
        try {
            Set<Integer> rentedBookIds = getRentedBookIds();
            view.showBookListForRent(books, rentedBookIds);
            int choice = Integer.parseInt(scanner.nextLine().trim());
            if (choice == 0) return;
            if (choice < 1 || choice > books.size()) {
                view.showMessage("Opcao invalida.");
                return;
            }
            Books chosen = books.get(choice - 1);
            if (user.hasPendingFines()) {
                view.showError(String.format("Emprestimo negado. Voce possui multa pendente de R$ %.2f.", user.getPendingFines()));
                return;
            }
            if (rentalDao.isBookCurrentlyRented(chosen.getId())) {
                view.showError("Livro nao esta disponivel no momento.");
                return;
            }
            Rental rental = new Rental(user, chosen);
            rentalDao.save(rental);
            view.showRentalConfirmation(rental);
        } catch (NumberFormatException e) {
            view.showMessage("Entrada invalida.");
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao registrar emprestimo", e);
        } catch (Exception e) {
            view.showError(e.getMessage());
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

    private void listMyRentals() {
        try {
            view.showActiveRentals(rentalDao.findActiveByUser(user.getId()));
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao buscar emprestimos", e);
        }
    }

    private void returnBook() {
        List<Rental> myRentals;
        try {
            myRentals = rentalDao.findActiveByUser(user.getId());
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao buscar emprestimos", e);
        }
        if (myRentals.isEmpty()) {
            view.showMessage("Voce nao tem livros para devolver.");
            return;
        }
        view.showReturnList(myRentals);
        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());
            if (choice == 0) return;
            if (choice < 1 || choice > myRentals.size()) {
                view.showMessage("Opcao invalida.");
                return;
            }
            Rental r = myRentals.get(choice - 1);
            boolean hadFine = r.isOverdue();
            long overdueDays = r.getOverdueDays();
            double fine = r.getFine();
            r.returnBook();
            rentalDao.update(r);
            userDao.update(user);
            view.showReturnConfirmation(r, hadFine, overdueDays, fine);
        } catch (NumberFormatException e) {
            view.showMessage("Entrada invalida.");
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao devolver livro", e);
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    private void myHistory() {
        try {
            view.showRentalHistory(rentalDao.findHistoryByUser(user.getId()));
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao buscar historico", e);
        }
    }

    private void payFine() {
        if (!user.hasPendingFines()) {
            view.showMessage("Voce nao possui multas pendentes.");
            return;
        }
        view.showPendingFines(user);
        System.out.print("Valor a pagar: R$ ");
        try {
            double amount = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
            user.payFine(amount);
            userDao.update(user);
            view.showPaymentResult(user);
        } catch (NumberFormatException e) {
            view.showMessage("Entrada invalida.");
        } catch (SQLException e) {
            throw new DatabaseException("Erro ao atualizar multa", e);
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }
}
