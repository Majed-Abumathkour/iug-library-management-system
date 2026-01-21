package librarymanagementsystem.datastructures;

import java.util.Iterator;

/**
 * Majed A. M. Abumathkour - 120221624
 * 
 * A queue (FIFO) implementation built on top of the custom LinkedList.
 *
 * This supports the Phase 2 service desk requests feature.
 */
public class Queue<E> implements Iterable<E> {

    private final LinkedList<E> list;

    public Queue() {
        list = new LinkedList<>();
    }

    public int size() {
        return list.size();
    }

    public boolean isEmpty() {
        return list.isEmpty();
    }

    public void enqueue(E element) {
        // Enqueue at the rear of the queue.
        list.addLast(element);
    }

    public E dequeue() {
        // Dequeue removes from the front of the queue.
        return list.removeFirst();
    }

    public E first() {
        return list.first();
    }

    @Override
    public Iterator<E> iterator() {
        return list.iterator();
    }
}
