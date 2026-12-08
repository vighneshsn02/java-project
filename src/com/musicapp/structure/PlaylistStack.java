package com.musicapp.structure;

import java.util.ArrayList;
import java.util.EmptyStackException;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Custom generic LIFO Stack implementation for playlist history management.
 * Supports push, pop, peek, isEmpty, size, clear, and top-down snapshot listing.
 */
public class PlaylistStack<T> {
    private static class Node<E> {
        final E data;
        final Node<E> next;

        Node(E data, Node<E> next) {
            this.data = data;
            this.next = next;
        }
    }

    private Node<T> top;
    private int size;

    public PlaylistStack() {
        this.top = null;
        this.size = 0;
    }

    /** Pushes an item onto the top of the stack. */
    public void push(T item) {
        if (item == null) {
            throw new IllegalArgumentException("Cannot push null item onto PlaylistStack.");
        }
        top = new Node<>(item, top);
        size++;
    }

    /** Removes and returns the item at the top of the stack. */
    public T pop() {
        if (isEmpty()) {
            throw new EmptyStackException();
        }
        T value = top.data;
        top = top.next;
        size--;
        return value;
    }

    /** Returns the item at the top of the stack without removing it. */
    public T peek() {
        if (isEmpty()) {
            throw new EmptyStackException();
        }
        return top.data;
    }

    public boolean isEmpty() {
        return top == null;
    }

    public int size() {
        return size;
    }

    public void clear() {
        top = null;
        size = 0;
    }

    /**
     * Searches for an item in the stack.
     * Returns the 1-based position from the top of the stack (1 = top), or -1 if not found.
     */
    public int search(T target) {
        return searchBy(item -> Objects.equals(item, target));
    }

    /**
     * Searches for the first item matching the predicate from top to bottom.
     * Returns the 1-based position from the top of the stack (1 = top), or -1 if not found.
     */
    public int searchBy(Predicate<T> matcher) {
        int position = 1;
        Node<T> current = top;
        while (current != null) {
            if (matcher.test(current.data)) {
                return position;
            }
            current = current.next;
            position++;
        }
        return -1;
    }

    /**
     * Returns all 1-based positions (from top of stack) matching the predicate.
     */
    public List<Integer> searchAllPositions(Predicate<T> matcher) {
        List<Integer> positions = new ArrayList<>();
        int position = 1;
        Node<T> current = top;
        while (current != null) {
            if (matcher.test(current.data)) {
                positions.add(position);
            }
            current = current.next;
            position++;
        }
        return positions;
    }

    /**
     * Returns elements ordered from top of the stack (most recent) to bottom.
     */
    public List<T> toListTopDown() {
        List<T> items = new ArrayList<>(size);
        Node<T> current = top;
        while (current != null) {
            items.add(current.data);
            current = current.next;
        }
        return items;
    }
}
