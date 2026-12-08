package library;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/** Console menu for the Library Management System. */
public class Main {
    public static void main(String[] args) throws IOException {
        FileStorage storage = new FileStorage(Path.of("data"));
        java.nio.file.Files.createDirectories(Path.of("data"));
        LibraryService library = storage.load();
        if (library.getAllBooks().isEmpty()) loadSampleData(library);

        Scanner in = new Scanner(System.in);
        boolean running = true;
        while (running) {
            printMenu();
            String choice = in.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> library.getAllBooks().forEach(System.out::println);
                    case "2" -> library.availableBooks().forEach(System.out::println);
                    case "3" -> {
                        System.out.print("Search text: ");
                        String text = in.nextLine();
                        List<Book> found = library.searchByTitle(text);
                        found.addAll(library.searchByAuthor(text).stream()
                                .filter(b -> !found.contains(b)).toList());
                        if (found.isEmpty()) System.out.println("No books found.");
                        found.forEach(System.out::println);
                    }
                    case "4" -> {
                        System.out.print("Book id: ");
                        String id = in.nextLine().trim();
                        System.out.print("Title: ");
                        String title = in.nextLine().trim();
                        System.out.print("Author: ");
                        String author = in.nextLine().trim();
                        System.out.print("Category: ");
                        String category = in.nextLine().trim();
                        library.addBook(new Book(id, title, author, category));
                        System.out.println("Book added.");
                    }
                    case "5" -> {
                        System.out.print("Member id: ");
                        String id = in.nextLine().trim();
                        System.out.print("Name: ");
                        String name = in.nextLine().trim();
                        library.addMember(new Member(id, name));
                        System.out.println("Member added.");
                    }
                    case "6" -> {
                        System.out.print("Member id: ");
                        String memberId = in.nextLine().trim();
                        System.out.print("Book id: ");
                        String bookId = in.nextLine().trim();
                        library.issueBook(memberId, bookId, LocalDate.now());
                        System.out.println("Book issued. Due in " + LibraryService.LOAN_DAYS + " days.");
                    }
                    case "7" -> {
                        System.out.print("Member id: ");
                        String memberId = in.nextLine().trim();
                        System.out.print("Book id: ");
                        String bookId = in.nextLine().trim();
                        int fine = library.returnBook(memberId, bookId, LocalDate.now());
                        System.out.println(fine == 0 ? "Book returned. No fine."
                                : "Book returned. Fine to pay: Rs " + fine);
                    }
                    case "8" -> library.getAllMembers().forEach(System.out::println);
                    case "9" -> {
                        List<String> report = library.overdueReport(LocalDate.now());
                        if (report.isEmpty()) System.out.println("No overdue books.");
                        report.forEach(System.out::println);
                    }
                    case "10" -> {
                        for (Map.Entry<String, Long> e : library.countByCategory().entrySet()) {
                            System.out.println(e.getKey() + ": " + e.getValue() + " book(s)");
                        }
                    }
                    case "0" -> {
                        storage.save(library);
                        System.out.println("Data saved. Goodbye!");
                        running = false;
                    }
                    default -> System.out.println("Invalid choice, try again.");
                }
            } catch (LibraryException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n===== Library Management System =====");
        System.out.println(" 1. View all books");
        System.out.println(" 2. View available books");
        System.out.println(" 3. Search by title or author");
        System.out.println(" 4. Add a book");
        System.out.println(" 5. Add a member");
        System.out.println(" 6. Issue a book");
        System.out.println(" 7. Return a book");
        System.out.println(" 8. View members");
        System.out.println(" 9. Overdue report");
        System.out.println("10. Books per category");
        System.out.println(" 0. Save and exit");
        System.out.print("Choose: ");
    }

    private static void loadSampleData(LibraryService library) {
        library.addBook(new Book("B101", "Effective Java", "Joshua Bloch", "Java"));
        library.addBook(new Book("B102", "Head First Java", "Kathy Sierra", "Java"));
        library.addBook(new Book("B103", "Clean Code", "Robert C. Martin", "Software"));
        library.addBook(new Book("B104", "Introduction to Algorithms", "Thomas Cormen", "Algorithms"));
        library.addBook(new Book("B105", "Database System Concepts", "Abraham Silberschatz", "Database"));
        library.addMember(new Member("M01", "Ravi"));
        library.addMember(new Member("M02", "Sneha"));
    }
}
