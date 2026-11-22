package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.Set;
import java.util.NavigableSet;

import static org.junit.Assert.*;

public class CollectionFactoryTest {

    private final CollectionFactory factory = new CollectionFactory();

    /**
     * Helper that calls the factory with dummy JsonObject/Resolver (both can be null because the
     * implementation does not use them).
     */
    private Object create(Class<?> clazz) {
        return factory.newInstance(clazz, null, null);
    }

    @Test
    public void testDequeBranchReturnsArrayDeque() {
        Object result = create(ArrayDeque.class); // ArrayDeque implements Deque
        assertTrue("Result should be an ArrayDeque", result instanceof ArrayDeque);
        // Ensure it is empty on creation
        assertTrue(((ArrayDeque<?>) result).isEmpty());
    }

    @Test
    public void testQueueBranchReturnsLinkedList() {
        // PriorityQueue implements Queue but NOT Deque
        Object result = create(PriorityQueue.class);
        assertTrue("Result should be a LinkedList", result instanceof LinkedList);
        assertTrue(((LinkedList<?>) result).isEmpty());
    }

    @Test
    public void testListBranchReturnsArrayList() {
        // ArrayList implements List but not Queue/Deque
        Object result = create(ArrayList.class);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
        assertTrue(((ArrayList<?>) result).isEmpty());
    }

    @Test
    public void testNavigableSetBranchReturnsTreeSet() {
        // TreeSet implements NavigableSet
        Object result = create(TreeSet.class);
        assertTrue("Result should be a TreeSet (NavigableSet case)", result instanceof TreeSet);
        assertTrue(((TreeSet<?>) result).isEmpty());
    }

    @Test
    public void testSortedSetBranchReturnsTreeSet() {
        // Use a custom SortedSet implementation that does NOT implement NavigableSet
        Object result = create(MySortedSet.class);
        assertTrue("Result should be a TreeSet (SortedSet case)", result instanceof TreeSet);
        assertTrue(((TreeSet<?>) result).isEmpty());
    }

    @Test
    public void testSetBranchReturnsLinkedHashSet() {
        // HashSet implements Set but not SortedSet/NavigableSet
        Object result = create(HashSet.class);
        assertTrue("Result should be a LinkedHashSet", result instanceof java.util.LinkedHashSet);
        assertTrue(((java.util.LinkedHashSet<?>) result).isEmpty());
    }

    @Test
    public void testCollectionBranchReturnsArrayList() {
        // Use a custom Collection implementation that is not List, Set, Queue, or Deque
        Object result = create(MyCollection.class);
        assertTrue("Result should be an ArrayList (Collection case)", result instanceof ArrayList);
        assertTrue(((ArrayList<?>) result).isEmpty());
    }

    @Test(expected = JsonIoException.class)
    public void testUnsupportedClassThrowsException() {
        try {
            factory.newInstance(String.class, null, null);
        } catch (JsonIoException ex) {
            // Verify the message contains the class name we passed
            assertTrue(ex.getMessage().contains("java.lang.String"));
            throw ex; // re‑throw to satisfy the expected exception rule
        }
    }

    // ------------------------------------------------------------------------
    // Helper classes used for the tests
    // ------------------------------------------------------------------------

    /**
     * Minimal SortedSet implementation that delegates to an internal TreeSet.
     * It does NOT implement NavigableSet, allowing us to hit the
     * {@code SortedSet.class.isAssignableFrom(c)} branch exclusively.
     */
    public static class MySortedSet<E> implements SortedSet<E> {
        private final TreeSet<E> delegate = new TreeSet<>();

        @Override public java.util.Comparator<? super E> comparator() { return delegate.comparator(); }
        @Override public SortedSet<E> subSet(E fromElement, E toElement) { return delegate.subSet(fromElement, toElement); }
        @Override public SortedSet<E> headSet(E toElement) { return delegate.headSet(toElement); }
        @Override public SortedSet<E> tailSet(E fromElement) { return delegate.tailSet(fromElement); }
        @Override public E first() { return delegate.first(); }
        @Override public E last() { return delegate.last(); }
        @Override public int size() { return delegate.size(); }
        @Override public boolean isEmpty() { return delegate.isEmpty(); }
        @Override public boolean contains(Object o) { return delegate.contains(o); }
        @Override public java.util.Iterator<E> iterator() { return delegate.iterator(); }
        @Override public Object[] toArray() { return delegate.toArray(); }
        @Override public <T> T[] toArray(T[] a) { return delegate.toArray(a); }
        @Override public boolean add(E e) { return delegate.add(e); }
        @Override public boolean remove(Object o) { return delegate.remove(o); }
        @Override public boolean containsAll(java.util.Collection<?> c) { return delegate.containsAll(c); }
        @Override public boolean addAll(java.util.Collection<? extends E> c) { return delegate.addAll(c); }
        @Override public boolean retainAll(java.util.Collection<?> c) { return delegate.retainAll(c); }
        @Override public boolean removeAll(java.util.Collection<?> c) { return delegate.removeAll(c); }
        @Override public void clear() { delegate.clear(); }
    }

    /**
     * Minimal Collection implementation that does NOT implement List, Set,
     * Queue, or Deque. It simply forwards all calls to an internal ArrayList.
     */
    public static class MyCollection<E> implements Collection<E> {
        private final java.util.ArrayList<E> delegate = new java.util.ArrayList<>();

        @Override public int size() { return delegate.size(); }
        @Override public boolean isEmpty() { return delegate.isEmpty(); }
        @Override public boolean contains(Object o) { return delegate.contains(o); }
        @Override public java.util.Iterator<E> iterator() { return delegate.iterator(); }
        @Override public Object[] toArray() { return delegate.toArray(); }
        @Override public <T> T[] toArray(T[] a) { return delegate.toArray(a); }
        @Override public boolean add(E e) { return delegate.add(e); }
        @Override public boolean remove(Object o) { return delegate.remove(o); }
        @Override public boolean containsAll(java.util.Collection<?> c) { return delegate.containsAll(c); }
        @Override public boolean addAll(java.util.Collection<? extends E> c) { return delegate.addAll(c); }
        @Override public boolean removeAll(java.util.Collection<?> c) { return delegate.removeAll(c); }
        @Override public boolean retainAll(java.util.Collection<?> c) { return delegate.retainAll(c); }
        @Override public void clear() { delegate.clear(); }
    }
}
