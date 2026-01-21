package librarymanagementsystem;

import librarymanagementsystem.datastructures.LinkedList;

/**
 *
 * @author Majed A. M. Abumathkour - 120221624
 *
 * this class represents a Book object with:
 *
 * 1- bookId (unique) - String
 *
 * 2- title - String
 *
 * 3- availability status (available / borrowed) - Boolean (defaut = true =
 * avialable)
 *
 * - Constructor: Book(String bookId, String title)
 *
 * - getters: getBookId(), getTitle(), isAvailable()
 *
 * - Setter: setAvailable(boolean available)
 *
 * - Waitlist: each borrowed book can hold a FIFO waitlist of user names,
 *   implemented with the custom LinkedList from Phase 2.
 *
 * - toString() format: B101 - Clean Code (Available) B101 - Clean Code
 * (Borrowed)
 */
public class Book {

    // Private fields (encapsulation)
    private String bookId;
    private String title;
    private boolean available = true; // initialized to true
    private final LinkedList<String> waitlist;

    /**
     * Constructor
     */
    public Book(String bookId, String title) {
        this.bookId = bookId;
        this.title = title;
        // available is by default true
        this.waitlist = new LinkedList<>();
    }

    // Getter methods (Encapsulation)
    public String getBookId() {
        return bookId;
    }

    public String getTitle() {
        return title;
    }

    public boolean isAvailable() {
        return available;
    }

    // Setter method (encapsulation)
    public void setAvailable(boolean available) {
        this.available = available;
    }

    /**
     * Returns true if no users are waiting for this book.
     */
    public boolean isWaitlistEmpty() {
        return waitlist.isEmpty();
    }

    /**
     * Adds a user to the end of the waitlist (FIFO) if not already present.
     * Duplicate prevention is case-insensitive to keep the list fair.
     */
    public boolean addToWaitlist(String userName) {
        if (isUserOnWaitlist(userName)) {
            return false;
        }
        waitlist.addLast(userName);
        return true;
    }

    /**
     * Removes and returns the next user in line, or null if empty.
     */
    public String popNextWaitlistUser() {
        return waitlist.removeFirst();
    }

    /**
     * Removes a user from the waitlist (case-insensitive).
     * This is used by the undo feature to revert a join operation.
     */
    public boolean removeFromWaitlist(String userName) {
        String actual = findWaitlistUser(userName);
        if (actual == null) {
            return false;
        }
        return waitlist.remove(actual);
    }

    /**
     * Inserts a user at the front of the waitlist.
     * This is used when undoing a return that auto-assigned a user.
     */
    public void addToWaitlistFront(String userName) {
        waitlist.addFirst(userName);
    }

    /**
     * Checks for a user in the waitlist (case-insensitive).
     */
    public boolean isUserOnWaitlist(String userName) {
        return findWaitlistUser(userName) != null;
    }

    private String findWaitlistUser(String userName) {
        for (String existing : waitlist) {
            if (existing.equalsIgnoreCase(userName)) {
                return existing;
            }
        }
        return null;
    }

    /**
     * format: Book_ID - Book_Name (Available) || book_Id - Book_name (borrowed)
     */
//   1
    @Override // (Polymorphism)
//   every java class implicitly extends java.lang.Object
    public String toString() {
        String status = available ? "Available" : "Borrowed";
        return bookId + " - " + title + " (" + status + ")";
    }
}
