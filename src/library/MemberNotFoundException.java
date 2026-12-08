package library;

public class MemberNotFoundException extends LibraryException {
    public MemberNotFoundException(String id) {
        super("No member found with id " + id);
    }
}
