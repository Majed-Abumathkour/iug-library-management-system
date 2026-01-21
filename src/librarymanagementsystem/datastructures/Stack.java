package librarymanagementsystem.datastructures;

/**
 * Majed A. M. Abumathkour - 120221624
 * 
 * A stack (LIFO) implementation built on top of the custom LinkedList.
 *
 * This supports the Phase 2 undo feature, where the last action is undone first.
 */
public class Stack<E> {

    private final LinkedList<E> list;

    public Stack() {
        list = new LinkedList<>();
    }

    public int size() {
        return list.size();
    }

    public boolean isEmpty() {
        return list.isEmpty();
    }

    public void push(E element) {
        // Push is constant-time by inserting at the head O(1).
        list.addFirst(element);
    }

    public E pop() {
        // Pop removes and returns the most recently pushed element.
        return list.removeFirst();
    }

    public E top() {
        return list.first();
    }
}
