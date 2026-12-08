package library;

/** A book in the library. */
public class Book {
    private final String id;
    private final String title;
    private final String author;
    private final String category;
    private boolean available = true;

    public Book(String id, String title, String author, String category) {
        this.id = id;
        this.title = title;
        this.author = author;
        this.category = category;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getCategory() { return category; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    @Override
    public String toString() {
        return String.format("%-6s %-32s %-22s %-12s %s",
                id, title, author, category, available ? "Available" : "Issued");
    }
}
