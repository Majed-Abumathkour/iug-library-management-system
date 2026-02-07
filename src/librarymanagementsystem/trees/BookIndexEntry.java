package librarymanagementsystem.trees;

import librarymanagementsystem.Book;

/**
 * A lightweight entry stored in the BST index.
 *
 * we keep the bookId as the primary key used for ordering,
 * and a reference to the Book so we can display the full title/status
 * when traversing the tree.
 */
public class BookIndexEntry {

    private final String bookId;
    private final Book book;

    public BookIndexEntry(String bookId, Book book) {
        this.bookId = bookId;
        this.book = book;
    }

    public String getBookId() {
        return bookId;
    }

    public Book getBook() {
        return book;
    }

    /**
     * Display format used by BST traversals (ID + title + availability).
     */
    @Override
    public String toString() {
        if (book == null) {
            return bookId + " - (Unknown Title)";
        }
        return book.toString();
    }
}
