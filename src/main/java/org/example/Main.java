package org.example;

import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) throws Exception {

        Scanner scanner = new Scanner(System.in);

        Users admin = new Users("joao emilio", "jotadev66@outlook.com", "12345678", "admin");
        admin.store();

        Users student = new Users("Maria Silva", "maria@email.com", "123456789", "student");
        student.store();

        Books b1 = new Books("Clean Code", "Boas praticas de programacao", "Robert C. Martin");
        b1.store();
        Books b2 = new Books("Design Patterns", "Padroes de projeto", "Gang of Four");
        b2.store();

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

            if ("admin".equals(user.getRole())) {

                int option = 0;
                while (option != 8) {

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

                    try {
                        option = Integer.parseInt(scanner.nextLine().trim());
                    } catch (NumberFormatException e) {
                        System.out.println("Opcao invalida!");
                        continue;
                    }

                    if (option == 1) {
                        System.out.print("Nome: ");
                        String sName = scanner.nextLine();
                        System.out.print("Email: ");
                        String sEmail = scanner.nextLine();
                        System.out.print("Senha: ");
                        String sPassword = scanner.nextLine();
                        System.out.print("Role (admin/student): ");
                        String sRole = scanner.nextLine();
                        try {
                            new Users(sName, sEmail, sPassword, sRole).store();
                            System.out.println("Usuario cadastrado com sucesso!");
                        } catch (Exception e) {
                            System.out.println("Erro: " + e.getMessage());
                        }

                    } else if (option == 2) {
                        System.out.println("\n===== ESTUDANTES =====");
                        boolean found = false;
                        for (Users u : Users.findAll()) {
                            if ("student".equals(u.getRole())) {
                                System.out.printf("Nome: %s | Email: %s | Multa pendente: R$ %.2f%n",
                                        u.getName(), u.getEmail(), u.getPendingFines());
                                found = true;
                            }
                        }
                        if (!found) System.out.println("Nenhum estudante cadastrado.");

                    } else if (option == 3) {
                        System.out.print("Nome do livro: ");
                        String bName = scanner.nextLine();
                        if (Books.findByName(bName) != null) {
                            System.out.println("Livro ja cadastrado!");
                        } else {
                            System.out.print("Descricao: ");
                            String bDesc = scanner.nextLine();
                            System.out.print("Autor: ");
                            String bAuthor = scanner.nextLine();
                            try {
                                new Books(bName, bDesc, bAuthor).store();
                                System.out.println("Livro cadastrado com sucesso!");
                            } catch (Exception e) {
                                System.out.println("Erro: " + e.getMessage());
                            }
                        }

                    } else if (option == 4) {
                        System.out.print("Buscar livro (nome, autor ou descricao): ");
                        String query = scanner.nextLine();
                        List<Books> results = Books.findByQuery(query);
                        System.out.println("\n===== RESULTADO: \"" + query + "\" =====");
                        if (results.isEmpty()) {
                            System.out.println("Nenhum livro encontrado.");
                        } else {
                            for (Books b : results) {
                                System.out.println("----------------------");
                                System.out.println("Nome:   " + b.getName());
                                System.out.println("Desc:   " + b.getDescription());
                                System.out.println("Autor:  " + b.getAuthor());
                                System.out.println("Status: " + (Rental.isBookCurrentlyRented(b) ? "ALUGADO" : "DISPONIVEL"));
                            }
                            System.out.println("----------------------");
                        }

                    } else if (option == 5) {
                        System.out.println("\n===== LIVROS =====");
                        List<Books> books = Books.findAll();
                        if (books.isEmpty()) System.out.println("Nenhum livro cadastrado.");
                        for (Books b : books) {
                            System.out.println("----------------------");
                            System.out.println("Nome:   " + b.getName());
                            System.out.println("Desc:   " + b.getDescription());
                            System.out.println("Autor:  " + b.getAuthor());
                            System.out.println("Status: " + (Rental.isBookCurrentlyRented(b) ? "ALUGADO" : "DISPONIVEL"));
                        }
                        System.out.println("----------------------");

                    } else if (option == 6) {
                        System.out.print("Email do estudante: ");
                        String sEmail = scanner.nextLine();
                        Users target = null;
                        for (Users u : Users.findAll()) {
                            if (u.getEmail().equalsIgnoreCase(sEmail)) {
                                target = u;
                                break;
                            }
                        }
                        if (target == null) {
                            System.out.println("Estudante nao encontrado.");
                        } else {
                            List<Rental> history = Rental.findHistoryByUser(target);
                            System.out.println("\n===== HISTORICO DE EMPRESTIMOS: " + target.getName() + " =====");
                            if (history.isEmpty()) {
                                System.out.println("Nenhum emprestimo registrado.");
                            } else {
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
                                        if (r.isOverdue()) {
                                            System.out.println("ATRASADO " + r.getOverdueDays() + " dia(s)");
                                        }
                                    }
                                }
                                System.out.println("----------------------");
                            }
                        }

                    } else if (option == 7) {
                        System.out.print("Email do estudante: ");
                        String sEmail = scanner.nextLine();
                        Users target = null;
                        for (Users u : Users.findAll()) {
                            if (u.getEmail().equalsIgnoreCase(sEmail)) {
                                target = u;
                                break;
                            }
                        }
                        if (target == null) {
                            System.out.println("Estudante nao encontrado.");
                        } else {
                            System.out.printf("Multa pendente de %s: R$ %.2f%n",
                                    target.getName(), target.getPendingFines());
                        }

                    } else if (option == 8) {
                        System.out.println("Logout realizado!");
                    } else {
                        System.out.println("Opcao invalida!");
                    }
                }

            } else if ("student".equals(user.getRole())) {

                int option = 0;
                while (option != 7) {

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

                    try {
                        option = Integer.parseInt(scanner.nextLine().trim());
                    } catch (NumberFormatException e) {
                        System.out.println("Opcao invalida!");
                        continue;
                    }

                    if (option == 1) {
                        List<Books> books = Books.findAll();
                        if (books.isEmpty()) {
                            System.out.println("Nenhum livro disponivel.");
                        } else {
                            System.out.println("\n===== LIVROS =====");
                            for (int i = 0; i < books.size(); i++) {
                                Books b = books.get(i);
                                String status = Rental.isBookCurrentlyRented(b) ? "[INDISPONIVEL]" : "[DISPONIVEL]";
                                System.out.println((i + 1) + " - " + b.getName() + " | " + b.getAuthor() + " " + status);
                            }
                            System.out.print("Numero do livro (0 para cancelar): ");
                            try {
                                int choice = Integer.parseInt(scanner.nextLine().trim());
                                if (choice > 0 && choice <= books.size()) {
                                    Books chosen = books.get(choice - 1);
                                    try {
                                        Rental rental = new Rental(user, chosen);
                                        rental.store();
                                        System.out.println("\"" + chosen.getName() + "\" alugado com sucesso!");
                                        System.out.println("Data de aluguel:    " + rental.getRentalDate());
                                        System.out.println("Prazo de devolucao: " + rental.getDueDate() + " (7 dias)");
                                    } catch (Exception e) {
                                        System.out.println("Erro: " + e.getMessage());
                                    }
                                } else if (choice != 0) {
                                    System.out.println("Opcao invalida.");
                                }
                            } catch (NumberFormatException e) {
                                System.out.println("Entrada invalida.");
                            }
                        }

                    } else if (option == 2) {
                        System.out.print("Buscar livro (nome, autor ou descricao): ");
                        String query = scanner.nextLine();
                        List<Books> results = Books.findByQuery(query);
                        System.out.println("\n===== RESULTADO: \"" + query + "\" =====");
                        if (results.isEmpty()) {
                            System.out.println("Nenhum livro encontrado.");
                        } else {
                            for (int i = 0; i < results.size(); i++) {
                                Books b = results.get(i);
                                String status = Rental.isBookCurrentlyRented(b) ? "[INDISPONIVEL]" : "[DISPONIVEL]";
                                System.out.println((i + 1) + " - " + b.getName()
                                        + " | Autor: " + b.getAuthor()
                                        + " | " + b.getDescription()
                                        + " " + status);
                            }
                        }

                    } else if (option == 3) {
                        List<Rental> myRentals = Rental.findActiveByUser(user);
                        System.out.println("\n===== MEUS LIVROS ALUGADOS =====");
                        if (myRentals.isEmpty()) {
                            System.out.println("Voce nao tem livros alugados.");
                        } else {
                            for (int i = 0; i < myRentals.size(); i++) {
                                Rental r = myRentals.get(i);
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

                    } else if (option == 4) {
                        List<Rental> myRentals = Rental.findActiveByUser(user);
                        if (myRentals.isEmpty()) {
                            System.out.println("Voce nao tem livros para devolver.");
                        } else {
                            System.out.println("\n===== DEVOLVER LIVRO =====");
                            for (int i = 0; i < myRentals.size(); i++) {
                                Rental r = myRentals.get(i);
                                String atraso = r.isOverdue() ? " ATRASADO " + r.getOverdueDays() + " dia(s)" : " No prazo";
                                System.out.println((i + 1) + " - " + r.getBook().getName()
                                        + " | Devolver ate: " + r.getDueDate() + atraso);
                            }
                            System.out.print("Numero do livro a devolver (0 para cancelar): ");
                            try {
                                int choice = Integer.parseInt(scanner.nextLine().trim());
                                if (choice > 0 && choice <= myRentals.size()) {
                                    Rental r = myRentals.get(choice - 1);
                                    boolean hadFine = r.isOverdue();
                                    long overdueDays = r.getOverdueDays();
                                    double fine = r.getFine();
                                    try {
                                        r.returnBook();
                                        System.out.println("\"" + r.getBook().getName() + "\" devolvido com sucesso!");
                                        if (hadFine) {
                                            System.out.println("Devolucao com atraso de " + overdueDays + " dia(s).");
                                            System.out.printf("Multa adicionada ao seu saldo: R$ %.2f%n", fine);
                                        } else {
                                            System.out.println("Devolvido dentro do prazo. Sem multa!");
                                        }
                                    } catch (Exception e) {
                                        System.out.println("Erro: " + e.getMessage());
                                    }
                                } else if (choice != 0) {
                                    System.out.println("Opcao invalida.");
                                }
                            } catch (NumberFormatException e) {
                                System.out.println("Entrada invalida.");
                            }
                        }

                    } else if (option == 5) {
                        List<Rental> history = Rental.findHistoryByUser(user);
                        System.out.println("\n===== MEU HISTORICO DE EMPRESTIMOS =====");
                        if (history.isEmpty()) {
                            System.out.println("Nenhum emprestimo registrado.");
                        } else {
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
                                    if (r.isOverdue()) {
                                        System.out.println("ATRASADO " + r.getOverdueDays() + " dia(s)");
                                    }
                                }
                            }
                            System.out.println("----------------------");
                        }

                    } else if (option == 6) {
                        if (!user.hasPendingFines()) {
                            System.out.println("Voce nao possui multas pendentes.");
                        } else {
                            System.out.printf("Multa pendente: R$ %.2f%n", user.getPendingFines());
                            System.out.print("Valor a pagar: R$ ");
                            try {
                                double amount = Double.parseDouble(scanner.nextLine().trim().replace(",", "."));
                                user.payFine(amount);
                                System.out.printf("Pagamento realizado! Saldo restante: R$ %.2f%n", user.getPendingFines());
                            } catch (Exception e) {
                                System.out.println("Erro: " + e.getMessage());
                            }
                        }

                    } else if (option == 7) {
                        System.out.println("Logout realizado!");
                    } else {
                        System.out.println("Opcao invalida!");
                    }
                }

            } else {
                System.out.println("Role nao reconhecida. Acesso negado.");
            }
        }
    }
}
