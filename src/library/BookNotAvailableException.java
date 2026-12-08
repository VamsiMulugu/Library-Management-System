package library;

public class BookNotAvailableException extends LibraryException {
    public BookNotAvailableException(String title) {
        super("'" + title + "' is already issued to another member");
    }
}
