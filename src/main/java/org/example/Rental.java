package org.example;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class Rental {

    private static final int DAYS_TO_RETURN = 7;
    private static final double FINE_PER_DAY = 2.50;

    private static List<Rental> rentalsList = new ArrayList<>();

    private Users user;
    private Books book;
    private boolean returned;
    private LocalDate rentalDate;
    private LocalDate dueDate;
    private LocalDate returnedDate;

    public Rental(Users user, Books book) {
        this.user = user;
        this.book = book;
        this.returned = false;
        this.rentalDate = LocalDate.now();
        this.dueDate = this.rentalDate.plusDays(DAYS_TO_RETURN);
    }

    public Users getUser() { return this.user; }
    public Books getBook() { return this.book; }
    public boolean isReturned() { return this.returned; }
    public LocalDate getRentalDate() { return this.rentalDate; }
    public LocalDate getDueDate() { return this.dueDate; }
    public LocalDate getReturnedDate() { return this.returnedDate; }

    public long getOverdueDays() {
        LocalDate reference = returned ? returnedDate : LocalDate.now();
        long diff = ChronoUnit.DAYS.between(dueDate, reference);
        return diff > 0 ? diff : 0;
    }

    public double getFine() { return getOverdueDays() * FINE_PER_DAY; }
    public boolean isOverdue() { return getOverdueDays() > 0; }

    public void store() throws Exception {
        if (this.user.hasPendingFines()) {
            throw new Exception(String.format(
                    "Emprestimo negado. %s possui multa pendente de R$ %.2f. Quite antes de alugar.",
                    this.user.getName(), this.user.getPendingFines()
            ));
        }
        if (isBookCurrentlyRented(this.book)) {
            throw new Exception("Livro \"" + this.book.getName() + "\" nao esta disponivel no momento.");
        }
        rentalsList.add(this);
    }

    public void returnBook() throws Exception {
        if (this.returned) throw new Exception("Livro ja foi devolvido.");
        this.returned = true;
        this.returnedDate = LocalDate.now();
        double fine = getFine();
        if (fine > 0) {
            this.user.addFine(fine);
        }
    }

    public static List<Rental> findActiveByUser(Users user) {
        List<Rental> result = new ArrayList<>();
        for (Rental r : rentalsList) {
            if (r.user == user && !r.returned) result.add(r);
        }
        return result;
    }

    public static List<Rental> findHistoryByUser(Users user) {
        List<Rental> result = new ArrayList<>();
        for (Rental r : rentalsList) {
            if (r.user == user) result.add(r);
        }
        result.sort((a, b) -> b.rentalDate.compareTo(a.rentalDate));
        return result;
    }

    public static boolean isBookCurrentlyRented(Books book) {
        for (Rental r : rentalsList) {
            if (r.book == book && !r.returned) return true;
        }
        return false;
    }
}
