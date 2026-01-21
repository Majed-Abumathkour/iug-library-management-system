package librarymanagementsystem;

/**
 * @author Majed A. M. Abumathkour - 120221624
 * 
 * Represents a service desk request queued for processing.
 */
public class Request {

    public enum Type {
        BORROW,
        RETURN
    }

    private final Type type;
    private final String bookId;

    public Request(Type type, String bookId) {
        this.type = type;
        this.bookId = bookId;
    }

    public Type getType() {
        return type;
    }

    public String getBookId() {
        return bookId;
    }

    @Override
    public String toString() {
        String label = (type == Type.BORROW) ? "Borrow" : "Return";
        return label + " Request - Book ID: " + bookId;
    }
}
