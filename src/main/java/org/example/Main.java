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

        Books b1 = new Books("Clean Code", "Boas práticas de programação", "Robert C. Martin");
        b1.store();
        Books b2 = new Books("Design Patterns", "Padrões de projeto", "Gang of Four");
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
                System.out.println("Credenciais inválidas!");
                continue;
            }

            if ("admin".equals(user.getRole())) {

                int option = 0;
                while (option != 6) {

                    System.out.println("\n===== MENU ADMIN =====");
                    System.out.println("1 - Cadastrar estudante");
                    System.out.println("2 - Listar estudantes");
                    System.out.println("3 - Cadastrar Livro");
                    System.out.println("4 - Buscar Livro");
                    System.out.println("5 - Listar todos os Livros");
                    System.out.println("6 - Logout");
                    System.out.print("Opção: ");
                    option = Integer.parseInt(scanner.nextLine().trim());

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
                            System.out.println("Usuário cadastrado!");
                        } catch (Exception e) {
                            System.out.println("Erro: " + e.getMessage());
                        }

                    } else if (option == 2) {
                        System.out.println("\n===== ESTUDANTES =====");
                        boolean found = false;
                        for (Users u : Users.findAll()) {
                            if ("student".equals(u.getRole())) {
                                System.out.println("Nome: " + u.getName() + " | Email: " + u.getEmail());
                                found = true;
                            }
                        }
                        if (!found) System.out.println("Nenhum estudante cadastrado.");

                    } else if (option == 3) {
                        System.out.print("Nome do livro: ");
                        String bName = scanner.nextLine();
                        if (Books.findByName(bName) != null) {
                            System.out.println("Livro já cadastrado!");
                        } else {
                            System.out.print("Descrição: ");
                            String bDesc = scanner.nextLine();
                            System.out.print("Autor: ");
                            String bAuthor = scanner.nextLine();
                            try {
                                new Books(bName, bDesc, bAuthor).store();
                                System.out.println("Livro cadastrado!");
                            } catch (Exception e) {
                                System.out.println("Erro: " + e.getMessage());
                            }
                        }

                    } else if (option == 4) {
                        System.out.print("\nBuscar livro (nome, autor ou descrição): ");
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
                                System.out.println("Status: " + (Rental.isBookCurrentlyRented(b) ? "ALUGADO" : "DISPONÍVEL"));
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
                            System.out.println("Status: " + (Rental.isBookCurrentlyRented(b) ? "ALUGADO" : "DISPONÍVEL"));
                        }
                        System.out.println("----------------------");

                    } else if (option == 6) {
                        System.out.println("Logout realizado!");
                    } else {
                        System.out.println("Opção inválida!");
                    }
                }

            } else if ("student".equals(user.getRole())) {

                int option = 0;
                while (option != 5) {

                    System.out.println("\n===== MENU ESTUDANTE =====");
                    System.out.println("Olá, " + user.getName() + "!");
                    System.out.println("1 - Alugar livro");
                    System.out.println("2 - Buscar livro");
                    System.out.println("3 - Meus livros alugados");
                    System.out.println("4 - Devolver livro");
                    System.out.println("5 - Logout");
                    System.out.print("Opção: ");
                    option = Integer.parseInt(scanner.nextLine().trim());

                    if (option == 1) {
                        List<Books> books = Books.findAll();
                        if (books.isEmpty()) {
                            System.out.println("Nenhum livro disponível.");
                        } else {
                            System.out.println("\n===== LIVROS =====");
                            for (int i = 0; i < books.size(); i++) {
                                Books b = books.get(i);
                                String status = Rental.isBookCurrentlyRented(b) ? "[INDISPONÍVEL]" : "[DISPONÍVEL]";
                                System.out.println((i + 1) + " - " + b.getName() + " | " + b.getAuthor() + " " + status);
                            }
                            System.out.print("Número do livro (0 para cancelar): ");
                            int choice = Integer.parseInt(scanner.nextLine().trim());
                            if (choice > 0 && choice <= books.size()) {
                                Books chosen = books.get(choice - 1);
                                try {
                                    Rental rental = new Rental(user, chosen);
                                    rental.store();
                                    System.out.println("\n\"" + chosen.getName() + "\" alugado com sucesso!");
                                    System.out.println("Data de aluguel:   " + rental.getRentalDate());
                                    System.out.println("Prazo de devolução: " + rental.getDueDate() + " (7 dias)");
                                } catch (Exception e) {
                                    System.out.println("Erro: " + e.getMessage());
                                }
                            } else if (choice != 0) {
                                System.out.println("Opção inválida.");
                            }
                        }

                    } else if (option == 2) {
                        System.out.print("\nBuscar livro (nome, autor ou descrição): ");
                        String query = scanner.nextLine();
                        List<Books> results = Books.findByQuery(query);

                        System.out.println("\n===== RESULTADO: \"" + query + "\" =====");
                        if (results.isEmpty()) {
                            System.out.println("Nenhum livro encontrado.");
                        } else {
                            for (int i = 0; i < results.size(); i++) {
                                Books b = results.get(i);
                                String status = Rental.isBookCurrentlyRented(b) ? "[INDISPONÍVEL]" : "[DISPONÍVEL]";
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
                            System.out.println("Você não tem livros alugados.");
                        } else {
                            for (int i = 0; i < myRentals.size(); i++) {
                                Rental r = myRentals.get(i);
                                System.out.println("----------------------");
                                System.out.println((i + 1) + " - " + r.getBook().getName() + " | " + r.getBook().getAuthor());
                                System.out.println("    Alugado em:  " + r.getRentalDate());
                                System.out.println("    Devolver até: " + r.getDueDate());
                                if (r.isOverdue()) {
                                    System.out.println("    ⚠ ATRASADO " + r.getOverdueDays() + " dia(s)!");
                                    System.out.printf("    ⚠ Multa acumulada: R$ %.2f%n", r.getFine());
                                } else {
                                    System.out.println("    ✓ No prazo");
                                }
                            }
                            System.out.println("----------------------");
                        }

                    } else if (option == 4) {
                        List<Rental> myRentals = Rental.findActiveByUser(user);
                        if (myRentals.isEmpty()) {
                            System.out.println("Você não tem livros para devolver.");
                        } else {
                            System.out.println("\n===== DEVOLVER LIVRO =====");
                            for (int i = 0; i < myRentals.size(); i++) {
                                Rental r = myRentals.get(i);
                                System.out.println((i + 1) + " - " + r.getBook().getName()
                                        + " | Devolver até: " + r.getDueDate()
                                        + (r.isOverdue() ? " ⚠ ATRASADO " + r.getOverdueDays() + " dia(s)" : " ✓ No prazo"));
                            }
                            System.out.print("Número do livro a devolver (0 para cancelar): ");
                            int choice = Integer.parseInt(scanner.nextLine().trim());
                            if (choice > 0 && choice <= myRentals.size()) {
                                Rental r = myRentals.get(choice - 1);
                                boolean hadFine = r.isOverdue();
                                long overdueDays = r.getOverdueDays();
                                double fine = r.getFine();
                                try {
                                    r.returnBook();
                                    System.out.println("\n\"" + r.getBook().getName() + "\" devolvido com sucesso!");
                                    if (hadFine) {
                                        System.out.println("⚠ Devolução com atraso de " + overdueDays + " dia(s).");
                                        System.out.printf("⚠ Multa a pagar: R$ %.2f%n", fine);
                                    } else {
                                        System.out.println("✓ Devolvido dentro do prazo. Sem multa!");
                                    }
                                } catch (Exception e) {
                                    System.out.println("Erro: " + e.getMessage());
                                }
                            } else if (choice != 0) {
                                System.out.println("Opção inválida.");
                            }
                        }

                    } else if (option == 5) {
                        System.out.println("Logout realizado!");
                    } else {
                        System.out.println("Opção inválida!");
                    }
                }

            } else {
                System.out.println("Role não reconhecida. Acesso negado.");
            }
        }
    }
}