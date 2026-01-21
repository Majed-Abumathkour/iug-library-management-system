# iug-library-management-system
A Java Application — Data Structures and Algorithms Practical (CSCI2109) — Final Project
# Library Management System (CSCI2109)

[YouTube Playlist](https://youtube.com/playlist?list=PLXDhlGKpiSWDIDrEV_axVc3wtwxe1PTHc&si=w4ZxclcVpTjPvXf1)

This repository contains a Java console application for the Data Structures and Algorithms Practical course (CSCI2109). The project is delivered in phases. Phase 1 builds the core library features using fixed-size arrays. Phase 2 refactors the storage to custom linear data structures and adds waitlists, undo, and service desk requests.

## Project Structure
- `src/librarymanagementsystem/LibraryManagementSystem.java` - Main menu, input handling, and feature logic.
- `src/librarymanagementsystem/Book.java` - Book model and waitlist management.
- `src/librarymanagementsystem/Action.java` - Undo action record (Phase 2).
- `src/librarymanagementsystem/Request.java` - Service desk request record (Phase 2).
- `src/librarymanagementsystem/datastructures/` - Custom data structures:
  - `ArrayList.java`
  - `LinkedList.java`
  - `Stack.java`
  - `Queue.java`

## How To Run
- Open the project in NetBeans, or
- Run with Ant:
  - `ant -f build.xml`

## Phase 1 (Array-Based)
Phase 1 implements a basic library system using fixed-size arrays.

Features:
- Add books with unique IDs.
- Borrow books with availability checks.
- Return borrowed books.
- View library inventory.
- View borrowed books.

Validation rules:
- No empty ID/title.
- No duplicate book IDs.
- Cannot borrow non-existent books.
- Cannot borrow already borrowed books.
- Cannot return books that are not borrowed.

Recording:
- [Phase 1 Video](https://youtu.be/jPPWh9m_pAs)

## Phase 2 (Refactor  Data Structures)
Phase 2 refactors the core storage to dynamic linear data structures and adds new features.

Refactoring:
- Replace fixed arrays with a custom `ArrayList` for library and borrowed storage.
- Remove manual counters and rely on list size.

New features:
- Waitlist per book using a custom `LinkedList` (FIFO order).
- Automatic assignment to the first waitlisted user when a book is returned.
- Undo last action using a custom `Stack` (LIFO order).
- Service desk requests using a custom `Queue` (FIFO order).
- Updated menu options to include waitlist, undo, and requests.

Integration behavior:
- Borrow/return validation is reused by request processing.
- Undo restores availability, borrowed list, and waitlist state correctly.

Recording:
- [Phase 2 Video](https://youtu.be/8KjgnrdmABo)

## Data Structures (Custom Implementations)
- ArrayList: dynamic array with resize logic.
- LinkedList: singly linked list with head and tail.
- Stack: LIFO built on LinkedList (push/pop at head).
- Queue: FIFO built on LinkedList (enqueue at tail, dequeue at head).

## Notes
- Only linear data structures are used.
- No built-in Java collections (Stack/Queue/LinkedList) or hash-based structures.
