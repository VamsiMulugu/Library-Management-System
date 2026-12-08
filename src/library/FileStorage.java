package library;

import java.io.IOException;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/** Saves and loads the library to simple text files so data survives restarts. */
public class FileStorage {
    private static final String SEP = "\\|";
    private final Path booksFile;
    private final Path membersFile;

    public FileStorage(Path folder) {
        this.booksFile = folder.resolve("books.txt");
        this.membersFile = folder.resolve("members.txt");
    }

    public void save(LibraryService service) throws IOException {
        List<String> bookLines = new ArrayList<>();
        for (Book b : service.getAllBooks()) {
            bookLines.add(String.join("|", b.getId(), b.getTitle(), b.getAuthor(),
                    b.getCategory(), String.valueOf(b.isAvailable())));
        }
        List<String> memberLines = new ArrayList<>();
        for (Member m : service.getAllMembers()) {
            StringBuilder loans = new StringBuilder();
            for (Map.Entry<String, LocalDate> e : m.getIssuedBooks().entrySet()) {
                if (loans.length() > 0) loans.append(",");
                loans.append(e.getKey()).append(":").append(e.getValue());
            }
            memberLines.add(String.join("|", m.getId(), m.getName(), loans.toString()));
        }
        Files.write(booksFile, bookLines);
        Files.write(membersFile, memberLines);
    }

    public LibraryService load() throws IOException {
        LibraryService service = new LibraryService();
        if (!Files.exists(booksFile) || !Files.exists(membersFile)) return service;

        for (String line : Files.readAllLines(booksFile)) {
            if (line.isBlank()) continue;
            String[] p = line.split(SEP, -1);
            Book book = new Book(p[0], p[1], p[2], p[3]);
            book.setAvailable(Boolean.parseBoolean(p[4]));
            service.addBook(book);
        }
        for (String line : Files.readAllLines(membersFile)) {
            if (line.isBlank()) continue;
            String[] p = line.split(SEP, -1);
            Member member = new Member(p[0], p[1]);
            if (!p[2].isEmpty()) {
                for (String loan : p[2].split(",")) {
                    String[] kv = loan.split(":");
                    member.getIssuedBooks().put(kv[0], LocalDate.parse(kv[1]));
                }
            }
            service.addMember(member);
        }
        return service;
    }
}
