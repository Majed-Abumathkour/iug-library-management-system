package librarymanagementsystem;

import java.util.Scanner;
import librarymanagementsystem.datastructures.ArrayList;
import librarymanagementsystem.datastructures.Queue;
import librarymanagementsystem.datastructures.Stack;

/**
 * @author Majed A. M. Abumathkour - 120221624
 * 
 * Phase 2 refactor of the Library Management System.
 *
 * Changes compared to Phase 1:
 * - Replaced fixed arrays with a custom dynamic ArrayList for core storage.
 * - Added per-book waitlists using a custom LinkedList.
 * - Added undo functionality using a custom Stack.
 * - Added service desk requests using a custom Queue.
 */
public class LibraryManagementSystem {

    // Core storage (dynamic, no fixed limits).
    private static final ArrayList<Book> library = new ArrayList<>();
    private static final ArrayList<Book> borrowed = new ArrayList<>();

    // Undo history (LIFO) for the "Undo Last Action" use case.
    private static final Stack<Action> actionHistory = new Stack<>();

    // Service desk request queue (FIFO).
    private static final Queue<Request> requestQueue = new Queue<>();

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
                    borrowBook();
                    break;
                case 3:
                    returnBook();
                    break;
                case 4:
                    viewLibraryInventory();
                    break;
                case 5:
                    viewBorrowedBooks();
                    break;
                case 6:
                    joinWaitlist();
                    break;
                case 7:
                    undoLastAction();
                    break;
                case 8:
                    addRequest();
                    break;
                case 9:
                    processNextRequest();
                    break;
                case 10:
                    viewPendingRequests();
                    break;
                case 11:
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
        System.out.println("2. Borrow Book");
        System.out.println("3. Return Book");
        System.out.println("4. View Library Inventory");
        System.out.println("5. View Borrowed Books");
        System.out.println("6. Join Waitlist");
        System.out.println("7. Undo Last Action");
        System.out.println("8. Add Request");
        System.out.println("9. Process Next Request");
        System.out.println("10. View Pending Requests");
        System.out.println("11. Exit");
        System.out.print("Enter your choice (1-11): ");
    }

    /**
     * Reads a valid menu choice between 1 and 11.
     * This keeps the menu robust against non-integer inputs.
     */
    private static int readMenuChoice() {
        while (true) {
            String line = scanner.nextLine().trim();
            try {
                int choice = Integer.parseInt(line);
                if (choice >= 1 && choice <= 11) {
                    return choice;
                }
                System.out.print("Invalid option. Enter a number between 1 and 11: ");
            } catch (NumberFormatException e) {
                System.out.print("Invalid input. Enter a number between 1 and 11: ");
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
        actionHistory.push(Action.addBook(book));

        System.out.println("Book added successfully.");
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

    private static void removeFromLibraryIfPresent(Book book) {
        int index = findBookIndexInLibrary(book.getBookId());
        if (index != -1) {
            library.remove(index);
        }
    }
}
