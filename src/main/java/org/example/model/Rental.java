package org.example.model;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

public class Rental {

    private static final int DAYS_TO_RETURN = 7;
    private static final double FINE_PER_DAY = 2.50;

    private Integer id;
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

    public Rental(Integer id, Users user, Books book, boolean returned,
                  LocalDate rentalDate, LocalDate dueDate, LocalDate returnedDate) {
        this.id = id;
        this.user = user;
        this.book = book;
        this.returned = returned;
        this.rentalDate = rentalDate;
        this.dueDate = dueDate;
        this.returnedDate = returnedDate;
    }

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }

    public Users getUser() { return user; }
    public void setUser(Users user) { this.user = user; }

    public Books getBook() { return book; }
    public void setBook(Books book) { this.book = book; }

    public boolean isReturned() { return returned; }
    public void setReturned(boolean returned) { this.returned = returned; }

    public LocalDate getRentalDate() { return rentalDate; }
    public void setRentalDate(LocalDate rentalDate) { this.rentalDate = rentalDate; }

    public LocalDate getDueDate() { return dueDate; }
    public void setDueDate(LocalDate dueDate) { this.dueDate = dueDate; }

    public LocalDate getReturnedDate() { return returnedDate; }
    public void setReturnedDate(LocalDate returnedDate) { this.returnedDate = returnedDate; }

    public long getOverdueDays() {
        LocalDate reference = returned ? returnedDate : LocalDate.now();
        long diff = ChronoUnit.DAYS.between(dueDate, reference);
        return diff > 0 ? diff : 0;
    }

    public double getFine() { return getOverdueDays() * FINE_PER_DAY; }
    public boolean isOverdue() { return getOverdueDays() > 0; }

    public void returnBook() throws Exception {
        if (this.returned) throw new Exception("Livro ja foi devolvido.");
        this.returned = true;
        this.returnedDate = LocalDate.now();
        double fine = getFine();
        if (fine > 0) this.user.addFine(fine);
    }
}
