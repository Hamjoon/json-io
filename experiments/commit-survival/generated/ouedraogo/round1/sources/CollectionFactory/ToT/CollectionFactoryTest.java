package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.LinkedList;
import java.util.PriorityQueue;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.Vector;

import static org.junit.Assert.*;

public class CollectionFactoryTest {

    private final CollectionFactory factory = new CollectionFactory();

    /**
     * Helper that invokes the factory with null JsonObject and Resolver
     * (they are not used by the implementation).
     */
    private Object newInstance(Class<?> clazz) {
        return factory.newInstance(clazz, null, null);
    }

    @Test
    public void testNewInstance_Deque_returnsArrayDeque() {
        Object result = newInstance(Deque.class);
        assertTrue("Result should be an ArrayDeque", result instanceof ArrayDeque);
        assertEquals(ArrayDeque.class, result.getClass());
    }

    @Test
    public void testNewInstance_Queue_returnsLinkedList() {
        // PriorityQueue implements Queue but not Deque, so it hits the Queue branch.
        Object result = newInstance(PriorityQueue.class);
        assertTrue("Result should be a LinkedList", result instanceof LinkedList);
        assertEquals(LinkedList.class, result.getClass());
    }

    @Test
    public void testNewInstance_List_returnsArrayList() {
        // Vector implements List but not Deque or Queue.
        Object result = newInstance(Vector.class);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
        assertEquals(ArrayList.class, result.getClass());
    }

    @Test
    public void testNewInstance_NavigableSet_returnsTreeSet() {
        Object result = newInstance(NavigableSet.class);
        assertTrue("Result should be a TreeSet", result instanceof TreeSet);
        assertEquals(TreeSet.class, result.getClass());
    }

    @Test
    public void testNewInstance_SortedSet_returnsTreeSet() {
        // Use a custom SortedSet implementation that does NOT implement NavigableSet.
        Object result = newInstance(MySortedSet.class);
        assertTrue("Result should be a TreeSet", result instanceof TreeSet);
        assertEquals(TreeSet.class, result.getClass());
    }

    @Test
    public void testNewInstance_Set_returnsLinkedHashSet() {
        // HashSet implements Set but not SortedSet/NavigableSet.
        Object result = newInstance(java.util.HashSet.class);
        assertTrue("Result should be a LinkedHashSet", result instanceof LinkedHashSet);
        assertEquals(LinkedHashSet.class, result.getClass());
    }

    @Test
    public void testNewInstance_Collection_returnsArrayList() {
        // Use a custom Collection that implements only Collection.
        Object result = newInstance(MyCollectionOnly.class);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
        assertEquals(ArrayList.class, result.getClass());
    }

    @Test
    public void testNewInstance_UnsupportedClass_throwsJsonIoException() {
        try {
            newInstance(String.class);
            fail("Expected JsonIoException to be thrown for unsupported class");
        } catch (JsonIoException ex) {
            assertTrue("Exception message should contain the class name",
                    ex.getMessage().contains(String.class.getName()));
        }
    }

    @Test
    public void testIsObjectFinal_defaultImplementation_returnsFalse() {
        // The default method in the interface returns false; ensure no exception is thrown.
        boolean result = factory.isObjectFinal();
        assertFalse("Default isObjectFinal should be false", result);
    }

    // -------------------------------------------------------------------------
    // Custom helper classes used for testing branches that have no concrete JDK
    // implementation (e.g., a SortedSet that does not also implement NavigableSet).
    // -------------------------------------------------------------------------

    /**
     * Minimal SortedSet implementation that delegates to an internal TreeSet.
     * It does NOT implement NavigableSet, allowing us to hit the SortedSet branch.
     */
    public static class MySortedSet<E> implements SortedSet<E> {
        private final TreeSet<E> delegate = new TreeSet<>();

        @Override public Comparator<? super E> comparator() { return delegate.comparator(); }
        @Override public SortedSet<E> subSet(E fromElement, E toElement) { return delegate.subSet(fromElement, toElement); }
        @Override public SortedSet<E> headSet(E toElement) { return delegate.headSet(toElement); }
        @Override public SortedSet<E> tailSet(E fromElement) { return delegate.tailSet(fromElement); }
        @Override public E first() { return delegate.first(); }
        @Override public E last() { return delegate.last(); }
        @Override public int size() { return delegate.size(); }
        @Override public boolean isEmpty() { return delegate.isEmpty(); }
        @Override public boolean contains(Object o) { return delegate.contains(o); }
        @Override public Iterator<E> iterator() { return delegate.iterator(); }
        @Override public Object[] toArray() { return delegate.toArray(); }
        @Override public <T> T[] toArray(T[] a) { return delegate.toArray(a); }
        @Override public boolean add(E e) { return delegate.add(e); }
        @Override public boolean remove(Object o) { return delegate.remove(o); }
        @Override public boolean containsAll(Collection<?> c) { return delegate.containsAll(c); }
        @Override public boolean addAll(Collection<? extends E> c) { return delegate.addAll(c); }
        @Override public boolean retainAll(Collection<?> c) { return delegate.retainAll(c); }
        @Override public boolean removeAll(Collection<?> c) { return delegate.removeAll(c); }
        @Override public void clear() { delegate.clear(); }
    }

    /**
     * Minimal Collection implementation that does not implement List, Set, Queue, or Deque.
     */
    public static class MyCollectionOnly<E> implements Collection<E> {
        private final ArrayList<E> delegate = new ArrayList<>();

        @Override public int size() { return delegate.size(); }
        @Override public boolean isEmpty() { return delegate.isEmpty(); }
        @Override public boolean contains(Object o) { return delegate.contains(o); }
        @Override public Iterator<E> iterator() { return delegate.iterator(); }
        @Override public Object[] toArray() { return delegate.toArray(); }
        @Override public <T> T[] toArray(T[] a) { return delegate.toArray(a); }
        @Override public boolean add(E e) { return delegate.add(e); }
        @Override public boolean remove(Object o) { return delegate.remove(o); }
        @Override public boolean containsAll(Collection<?> c) { return delegate.containsAll(c); }
        @Override public boolean addAll(Collection<? extends E> c) { return delegate.addAll(c); }
        @Override public boolean removeAll(Collection<?> c) { return delegate.removeAll(c); }
        @Override public boolean retainAll(Collection<?> c) { return delegate.retainAll(c); }
        @Override public void clear() { delegate.clear(); }
    }
}
