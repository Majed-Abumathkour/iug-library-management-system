package librarymanagementsystem;

import java.util.Scanner;

/**
 *
 * @author Majed A. M. Abumathkour - 120221624
 *
 * simple library management system application
 *
 * - Menu options:
 *
 * 1) add Book (max 5)
 *
 * 2) borrow Book(max 3)
 *
 * 3) return Book (shift borrowed array left after removal)
 *
 * 4) View Library inventory
 *
 * 5) view borrowed books
 *
 * 6) Exit
 *
 * Rules:
 *
 * - no empty id/title
 *
 * - no dupllicates
 *
 * - cannot exceed capacities (5 total books, 3 borowed books)
 *
 * - cannot borrow non-existent books
 *
 * - can't borrow already borrowed books
 *
 * - Can not return not borrowed bboks
 */
public class LibraryManagementSystem {

    // Fixed Arrays Varialbes
    private static final int MAX_BOOKS = 5;
    private static final int MAX_BORROWED = 3;

    // fixed arrays (max total of 5 books, and only 3 can be borrowed)
    private static final Book[] library = new Book[MAX_BOOKS];
    private static final Book[] borrowed = new Book[MAX_BORROWED];

    // Counters of total books, and number of books borrowed.
    private static int bookCount = 0;
    private static int borrowedCount = 0;

//    to take user input.
    private static final Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        while (true) {
//          Seperation of concerns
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
                    System.out.println("Thank you for using my application\n"
                            + "Made with <3 by MAJED A. M. ABUMATHKOUR - 120221624\n"
                            + "Goodbye!");
                    scanner.close();
                    return;
                // Default is not needed, because invalid inputs are handeled in  readMenuChoice(scanner)
            }
            System.out.println(); // blank line to seperate each operation, when the loop repeats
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
        System.out.println("6. Exit");
        System.out.print("Enter your choice (1-6): ");
    }

    /**
     * What it does:
     *
     * - handles non-integer input
     *
     * - enforces range 1..6.
     */
    private static int readMenuChoice() {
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

    /**
     * What it does:
     *
     * - handles Empty user inputs
     *
     * - it is used in all application core operations
     *
     * - it is not used in readMenuChoice(), because it handels it itslef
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
     * What it does:
     *
     * - all the functionality of readNonEmptyLine("")
     *
     * - used to add constraints on inputted bookIDs
     *
     * - for now it just prevents spaces in the middle of an id.
     */
    private static String readValidBookID() {
        while (true) {
            String bookID = readNonEmptyLine("Enter Book ID: ");
//            other constrainsts can be added here later.
            if (!bookID.contains(" ")) {
                return bookID;
            }
            System.out.println("Error: ID cannot contain a space.");
        }
    }

// ---------------------------------------- Searching Helpers ----------------------------------------
    /**
     * Returns index of the book in library array by ID, or -1 if not found.
     */
    private static int findBookIndexInLibrary(String bookId) {
        for (int i = 0; i < bookCount; i++) {
            if (library[i].getBookId().equalsIgnoreCase(bookId)) {
                return i;
            }
        }
        return -1;
    }

    /**
     * Returns index of the book in borrowed array by ID, or -1 if not found.
     */
    private static int findBookIndexInBorrowed(String bookId) {
        for (int i = 0; i < borrowedCount; i++) {
            if (borrowed[i].getBookId().equalsIgnoreCase(bookId)) {
                return i;
            }
        }
        return -1;
    }

    // ---------------------------------------- Core Operations ----------------------------------------
    private static void addBook() {
        if (bookCount >= MAX_BOOKS) {
            System.out.println("Error: Cannot add more than " + MAX_BOOKS + " books.");
            return;
        }

        String bookId = readValidBookID();
        String title = readNonEmptyLine("Enter Book Title: ");

        if (findBookIndexInLibrary(bookId) != -1) {
            System.out.println("Error: Duplicate Book ID. Each book must have a unique ID.");
            return;
        }

        library[bookCount] = new Book(bookId, title);
        bookCount++;

        System.out.println("Book added successfully.");
    }

    private static void borrowBook() {
        if (borrowedCount >= MAX_BORROWED) {
            System.out.println("Error: Cannot borrow more than " + MAX_BORROWED + " books at a time.");
            return;
        }

        if (bookCount == 0) {
            System.out.println("Error: Library is empty. Add books first.");
            return;
        }

        String bookId = readValidBookID();

        int libIndex = findBookIndexInLibrary(bookId);
        if (libIndex == -1) {
            System.out.println("Error: Book not found in library.");
            return;
        }
//        book here is just a reference of the book address, not the book itself
        Book book = library[libIndex];

        if (!book.isAvailable()) {
            System.out.println("Error: This book is already borrowed.");
            return;
        }

        // Mark as borrowed
        book.setAvailable(false);
        // store >>>reference<<< in borrowed array
        borrowed[borrowedCount] = book;
        borrowedCount++;

        System.out.println("Book borrowed successfully.");
    }

    private static void returnBook() {
        if (borrowedCount == 0) {
            System.out.println("Error: No borrowed books to return.");
            return;
        }

        String bookId = readValidBookID();

        if (findBookIndexInLibrary(bookId) == -1) {
            System.out.println("Error: Book not found in library at all.");
            return;
        }

        int borrowedIndex = findBookIndexInBorrowed(bookId);
        if (borrowedIndex == -1) {
            System.out.println("Error: This book was not borrowed.");
            return;
        }

        // The borrowed array stores the same Book object >>>reference<<< as the library array.
        // So marking it available here updates it for the library inventory too.
        borrowed[borrowedIndex].setAvailable(true);

        // Remove from borrowed array by shifting left
        // Note: we start the loop from borrowedIndex, not from 0
        for (int i = borrowedIndex; i < borrowedCount - 1; i++) {
            borrowed[i] = borrowed[i + 1];
        }

        // Clear last duplicate reference and decrement count
        borrowed[borrowedCount - 1] = null;
        borrowedCount--;

        System.out.println("Book returned successfully.");
    }

    private static void viewLibraryInventory() {
        System.out.println("----- Library Inventory -----");
        if (bookCount == 0) {
            System.out.println("No books in the library.");
            return;
        }

        for (int i = 0; i < bookCount; i++) {
            System.out.println(library[i]);
        }
    }

    private static void viewBorrowedBooks() {
        System.out.println("----- Borrowed Books -----");
        if (borrowedCount == 0) {
            System.out.println("No books are currently borrowed.");
            return;
        }

        for (int i = 0; i < borrowedCount; i++) {
//          Here we used toString(), but we may not use it just like viewLibraryInventory() function
            System.out.println(borrowed[i].toString());
        }
    }
}
