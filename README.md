# Library Management System

A Java-based Library Management System demonstrating Object-Oriented Programming (OOP), SOLID principles, and design patterns.

## Features

- **Book Management** — Add, remove, update, and search books by title, author, or ISBN
- **Patron Management** — Register patrons, update their info, and track borrowing history
- **Lending Process** — Checkout and return books with full audit trail
- **Inventory Management** — Track available and borrowed books in real time

## Design Patterns Used

### 1. Observer Pattern
Used for event-driven logging and notifications. When books are added, removed, checked out, or returned, registered listeners are notified automatically.

- `LibraryEventManager` — Manages subscriptions and dispatches events
- `LibraryEventListener` — Interface for event subscribers
- `LoggingEventListener` — Concrete listener that logs events via `java.util.logging`
- `LibraryEvent` / `LibraryEventType` — Event data and types

### 2. Strategy Pattern
Used for pluggable search algorithms. Different search strategies can be swapped at runtime without changing the calling code.

- `SearchStrategy` — Interface defining the search contract
- `TitleSearchStrategy` — Searches books by title (case-insensitive, partial match)
- `AuthorSearchStrategy` — Searches books by author (case-insensitive, partial match)
- `IsbnSearchStrategy` — Searches books by exact ISBN match

## SOLID Principles Applied

| Principle | Application |
|-----------|-------------|
| **Single Responsibility** | Each class has one job: `BookService` manages inventory, `LendingService` handles checkouts, `PatronService` manages members |
| **Open/Closed** | New search strategies can be added by implementing `SearchStrategy` without modifying existing code |
| **Liskov Substitution** | All `SearchStrategy` implementations are interchangeable wherever the interface is used |
| **Interface Segregation** | `LibraryEventListener` is a focused single-method interface; `SearchStrategy` is likewise minimal |
| **Dependency Inversion** | Services depend on the `LibraryEventManager` abstraction; search uses the `SearchStrategy` interface, not concrete classes |

## Project Structure

```
src/
└── com/library/
    ├── Main.java                          # Demo entry point
    ├── model/
    │   ├── Book.java                      # Book entity
    │   ├── Patron.java                    # Library member entity
    │   └── LendingRecord.java             # Checkout/return record
    ├── service/
    │   ├── BookService.java               # Book inventory management
    │   ├── PatronService.java             # Patron management
    │   └── LendingService.java            # Lending operations
    ├── observer/
    │   ├── LibraryEventType.java          # Event types enum
    │   ├── LibraryEvent.java              # Event data object
    │   ├── LibraryEventListener.java      # Observer interface
    │   ├── LibraryEventManager.java       # Event dispatcher (subject)
    │   └── LoggingEventListener.java      # Logging observer
    └── strategy/
        ├── SearchStrategy.java            # Search strategy interface
        ├── TitleSearchStrategy.java       # Search by title
        ├── AuthorSearchStrategy.java      # Search by author
        └── IsbnSearchStrategy.java        # Search by ISBN
```

## Class Diagram

```mermaid
classDiagram
    class Book {
        -String title
        -String author
        -String isbn
        -int publicationYear
        -boolean available
        +getTitle() String
        +getAuthor() String
        +getIsbn() String
        +isAvailable() boolean
        +setAvailable(boolean)
    }

    class Patron {
        -String id
        -String name
        -String email
        -String phone
        -List~LendingRecord~ borrowingHistory
        +getBorrowingHistory() List~LendingRecord~
        +addLendingRecord(LendingRecord)
    }

    class LendingRecord {
        -Book book
        -Patron patron
        -LocalDate checkoutDate
        -LocalDate returnDate
        +isActive() boolean
        +setReturnDate(LocalDate)
    }

    class BookService {
        -List~Book~ books
        -LibraryEventManager eventManager
        +addBook(Book)
        +removeBook(String) boolean
        +updateBook(String, String, String, int)
        +findByIsbn(String) Book
        +search(SearchStrategy, String) List~Book~
        +getAvailableBooks() List~Book~
        +getBorrowedBooks() List~Book~
    }

    class PatronService {
        -List~Patron~ patrons
        +addPatron(Patron)
        +updatePatron(String, String, String, String)
        +findById(String) Patron
    }

    class LendingService {
        -List~LendingRecord~ lendingRecords
        -LibraryEventManager eventManager
        +checkoutBook(Book, Patron) LendingRecord
        +returnBook(Book, Patron)
        +getActiveLendings() List~LendingRecord~
    }

    class SearchStrategy {
        <<interface>>
        +search(List~Book~, String) List~Book~
    }

    class TitleSearchStrategy {
        +search(List~Book~, String) List~Book~
    }

    class AuthorSearchStrategy {
        +search(List~Book~, String) List~Book~
    }

    class IsbnSearchStrategy {
        +search(List~Book~, String) List~Book~
    }

    class LibraryEventListener {
        <<interface>>
        +onEvent(LibraryEvent)
    }

    class LibraryEventManager {
        -Map~LibraryEventType, List~ listeners
        +subscribe(LibraryEventType, LibraryEventListener)
        +unsubscribe(LibraryEventType, LibraryEventListener)
        +notify(LibraryEvent)
    }

    class LibraryEvent {
        -LibraryEventType type
        -String message
    }

    class LibraryEventType {
        <<enumeration>>
        BOOK_ADDED
        BOOK_REMOVED
        BOOK_CHECKED_OUT
        BOOK_RETURNED
    }

    class LoggingEventListener {
        +onEvent(LibraryEvent)
    }

    LendingRecord --> Book
    LendingRecord --> Patron
    Patron --> LendingRecord : borrowingHistory

    BookService --> Book
    BookService --> LibraryEventManager
    BookService --> SearchStrategy : uses

    PatronService --> Patron

    LendingService --> LendingRecord
    LendingService --> LibraryEventManager

    SearchStrategy <|.. TitleSearchStrategy
    SearchStrategy <|.. AuthorSearchStrategy
    SearchStrategy <|.. IsbnSearchStrategy

    LibraryEventListener <|.. LoggingEventListener
    LibraryEventManager --> LibraryEventListener
    LibraryEventManager --> LibraryEvent
    LibraryEvent --> LibraryEventType
```

## How to Compile and Run

```bash
# From the project root directory
cd src
javac com/library/Main.java
java com.library.Main
```

## Technologies

- **Java** (no external dependencies)
- **java.util.logging** — Logging framework
- **Java Collections** — `List`, `Map`, `EnumMap` for data management
- **Java Streams** — Functional-style search and filtering
