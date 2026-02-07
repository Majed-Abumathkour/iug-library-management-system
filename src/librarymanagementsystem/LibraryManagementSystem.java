package librarymanagementsystem;

import java.util.Scanner;
import librarymanagementsystem.datastructures.ArrayList;
import librarymanagementsystem.datastructures.Queue;
import librarymanagementsystem.datastructures.Stack;
import librarymanagementsystem.trees.BinaryTree;
import librarymanagementsystem.trees.BookIdComparator;
import librarymanagementsystem.trees.BookIndexEntry;

/**
 * @author Majed A. M. Abumathkour - 120221624
 * 
 * Phase 3 extension of the Library Management System.
 *
 * Changes compared to Phase 1:
 * - Replaced fixed arrays with a custom dynamic ArrayList for core storage.
 * - Added per-book waitlists using a custom LinkedList.
 * - Added undo functionality using a custom Stack.
 * - Added service desk requests using a custom Queue.
 * - Phase 3 adds a BST index for sorted inventory, fast search, range search,
 *   and a Tree Explorer traversal demo.
 */
public class LibraryManagementSystem {

    // Core storage (dynamic, no fixed limits).
    private static final ArrayList<Book> library = new ArrayList<>();
    private static final ArrayList<Book> borrowed = new ArrayList<>();

    // Undo history (LIFO) for the "Undo Last Action" use case.
    private static final Stack<Action> actionHistory = new Stack<>();

    // Service desk request queue (FIFO).
    private static final Queue<Request> requestQueue = new Queue<>();

    // BST index for books (Phase 3).
    private static final BinaryTree<BookIndexEntry> bookIndex = new BinaryTree<>();
    private static final BookIdComparator bookIdComparator = new BookIdComparator();

    // Input scanner for all user interactions.
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        while (true) {
            printMenu();
            int choice = readMenuChoice();

            switch (choice) {
                case 1:
                    addBook();
                    break;
                case 2:
                    removeBook();
                    break;
                case 3:
                    borrowBook();
                    break;
                case 4:
                    returnBook();
                    break;
                case 5:
                    viewLibraryInventory();
                    break;
                case 6:
                    viewBorrowedBooks();
                    break;
                case 7:
                    joinWaitlist();
                    break;
                case 8:
                    undoLastAction();
                    break;
                case 9:
                    addRequest();
                    break;
                case 10:
                    processNextRequest();
                    break;
                case 11:
                    viewPendingRequests();
                    break;
                case 12:
                    viewInventorySortedById();
                    break;
                case 13:
                    searchBookById();
                    break;
                case 14:
                    findBooksByIdRange();
                    break;
                case 15:
                    treeExplorer();
                    break;
                case 16:
                    System.out.println("Thank you for using my application\n"
                            + "Made with <3 by MAJED A. M. ABUMATHKOUR - 120221624\n"
                            + "Goodbye!");
                    scanner.close();
                    return;
            }
            System.out.println(); // blank line for readability between operations
        }
    }

// ---------------------------------------- Menu & Input Helpers ----------------------------------------
    private static void printMenu() {
        System.out.println("===== Simple Library Management System =====");
        System.out.println("1. Add Book");
        System.out.println("2. Remove Book");
        System.out.println("3. Borrow Book");
        System.out.println("4. Return Book");
        System.out.println("5. View Library Inventory (Original)");
        System.out.println("6. View Borrowed Books");
        System.out.println("7. Join Waitlist");
        System.out.println("8. Undo Last Action");
        System.out.println("9. Add Request");
        System.out.println("10. Process Next Request");
        System.out.println("11. View Pending Requests");
        System.out.println("12. View Inventory Sorted by Book ID (BST InOrder)");
        System.out.println("13. Search Book by ID (BST contains)");
        System.out.println("14. Find Books by ID Range (BST rangeSearch)");
        System.out.println("15. Tree Explorer (Traversals + Height)");
        System.out.println("16. Exit");
        System.out.print("Enter your choice (1-16): ");
    }

    /**
     * Reads a valid menu choice between 1 and 16.
     * This keeps the menu robust against non-integer inputs.
     */
    private static int readMenuChoice() {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                int choice = Integer.parseInt(line);
                if (choice >= 1 && choice <= 16) {
                    return choice;
                }
                System.out.print("Invalid option. Enter a number between 1 and 16: ");
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Enter a number between 1 and 16: ");
            }
        }
    }

    /**
     * Reads a non-empty line from the user.
     * Used to protect core operations from empty strings.
     */
    private static String readNonEmptyLine(String prompt) {
        while (true) {
            System.out.print(prompt);
            String s = scanner.nextLine().trim();
            if (!s.isEmpty()) {
                return s;
            }
            System.out.println("Error: input cannot be empty.");
        }
    }

    /**
     * Reads a valid book ID.
     * Currently only rejects spaces to keep IDs consistent.
     */
    private static String readValidBookID() {
        while (true) {
            String bookID = readNonEmptyLine("Enter Book ID: ");
            if (!bookID.contains(" ")) {
                return bookID;
            }
            System.out.println("Error: ID cannot contain a space.");
        }
    }

    /**
     * Reads a valid request type for the service desk queue.
     */
    private static Request.Type readRequestType() {
        while (true) {
            String input = readNonEmptyLine("Enter request type (1=Borrow, 2=Return): ");
            if (input.equalsIgnoreCase("1") || input.equalsIgnoreCase("borrow")) {
                return Request.Type.BORROW;
            }
            if (input.equalsIgnoreCase("2") || input.equalsIgnoreCase("return")) {
                return Request.Type.RETURN;
            }
            System.out.println("Invalid request type. Please enter 1 or 2.");
        }
    }

// ---------------------------------------- Searching Helpers ----------------------------------------
    /**
     * Returns index of the book in library list by ID, or -1 if not found.
     */
    private static int findBookIndexInLibrary(String bookId) {
        for (int i = 0; i < library.size(); i++) {
            if (library.get(i).getBookId().equalsIgnoreCase(bookId)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns index of the book in borrowed list by ID, or -1 if not found.
     */
    private static int findBookIndexInBorrowed(String bookId) {
        for (int i = 0; i < borrowed.size(); i++) {
            if (borrowed.get(i).getBookId().equalsIgnoreCase(bookId)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns the Book object from the library by ID, or null if not found.
     */
    private static Book findBookInLibrary(String bookId) {
        int index = findBookIndexInLibrary(bookId);
        if (index == -1) {
            return null;
        }
        return library.get(index);
    }

// ---------------------------------------- Core Operations ----------------------------------------
    /**
     * Adds a new book using the dynamic ArrayList storage.
     * Duplicate IDs are rejected to preserve Phase 1 validation rules.
     */
    private static void addBook() {
        String bookId = readValidBookID();
        String title = readNonEmptyLine("Enter Book Title: ");

        if (findBookIndexInLibrary(bookId) != -1) {
            System.out.println("Error: Duplicate Book ID. Each book must have a unique ID.");
            return;
        }

        Book book = new Book(bookId, title);
        library.add(book);
        // Keep the BST index in sync with the library storage.
        bookIndex.add(new BookIndexEntry(bookId, book), bookIdComparator);
        actionHistory.push(Action.addBook(book));

        System.out.println("Book added successfully.");
    }

    /**
     * Removes a book from the library and the BST index (US-T3).
     * This also removes the book from the borrowed list if present.
     */
    private static void removeBook() {
        String bookId = readValidBookID();
        Book book = findBookInLibrary(bookId);

        if (book == null) {
            System.out.println("Error: Book not found in library.");
            return;
        }

        boolean wasBorrowed = findBookIndexInBorrowed(bookId) != -1;

        // Remove from borrowed list if the book is currently borrowed.
        removeFromBorrowedIfPresent(book);

        // Remove from BST index and main library list.
        removeFromIndexIfPresent(book);
        removeFromLibraryIfPresent(book);

        // Record removal so undo can restore the book and its state.
        actionHistory.push(Action.removeBook(book, wasBorrowed));

        System.out.println("Book removed successfully.");
    }

/**
     * Manual borrow entry point (reads input then delegates to shared logic).
     */
    private static void borrowBook() {
        String bookId = readValidBookID();
        borrowBookById(bookId);
    }

    /**
     * Shared borrow logic used by both manual borrowing and request processing.
     * This ensures consistent validation across the system.
     */
    private static boolean borrowBookById(String bookId) {
        Book book = findBookInLibrary(bookId);
        if (book == null) {
            System.out.println("Error: Book not found in library.");
            return false;
        }

        if (!book.isAvailable()) {
            System.out.println("Error: This book is already borrowed.");
            return false;
        }

        book.setAvailable(false);
        addToBorrowedIfMissing(book);
        actionHistory.push(Action.borrowBook(book));

        System.out.println("Book borrowed successfully.");
        return true;
    }

    /**
     * Manual return entry point (reads input then delegates to shared logic).
     */
    private static void returnBook() {
        String bookId = readValidBookID();
        returnBookById(bookId);
    }

    /**
     * Shared return logic used by both manual returns and request processing.
     * Handles auto-assignment if a waitlist exists.
     */
    private static boolean returnBookById(String bookId) {
        Book book = findBookInLibrary(bookId);
        if (book == null) {
            System.out.println("Error: Book not found in library.");
            return false;
        }

        if (book.isAvailable()) {
            System.out.println("Error: This book is not currently borrowed.");
            return false;
        }

        int borrowedIndex = findBookIndexInBorrowed(bookId);
        if (borrowedIndex == -1) {
            System.out.println("Error: This book was not found in borrowed list.");
            return false;
        }

        // Return the book first, then auto-assign if waitlist exists.
        borrowed.remove(borrowedIndex);
        book.setAvailable(true);

        String autoAssignedUser = null;
        if (!book.isWaitlistEmpty()) {
            autoAssignedUser = book.popNextWaitlistUser();
            book.setAvailable(false);
            addToBorrowedIfMissing(book);
            System.out.println("Book returned and automatically assigned to: " + autoAssignedUser);
        } else {
            System.out.println("Book returned successfully.");
        }

        actionHistory.push(Action.returnBook(book, autoAssignedUser));
        return true;
    }

    /**
     * Joins the waitlist for a borrowed book using the custom LinkedList.
     */
    private static void joinWaitlist() {
        String bookId = readValidBookID();
        Book book = findBookInLibrary(bookId);

        if (book == null) {
            System.out.println("Error: Book not found in library.");
            return;
        }

        if (book.isAvailable()) {
            System.out.println("Error: This book is available. Waitlist is only for borrowed books.");
            return;
        }

        String userName = readNonEmptyLine("Enter your name: ");
        if (!book.addToWaitlist(userName)) {
            System.out.println("Error: You are already on this waitlist.");
            return;
        }

        actionHistory.push(Action.joinWaitlist(book, userName));
        System.out.println("You have joined the waitlist.");
    }

    /**
     * Undoes the last action using the custom Stack.
     * Each action restores the previous state of the system.
     */
    private static void undoLastAction() {
        if (actionHistory.isEmpty()) {
            System.out.println("No actions to undo.");
            return;
        }

        Action action = actionHistory.pop();
        Book book = action.getBook();

        switch (action.getType()) {
            case ADD_BOOK:
                // Remove the book from all storage to fully revert the add.
                removeFromBorrowedIfPresent(book);
                removeFromIndexIfPresent(book);
                removeFromLibraryIfPresent(book);
                book.setAvailable(true);
                System.out.println("Undo: Book addition removed.");
                break;
            case BORROW_BOOK:
                // Revert borrow by marking available and removing from borrowed list.
                book.setAvailable(true);
                removeFromBorrowedIfPresent(book);
                System.out.println("Undo: Borrow operation reverted.");
                break;
            case RETURN_BOOK:
                // Revert return by restoring borrowed status and waitlist if needed.
                String autoUser = action.getAutoAssignedUser();
                if (autoUser != null) {
                    book.addToWaitlistFront(autoUser);
                }
                book.setAvailable(false);
                addToBorrowedIfMissing(book);
                System.out.println("Undo: Return operation reverted.");
                break;
            case JOIN_WAITLIST:
                // Remove the user from the waitlist to undo the join.
                if (book.removeFromWaitlist(action.getWaitlistUser())) {
                    System.out.println("Undo: Waitlist join reverted.");
                } else {
                    System.out.println("Undo: Waitlist join could not be reverted (user not found).");
                }
                break;
            case REMOVE_BOOK:
                // Restore the book to library + BST, and borrowed state if needed.
                library.add(book);
                bookIndex.add(new BookIndexEntry(book.getBookId(), book), bookIdComparator);
                if (action.getWasBorrowed()) {
                    book.setAvailable(false);
                    addToBorrowedIfMissing(book);
                } else {
                    book.setAvailable(true);
                }
                System.out.println("Undo: Book removal reverted.");
                break;
            default:
                System.out.println("Undo: Unknown action type.");
                break;
        }
    }

    /**
     * Adds a new request to the service desk queue.
     */
    private static void addRequest() {
        Request.Type type = readRequestType();
        String bookId = readValidBookID();
        requestQueue.enqueue(new Request(type, bookId));
        System.out.println("Request added to queue.");
    }

    /**
     * Processes the next request in FIFO order.
     * Uses the same borrow/return validation as manual operations.
     */
    private static void processNextRequest() {
        if (requestQueue.isEmpty()) {
            System.out.println("No pending requests to process.");
            return;
        } 

        Request request = requestQueue.dequeue();
        System.out.println("Processing: " + request);

        if (request.getType() == Request.Type.BORROW) {
            borrowBookById(request.getBookId());
        } else {
            returnBookById(request.getBookId());
        }
    }

    /**
     * Displays all pending requests without modifying the queue.
     */
    private static void viewPendingRequests() {
        System.out.println("----- Pending Requests -----");
        if (requestQueue.isEmpty()) {
            System.out.println("No pending requests.");
            return;
        }

        int count = 1;
        for (Request request : requestQueue) {
            System.out.println(count + ". " + request);
            count++;
        }
    }

    private static void viewLibraryInventory() {
        System.out.println("----- Library Inventory -----");
        if (library.isEmpty()) {
            System.out.println("No books in the library.");
            return;
        }

        for (int i = 0; i < library.size(); i++) {
            System.out.println(library.get(i));
        }
    }

    private static void viewBorrowedBooks() {
        System.out.println("----- Borrowed Books -----");
        if (borrowed.isEmpty()) {
            System.out.println("No books are currently borrowed.");
            return;
        }

        for (int i = 0; i < borrowed.size(); i++) {
            System.out.println(borrowed.get(i));
        }
    }

// ---------------------------------------- Phase 3 BST Features ----------------------------------------
    /**
     * Displays the library inventory sorted by Book ID using BST InOrder traversal.
     */
    private static void viewInventorySortedById() {
        System.out.println("----- Inventory Sorted by Book ID (BST) -----");
        if (library.isEmpty()) {
            System.out.println("No books in the library.");
            return;
        }
        bookIndex.inOrder();
    }

    /**
     * Searches for a book by ID using the BST contains method.
     */
    private static void searchBookById() {
        String bookId = readValidBookID();
        BookIndexEntry probe = new BookIndexEntry(bookId, null);
        boolean found = bookIndex.contains(probe, bookIdComparator);
        if (!found) {
            System.out.println("Book not found in BST index.");
            return;
        }
        Book book = findBookInLibrary(bookId);
        if (book == null) {
            System.out.println("Book not found in library storage.");
            return;
        }
        System.out.println("Found: " + book);
    }

    /**
     * Finds books within an ID range using BST rangeSearch with pruning.
     */
    private static void findBooksByIdRange() {
        System.out.println("Enter the ID range (e.g., B100 to B250).");
        String minId = readValidBookID();
        String maxId = readValidBookID();

        BookIndexEntry minEntry = new BookIndexEntry(minId, null);
        BookIndexEntry maxEntry = new BookIndexEntry(maxId, null);

        // If user entered a reversed range, swap to keep min <= max.
        if (bookIdComparator.compare(minEntry, maxEntry) > 0) {
            BookIndexEntry tmp = minEntry;
            minEntry = maxEntry;
            maxEntry = tmp;
        }

        ArrayList<BookIndexEntry> results = bookIndex.rangeSearch(minEntry, maxEntry, bookIdComparator);
        if (results.isEmpty()) {
            System.out.println("No books found in this range.");
            return;
        }

        System.out.println("----- Range Search Results -----");
        for (int i = 0; i < results.size(); i++) {
            System.out.println(results.get(i));
        }
    }

    /**
     * Tree Explorer submenu that shows DFS/BFS traversals and tree height.
     */
    private static void treeExplorer() {
        if (library.isEmpty()) {
            System.out.println("Tree is empty. Add books first.");
            return;
        }

        while (true) {
            printTreeExplorerMenu();
            int choice = readTreeExplorerChoice();

            switch (choice) {
                case 1:
                    bookIndex.inOrder();
                    break;
                case 2:
                    bookIndex.preOrder();
                    break;
                case 3:
                    bookIndex.postOrder();
                    break;
                case 4:
                    bookIndex.breadthTraverse();
                    break;
                case 5:
                    System.out.println("Tree height: " + bookIndex.height());
                    break;
                case 6:
                    return;
            }
            System.out.println();
        }
    }

    private static void printTreeExplorerMenu() {
        System.out.println("----- Tree Explorer -----");
        System.out.println("1. InOrder traversal (sorted output)");
        System.out.println("2. PreOrder traversal (root-first)");
        System.out.println("3. PostOrder traversal (root-last)");
        System.out.println("4. Breadth-first traversal (level order)");
        System.out.println("5. Tree height");
        System.out.println("6. Back to main menu");
        System.out.print("Enter your choice (1-6): ");
    }

    private static int readTreeExplorerChoice() {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                int choice = Integer.parseInt(line);
                if (choice >= 1 && choice <= 6) {
                    return choice;
                }
                System.out.print("Invalid option. Enter a number between 1 and 6: ");
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Enter a number between 1 and 6: ");
            }
        }
    }

// ---------------------------------------- Storage Helpers ----------------------------------------
    private static void addToBorrowedIfMissing(Book book) {
        if (findBookIndexInBorrowed(book.getBookId()) == -1) {
            borrowed.add(book);
        }
    }

    private static void removeFromBorrowedIfPresent(Book book) {
        int index = findBookIndexInBorrowed(book.getBookId());
        if (index != -1) {
            borrowed.remove(index);
        }
    }

    private static void removeFromIndexIfPresent(Book book) {
        BookIndexEntry entry = new BookIndexEntry(book.getBookId(), book);
        bookIndex.delete(entry, bookIdComparator);
    }

    private static void removeFromLibraryIfPresent(Book book) {
        int index = findBookIndexInLibrary(book.getBookId());
        if (index != -1) {
            library.remove(index);
        }
    }
}
