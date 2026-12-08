package library;

/** Base class for all library related errors. */
public class LibraryException extends RuntimeException {
    public LibraryException(String message) {
        super(message);
    }
}
