package com.library;

import com.library.model.Book;
import com.library.model.LendingRecord;
import com.library.model.Patron;
import com.library.observer.LibraryEventManager;
import com.library.observer.LibraryEventType;
import com.library.observer.LoggingEventListener;
import com.library.service.BookService;
import com.library.service.LendingService;
import com.library.service.PatronService;
import com.library.strategy.AuthorSearchStrategy;
import com.library.strategy.IsbnSearchStrategy;
import com.library.strategy.TitleSearchStrategy;

import java.util.List;

public class Main {
    public static void main(String[] args) {
        // --- Setup: wire Observer pattern ---
        LibraryEventManager eventManager = new LibraryEventManager();
        LoggingEventListener loggingListener = new LoggingEventListener();

        // Subscribe the logging listener to all event types
        for (LibraryEventType type : LibraryEventType.values()) {
            eventManager.subscribe(type, loggingListener);
        }

        // --- Initialize services ---
        BookService bookService = new BookService(eventManager);
        PatronService patronService = new PatronService();
        LendingService lendingService = new LendingService(eventManager);

        // === Book Management ===
        System.out.println("=== Adding Books ===");
        bookService.addBook(new Book("The Great Gatsby", "F. Scott Fitzgerald", "978-0743273565", 1925));
        bookService.addBook(new Book("To Kill a Mockingbird", "Harper Lee", "978-0061120084", 1960));
        bookService.addBook(new Book("1984", "George Orwell", "978-0451524935", 1949));
        bookService.addBook(new Book("Pride and Prejudice", "Jane Austen", "978-0141439518", 1813));
        bookService.addBook(new Book("The Catcher in the Rye", "J.D. Salinger", "978-0316769488", 1951));

        System.out.println("\nAll books in library:");
        bookService.getAllBooks().forEach(System.out::println);

        // Update a book
        System.out.println("\n=== Updating a Book ===");
        bookService.updateBook("978-0743273565", "The Great Gatsby (Revised)", "F. Scott Fitzgerald", 1925);

        // Search using Strategy pattern
        System.out.println("\n=== Searching Books (Strategy Pattern) ===");

        System.out.println("\nSearch by title ('the'):");
        List<Book> titleResults = bookService.search(new TitleSearchStrategy(), "the");
        titleResults.forEach(System.out::println);

        System.out.println("\nSearch by author ('orwell'):");
        List<Book> authorResults = bookService.search(new AuthorSearchStrategy(), "orwell");
        authorResults.forEach(System.out::println);

        System.out.println("\nSearch by ISBN ('978-0061120084'):");
        List<Book> isbnResults = bookService.search(new IsbnSearchStrategy(), "978-0061120084");
        isbnResults.forEach(System.out::println);

        // === Patron Management ===
        System.out.println("\n=== Registering Patrons ===");
        Patron alice = new Patron("P001", "Alice Johnson", "alice@email.com", "555-0101");
        Patron bob = new Patron("P002", "Bob Smith", "bob@email.com", "555-0102");
        patronService.addPatron(alice);
        patronService.addPatron(bob);

        System.out.println("All patrons:");
        patronService.getAllPatrons().forEach(System.out::println);

        // Update patron info
        patronService.updatePatron("P001", "Alice M. Johnson", "alice.johnson@email.com", "555-0101");

        // === Lending Process ===
        System.out.println("\n=== Checkout and Return ===");
        Book gatsby = bookService.findByIsbn("978-0743273565");
        Book mockingbird = bookService.findByIsbn("978-0061120084");
        Book nineteen84 = bookService.findByIsbn("978-0451524935");

        // Checkouts
        lendingService.checkoutBook(gatsby, alice);
        lendingService.checkoutBook(mockingbird, alice);
        lendingService.checkoutBook(nineteen84, bob);

        // === Inventory Management ===
        System.out.println("\n=== Inventory Status ===");
        System.out.println("Available books:");
        bookService.getAvailableBooks().forEach(b -> System.out.println("  " + b));
        System.out.println("Borrowed books:");
        bookService.getBorrowedBooks().forEach(b -> System.out.println("  " + b));

        // Return a book
        System.out.println("\n=== Returning a Book ===");
        lendingService.returnBook(gatsby, alice);

        System.out.println("\nAvailable books after return:");
        bookService.getAvailableBooks().forEach(b -> System.out.println("  " + b));

        // Remove a book
        System.out.println("\n=== Removing a Book ===");
        boolean removed = bookService.removeBook("978-0316769488");
        System.out.println("Removed 'The Catcher in the Rye': " + removed);

        // Try removing a borrowed book
        removed = bookService.removeBook("978-0061120084");
        System.out.println("Removed borrowed 'To Kill a Mockingbird': " + removed);

        // === Borrowing History ===
        System.out.println("\n=== Borrowing History ===");
        System.out.println("Alice's history:");
        for (LendingRecord record : alice.getBorrowingHistory()) {
            System.out.println("  " + record);
        }
        System.out.println("Bob's history:");
        for (LendingRecord record : bob.getBorrowingHistory()) {
            System.out.println("  " + record);
        }

        // === Active Lendings ===
        System.out.println("\n=== Active Lendings ===");
        lendingService.getActiveLendings().forEach(r -> System.out.println("  " + r));

        System.out.println("\n=== Done ===");
    }
}
