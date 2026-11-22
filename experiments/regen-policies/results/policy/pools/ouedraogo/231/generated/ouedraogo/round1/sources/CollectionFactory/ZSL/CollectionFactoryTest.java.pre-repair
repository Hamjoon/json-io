package com.cedarsoftware.io.factory;

import com.cedarsoftware.io.JsonIoException;
import com.cedarsoftware.io.JsonObject;
import com.cedarsoftware.io.Resolver;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Deque;
import java.util.LinkedList;
import java.util.NavigableSet;
import java.util.Queue;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;

import static org.junit.Assert.*;

public class CollectionFactoryTest {

    private final CollectionFactory factory = new CollectionFactory();

    /** Helper method to invoke the factory with null JsonObject/Resolver (they are unused). */
    private Object createInstance(Class<?> clazz) {
        return factory.newInstance(clazz, null, null);
    }

    @Test
    public void testDequeReturnsArrayDeque() {
        Object result = createInstance(Deque.class);
        assertTrue("Result should be an ArrayDeque", result instanceof ArrayDeque);
        assertEquals(ArrayDeque.class, result.getClass());
    }

    @Test
    public void testArrayDequeClassIsHandledByDequeBranch() {
        Object result = createInstance(ArrayDeque.class);
        // ArrayDeque implements Deque, so the Deque branch must win.
        assertTrue(result instanceof ArrayDeque);
        assertEquals(ArrayDeque.class, result.getClass());
    }

    @Test
    public void testQueueReturnsLinkedList() {
        Object result = createInstance(Queue.class);
        assertTrue("Result should be a LinkedList", result instanceof LinkedList);
        assertEquals(LinkedList.class, result.getClass());
    }

    @Test
    public void testLinkedListClassIsHandledByQueueBranch() {
        Object result = createInstance(LinkedList.class);
        // LinkedList implements Queue (and List) but Queue is checked before List.
        assertTrue(result instanceof LinkedList);
        assertEquals(LinkedList.class, result.getClass());
    }

    @Test
    public void testListReturnsArrayList() {
        Object result = createInstance(List.class);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
        assertEquals(ArrayList.class, result.getClass());
    }

    @Test
    public void testArrayListClassIsHandledByListBranch() {
        Object result = createInstance(ArrayList.class);
        assertTrue(result instanceof ArrayList);
        assertEquals(ArrayList.class, result.getClass());
    }

    @Test
    public void testNavigableSetReturnsTreeSet() {
        Object result = createInstance(NavigableSet.class);
        assertTrue("Result should be a TreeSet", result instanceof TreeSet);
        assertEquals(TreeSet.class, result.getClass());
    }

    @Test
    public void testSortedSetReturnsTreeSet() {
        Object result = createInstance(SortedSet.class);
        assertTrue("Result should be a TreeSet", result instanceof TreeSet);
        assertEquals(TreeSet.class, result.getClass());
    }

    @Test
    public void testTreeSetClassIsHandledByNavigableSetBranch() {
        Object result = createInstance(TreeSet.class);
        // TreeSet implements NavigableSet, so that branch wins.
        assertTrue(result instanceof TreeSet);
        assertEquals(TreeSet.class, result.getClass());
    }

    @Test
    public void testSetReturnsLinkedHashSet() {
        Object result = createInstance(Set.class);
        assertTrue("Result should be a LinkedHashSet", result instanceof java.util.LinkedHashSet);
        assertEquals(java.util.LinkedHashSet.class, result.getClass());
    }

    @Test
    public void testLinkedHashSetClassIsHandledBySetBranch() {
        Object result = createInstance(java.util.LinkedHashSet.class);
        assertTrue(result instanceof java.util.LinkedHashSet);
        assertEquals(java.util.LinkedHashSet.class, result.getClass());
    }

    @Test
    public void testCollectionInterfaceReturnsArrayList() {
        Object result = createInstance(Collection.class);
        assertTrue("Result should be an ArrayList", result instanceof ArrayList);
        assertEquals(ArrayList.class, result.getClass());
    }

    /**
     * A minimal concrete Collection implementation that does NOT implement
     * List, Set, Queue, Deque, SortedSet or NavigableSet. This allows us to
     * verify the fallback branch that returns a plain ArrayList.
     */
    private static class SimpleCollection<E> implements Collection<E> {
        private final java.util.ArrayList<E> backing = new java.util.ArrayList<>();

        @Override public int size() { return backing.size(); }
        @Override public boolean isEmpty() { return backing.isEmpty(); }
        @Override public boolean contains(Object o) { return backing.contains(o); }
        @Override public java.util.Iterator<E> iterator() { return backing.iterator(); }
        @Override public Object[] toArray() { return backing.toArray(); }
        @Override public <T> T[] toArray(T[] a) { return backing.toArray(a); }
        @Override public boolean add(E e) { return backing.add(e); }
        @Override public boolean remove(Object o) { return backing.remove(o); }
        @Override public boolean containsAll(java.util.Collection<?> c) { return backing.containsAll(c); }
        @Override public boolean addAll(java.util.Collection<? extends E> c) { return backing.addAll(c); }
        @Override public boolean removeAll(java.util.Collection<?> c) { return backing.removeAll(c); }
        @Override public boolean retainAll(java.util.Collection<?> c) { return backing.retainAll(c); }
        @Override public void clear() { backing.clear(); }
    }

    @Test
    public void testCustomCollectionFallsBackToArrayList() {
        Object result = createInstance(SimpleCollection.class);
        assertTrue("Result should be an ArrayList for unknown Collection types", result instanceof ArrayList);
        assertEquals(ArrayList.class, result.getClass());
    }

    @Test
    public void testFactoryThrowsExceptionForNonCollectionClass() {
        try {
            createInstance(String.class);
            fail("Expected JsonIoException for non-collection class");
        } catch (JsonIoException ex) {
            assertTrue("Exception message should contain the class name",
                    ex.getMessage().contains(String.class.getName()));
        }
    }

    @Test
    public void testFactoryThrowsExceptionWhenClassIsNull() {
        try {
            createInstance(null);
            fail("Expected NullPointerException when class is null");
        } catch (NullPointerException expected) {
            // Expected – the factory tries to call isAssignableFrom on null.
        }
    }
}
