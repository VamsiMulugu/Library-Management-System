package library;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

/** Business logic of the library: books, members, issuing, returning and fines. */
public class LibraryService {
    public static final int LOAN_DAYS = 14;
    public static final int FINE_PER_DAY = 2;   // rupees per day after the due date
    public static final int MAX_BOOKS = 3;

    private final Map<String, Book> books = new LinkedHashMap<>();
    private final Map<String, Member> members = new LinkedHashMap<>();

    // ---------- books and members ----------
    public void addBook(Book book) {
        if (books.containsKey(book.getId())) {
            throw new LibraryException("A book with id " + book.getId() + " already exists");
        }
        books.put(book.getId(), book);
    }

    public void addMember(Member member) {
        if (members.containsKey(member.getId())) {
            throw new LibraryException("A member with id " + member.getId() + " already exists");
        }
        members.put(member.getId(), member);
    }

    public Book getBook(String id) {
        Book book = books.get(id);
        if (book == null) throw new BookNotFoundException(id);
        return book;
    }

    public Member getMember(String id) {
        Member member = members.get(id);
        if (member == null) throw new MemberNotFoundException(id);
        return member;
    }

    public Collection<Book> getAllBooks() { return books.values(); }
    public Collection<Member> getAllMembers() { return members.values(); }

    // ---------- issue and return ----------
    public void issueBook(String memberId, String bookId, LocalDate issueDate) {
        Member member = getMember(memberId);
        Book book = getBook(bookId);
        if (!book.isAvailable()) throw new BookNotAvailableException(book.getTitle());
        if (member.getIssuedBooks().size() >= MAX_BOOKS) {
            throw new LimitExceededException(member.getName(), MAX_BOOKS);
        }
        book.setAvailable(false);
        member.getIssuedBooks().put(bookId, issueDate);
    }

    /** Returns the book and gives back the fine to pay (0 if returned on time). */
    public int returnBook(String memberId, String bookId, LocalDate returnDate) {
        Member member = getMember(memberId);
        Book book = getBook(bookId);
        LocalDate issueDate = member.getIssuedBooks().get(bookId);
        if (issueDate == null) {
            throw new LibraryException(member.getName() + " has not borrowed '" + book.getTitle() + "'");
        }
        int fine = calculateFine(issueDate, returnDate);
        member.getIssuedBooks().remove(bookId);
        book.setAvailable(true);
        return fine;
    }

    public int calculateFine(LocalDate issueDate, LocalDate returnDate) {
        long daysKept = ChronoUnit.DAYS.between(issueDate, returnDate);
        long lateDays = Math.max(0, daysKept - LOAN_DAYS);
        return (int) (lateDays * FINE_PER_DAY);
    }

    // ---------- search and reports ----------
    public List<Book> searchByTitle(String text) {
        String q = text.toLowerCase();
        return books.values().stream()
                .filter(b -> b.getTitle().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public List<Book> searchByAuthor(String text) {
        String q = text.toLowerCase();
        return books.values().stream()
                .filter(b -> b.getAuthor().toLowerCase().contains(q))
                .collect(Collectors.toList());
    }

    public List<Book> availableBooks() {
        return books.values().stream().filter(Book::isAvailable).collect(Collectors.toList());
    }

    public Map<String, Long> countByCategory() {
        return books.values().stream()
                .collect(Collectors.groupingBy(Book::getCategory, TreeMap::new, Collectors.counting()));
    }

    /** Lines describing every book that is past its due date on the given day. */
    public List<String> overdueReport(LocalDate today) {
        List<String> lines = new ArrayList<>();
        for (Member m : members.values()) {
            for (Map.Entry<String, LocalDate> e : m.getIssuedBooks().entrySet()) {
                LocalDate due = e.getValue().plusDays(LOAN_DAYS);
                if (today.isAfter(due)) {
                    long late = ChronoUnit.DAYS.between(due, today);
                    lines.add(String.format("%s - '%s' is %d day(s) overdue (fine so far: Rs %d)",
                            m.getName(), getBook(e.getKey()).getTitle(), late, late * FINE_PER_DAY));
                }
            }
        }
        return lines;
    }
}
