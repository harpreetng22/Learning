package com.library.service;

import com.library.model.Book;
import com.library.model.LendingRecord;
import com.library.model.Patron;
import com.library.observer.LibraryEvent;
import com.library.observer.LibraryEventManager;
import com.library.observer.LibraryEventType;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

public class LendingService {
    private static final Logger logger = Logger.getLogger(LendingService.class.getName());
    private final List<LendingRecord> lendingRecords;
    private final LibraryEventManager eventManager;

    public LendingService(LibraryEventManager eventManager) {
        this.lendingRecords = new ArrayList<>();
        this.eventManager = eventManager;
    }

    public LendingRecord checkoutBook(Book book, Patron patron) {
        if (book == null || patron == null) {
            throw new IllegalArgumentException("Book and patron cannot be null");
        }
        if (!book.isAvailable()) {
            throw new IllegalStateException("Book '" + book.getTitle() + "' is not available for checkout");
        }

        book.setAvailable(false);
        LendingRecord record = new LendingRecord(book, patron, LocalDate.now());
        lendingRecords.add(record);
        patron.addLendingRecord(record);

        eventManager.notify(new LibraryEvent(
                LibraryEventType.BOOK_CHECKED_OUT,
                "'" + book.getTitle() + "' checked out by " + patron.getName()));

        return record;
    }

    public void returnBook(Book book, Patron patron) {
        if (book == null || patron == null) {
            throw new IllegalArgumentException("Book and patron cannot be null");
        }

        LendingRecord activeRecord = findActiveRecord(book, patron);
        if (activeRecord == null) {
            throw new IllegalStateException("No active lending record found for this book and patron");
        }

        activeRecord.setReturnDate(LocalDate.now());
        book.setAvailable(true);

        eventManager.notify(new LibraryEvent(
                LibraryEventType.BOOK_RETURNED,
                "'" + book.getTitle() + "' returned by " + patron.getName()));
    }

    private LendingRecord findActiveRecord(Book book, Patron patron) {
        return lendingRecords.stream()
                .filter(r -> r.isActive()
                        && r.getBook().equals(book)
                        && r.getPatron().equals(patron))
                .findFirst()
                .orElse(null);
    }

    public List<LendingRecord> getActiveLendings() {
        List<LendingRecord> active = new ArrayList<>();
        for (LendingRecord record : lendingRecords) {
            if (record.isActive()) {
                active.add(record);
            }
        }
        return Collections.unmodifiableList(active);
    }

    public List<LendingRecord> getAllRecords() {
        return Collections.unmodifiableList(lendingRecords);
    }
}
