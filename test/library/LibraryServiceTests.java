package library;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Simple unit tests with no external libraries, so they run with plain Java.
 * Run: java -cp out library.LibraryServiceTests
 */
public class LibraryServiceTests {
    private static int passed = 0;
    private static int failed = 0;

    public static void main(String[] args) throws Exception {
        test("issue book marks it unavailable", LibraryServiceTests::issueMarksUnavailable);
        test("return book makes it available again", LibraryServiceTests::returnMakesAvailable);
        test("no fine when returned within 14 days", LibraryServiceTests::noFineOnTime);
        test("fine is Rs 2 per late day", LibraryServiceTests::fineForLateReturn);
        test("issuing an already issued book fails", LibraryServiceTests::issueTwiceFails);
        test("member cannot borrow more than 3 books", LibraryServiceTests::limitExceeded);
        test("unknown book id throws BookNotFoundException", LibraryServiceTests::unknownBook);
        test("unknown member id throws MemberNotFoundException", LibraryServiceTests::unknownMember);
        test("returning a book not borrowed fails", LibraryServiceTests::returnNotBorrowed);
        test("duplicate book id is rejected", LibraryServiceTests::duplicateBook);
        test("search by title ignores case", LibraryServiceTests::searchByTitle);
        test("books are counted per category", LibraryServiceTests::countByCategory);
        test("overdue report lists late books", LibraryServiceTests::overdueReport);
        test("data survives save and load", LibraryServiceTests::saveAndLoad);

        System.out.println("\nPassed: " + passed + "  Failed: " + failed);
        if (failed > 0) System.exit(1);
    }

    // ---------- helpers ----------
    private interface TestCase { void run() throws Exception; }

    private static void test(String name, TestCase tc) {
        try {
            tc.run();
            passed++;
            System.out.println("PASS  " + name);
        } catch (Throwable t) {
            failed++;
            System.out.println("FAIL  " + name + "  ->  " + t);
        }
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }

    private static <T extends Throwable> void expectThrows(Class<T> type, Runnable action) {
        try {
            action.run();
        } catch (Throwable t) {
            if (type.isInstance(t)) return;
            throw new AssertionError("Expected " + type.getSimpleName() + " but got " + t);
        }
        throw new AssertionError("Expected " + type.getSimpleName() + " but nothing was thrown");
    }

    private static LibraryService sampleLibrary() {
        LibraryService lib = new LibraryService();
        lib.addBook(new Book("B1", "Effective Java", "Joshua Bloch", "Java"));
        lib.addBook(new Book("B2", "Head First Java", "Kathy Sierra", "Java"));
        lib.addBook(new Book("B3", "Clean Code", "Robert Martin", "Software"));
        lib.addBook(new Book("B4", "Algorithms", "Thomas Cormen", "Algorithms"));
        lib.addMember(new Member("M1", "Ravi"));
        lib.addMember(new Member("M2", "Sneha"));
        return lib;
    }

    // ---------- tests ----------
    private static void issueMarksUnavailable() {
        LibraryService lib = sampleLibrary();
        lib.issueBook("M1", "B1", LocalDate.of(2026, 1, 1));
        check(!lib.getBook("B1").isAvailable(), "book should be unavailable");
        check(lib.getMember("M1").getIssuedBooks().containsKey("B1"), "member should hold the book");
    }

    private static void returnMakesAvailable() {
        LibraryService lib = sampleLibrary();
        lib.issueBook("M1", "B1", LocalDate.of(2026, 1, 1));
        lib.returnBook("M1", "B1", LocalDate.of(2026, 1, 5));
        check(lib.getBook("B1").isAvailable(), "book should be available");
        check(lib.getMember("M1").getIssuedBooks().isEmpty(), "member should hold nothing");
    }

    private static void noFineOnTime() {
        LibraryService lib = sampleLibrary();
        lib.issueBook("M1", "B1", LocalDate.of(2026, 1, 1));
        int fine = lib.returnBook("M1", "B1", LocalDate.of(2026, 1, 15)); // exactly 14 days
        check(fine == 0, "fine should be 0 but was " + fine);
    }

    private static void fineForLateReturn() {
        LibraryService lib = sampleLibrary();
        lib.issueBook("M1", "B1", LocalDate.of(2026, 1, 1));
        int fine = lib.returnBook("M1", "B1", LocalDate.of(2026, 1, 20)); // 19 days, 5 late
        check(fine == 10, "fine should be 10 but was " + fine);
    }

    private static void issueTwiceFails() {
        LibraryService lib = sampleLibrary();
        lib.issueBook("M1", "B1", LocalDate.of(2026, 1, 1));
        expectThrows(BookNotAvailableException.class,
                () -> lib.issueBook("M2", "B1", LocalDate.of(2026, 1, 2)));
    }

    private static void limitExceeded() {
        LibraryService lib = sampleLibrary();
        LocalDate day = LocalDate.of(2026, 1, 1);
        lib.issueBook("M1", "B1", day);
        lib.issueBook("M1", "B2", day);
        lib.issueBook("M1", "B3", day);
        expectThrows(LimitExceededException.class, () -> lib.issueBook("M1", "B4", day));
    }

    private static void unknownBook() {
        LibraryService lib = sampleLibrary();
        expectThrows(BookNotFoundException.class,
                () -> lib.issueBook("M1", "B99", LocalDate.of(2026, 1, 1)));
    }

    private static void unknownMember() {
        LibraryService lib = sampleLibrary();
        expectThrows(MemberNotFoundException.class,
                () -> lib.issueBook("M99", "B1", LocalDate.of(2026, 1, 1)));
    }

    private static void returnNotBorrowed() {
        LibraryService lib = sampleLibrary();
        expectThrows(LibraryException.class,
                () -> lib.returnBook("M1", "B1", LocalDate.of(2026, 1, 1)));
    }

    private static void duplicateBook() {
        LibraryService lib = sampleLibrary();
        expectThrows(LibraryException.class,
                () -> lib.addBook(new Book("B1", "Another", "Someone", "Java")));
    }

    private static void searchByTitle() {
        LibraryService lib = sampleLibrary();
        check(lib.searchByTitle("JAVA").size() == 2, "expected 2 books matching 'JAVA'");
        check(lib.searchByAuthor("martin").size() == 1, "expected 1 book by 'martin'");
    }

    private static void countByCategory() {
        LibraryService lib = sampleLibrary();
        check(lib.countByCategory().get("Java") == 2L, "expected 2 Java books");
        check(lib.countByCategory().get("Software") == 1L, "expected 1 Software book");
    }

    private static void overdueReport() {
        LibraryService lib = sampleLibrary();
        lib.issueBook("M1", "B1", LocalDate.of(2026, 1, 1));
        check(lib.overdueReport(LocalDate.of(2026, 1, 10)).isEmpty(), "nothing should be overdue yet");
        check(lib.overdueReport(LocalDate.of(2026, 1, 20)).size() == 1, "one book should be overdue");
    }

    private static void saveAndLoad() throws Exception {
        LibraryService lib = sampleLibrary();
        lib.issueBook("M1", "B1", LocalDate.of(2026, 1, 1));
        Path folder = Files.createTempDirectory("library-test");
        FileStorage storage = new FileStorage(folder);
        storage.save(lib);
        LibraryService loaded = storage.load();
        check(loaded.getAllBooks().size() == 4, "all books should be loaded");
        check(!loaded.getBook("B1").isAvailable(), "B1 should still be issued");
        check(loaded.getMember("M1").getIssuedBooks().get("B1").equals(LocalDate.of(2026, 1, 1)),
                "issue date should be kept");
    }
}
