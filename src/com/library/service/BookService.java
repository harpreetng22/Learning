package com.library.service;

import com.library.model.Book;
import com.library.observer.LibraryEvent;
import com.library.observer.LibraryEventManager;
import com.library.observer.LibraryEventType;
import com.library.strategy.SearchStrategy;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.logging.Logger;

public class BookService {
    private static final Logger logger = Logger.getLogger(BookService.class.getName());
    private final List<Book> books;
    private final LibraryEventManager eventManager;

    public BookService(LibraryEventManager eventManager) {
        this.books = new ArrayList<>();
        this.eventManager = eventManager;
    }

    public void addBook(Book book) {
        if (book == null) {
            throw new IllegalArgumentException("Book cannot be null");
        }
        if (findByIsbn(book.getIsbn()) != null) {
            throw new IllegalArgumentException("A book with ISBN " + book.getIsbn() + " already exists");
        }
        books.add(book);
        eventManager.notify(new LibraryEvent(
                LibraryEventType.BOOK_ADDED,
                "Book added: " + book.getTitle() + " by " + book.getAuthor()));
    }

    public boolean removeBook(String isbn) {
        Book book = findByIsbn(isbn);
        if (book != null) {
            if (!book.isAvailable()) {
                logger.warning("Cannot remove book '" + book.getTitle() + "' — currently checked out");
                return false;
            }
            books.remove(book);
            eventManager.notify(new LibraryEvent(
                    LibraryEventType.BOOK_REMOVED,
                    "Book removed: " + book.getTitle()));
            return true;
        }
        return false;
    }

    public void updateBook(String isbn, String newTitle, String newAuthor, int newYear) {
        Book book = findByIsbn(isbn);
        if (book == null) {
            throw new IllegalArgumentException("No book found with ISBN: " + isbn);
        }
        book.setTitle(newTitle);
        book.setAuthor(newAuthor);
        book.setPublicationYear(newYear);
        logger.info("Book updated: " + book);
    }

    public Book findByIsbn(String isbn) {
        return books.stream()
                .filter(b -> b.getIsbn().equals(isbn))
                .findFirst()
                .orElse(null);
    }

    public List<Book> search(SearchStrategy strategy, String query) {
        return strategy.search(books, query);
    }

    public List<Book> getAllBooks() {
        return Collections.unmodifiableList(books);
    }

    public List<Book> getAvailableBooks() {
        List<Book> available = new ArrayList<>();
        for (Book book : books) {
            if (book.isAvailable()) {
                available.add(book);
            }
        }
        return Collections.unmodifiableList(available);
    }

    public List<Book> getBorrowedBooks() {
        List<Book> borrowed = new ArrayList<>();
        for (Book book : books) {
            if (!book.isAvailable()) {
                borrowed.add(book);
            }
        }
        return Collections.unmodifiableList(borrowed);
    }
}
