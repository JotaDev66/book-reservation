package org.example.view;

import org.example.model.Books;
import org.example.model.Rental;
import org.example.model.Users;

import java.util.List;

public class AdminView {

    public void showMenu() {
        System.out.println("\n===== MENU ADMIN =====");
        System.out.println("1 - Cadastrar estudante");
        System.out.println("2 - Listar estudantes");
        System.out.println("3 - Cadastrar livro");
        System.out.println("4 - Buscar livro");
        System.out.println("5 - Listar todos os livros");
        System.out.println("6 - Historico de emprestimos de um estudante");
        System.out.println("7 - Ver multas de um estudante");
        System.out.println("8 - Logout");
        System.out.print("Opcao: ");
    }

    public void showStudentList(List<Users> students) {
        System.out.println("\n===== ESTUDANTES =====");
        if (students.isEmpty()) {
            System.out.println("Nenhum estudante cadastrado.");
            return;
        }
        for (Users u : students) {
            System.out.printf("Nome: %s | Email: %s | Multa pendente: R$ %.2f%n",
                    u.getName(), u.getEmail(), u.getPendingFines());
        }
    }

    public void showBookList(List<Books> books) {
        System.out.println("\n===== LIVROS =====");
        if (books.isEmpty()) {
            System.out.println("Nenhum livro cadastrado.");
            return;
        }
        for (Books b : books) {
            System.out.println("----------------------");
            System.out.println("Nome:   " + b.getName());
            System.out.println("Desc:   " + b.getDescription());
            System.out.println("Autor:  " + b.getAuthor());
            System.out.println("Status: " + (Rental.isBookCurrentlyRented(b) ? "ALUGADO" : "DISPONIVEL"));
        }
        System.out.println("----------------------");
    }

    public void showBookSearchResults(String query, List<Books> results) {
        System.out.println("\n===== RESULTADO: \"" + query + "\" =====");
        if (results.isEmpty()) {
            System.out.println("Nenhum livro encontrado.");
            return;
        }
        for (Books b : results) {
            System.out.println("----------------------");
            System.out.println("Nome:   " + b.getName());
            System.out.println("Desc:   " + b.getDescription());
            System.out.println("Autor:  " + b.getAuthor());
            System.out.println("Status: " + (Rental.isBookCurrentlyRented(b) ? "ALUGADO" : "DISPONIVEL"));
        }
        System.out.println("----------------------");
    }

    public void showRentalHistory(Users target, List<Rental> history) {
        System.out.println("\n===== HISTORICO DE EMPRESTIMOS: " + target.getName() + " =====");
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

    public void showStudentFines(Users target) {
        System.out.printf("Multa pendente de %s: R$ %.2f%n",
                target.getName(), target.getPendingFines());
    }

    public void showMessage(String msg) {
        System.out.println(msg);
    }

    public void showError(String msg) {
        System.out.println("Erro: " + msg);
    }
}
