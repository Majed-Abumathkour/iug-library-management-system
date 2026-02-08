# Library Management System (CSCI2109)

Java console application for the Data Structures and Algorithms Practical course at IUG.

## YouTube
- Playlist: [Project Playlist](https://youtube.com/playlist?list=PLXDhlGKpiSWDIDrEV_axVc3wtwxe1PTHc&si=w4ZxclcVpTjPvXf1)
- Phase 1 recording: [Phase 1 Video](https://youtu.be/jPPWh9m_pAs)
- Phase 2 recording: [Phase 2 Video](https://youtu.be/8KjgnrdmABo)
- Phase 3 recording: [Phase 3 Video](https://youtu.be/43n8AggonwA)

## Project Overview
This project is implemented in phases:
- Phase 1: core library features using array-based storage.
- Phase 2: refactor to custom linear data structures and add undo, waitlist, and requests.
- Phase 3: add a comparator-based Binary Search Tree index for sorted output and faster ID-based operations.

## Project Structure
- `src/librarymanagementsystem/LibraryManagementSystem.java`: main menu, input handling, and integration logic.
- `src/librarymanagementsystem/Book.java`: book model and per-book waitlist behavior.
- `src/librarymanagementsystem/Action.java`: undo action model with typed factory methods.
- `src/librarymanagementsystem/Request.java`: service desk request model.
- `src/librarymanagementsystem/datastructures/`: custom linear data structures.
- `src/librarymanagementsystem/trees/`: Phase 3 tree index classes.

## Custom Data Structures Used
- `ArrayList<E>`: core storage for library inventory and borrowed books.
- `LinkedList<E>`: waitlists and internal base for stack/queue operations.
- `Stack<E>`: undo history (LIFO).
- `Queue<E>`: request processing order and BFS traversal support.
- `BinaryTree<E>`: Phase 3 BST index for book IDs.

## Phase 1 Features
- Add books with unique IDs.
- Borrow books with availability checks.
- Return books.
- View full library inventory.
- View borrowed books.

## Phase 2 Features
- Replace fixed arrays with custom `ArrayList`.
- Add per-book waitlist using custom `LinkedList`.
- Auto-assign returned books to first waitlisted user.
- Add Undo Last Action using custom `Stack`.
- Add request queue using custom `Queue`.

## Phase 3 Features
- Add BST index classes:
- `BookIndexEntry` for key-value style entries (`bookId` + `Book`).
- `BookIdComparator` for comparator-based ordering.
- `BinaryTree` for insert, delete, contains, traversals, range search, and height.
- Add menu options:
- Remove Book.
- View inventory sorted by book ID (`InOrder`).
- Search book by ID (`contains`).
- Find books by ID range (`rangeSearch` with pruning).
- Tree Explorer:
- InOrder, PreOrder, PostOrder, Breadth-first traversal.
- Tree height.
- Keep `ArrayList` storage and BST index synchronized on add, remove, and undo.

## How To Run
From project root:

```powershell
javac -d build\classes (Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName })
java -cp build\classes librarymanagementsystem.LibraryManagementSystem
```

Or run with Ant in NetBeans using the project `build.xml`.

## Main Menu (Current)
1. Add Book
2. Remove Book
3. Borrow Book
4. Return Book
5. View Library Inventory (Original)
6. View Borrowed Books
7. Join Waitlist
8. Undo Last Action
9. Add Request
10. Process Next Request
11. View Pending Requests
12. View Inventory Sorted by Book ID (BST InOrder)
13. Search Book by ID (BST contains)
14. Find Books by ID Range (BST rangeSearch)
15. Tree Explorer (Traversals + Height)
16. Exit

## Notes
- Core storage operations use custom data structures.
- No built-in Java collection implementations are used for stack/queue/list behavior in project logic.