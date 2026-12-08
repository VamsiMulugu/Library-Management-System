# Library Management System

A console application in core Java for managing books, members, issuing and returning books, and fines.

## Features
- Add books and members, view all books, view available books
- Search books by title or author (case-insensitive)
- Issue a book (loan period 14 days, maximum 3 books per member)
- Return a book and calculate the fine (Rs 2 per day after the due date)
- Overdue report and books-per-category report
- Data is saved to text files, so it is kept between runs

## Concepts used
- Object-oriented design: Book, Member, LibraryService, FileStorage, with encapsulation
- Collections: HashMap, LinkedHashMap, TreeMap, List
- Java Streams: filtering, searching and grouping (`Collectors.groupingBy`)
- Custom exception hierarchy: `LibraryException` and its subclasses for each error case
- `java.time.LocalDate` for dates and `ChronoUnit` for date calculations
- File I/O with `java.nio.file`
- Unit tests for the business logic (14 tests)

## Project structure
```
src/library/    Book, Member, LibraryService, FileStorage, Main and the exception classes
test/library/   LibraryServiceTests (14 tests, plain Java)
```

## How to run
Needs JDK 17 or later (tested on JDK 21).

```
javac -d out src/library/*.java test/library/*.java
java -cp out library.Main                    # run the application
java -cp out library.LibraryServiceTests     # run the tests
```
Sample ids on first run: members M01, M02 and books B101 to B105.

## Possible improvements
- Convert the tests to JUnit 5
- Use a MySQL database with JDBC instead of text files
- Turn it into a Spring Boot REST API
