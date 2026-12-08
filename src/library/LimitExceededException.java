package library;

public class LimitExceededException extends LibraryException {
    public LimitExceededException(String name, int max) {
        super(name + " has already borrowed the maximum of " + max + " books");
    }
}
