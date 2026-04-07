package org.example.controller;

import org.example.model.Books;
import org.example.model.Rental;
import org.example.model.Users;
import org.example.view.StudentView;

import java.util.List;
import java.util.Scanner;

public class StudentController {

    private final StudentView view;
    private final Scanner scanner;
    private final Users user;

    public StudentController(Users user, Scanner scanner) {
        this.view = new StudentView();
        this.scanner = scanner;
        this.user = user;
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
        List<Books> books = Books.findAll();
        if (books.isEmpty()) {
            view.showMessage("Nenhum livro disponivel.");
            return;
        }
        view.showBookListForRent(books);
        try {
            int choice = Integer.parseInt(scanner.nextLine().trim());
            if (choice == 0) return;
            if (choice < 1 || choice > books.size()) {
                view.showMessage("Opcao invalida.");
                return;
            }
            Books chosen = books.get(choice - 1);
            Rental rental = new Rental(user, chosen);
            rental.store();
            view.showRentalConfirmation(rental);
        } catch (NumberFormatException e) {
            view.showMessage("Entrada invalida.");
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    private void searchBook() {
        System.out.print("Buscar livro (nome, autor ou descricao): ");
        String query = scanner.nextLine();
        view.showBookSearchResults(query, Books.findByQuery(query));
    }

    private void listMyRentals() {
        view.showActiveRentals(Rental.findActiveByUser(user));
    }

    private void returnBook() {
        List<Rental> myRentals = Rental.findActiveByUser(user);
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
            view.showReturnConfirmation(r, hadFine, overdueDays, fine);
        } catch (NumberFormatException e) {
            view.showMessage("Entrada invalida.");
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }

    private void myHistory() {
        view.showRentalHistory(Rental.findHistoryByUser(user));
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
            view.showPaymentResult(user);
        } catch (NumberFormatException e) {
            view.showMessage("Entrada invalida.");
        } catch (Exception e) {
            view.showError(e.getMessage());
        }
    }
}
