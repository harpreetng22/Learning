package com.library.model;

import java.time.LocalDate;

public class LendingRecord {
    private final Book book;
    private final Patron patron;
    private final LocalDate checkoutDate;
    private LocalDate returnDate;

    public LendingRecord(Book book, Patron patron, LocalDate checkoutDate) {
        this.book = book;
        this.patron = patron;
        this.checkoutDate = checkoutDate;
        this.returnDate = null;
    }

    public Book getBook() {
        return book;
    }

    public Patron getPatron() {
        return patron;
    }

    public LocalDate getCheckoutDate() {
        return checkoutDate;
    }

    public LocalDate getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(LocalDate returnDate) {
        this.returnDate = returnDate;
    }

    public boolean isActive() {
        return returnDate == null;
    }

    @Override
    public String toString() {
        return String.format("LendingRecord{book='%s', patron='%s', checkout=%s, return=%s}",
                book.getTitle(), patron.getName(), checkoutDate,
                returnDate != null ? returnDate : "not returned");
    }
}
