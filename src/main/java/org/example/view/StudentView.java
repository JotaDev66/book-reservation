package org.example.view;

import org.example.model.Books;
import org.example.model.Rental;
import org.example.model.Users;

import java.util.List;
import java.util.Set;

public class StudentView {

    public void showMenu(Users user) {
        System.out.println("\n===== MENU ESTUDANTE =====");
        System.out.println("Ola, " + user.getName() + "!");
        if (user.hasPendingFines()) {
            System.out.printf("Multa pendente: R$ %.2f%n", user.getPendingFines());
        }
        System.out.println("1 - Alugar livro");
        System.out.println("2 - Buscar livro");
        System.out.println("3 - Meus livros alugados");
        System.out.println("4 - Devolver livro");
        System.out.println("5 - Meu historico de emprestimos");
        System.out.println("6 - Pagar multa");
        System.out.println("7 - Logout");
        System.out.print("Opcao: ");
    }

    public void showBookListForRent(List<Books> books, Set<Integer> rentedBookIds) {
        System.out.println("\n===== LIVROS =====");
        for (int i = 0; i < books.size(); i++) {
            Books b = books.get(i);
            String status = rentedBookIds.contains(b.getId()) ? "[INDISPONIVEL]" : "[DISPONIVEL]";
            System.out.println((i + 1) + " - " + b.getName() + " | " + b.getAuthor() + " " + status);
        }
        System.out.print("Numero do livro (0 para cancelar): ");
    }

    public void showRentalConfirmation(Rental rental) {
        System.out.println("\"" + rental.getBook().getName() + "\" alugado com sucesso!");
        System.out.println("Data de aluguel:    " + rental.getRentalDate());
        System.out.println("Prazo de devolucao: " + rental.getDueDate() + " (7 dias)");
    }

    public void showBookSearchResults(String query, List<Books> results, Set<Integer> rentedBookIds) {
        System.out.println("\n===== RESULTADO: \"" + query + "\" =====");
        if (results.isEmpty()) {
            System.out.println("Nenhum livro encontrado.");
            return;
        }
        for (int i = 0; i < results.size(); i++) {
            Books b = results.get(i);
            String status = rentedBookIds.contains(b.getId()) ? "[INDISPONIVEL]" : "[DISPONIVEL]";
            System.out.println((i + 1) + " - " + b.getName()
                    + " | Autor: " + b.getAuthor()
                    + " | " + b.getDescription()
                    + " " + status);
        }
    }

    public void showActiveRentals(List<Rental> rentals) {
        System.out.println("\n===== MEUS LIVROS ALUGADOS =====");
        if (rentals.isEmpty()) {
            System.out.println("Voce nao tem livros alugados.");
            return;
        }
        for (int i = 0; i < rentals.size(); i++) {
            Rental r = rentals.get(i);
            System.out.println("----------------------");
            System.out.println((i + 1) + " - " + r.getBook().getName() + " | " + r.getBook().getAuthor());
            System.out.println("    Alugado em:   " + r.getRentalDate());
            System.out.println("    Devolver ate: " + r.getDueDate());
            if (r.isOverdue()) {
                System.out.println("    ATRASADO " + r.getOverdueDays() + " dia(s)!");
                System.out.printf("    Multa acumulada: R$ %.2f%n", r.getFine());
            } else {
                System.out.println("    No prazo.");
            }
        }
        System.out.println("----------------------");
    }

    public void showReturnList(List<Rental> rentals) {
        System.out.println("\n===== DEVOLVER LIVRO =====");
        for (int i = 0; i < rentals.size(); i++) {
            Rental r = rentals.get(i);
            String atraso = r.isOverdue() ? " ATRASADO " + r.getOverdueDays() + " dia(s)" : " No prazo";
            System.out.println((i + 1) + " - " + r.getBook().getName()
                    + " | Devolver ate: " + r.getDueDate() + atraso);
        }
        System.out.print("Numero do livro a devolver (0 para cancelar): ");
    }

    public void showReturnConfirmation(Rental r, boolean hadFine, long overdueDays, double fine) {
        System.out.println("\"" + r.getBook().getName() + "\" devolvido com sucesso!");
        if (hadFine) {
            System.out.println("Devolucao com atraso de " + overdueDays + " dia(s).");
            System.out.printf("Multa adicionada ao seu saldo: R$ %.2f%n", fine);
        } else {
            System.out.println("Devolvido dentro do prazo. Sem multa!");
        }
    }

    public void showRentalHistory(List<Rental> history) {
        System.out.println("\n===== MEU HISTORICO DE EMPRESTIMOS =====");
        if (history.isEmpty()) {
            System.out.println("Nenhum emprestimo registrado.");
            return;
        }
        for (Rental r : history) {
            System.out.println("----------------------");
            System.out.println("Livro:      " + r.getBook().getName());
            System.out.println("Alugado em: " + r.getRentalDate());
            System.out.println("Prazo:      " + r.getDueDate());
            if (r.isReturned()) {
                System.out.println("Devolvido:  " + r.getReturnedDate());
                System.out.printf("Multa:      R$ %.2f%n", r.getFine());
            } else {
                System.out.println("Status:     EM ANDAMENTO");
                if (r.isOverdue())
                    System.out.println("ATRASADO " + r.getOverdueDays() + " dia(s)");
            }
        }
        System.out.println("----------------------");
    }

    public void showPendingFines(Users user) {
        System.out.printf("Multa pendente: R$ %.2f%n", user.getPendingFines());
    }

    public void showPaymentResult(Users user) {
        System.out.printf("Pagamento realizado! Saldo restante: R$ %.2f%n", user.getPendingFines());
    }

    public void showMessage(String msg) {
        System.out.println(msg);
    }

    public void showError(String msg) {
        System.out.println("Erro: " + msg);
    }
}
