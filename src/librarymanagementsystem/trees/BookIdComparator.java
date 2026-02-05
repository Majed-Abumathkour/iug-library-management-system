package librarymanagementsystem.trees;

import java.util.Comparator;

/**
 * Comparator for BookIndexEntry, ordered by bookId (case-insensitive).
 * This matches the course requirement for a comparator-based BST.
 */
public class BookIdComparator implements Comparator<BookIndexEntry> {

    @Override
    public int compare(BookIndexEntry a, BookIndexEntry b) {
        if (a == null && b == null) {
            return 0;
        }
        if (a == null) {
            return -1;
        }
        if (b == null) {
            return 1;
        }
        return a.getBookId().compareToIgnoreCase(b.getBookId());
    }
}
