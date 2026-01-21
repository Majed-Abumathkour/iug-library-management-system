package librarymanagementsystem;

/**
 * @author Majed A. M. Abumathkour - 120221624
 * 
 * Represents an undoable action in the system.
 *
 * This captures the minimum state needed to roll back an operation while
 * keeping the implementation simple and consistent with the Phase 2 stack.
 */
public class Action {

    public enum Type {
        ADD_BOOK,
        BORROW_BOOK,
        RETURN_BOOK,
        JOIN_WAITLIST
    }

    private final Type type;
    private final Book book;
    private final String waitlistUser;
    private final String autoAssignedUser;

    private Action(Type type, Book book, String waitlistUser, String autoAssignedUser) {
        this.type = type;
        this.book = book;
        this.waitlistUser = waitlistUser;
        this.autoAssignedUser = autoAssignedUser;
    }

    public static Action addBook(Book book) {
        return new Action(Type.ADD_BOOK, book, null, null);
    }

    public static Action borrowBook(Book book) {
        return new Action(Type.BORROW_BOOK, book, null, null);
    }

    public static Action returnBook(Book book, String autoAssignedUser) {
        return new Action(Type.RETURN_BOOK, book, null, autoAssignedUser);
    }

    public static Action joinWaitlist(Book book, String userName) {
        return new Action(Type.JOIN_WAITLIST, book, userName, null);
    }

    public Type getType() {
        return type;
    }

    public Book getBook() {
        return book;
    }

    public String getWaitlistUser() {
        return waitlistUser;
    }

    public String getAutoAssignedUser() {
        return autoAssignedUser;
    }
}
