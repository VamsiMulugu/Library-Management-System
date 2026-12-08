package library;

public class BookNotFoundException extends LibraryException {
    public BookNotFoundException(String id) {
        super("No book found with id " + id);
    }
}
