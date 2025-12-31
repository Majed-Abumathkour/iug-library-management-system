package librarymanagementsystem;

/**
 *
 * @author Majed Mathkour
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
 * - toString() format: B101 - Clean Code (Available) B101 - Clean Code
 * (Borrowed)
 */
public class Book {

    // Private fields (encapsulation)
    private String bookId;
    private String title;
    private boolean available = true; // initialized to true

    /**
     * Constructor
     */
    public Book(String bookId, String title) {
        this.bookId = bookId;
        this.title = title;
        // available is by default true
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
