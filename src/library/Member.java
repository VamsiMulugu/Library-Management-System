package library;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

/** A library member and the books currently issued to them. */
public class Member {
    private final String id;
    private final String name;
    // bookId -> date the book was issued
    private final Map<String, LocalDate> issuedBooks = new HashMap<>();

    public Member(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public Map<String, LocalDate> getIssuedBooks() { return issuedBooks; }

    @Override
    public String toString() {
        return String.format("%-6s %-20s Books issued: %d", id, name, issuedBooks.size());
    }
}
